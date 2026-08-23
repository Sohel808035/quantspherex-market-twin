package com.example.quantspherex.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quantspherex.data.analysis.ScannerRepository
import com.example.quantspherex.data.orchestrator.AiResult
import com.example.quantspherex.data.orchestrator.MarketEvent
import com.example.quantspherex.data.orchestrator.MarketOrchestrator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AIAnalysisUiState(
    val isLoading: Boolean = true,
    val extractedText: String = "",
    val error: String? = null,
    val company: String = "Unknown Company",
    val symbol: String = "--",
    val sector: String = "Unknown Sector",
    val sentiment: String = "Neutral",
    val confidence: Float = 0.5f,
    val risk: String = "Moderate",
    val expectedMove: String = "No forecast available",
    val verdict: String = "Hold",
    val reasoning: List<String> = emptyList(),
    val similarEvents: List<MarketEvent> = emptyList(),
    val currentPrice: String = "0.00",
    val priceChange: String = "0.00 (0.00%)",
    val detectedCompanies: List<String> = emptyList()
)

@HiltViewModel
class AIAnalysisViewModel @Inject constructor(
    private val scannerRepository: ScannerRepository,
    private val orchestrator: MarketOrchestrator
) : ViewModel() {

    private val _uiState = MutableStateFlow(AIAnalysisUiState())
    val uiState: StateFlow<AIAnalysisUiState> = _uiState.asStateFlow()
    
    init {
        observeScannerData()
    }

    private fun observeScannerData() {
        // Sync AI Result and Scanning State
        combine(
            scannerRepository.latestScan,
            scannerRepository.latestAiResult
        ) { text, result ->
            if (text.isNotBlank()) {
                if (result != null) {
                    mapToUiState(text, result)
                } else {
                    AIAnalysisUiState(isLoading = true, extractedText = text)
                }
            } else {
                AIAnalysisUiState(isLoading = false, extractedText = "")
            }
        }.onEach { newState ->
            _uiState.value = newState
        }.launchIn(viewModelScope)

        // Trigger analysis if scan is updated but result is null
        viewModelScope.launch {
            scannerRepository.latestScan.collect { text ->
                if (text.isNotBlank() && scannerRepository.latestAiResult.value == null) {
                    orchestrator.analyzeNews(text)?.let {
                        scannerRepository.updateAiResult(it)
                    }
                }
            }
        }
    }

    private fun mapToUiState(text: String, result: AiResult): AIAnalysisUiState {
        return AIAnalysisUiState(
            isLoading = false,
            extractedText = text,
            company = result.company ?: "Unknown Company",
            symbol = result.symbol ?: "--",
            sector = result.sector ?: "Unknown Sector",
            sentiment = result.sentiment ?: "Neutral",
            confidence = result.confidence ?: 0.5f,
            risk = result.risk ?: "Moderate",
            expectedMove = result.expectedMove ?: "No forecast available",
            verdict = result.verdict ?: "Hold",
            reasoning = result.reasoning ?: emptyList(),
            similarEvents = result.similarEvents ?: emptyList(),
            currentPrice = result.currentPrice ?: "0.00",
            priceChange = result.priceChange ?: "0.00 (0.00%)",
            detectedCompanies = result.detectedCompanies ?: emptyList()
        )
    }

    fun saveToWatchlist() {
        // Logic for bookmarking
    }
}
