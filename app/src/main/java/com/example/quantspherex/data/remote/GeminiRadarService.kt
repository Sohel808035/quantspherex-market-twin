package com.example.quantspherex.data.remote

import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import javax.inject.Inject
import javax.inject.Singleton

data class GeminiRadarResponse(
    @SerializedName("confidence") val confidence: Int?,
    @SerializedName("expectedImpact") val expectedImpact: Double?,
    @SerializedName("reasoning") val reasoning: List<String>?,
    @SerializedName("sectorImpact") val sectorImpact: List<GeminiSectorImpactItem>?
)

data class GeminiSectorImpactItem(
    @SerializedName("sector") val sector: String?,
    @SerializedName("impact") val impact: Double?
)

@Singleton
class GeminiRadarService @Inject constructor(
    private val groqReasoningService: GroqReasoningService
) {

    private val gson = Gson()

    suspend fun analyzeRadarImpact(
        companyName: String,
        symbol: String,
        currentPrice: Double,
        changePercent: Double
    ): GeminiRadarResponse? {
        val prompt = """
You are a Senior Quantitative Market Simulation AI.
Analyze the sector impact for $companyName ($symbol) trading at ₹$currentPrice ($changePercent% today).

Return STRICT JSON only matching this exact schema:

{
  "confidence": 0,
  "expectedImpact": 0.0,
  "reasoning": [
    "Short 1-line reason"
  ],
  "sectorImpact": [
    {"sector": "Sector Name", "impact": 0.0}
  ]
}

DO NOT include markdown backticks or text outside JSON.
        """.trimIndent()

        return try {
            val responseText = groqReasoningService.analyzeText(prompt)
            if (responseText.isNullOrBlank()) return null

            val cleanJson = responseText
                .replace("```json", "")
                .replace("```", "")
                .trim()

            val parsed = gson.fromJson(cleanJson, GeminiRadarResponse::class.java)
            Log.d("QuantSphereX", "SECTOR_IMPACT_READY | Parsed response for $symbol via Groq LLM")
            parsed
        } catch (e: Exception) {
            Log.e("QuantSphereX", "RADAR_GROQ_ERROR: ${e.message}")
            null
        }
    }
}
