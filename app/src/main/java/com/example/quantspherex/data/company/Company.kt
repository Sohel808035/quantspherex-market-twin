package com.example.quantspherex.data.company

data class Company(
    val name: String,
    val symbol: String,
    val sector: String,
    val aliases: List<String>,
    val exchange: String = "NSE"
)
