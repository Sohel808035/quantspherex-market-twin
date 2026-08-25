package com.example.quantspherex.data.sector

data class Sector(
    val sectorName: String,
    val symbol: String,
    val companyName: String,
    val price: Double,
    val change: Double,
    val changePercent: Double
)
