package com.example.quantspherex.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quantspherex.data.analysis.ScannerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DigitalTwinUiState(
    val isLoading: Boolean = true,
    val healthScore: Int = 0,
    val momentum: String = "--",
    val volatility: String = "--",
    val liquidity: String = "OPTIMAL",
    val riskLevel: Float = 0.5f,
    val confidenceScore: Float = 0f,
    val projectionData: List<Number> = emptyList(),
    val recommendation: String = "--",
    val insights: List<String> = emptyList(),
    val expectedMove: String = "--"
)

@HiltViewModel
class DigitalTwinViewModel @Inject constructor(
    scannerRepository: ScannerRepository
) : ViewModel() {

    val uiState: StateFlow<DigitalTwinUiState> = scannerRepository.latestAiResult
        .map { result ->
            if (result != null) {
                Log.d("QuantSphereX", "DIGITAL_TWIN_READY | Symbol: ${result.symbol ?: "N/A"}")
                
                val sentiment = result.sentiment ?: "Neutral"
                val confidence = result.confidence ?: 0.5f
                val expectedMove = result.expectedMove ?: "Consolidation"
                val risk = result.risk ?: "Medium"
                
                // Formula: 40% sentiment, 30% confidence, 20% momentum, 10% volatility
                val s = if (sentiment.contains("Bullish", true)) 100 else if (sentiment.contains("Neutral", true)) 50 else 20
                val c = (confidence * (if(confidence <= 1f) 100f else 1f)).toInt()
                val m = if (expectedMove.contains("Up", true) || sentiment.contains("Bullish", true)) 90 else 40
                val v = if (risk.contains("Low", true)) 90 else if (risk.contains("High", true)) 30 else 60
                
                val calculatedHealth = (s * 0.4 + c * 0.3 + m * 0.2 + v * 0.1).toInt()
                Log.d("QuantSphereX", "HEALTH_CALCULATED | Score: $calculatedHealth")

                DigitalTwinUiState(
                    isLoading = false,
                    healthScore = calculatedHealth,
                    momentum = if (calculatedHealth > 70) "ACCELERATING" else if (calculatedHealth > 40) "STABLE" else "DECLINING",
                    volatility = risk.uppercase(),
                    riskLevel = if (risk.contains("High", true)) 0.8f else if (risk.contains("Medium", true)) 0.5f else 0.2f,
                    confidenceScore = if(confidence <= 1f) confidence else confidence / 100f,
                    projectionData = listOf(150, 155, 153, 162, 160, 168, 175, 172, 185), // Mocked for hackathon
                    recommendation = result.verdict ?: "Hold",
                    insights = result.reasoning ?: emptyList(),
                    expectedMove = expectedMove
                )
            } else {
                DigitalTwinUiState(isLoading = true)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DigitalTwinUiState(isLoading = true)
        )
}
