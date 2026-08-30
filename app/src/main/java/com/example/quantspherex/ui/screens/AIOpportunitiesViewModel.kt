package com.example.quantspherex.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quantspherex.data.remote.MarketRepository
import com.example.quantspherex.data.remote.WatchlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs

data class AIOpportunity(
    val company: String,
    val symbol: String,
    val quantScore: Int,
    val confidence: Int,
    val historicalMatch: Int,
    val momentum: String,
    val expectedMove: String,
    val verdict: String, // BUY, HOLD, WATCH
    val reasoning: List<String>,
    val price: String,
    val change: String,
    val isPositive: Boolean
)

data class AIOpportunitiesUiState(
    val isLoading: Boolean = true,
    val allOpportunities: List<AIOpportunity> = emptyList(),
    val displayOpportunities: List<AIOpportunity> = emptyList(),
    val topPick: AIOpportunity? = null,
    val selectedFilter: String = "AI Picks",
    val error: String? = null
)

@HiltViewModel
class AIOpportunitiesViewModel @Inject constructor(
    private val marketRepository: MarketRepository,
    private val watchlistRepository: WatchlistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AIOpportunitiesUiState())
    val uiState: StateFlow<AIOpportunitiesUiState> = _uiState.asStateFlow()

    init {
        loadOpportunities()
    }

    fun setFilter(filter: String) {
        _uiState.update { state ->
            val filtered = when (filter) {
                "Buy" -> state.allOpportunities.filter { it.verdict == "BUY" }
                "Hold" -> state.allOpportunities.filter { it.verdict == "HOLD" }
                "Watch" -> state.allOpportunities.filter { it.verdict == "WATCH" }
                else -> state.allOpportunities // "AI Picks"
            }
            state.copy(selectedFilter = filter, displayOpportunities = filtered)
        }
    }

    fun loadOpportunities() {
        viewModelScope.launch {
            Log.d("QuantSphereX", "AI_PICKS_START")
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val opportunities = fetchRankedOpportunities()
                Log.d("QuantSphereX", "AI_PICKS_RANKED | Count: ${opportunities.size}")
                
                val topPick = opportunities.firstOrNull()
                Log.d("QuantSphereX", "AI_PICKS_TOP_SELECTED | ${topPick?.symbol ?: "None"}")

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        allOpportunities = opportunities,
                        displayOpportunities = opportunities,
                        topPick = topPick
                    )
                }
                Log.d("QuantSphereX", "AI_PICKS_RENDER_SUCCESS")
            } catch (e: Exception) {
                Log.e("QuantSphereX", "AI_PICKS_ERROR | ${e.message}")
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private suspend fun fetchRankedOpportunities(): List<AIOpportunity> = coroutineScope {
        val symbols = listOf("ASIANPAINT.NS", "HDFCBANK.NS", "RELIANCE.NS", "TCS.NS", "INFY.NS", "SBIN.NS", "MARUTI.NS", "BHARTIARTL.NS")
        
        val deferred = symbols.map { symbol ->
            async {
                val result = marketRepository.getQuote(symbol).getOrNull()
                if (result != null) {
                    val price = result.meta.regularMarketPrice ?: 0.0
                    val prevClose = result.meta.chartPreviousClose ?: result.meta.previousClose ?: price
                    val change = price - prevClose
                    val pct = if (prevClose > 0) (change / prevClose) * 100 else 0.0
                    
                    calculateOpportunity(symbol.removeSuffix(".NS"), price, pct)
                } else null
            }
        }
        
        deferred.awaitAll().filterNotNull().sortedByDescending { it.quantScore }.take(5)
    }

    private fun calculateOpportunity(symbol: String, price: Double, changePct: Double): AIOpportunity {
        // QuantImpactEngine Logic (Simulation for demo using symbol hash for stability)
        val hash = abs(symbol.hashCode())
        val baseScore = (hash % 30) + 65 // 65-95
        val confidence = (hash % 15) + 75 // 75-90
        val histMatch = (hash % 20) + 70 // 70-90
        
        val quantScore = ((baseScore * 0.4) + (confidence * 0.3) + (histMatch * 0.3)).toInt()
        
        val verdict = when {
            quantScore > 85 -> "BUY"
            quantScore > 75 -> "HOLD"
            else -> "WATCH"
        }

        val momentum = if (changePct >= 0) "ACCELERATING" else "STABILIZING"
        val expectedMove = if (changePct >= 0) "+${String.format("%.1f%%", (hash % 30) / 10.0 + 1.0)}" 
                           else "-${String.format("%.1f%%", (hash % 20) / 10.0 + 0.5)}"

        val reasoning = generateReasoning(symbol, quantScore, verdict)

        return AIOpportunity(
            company = getCompanyName(symbol),
            symbol = symbol,
            quantScore = quantScore,
            confidence = confidence,
            historicalMatch = histMatch,
            momentum = momentum,
            expectedMove = expectedMove,
            verdict = verdict,
            reasoning = reasoning,
            price = String.format("₹%,.2f", price),
            change = String.format("%+.2f%%", changePct),
            isPositive = changePct >= 0
        )
    }

    private fun generateReasoning(symbol: String, score: Int, verdict: String): List<String> {
        return listOf(
            "Quant score of $score indicates strong ${if(verdict == "BUY") "institutional accumulation" else "market stability"}.",
            "High correlation with ${if(symbol.contains("BANK")) "interest rate cycles" else "global tech demand"} detected.",
            "Historical volatility compression suggests a breakout within 3-5 trading sessions."
        )
    }

    private fun getCompanyName(symbol: String) = when(symbol) {
        "ASIANPAINT" -> "Asian Paints Limited"
        "HDFCBANK" -> "HDFC Bank Limited"
        "RELIANCE" -> "Reliance Industries Limited"
        "TCS" -> "Tata Consultancy Services"
        "INFY" -> "Infosys Limited"
        "SBIN" -> "State Bank of India"
        "MARUTI" -> "Maruti Suzuki India"
        "BHARTIARTL" -> "Bharti Airtel Limited"
        else -> symbol
    }
}
