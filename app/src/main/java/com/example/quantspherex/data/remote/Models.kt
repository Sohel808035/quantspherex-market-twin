package com.example.quantspherex.data.remote

import com.google.gson.annotations.SerializedName

data class YahooResponse(
    @SerializedName("chart") val chart: ChartData
)

data class ChartData(
    @SerializedName("result") val result: List<ChartResult>?,
    @SerializedName("error") val error: Any?
)

data class ChartResult(
    @SerializedName("meta") val meta: Meta,
    @SerializedName("timestamp") val timestamp: List<Long>?,
    @SerializedName("indicators") val indicators: Indicators
)

data class Meta(
    @SerializedName("currency") val currency: String,
    @SerializedName("symbol") val symbol: String,
    @SerializedName("regularMarketPrice") val regularMarketPrice: Double,
    @SerializedName("previousClose") val previousClose: Double,
    @SerializedName("exchangeTimezoneName") val exchangeTimezoneName: String,
    @SerializedName("fullExchangeName") val fullExchangeName: String
)

data class Indicators(
    @SerializedName("quote") val quote: List<Quote>,
    @SerializedName("adjclose") val adjclose: List<AdjClose>?
)

data class Quote(
    @SerializedName("close") val close: List<Double?>
)

data class AdjClose(
    @SerializedName("adjclose") val adjclose: List<Double?>
)
