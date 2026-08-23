package com.example.quantspherex.ai.extraction

import com.google.gson.annotations.SerializedName

/**
 * Immutable model representing extracted market intelligence from AI analysis.
 */
data class MarketIntelligence(
    @SerializedName("company") val company: String?,
    @SerializedName("symbol") val symbol: String?,
    @SerializedName("sector") val sector: String?,
    @SerializedName("exchange") val exchange: String?,
    @SerializedName("eventType") val eventType: String?,
    @SerializedName("sentiment") val sentiment: String?,
    @SerializedName("confidence") val confidence: Float?,
    @SerializedName("importance") val importance: Float?,
    @SerializedName("priceFromImage") val priceFromImage: Double?,
    @SerializedName("detectedEntities") val detectedEntities: List<String>?
)
