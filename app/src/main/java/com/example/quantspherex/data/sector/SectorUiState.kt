package com.example.quantspherex.data.sector

data class SectorUiState(
    val isLoading: Boolean = true,
    val sectors: List<Sector> = emptyList(),
    val averageChangePercent: Double = 0.0,
    val marketMood: String = "Neutral",
    val error: String? = null
)
