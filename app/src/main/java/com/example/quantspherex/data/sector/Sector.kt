package com.example.quantspherex.data.sector

data class Contributor(
    val symbol: String,
    val changePercent: Double
)

data class Sector(
    val sectorName: String,
    val changePercent: Double,
    val stockCount: Int,
    val topContributors: List<Contributor>
)
