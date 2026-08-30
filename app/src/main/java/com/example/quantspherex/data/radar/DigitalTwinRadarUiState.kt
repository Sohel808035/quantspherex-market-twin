package com.example.quantspherex.data.radar

data class DigitalTwinRadarUiState(
    val isLoading: Boolean = true,
    val symbol: String = "N/A",
    val companyName: String = "N/A",
    val currentPrice: String = "N/A",
    val changePercent: String = "N/A",
    val isPositive: Boolean = true,
    val expectedImpact: Double = 0.0,
    val confidence: Int = 0,
    val reasoning: List<String> = emptyList(),
    val sectorImpacts: List<SectorImpact> = emptyList(),
    val radarPoints: List<RadarPoint> = emptyList(),
    val radarMetrics: RadarMetrics? = null,
    val similarEvents: List<RadarHistoricalEvent> = emptyList(),
    val error: String? = null
)

data class RadarMetrics(
    val historical: Float,
    val sentiment: Float,
    val momentum: Float,
    val sector: Float,
    val volume: Float
)

data class RadarHistoricalEvent(
    val title: String,
    val year: String,
    val similarity: Int,
    val impactDescription: String
)
