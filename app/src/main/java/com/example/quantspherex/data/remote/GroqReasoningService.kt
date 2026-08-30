package com.example.quantspherex.data.remote

import android.util.Log
import com.example.quantspherex.BuildConfig
import com.example.quantspherex.data.orchestrator.AiResult
import com.google.gson.Gson
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroqReasoningService @Inject constructor(
    private val groqApiService: GroqApiService
) {
    private val gson = Gson()

    private val candidateModels = listOf(
        "groq/compound",
        "llama-3.3-70b-versatile",
        "openai/gpt-oss-120b",
        "qwen/qwen3.6-27b"
    )

    /**
     * Executes raw prompt against Groq LLM.
     * Returns extracted choices[0].message.content string.
     */
    suspend fun analyzeText(prompt: String): String? {
        val ocrLength = prompt.length
        Log.d("QuantSphereX", "================================")
        Log.d("QuantSphereX", "GROQ_REQUEST")
        Log.d("QuantSphereX", "OCR length = $ocrLength")

        val authHeader = "Bearer ${BuildConfig.GROQ_API_KEY}"

        for (modelName in candidateModels) {
            try {
                val request = GroqChatRequest(
                    model = modelName,
                    temperature = 0.2,
                    messages = listOf(
                        GroqMessage(
                            role = "system",
                            content = "You are a quantitative financial analyst. Return JSON only."
                        ),
                        GroqMessage(
                            role = "user",
                            content = prompt
                        )
                    )
                )

                val response = withTimeout(15000) {
                    groqApiService.chatCompletions(
                        authorization = authHeader,
                        request = request
                    )
                }

                if (response.isSuccessful) {
                    val body = response.body()
                    val content = body?.choices?.firstOrNull()?.message?.content

                    if (!content.isNullOrBlank()) {
                        Log.d("QuantSphereX", "GROQ_SUCCESS | Model: $modelName")
                        Log.d("QuantSphereX", "RESPONSE_PREVIEW=${content.take(150)}")
                        return content
                    }
                } else {
                    val code = response.code()
                    val errorBody = response.errorBody()?.string() ?: ""
                    Log.w("QuantSphereX", "GROQ_TRY_FAILED | Model $modelName HTTP $code: $errorBody")
                }
            } catch (e: Exception) {
                Log.w("QuantSphereX", "GROQ_TRY_EXCEPTION | Model $modelName: ${e.message}")
            }
        }

        Log.e("QuantSphereX", "GROQ_ERROR | All candidate models failed")
        return null
    }

    /**
     * Analyzes financial OCR text and live Yahoo metrics to generate AI reasoning JSON.
     */
    suspend fun analyzeFinancialNews(
        ocrText: String,
        companyName: String,
        livePrice: Double,
        prevClose: Double,
        historicalPrices: List<Double>,
        similarEvents: List<com.example.quantspherex.data.orchestrator.MarketEvent>
    ): AiResult? {
        val cleanedText = ocrText
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(700)

        val eventsContext = if (similarEvents.isEmpty()) {
            "No specific historical matches found in memory."
        } else {
            similarEvents.joinToString("\n") { event ->
                "- ${event.year}: ${event.title} | Impact: ${event.impact} | Summary: ${event.summary}"
            }
        }

        val prompt = """
You are a Senior Quantitative Analyst.
Analyze this scanned financial news and live stock metrics.

OCR News Text:
$cleanedText

Company: $companyName
Live Price: $livePrice
Previous Close: $prevClose
Historical Prices: ${historicalPrices.joinToString(",")}

Historical Context (Market Memory):
$eventsContext

Use only the supplied historical events. Never invent events, dates, returns, correlations, or historical prices.

Return STRICT JSON matching this exact schema only:
{
  "company": "$companyName",
  "symbol": "",
  "sector": "",
  "sentiment": "Bullish",
  "confidence": 85,
  "risk": "Low",
  "expectedMove": "Up 2.5%",
  "verdict": "BUY",
  "reasoning": ["Reason line 1", "Reason line 2", "Reason line 3"],
  "similarEvents": []
}
        """.trimIndent()

        Log.d("QuantSphereX", "GROQ_REASONING_START")
        val rawResponse = analyzeText(prompt) ?: return null

        return try {
            val cleanJson = rawResponse
                .replace("```json", "")
                .replace("```", "")
                .trim()

            val aiResult = gson.fromJson(cleanJson, AiResult::class.java)
            Log.d("QuantSphereX", "GROQ_JSON_PARSED | Verdict: ${aiResult.verdict}, Confidence: ${aiResult.confidence}")
            aiResult
        } catch (e: Exception) {
            Log.e("QuantSphereX", "GROQ_ERROR | Failed to parse JSON response: ${e.message}", e)
            null
        }
    }
}
