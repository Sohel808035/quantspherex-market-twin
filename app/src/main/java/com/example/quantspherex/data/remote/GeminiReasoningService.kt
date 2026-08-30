package com.example.quantspherex.data.remote

import com.example.quantspherex.data.orchestrator.AiResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Delegation wrapper preserving backward compatibility.
 * All reasoning calls are routed through [GroqReasoningService] using Groq LLM (llama-3.3-70b-versatile).
 */
@Singleton
class GeminiReasoningService @Inject constructor(
    private val groqReasoningService: GroqReasoningService
) {

    suspend fun analyzeText(prompt: String): String? {
        return groqReasoningService.analyzeText(prompt)
    }

    suspend fun analyzeFinancialNews(
        ocrText: String,
        companyName: String,
        livePrice: Double,
        prevClose: Double,
        historicalPrices: List<Double>,
        similarEvents: List<com.example.quantspherex.data.orchestrator.MarketEvent>
    ): AiResult? {
        return groqReasoningService.analyzeFinancialNews(
            ocrText = ocrText,
            companyName = companyName,
            livePrice = livePrice,
            prevClose = prevClose,
            historicalPrices = historicalPrices,
            similarEvents = similarEvents
        )
    }
}