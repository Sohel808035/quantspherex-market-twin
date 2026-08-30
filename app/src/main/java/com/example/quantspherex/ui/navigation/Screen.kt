package com.example.quantspherex.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object MarketLens : Screen("market_lens")
    object AIAnalysis : Screen("ai_analysis")
    object MarketMemory : Screen("market_memory")
    object DigitalTwin : Screen("digital_twin?symbol={symbol}&company={company}") {
        fun createRoute(symbol: String = "HDFCBANK.NS", company: String = "HDFC Bank") =
            "digital_twin?symbol=$symbol&company=$company"
    }
    object IntelligenceHub : Screen("intelligence_hub")
    object Profile : Screen("profile")
    object SectorHeatmap : Screen("sector_heatmap")
    object AIOpportunities : Screen("ai_opportunities")
}
