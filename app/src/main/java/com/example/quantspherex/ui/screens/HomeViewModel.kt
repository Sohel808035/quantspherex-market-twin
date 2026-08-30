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
    val niftyPrice: String = "N/A",
    val niftyChange: String = "N/A",
    val niftyIsPositive: Boolean = true,

    val sensexPrice: String = "N/A",
    val sensexChange: String = "N/A",
    val sensexIsPositive: Boolean = true,

    val bankNiftyPrice: String = "N/A",
    val bankNiftyChange: String = "N/A",
    val bankNiftyIsPositive: Boolean = true,

    val finNiftyPrice: String = "N/A",
    val finNiftyChange: String = "N/A",
    val finNiftyIsPositive: Boolean = true,

    val vixPrice: String = "N/A",
    val vixChange: String = "N/A",
    val vixIsPositive: Boolean = true,

    val watchlist: List<WatchlistData> = emptyList(),
    val displayWatchlist: List<WatchlistData> = emptyList(),
    val selectedTab: String = "Watchlist",
    val niftyChartData: List<Float> = emptyList(),
    val aiPulseConfidence: Int = 0,
    val aiPulseInsight: String = "N/A",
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
                    val existingItem = state.watchlist.getOrNull(index)
                    result.toWatchlistData(defaultWatchlistNames.getOrElse(index) { "" }, existingItem)
                }
                val currentTab = state.selectedTab
                val filtered = filterWatchlist(allWatchlist, currentTab)

                state.copy(
                    loading = false,
                    niftyPrice = niftyResult.formatPrice(state.niftyPrice),
                    niftyChange = niftyResult.formatChange(state.niftyChange),
                    niftyIsPositive = niftyResult.isPositive(state.niftyIsPositive),

                    sensexPrice = sensexResult.formatPrice(state.sensexPrice),
                    sensexChange = sensexResult.formatChange(state.sensexChange),
                    sensexIsPositive = sensexResult.isPositive(state.sensexIsPositive),

                    bankNiftyPrice = bankNiftyResult.formatPrice(state.bankNiftyPrice),
                    bankNiftyChange = bankNiftyResult.formatChange(state.bankNiftyChange),
                    bankNiftyIsPositive = bankNiftyResult.isPositive(state.bankNiftyIsPositive),

                    finNiftyPrice = finNiftyResult.formatPrice(state.finNiftyPrice),
                    finNiftyChange = finNiftyResult.formatChange(state.finNiftyChange),
                    finNiftyIsPositive = finNiftyResult.isPositive(state.finNiftyIsPositive),

                    vixPrice = vixResult.formatPrice(state.vixPrice),
                    vixChange = vixResult.formatChange(state.vixChange),
                    vixIsPositive = vixResult.isPositive(state.vixIsPositive),

                    niftyChartData = niftyResult.toChartData().ifEmpty { state.niftyChartData },
                    watchlist = allWatchlist,
                    displayWatchlist = filtered
                )
            }
        } catch (e: Exception) {
            Log.e("QuantSphereX", "MARKET_FETCH_FAILED | ${e.message}")
            _uiState.update { it.copy(loading = false) }
        }
    }

    private fun Result<ChartResult>.formatPrice(fallback: String = "N/A"): String {
        val result = getOrNull() ?: return fallback
        val price = result.meta.regularMarketPrice ?: 0.0
        return if (price > 0.0) String.format(java.util.Locale.US, "%,.2f", price) else fallback
    }

    private fun Result<ChartResult>.formatChange(fallback: String = "N/A"): String {
        val result = getOrNull() ?: return fallback
        val price = result.meta.regularMarketPrice ?: 0.0
        val prevClose = result.meta.chartPreviousClose ?: result.meta.previousClose ?: 0.0
        if (prevClose <= 0.0 || prevClose.isNaN() || price.isNaN()) return fallback
        val change = price - prevClose
        val percent = (change / prevClose) * 100
        if (percent.isNaN() || percent.isInfinite()) return String.format(java.util.Locale.US, "%+,.2f (+0.00%%)", change)
        return String.format(java.util.Locale.US, "%+,.2f (%+.2f%%)", change, percent)
    }

    private fun Result<ChartResult>.isPositive(fallback: Boolean = true): Boolean {
        val result = getOrNull() ?: return fallback
        val price = result.meta.regularMarketPrice ?: 0.0
        val prevClose = result.meta.chartPreviousClose ?: result.meta.previousClose ?: 0.0
        if (prevClose <= 0.0) return fallback
        return price >= prevClose
    }

    private fun Result<ChartResult>.toWatchlistData(name: String, fallback: WatchlistData? = null): WatchlistData {
        val result = getOrNull() ?: return fallback ?: WatchlistData("N/A", name, "N/A", "N/A", true, 0.0)
        val price = result.meta.regularMarketPrice ?: 0.0
        val prevClose = result.meta.chartPreviousClose ?: result.meta.previousClose ?: 0.0
        val symbol = result.meta.symbol?.removeSuffix(".NS") ?: "N/A"
        val change = if (prevClose > 0.0) price - prevClose else 0.0
        val rawPercent = if (prevClose > 0.0) (change / prevClose) * 100 else 0.0
        val percent = if (rawPercent.isNaN() || rawPercent.isInfinite()) 0.0 else rawPercent
        
        val formattedPrice = if (price > 0) String.format(java.util.Locale.US, "₹%,.2f", price) else "N/A"
        val formattedChange = if (prevClose > 0) String.format(java.util.Locale.US, "%+,.2f (%+.2f%%)", change, percent) else "N/A"

        return WatchlistData(
            symbol = symbol,
            name = name,
            price = formattedPrice,
            change = formattedChange,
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
