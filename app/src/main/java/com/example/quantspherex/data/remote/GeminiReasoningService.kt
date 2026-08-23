package com.example.quantspherex.data.remote

import android.util.Log
import com.example.quantspherex.BuildConfig
import com.example.quantspherex.data.orchestrator.AiResult
import com.google.ai.client.generativeai.GenerativeModel
import com.google.gson.Gson
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiReasoningService @Inject constructor() {

    private val gson = Gson()

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY
        )
    }

    /**
     * Generic Gemini request used by the Extraction Agent.
     * Returns plain text (usually JSON).
     */
    suspend fun analyzeText(prompt: String): String? {

        Log.d("QuantSphereX", "================================")
        Log.d("QuantSphereX", "GEMINI_REQUEST_START")
        Log.d("QuantSphereX", "API_KEY_LENGTH=${BuildConfig.GEMINI_API_KEY.length}")

        return try {

            val response = withTimeout(30000) {
                generativeModel.generateContent(prompt)
            }

            Log.d("QuantSphereX", "GEMINI_RESPONSE_RECEIVED")

            val text = response.text

            if (text.isNullOrBlank()) {
                Log.e("QuantSphereX", "RESPONSE_EMPTY")
                null
            } else {
                Log.d("QuantSphereX", "GEMINI_RESPONSE_SUCCESS")
                Log.d(
                    "QuantSphereX",
                    "RESPONSE_PREVIEW=${text.take(200)}"
                )
                text
            }

        } catch (e: TimeoutCancellationException) {

            Log.e("QuantSphereX", "TIMEOUT_30_SECONDS", e)
            null

        } catch (e: Exception) {

            Log.e(
                "QuantSphereX",
                "GEMINI_EXCEPTION=${e.message}",
                e
            )
            null
        }
    }

    /**
     * Digital Twin reasoning after live Yahoo data.
     */
    suspend fun analyzeFinancialNews(
        ocrText: String,
        companyName: String,
        livePrice: Double,
        prevClose: Double,
        peRatio: String,
        marketCap: String,
        historicalPrices: List<Double>
    ): AiResult? {

        val cleanedText = ocrText
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(700)

        val prompt = """
You are a Senior Quantitative Analyst.

Return STRICT JSON only.

OCR:
$cleanedText

Company:
$companyName

Live Price:
$livePrice

Previous Close:
$prevClose

P/E:
$peRatio

Market Cap:
$marketCap

Historical Prices:
${historicalPrices.joinToString(",")}

Return this schema only:

{
  "company":"",
  "symbol":"",
  "sector":"",
  "sentiment":"",
  "confidence":0,
  "risk":"",
  "expectedMove":"",
  "verdict":"",
  "reasoning":["","",""],
  "similarEvents":[
    {
      "title":"",
      "year":"",
      "impact":"",
      "correlation":0
    }
  ]
}
        """.trimIndent()

        Log.d("QuantSphereX", "REASONING_START")

        val rawResponse = analyzeText(prompt)

        if (rawResponse == null) {
            Log.e("QuantSphereX", "REASONING_FAILED")
            return null
        }

        return try {

            val json = rawResponse
                .replace("```json", "")
                .replace("```", "")
                .trim()

            val result = gson.fromJson(json, AiResult::class.java)

            Log.d("QuantSphereX", "REASONING_PARSED_SUCCESS")
            Log.d("QuantSphereX", "VERDICT=${result.verdict}")
            Log.d("QuantSphereX", "CONFIDENCE=${result.confidence}")

            result

        } catch (e: Exception) {

            Log.e("QuantSphereX", "JSON_PARSE_FAILED", e)
            Log.d("QuantSphereX", "RAW_JSON=$rawResponse")

            null
        }
    }
}