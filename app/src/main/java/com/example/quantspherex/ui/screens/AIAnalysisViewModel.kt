package com.example.quantspherex.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AIAnalysisUiState(
    val isLoading: Boolean = true,
    val analysisResult: AnalysisData? = null,
    val isSaved: Boolean = false
)

data class AnalysisData(
    val headline: String,
    val companies: List<String>,
    val confidenceScore: Float,
    val similarityScore: Float,
    val reasoning: String,
    val insights: List<String>,
    val sentiment: String,
    val isBullish: Boolean
)

@HiltViewModel
class AIAnalysisViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(AIAnalysisUiState())
    val uiState: StateFlow<AIAnalysisUiState> = _uiState.asStateFlow()

    init {
        loadAnalysis()
    }

    private fun loadAnalysis() {
        viewModelScope.launch {
            delay(2000) // Simulate complex AI processing
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                analysisResult = AnalysisData(
                    headline = "HDFC Bank earnings beat estimates by 12% with improved NIMs.",
                    companies = listOf("HDFC BANK", "RELIANCE", "TCS"),
                    confidenceScore = 0.94f,
                    similarityScore = 0.87f,
                    sentiment = "Strongly Bullish",
                    isBullish = true,
                    reasoning = "Historically, similar earnings beats in the banking sector have led to a 3.5% - 5% rally within 3 trading sessions.",
                    insights = listOf(
                        "Net Interest Margins (NIM) improved to 4.3%, signaling strong credit demand.",
                        "Asset quality remains stable with GNPA below 1.2%.",
                        "Projected EPS growth revised upwards by 8% for FY25.",
                        "High correlation with global banking recovery indices."
                    )
                )
            )
        }
    }

    fun saveToWatchlist() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }
}
