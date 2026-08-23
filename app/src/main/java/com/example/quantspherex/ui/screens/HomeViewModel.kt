package com.example.quantspherex.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quantspherex.data.remote.ChartResult
import com.example.quantspherex.data.remote.MarketRepository
import com.example.quantspherex.data.remote.WatchlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class WatchlistData(
    val symbol: String,
    val name: String,
    val price: String,
    val change: String,
    val isPositive: Boolean
)

data class HomeUiState(
    val niftyPrice: String = "--",
    val niftyChange: String = "--",
    val niftyIsPositive: Boolean = true,
    val sensexPrice: String = "--",
    val sensexChange: String = "--",
    val sensexIsPositive: Boolean = true,
    val usdInr: String = "--",
    val usdChange: String = "--",
    val usdIsPositive: Boolean = true,
    val watchlist: List<WatchlistData> = emptyList(),
    val niftyChartData: List<Float> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val marketRepository: MarketRepository,
    private val watchlistRepository: WatchlistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    init {
        startMarketRefresh()
    }

    private fun startMarketRefresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            while (isActive) {
                Log.d("QuantSphereX", "HOME_REFRESH")
                fetchMarketData()
                delay(30000)
            }
        }
    }

    private suspend fun fetchMarketData() = coroutineScope {
        _uiState.update { it.copy(loading = true, error = null) }
        
        try {
            val niftyDeferred = async { marketRepository.getNifty() }
            val sensexDeferred = async { marketRepository.getSensex() }
            val usdInrDeferred = async { marketRepository.getUsdInr() }
            val watchlistDeferred = async { watchlistRepository.getWatchlistQuotes() }

            val niftyResult = niftyDeferred.await()
            val sensexResult = sensexDeferred.await()
            val usdInrResult = usdInrDeferred.await()
            val watchlistResults = watchlistDeferred.await()

            _uiState.update { state ->
                state.copy(
                    loading = false,
                    niftyPrice = niftyResult.formatPrice(),
                    niftyChange = niftyResult.formatChange(),
                    niftyIsPositive = niftyResult.isPositive(),
                    sensexPrice = sensexResult.formatPrice(),
                    sensexChange = sensexResult.formatChange(),
                    sensexIsPositive = sensexResult.isPositive(),
                    usdInr = usdInrResult.formatPrice(),
                    usdChange = usdInrResult.formatChange(),
                    usdIsPositive = usdInrResult.isPositive(),
                    niftyChartData = niftyResult.toChartData(),
                    watchlist = watchlistResults.mapIndexed { index, result ->
                        result.toWatchlistData(defaultWatchlistNames.getOrElse(index) { "" })
                    }
                )
            }
        } catch (e: Exception) {
            Log.e("QuantSphereX", "MARKET_FETCH_FAILED | ${e.message}")
            _uiState.update { it.copy(loading = false, error = "Unable to fetch live market data") }
        }
    }

    private fun Result<ChartResult>.formatPrice(): String {
        val result = getOrNull() ?: return "--"
        return String.format("%.2f", result.meta.regularMarketPrice)
    }

    private fun Result<ChartResult>.formatChange(): String {
        val result = getOrNull() ?: return "--"
        val change = result.meta.regularMarketPrice - result.meta.previousClose
        val percent = (change / result.meta.previousClose) * 100
        return String.format("%+.2f (%+.2f%%)", change, percent)
    }

    private fun Result<ChartResult>.isPositive(): Boolean {
        val result = getOrNull() ?: return true
        return result.meta.regularMarketPrice >= result.meta.previousClose
    }

    private fun Result<ChartResult>.toWatchlistData(name: String): WatchlistData {
        val result = getOrNull() ?: return WatchlistData("N/A", name, "--", "--", true)
        val change = result.meta.regularMarketPrice - result.meta.previousClose
        val percent = (change / result.meta.previousClose) * 100
        return WatchlistData(
            symbol = result.meta.symbol.removeSuffix(".NS"),
            name = name,
            price = String.format("₹%.2f", result.meta.regularMarketPrice),
            change = String.format("%+.2f%%", percent),
            isPositive = change >= 0
        )
    }

    private fun Result<ChartResult>.toChartData(): List<Float> {
        val result = getOrNull() ?: return emptyList()
        return result.indicators.quote.firstOrNull()?.close?.filterNotNull()?.map { it.toFloat() } ?: emptyList()
    }

    private val defaultWatchlistNames = listOf(
        "RELIANCE INDUSTRIES LTD",
        "HDFC BANK LIMITED",
        "TATA CONSULTANCY SERVICES",
        "INFOSYS LIMITED"
    )

    fun retry() {
        startMarketRefresh()
    }
}
