package com.example.quantspherex.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface YahooApi {
    @GET("v8/finance/chart/{symbol}")
    suspend fun getChart(
        @Path("symbol") symbol: String,
        @Query("interval") interval: String = "1d",
        @Query("range") range: String = "1d"
    ): YahooResponse

    @GET("v1/finance/search")
    suspend fun getNews(
        @Query("q") query: String,
        @Query("newsCount") newsCount: Int = 20
    ): YahooNewsSearchResponse
}

