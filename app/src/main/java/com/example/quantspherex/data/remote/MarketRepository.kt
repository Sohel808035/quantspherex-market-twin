package com.example.quantspherex.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketRepository @Inject constructor() {
    private val api = RetrofitClient.instance

    suspend fun getNifty(): Result<ChartResult> = getQuote("^NSEI")
    suspend fun getSensex(): Result<ChartResult> = getQuote("^BSESN")
    suspend fun getUsdInr(): Result<ChartResult> = getQuote("INR=X")

    suspend fun getQuote(symbol: String): Result<ChartResult> = withContext(Dispatchers.IO) {
        Log.d("QuantSphereX", "YAHOO_FETCH_START | Symbol: $symbol")
        try {
            val response = api.getChart(symbol)
            val result = response.chart.result?.firstOrNull()
            if (result != null) {
                Log.d("QuantSphereX", "YAHOO_FETCH_SUCCESS | Symbol: $symbol | Price: ${result.meta.regularMarketPrice}")
                Result.success(result)
            } else {
                Log.e("QuantSphereX", "YAHOO_FETCH_FAILED | Symbol: $symbol | No result in chart")
                Result.failure(Exception("No data found"))
            }
        } catch (e: Exception) {
            Log.e("QuantSphereX", "YAHOO_FETCH_ERROR | Symbol: $symbol | ${e.message}")
            when (e) {
                is IOException, is HttpException, is UnknownHostException -> Result.failure(e)
                else -> Result.failure(e)
            }
        }
    }
}
