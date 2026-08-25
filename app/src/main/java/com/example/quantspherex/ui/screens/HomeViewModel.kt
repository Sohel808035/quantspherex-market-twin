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
    val isPositive: Boolean,
    val rawPercent: Double = 0.0
)

data class HomeUiState(
    val niftyPrice: String = "--",
    val niftyChange: String = "--",
    val niftyIsPositive: Boolean = true,

    val sensexPrice: String = "--",
    val sensexChange: String = "--",
    val sensexIsPositive: Boolean = true,

    val bankNiftyPrice: String = "--",
    val bankNiftyChange: String = "--",
    val bankNiftyIsPositive: Boolean = true,

    val finNiftyPrice: String = "--",
    val finNiftyChange: String = "--",
    val finNiftyIsPositive: Boolean = true,

    val vixPrice: String = "--",
    val vixChange: String = "--",
    val vixIsPositive: Boolean = true,

    val watchlist: List<WatchlistData> = emptyList(),
    val displayWatchlist: List<WatchlistData> = emptyList(),
    val selectedTab: String = "Watchlist",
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

    fun selectTab(tab: String) {
        _uiState.update { state ->
            val filtered = filterWatchlist(state.watchlist, tab)
            state.copy(selectedTab = tab, displayWatchlist = filtered)
        }
    }

    private fun filterWatchlist(all: List<WatchlistData>, tab: String): List<WatchlistData> {
        return when (tab) {
            "Gainers" -> {
                val gainers = all.filter { it.isPositive }.sortedByDescending { it.rawPercent }
                if (gainers.isEmpty()) all.sortedByDescending { it.rawPercent }.take(5) else gainers
            }
            "Losers" -> {
                val losers = all.filter { !it.isPositive }.sortedBy { it.rawPercent }
                if (losers.isEmpty()) all.sortedBy { it.rawPercent }.take(5) else losers
            }
            "AI Picks" -> {
                // Top quant momentum picks
                all.sortedByDescending { kotlin.math.abs(it.rawPercent) }.take(4)
            }
            else -> all // "Watchlist" default
        }
    }

    private suspend fun fetchMarketData() = coroutineScope {
        _uiState.update { it.copy(loading = true, error = null) }
        
        try {
            val niftyDeferred = async { marketRepository.getNifty() }
            val sensexDeferred = async { marketRepository.getSensex() }
            val bankNiftyDeferred = async { marketRepository.getBankNifty() }
            val finNiftyDeferred = async { marketRepository.getFinNifty() }
            val vixDeferred = async { marketRepository.getIndiaVix() }
            val watchlistDeferred = async { watchlistRepository.getWatchlistQuotes() }

            val niftyResult = niftyDeferred.await()
            val sensexResult = sensexDeferred.await()
            val bankNiftyResult = bankNiftyDeferred.await()
            val finNiftyResult = finNiftyDeferred.await()
            val vixResult = vixDeferred.await()
            val watchlistResults = watchlistDeferred.await()

            _uiState.update { state ->
                val allWatchlist = watchlistResults.mapIndexed { index, result ->
                    result.toWatchlistData(defaultWatchlistNames.getOrElse(index) { "" })
                }
                val currentTab = state.selectedTab
                val filtered = filterWatchlist(allWatchlist, currentTab)

                state.copy(
                    loading = false,
                    niftyPrice = niftyResult.formatPrice(),
                    niftyChange = niftyResult.formatChange(),
                    niftyIsPositive = niftyResult.isPositive(),

                    sensexPrice = sensexResult.formatPrice(),
                    sensexChange = sensexResult.formatChange(),
                    sensexIsPositive = sensexResult.isPositive(),

                    bankNiftyPrice = bankNiftyResult.formatPrice(),
                    bankNiftyChange = bankNiftyResult.formatChange(),
                    bankNiftyIsPositive = bankNiftyResult.isPositive(),

                    finNiftyPrice = finNiftyResult.formatPrice(),
                    finNiftyChange = finNiftyResult.formatChange(),
                    finNiftyIsPositive = finNiftyResult.isPositive(),

                    vixPrice = vixResult.formatPrice(),
                    vixChange = vixResult.formatChange(),
                    vixIsPositive = vixResult.isPositive(),

                    niftyChartData = niftyResult.toChartData(),
                    watchlist = allWatchlist,
                    displayWatchlist = filtered
                )
            }
        } catch (e: Exception) {
            Log.e("QuantSphereX", "MARKET_FETCH_FAILED | ${e.message}")
            _uiState.update { it.copy(loading = false, error = "Unable to fetch live market data") }
        }
    }

    private fun Result<ChartResult>.formatPrice(): String {
        val result = getOrNull() ?: return "--"
        val price = result.meta.regularMarketPrice ?: 0.0
        return String.format("%.2f", price)
    }

    private fun Result<ChartResult>.formatChange(): String {
        val result = getOrNull() ?: return "--"
        val price = result.meta.regularMarketPrice ?: 0.0
        val prevClose = result.meta.chartPreviousClose ?: result.meta.previousClose ?: 0.0
        if (prevClose <= 0.0 || prevClose.isNaN() || price.isNaN()) return "+0.00 (+0.00%)"
        val change = price - prevClose
        val percent = (change / prevClose) * 100
        if (percent.isNaN() || percent.isInfinite()) return String.format("%+.2f (+0.00%%)", change)
        return String.format("%+.2f (%+.2f%%)", change, percent)
    }

    private fun Result<ChartResult>.isPositive(): Boolean {
        val result = getOrNull() ?: return true
        val price = result.meta.regularMarketPrice ?: 0.0
        val prevClose = result.meta.chartPreviousClose ?: result.meta.previousClose ?: 0.0
        if (prevClose <= 0.0) return true
        return price >= prevClose
    }

    private fun Result<ChartResult>.toWatchlistData(name: String): WatchlistData {
        val result = getOrNull() ?: return WatchlistData("N/A", name, "--", "--", true, 0.0)
        val price = result.meta.regularMarketPrice ?: 0.0
        val prevClose = result.meta.chartPreviousClose ?: result.meta.previousClose ?: 0.0
        val symbol = result.meta.symbol?.removeSuffix(".NS") ?: "N/A"
        val change = if (prevClose > 0.0) price - prevClose else 0.0
        val rawPercent = if (prevClose > 0.0) (change / prevClose) * 100 else 0.0
        val percent = if (rawPercent.isNaN() || rawPercent.isInfinite()) 0.0 else rawPercent
        return WatchlistData(
            symbol = symbol,
            name = name,
            price = String.format("₹%.2f", price),
            change = String.format("%+.2f (%+.2f%%)", change, percent),
            isPositive = change >= 0,
            rawPercent = percent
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
        "INFOSYS LIMITED",
        "ICICI BANK LIMITED",
        "STATE BANK OF INDIA",
        "BHARTI AIRTEL LIMITED",
        "MARUTI SUZUKI INDIA LTD",
        "WIPRO LIMITED",
        "AXIS BANK LIMITED"
    )

    fun retry() {
        startMarketRefresh()
    }
}
