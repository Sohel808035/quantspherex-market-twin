package com.example.quantspherex.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quantspherex.data.radar.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DigitalTwinRadarViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(DigitalTwinRadarUiState())
    val uiState: StateFlow<DigitalTwinRadarUiState> = _uiState.asStateFlow()

    init {
        loadDigitalTwinRadar()
    }

    fun loadDigitalTwinRadar() {
        viewModelScope.launch {
            Log.d("QuantSphereX", "RADAR_DEMO_MODE | Starting AI Simulation")
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            // Simulate AI processing delay
            delay(1200)

            val demoSectorImpacts = listOf(
                SectorImpact("Banking", 2.3, "Bullish"),
                SectorImpact("IT", -0.8, "Bearish"),
                SectorImpact("Auto", 1.1, "Bullish"),
                SectorImpact("Energy", 0.5, "Bullish"),
                SectorImpact("FMCG", 0.2, "Bullish")
            )

            // Radar Points based on "Radar Scores" (0-100)
            val demoRadarPoints = listOf(
                RadarPoint("Banking", 78.0, -90f),
                RadarPoint("IT", 42.0, -18f),
                RadarPoint("Auto", 71.0, 54f),
                RadarPoint("Energy", 69.0, 126f),
                RadarPoint("FMCG", 82.0, 198f)
            )

            val demoEvents = listOf(
                RadarHistoricalEvent("Asian Paints Capacity Expansion", "2023", 84, "Decorative Paint Market Share +4.2%"),
                RadarHistoricalEvent("Decorative Paint Demand Recovery", "2024", 79, "Retail volume growth +12% YoY")
            )

            val demoReasoning = listOf(
                "Strong raw material deflation improving gross margins across decorative segments.",
                "Institutional accumulation detected in recent trading sessions with 87% conviction.",
                "High correlation with real-estate cycle recovery in tier-2 and tier-3 cities."
            )

            _uiState.update {
                it.copy(
                    isLoading = false,
                    symbol = "ASIANPAINT",
                    companyName = "Asian Paints Limited",
                    currentPrice = "₹3,245.50",
                    changePercent = "+3.42%",
                    isPositive = true,
                    expectedImpact = 3.4,
                    confidence = 87,
                    reasoning = demoReasoning,
                    sectorImpacts = demoSectorImpacts,
                    radarPoints = demoRadarPoints,
                    similarEvents = demoEvents,
                    error = null
                )
            }
            Log.d("QuantSphereX", "RADAR_DEMO_READY | Simulation Complete")
        }
    }
}
