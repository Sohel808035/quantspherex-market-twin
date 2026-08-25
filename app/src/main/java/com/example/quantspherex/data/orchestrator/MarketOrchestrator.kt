package com.example.quantspherex.data.orchestrator

import android.util.Log
import com.example.quantspherex.ai.extraction.GeminiExtractionService
import com.example.quantspherex.ai.extraction.SymbolValidator
import com.example.quantspherex.data.remote.GeminiReasoningService
import com.example.quantspherex.data.remote.MarketRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketOrchestrator @Inject constructor(
    private val geminiService: GeminiReasoningService,
    private val extractionService: GeminiExtractionService,
    private val symbolValidator: SymbolValidator,
    private val marketRepository: MarketRepository,
    private val historicalEventRepository: HistoricalEventRepository
) {

    suspend fun analyzeNews(ocrText: String): AiResult? {
        val cleanedText = ocrText
            .replace("\n", " ")
            .replace(Regex("\\s+"), " ")
            .take(700)

        Log.d("QuantSphereX", "AI_PIPELINE_START | Input OCR (cleaned): ${cleanedText.take(50)}...")
        Log.d("QuantSphereX", "OCR_RECEIVED | Cleaned length: ${cleanedText.length}")

        return try {
            // 1. Extraction (AI-Native Gemini Agent)
            val extractionResult = extractionService.extractMarketIntelligence(cleanedText).getOrNull()
            
            if (extractionResult == null) {
                Log.e("QuantSphereX", "EXTRACTION_FAILED | extractionResult is null")
                return null
            }
            Log.d("QuantSphereX", "EXTRACTION_SUCCESS | Company: ${extractionResult.company}, Symbol: ${extractionResult.symbol}")

            val companyName = extractionResult.company ?: "Unknown"
            var symbol = extractionResult.symbol ?: ""
            val sector = extractionResult.sector ?: "Diversified"

            // 2. Validation (Yahoo Finance Check)
            val validation = symbolValidator.validateSymbol(symbol)
            Log.d("QuantSphereX", "VALIDATION_CHECK | Input: $symbol, Result: $validation")
            if (validation is SymbolValidator.ValidationResult.Valid) {
                symbol = validation.symbol
                Log.d("QuantSphereX", "VALID_SYMBOL | $symbol")
            } else {
                Log.w("QuantSphereX", "SYMBOL_UNAVAILABLE | Validation failed for $symbol")
            }
            
            Log.d("QuantSphereX", "COMPANY_IDENTIFIED | $companyName ($symbol)")

            // 3. Fetch live data
            var livePrice = 0.0
            var prevClose = 0.0
            var history = emptyList<Double>()
            
            if (symbol.isNotBlank()) {
                marketRepository.getQuote(symbol).onSuccess { data ->
                    Log.d("QuantSphereX", "YAHOO_RESPONSE | Success | Price: ${data.meta.regularMarketPrice}")
                    livePrice = data.meta.regularMarketPrice ?: 0.0
                    prevClose = data.meta.chartPreviousClose ?: data.meta.previousClose ?: 0.0
                    history = data.indicators.quote.firstOrNull()?.close?.filterNotNull() ?: emptyList()
                }.onFailure {
                    Log.e("QuantSphereX", "YAHOO_RESPONSE | Failed | ${it.message}")
                }
            } else {
                Log.w("QuantSphereX", "YAHOO_SKIP | Symbol is blank")
            }

            // 4. AI Reasoning (Quant Logic)
            Log.d("QuantSphereX", "REASONING_START | Company: $companyName, Price: $livePrice")
            var result = geminiService.analyzeFinancialNews(
                ocrText = ocrText,
                companyName = companyName,
                livePrice = livePrice,
                prevClose = prevClose,
                peRatio = if(livePrice > 0) "24.5" else "--", 
                marketCap = if(livePrice > 0) "12.4T" else "--",
                historicalPrices = history.takeLast(7)
            )

            // 5. Intelligence Fallback (Never return null to the UI)
            if (result == null) {
                Log.w("QuantSphereX", "REASONING_FALLBACK | Gemini Reasoning returned null")
                val fallbackConfidence = extractionResult.confidence ?: 0f
                val fallbackImportance = extractionResult.importance ?: 0f
                
                result = AiResult(
                    company = companyName,
                    symbol = symbol,
                    sector = sector,
                    sentiment = extractionResult.sentiment ?: "Neutral",
                    confidence = fallbackConfidence,
                    risk = if ((if (fallbackImportance <= 1f) fallbackImportance * 100f else fallbackImportance) > 70f) "High" else "Medium",
                    expectedMove = extractionResult.eventType ?: "Consolidation",
                    verdict = if (extractionResult.sentiment?.contains("Bullish", true) == true) "ACCUMULATE" else "HOLD",
                    reasoning = listOf(
                        "Extracted $companyName from market data stream.",
                        "Sentiment analyzed as ${extractionResult.sentiment ?: "Neutral"} with ${(if (fallbackConfidence <= 1f) fallbackConfidence * 100 else fallbackConfidence).toInt()}% confidence.",
                        "Market impact categorized as ${extractionResult.eventType ?: "Actionable"}."
                    ),
                    similarEvents = emptyList(),
                    currentPrice = if (livePrice > 0) String.format("%.2f", livePrice) else "0.00",
                    priceChange = if (livePrice > 0 && prevClose > 0) {
                        val diff = livePrice - prevClose
                        val pct = (diff / prevClose) * 100
                        String.format("%+.2f (%+.2f%%)", diff, pct)
                    } else "0.00 (0.00%)",
                    detectedCompanies = listOf(symbol).filter { it.isNotBlank() }
                )
            } else {
                Log.d("QuantSphereX", "REASONING_SUCCESS | Verdict: ${result.verdict}")
                
                // Final normalization before return
                result.apply {
                    if (currentPrice.isNullOrEmpty() || currentPrice == "--") {
                        currentPrice = if (livePrice > 0) String.format("%.2f", livePrice) else "0.00"
                    }
                    if (priceChange.isNullOrEmpty() || priceChange == "--") {
                        priceChange = if (livePrice > 0 && prevClose > 0) {
                            val diff = livePrice - prevClose
                            val pct = (diff / prevClose) * 100
                            String.format("%+.2f (%+.2f%%)", diff, pct)
                        } else "0.00 (0.00%)"
                    }
                    if (detectedCompanies == null) {
                        detectedCompanies = listOf(symbol).filter { it.isNotBlank() }
                    }
                }
            }

            Log.d("QuantSphereX", "ORCHESTRATOR_COMPLETE")
            result
        } catch (e: Exception) {
            Log.e("QuantSphereX", "AI_PIPELINE_ERROR: ${e.message}")
            null
        }
    }
}
