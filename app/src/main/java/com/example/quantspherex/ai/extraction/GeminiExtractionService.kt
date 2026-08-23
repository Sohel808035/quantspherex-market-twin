package com.example.quantspherex.ai.extraction

import android.util.Log
import com.example.quantspherex.data.remote.GeminiReasoningService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiExtractionService @Inject constructor(
    private val geminiService: GeminiReasoningService,
    private val jsonParser: JsonParser
) {

    suspend fun extractMarketIntelligence(ocrText: String): Result<MarketIntelligence> {
        Log.d("QuantSphereX", "EXTRACTION_START | Input OCR length: ${ocrText.length}")
        Log.d("QuantSphereX", "OCR_RECEIVED | Text: ${ocrText.take(50)}...")

        val prompt = """
            SYSTEM ROLE:
            You are a Financial Entity Extraction Engine for the Indian Stock Market.
            Your task is to identify primary companies and their symbols from messy financial OCR text.

            EXTRACTION RULES:
            1. Identify the Primary Company: Use official full names. 
               - "Asian Paints" -> "Asian Paints Limited"
               - "HDFC Bank" -> "HDFC Bank Limited"
               - "Reliance" -> "Reliance Industries Limited"
               - "Tata Motors" -> "Tata Motors Limited"
               - "Infosys" -> "Infosys Limited"
               - "TCS" -> "Tata Consultancy Services Limited"
            2. Extract NSE Symbol: Use standard tickers (e.g., HDFCBANK, RELIANCE, ASIANPAINT, TCS, INFY).
            3. Detect Sector: (e.g., Banking, IT, Consumer Durables, Energy).
            4. Detect Sentiment: Must be "Bullish", "Bearish", or "Neutral".
            5. Handle OCR Noise: Ignore generic terms like "Share Price", "LTP", "Chart".

            STRICT JSON SCHEMA (Return ONLY this, no backticks, no markdown):
            {
              "company": "Company Name or null",
              "symbol": "TICKER or null",
              "sector": "Sector or null",
              "exchange": "NSE",
              "eventType": "Market Action or null",
              "sentiment": "Neutral",
              "confidence": 0,
              "importance": 0,
              "priceFromImage": null,
              "detectedEntities": []
            }

            INPUT TEXT:
            $ocrText
        """.trimIndent()

        val rawResponse = geminiService.analyzeText(prompt)
        Log.d("QuantSphereX", "GEMINI_RAW_RESPONSE | Response exists: ${rawResponse != null}")
        
        return if (rawResponse != null) {
            Log.d("QuantSphereX", "GEMINI_JSON_SUCCESS | Parsing started")
            val parseResult = jsonParser.parse(rawResponse, MarketIntelligence::class.java)
            Log.d("QuantSphereX", "PARSED_JSON | Success: ${parseResult.isSuccess}")
            parseResult
        } else {
            Log.e("QuantSphereX", "GEMINI_EXTRACTION_FAILED | Empty response from Gemini")
            Result.failure(Exception("Gemini returned empty response"))
        }
    }
}
