package com.example.quantspherex.data.remote

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WatchlistRepository @Inject constructor(
    private val marketRepository: MarketRepository
) {
    private val defaultSymbols = listOf(
        "RELIANCE.NS",
        "HDFCBANK.NS",
        "TCS.NS",
        "INFY.NS",
        "ICICIBANK.NS",
        "SBIN.NS",
        "BHARTIARTL.NS",
        "MARUTI.NS",
        "WIPRO.NS",
        "AXISBANK.NS"
    )

    suspend fun getWatchlistQuotes(): List<Result<ChartResult>> = coroutineScope {
        defaultSymbols.map { symbol ->
            async { marketRepository.getQuote(symbol) }
        }.awaitAll()
    }
}
