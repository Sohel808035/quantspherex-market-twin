package com.example.quantspherex.data.orchestrator

import com.google.gson.annotations.SerializedName

data class AiResult(
    @SerializedName("company") val company: String?,
    @SerializedName("symbol") val symbol: String?,
    @SerializedName("sector") val sector: String?,
    @SerializedName("sentiment") val sentiment: String?,
    @SerializedName("confidence") val confidence: Float?,
    @SerializedName("risk") val risk: String?,
    @SerializedName("expectedMove") val expectedMove: String?,
    @SerializedName("verdict") val verdict: String?,
    @SerializedName("reasoning") val reasoning: List<String>?,
    @SerializedName("similarEvents") var similarEvents: List<MarketEvent>?,
    @SerializedName("currentPrice") var currentPrice: String? = "",
    @SerializedName("priceChange") var priceChange: String? = "",
    @SerializedName("detectedCompanies") var detectedCompanies: List<String>? = emptyList()
)
