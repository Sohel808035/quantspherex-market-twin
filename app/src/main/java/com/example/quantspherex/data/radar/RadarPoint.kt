package com.example.quantspherex.data.radar

data class RadarPoint(
    val label: String,
    val value: Double, // Normalized value between -100.0 and +100.0
    val angleDegrees: Float
)
