package com.example.quantspherex.data.orchestrator

import com.google.gson.annotations.SerializedName

data class MarketEvent(
    @SerializedName("title") val title: String,
    @SerializedName("company") val company: String,
    @SerializedName("sector") val sector: String,
    @SerializedName("year") val year: String,
    @SerializedName("summary") val summary: String,
    @SerializedName("impact") val impact: String,
    @SerializedName("gain") val gain: String,
    @SerializedName("loss") val loss: String,
    @SerializedName("correlation") val correlation: Float = 0f,
    @SerializedName("keywords") val keywords: List<String>
)
