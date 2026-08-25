package com.example.quantspherex.data.sector

import com.example.quantspherex.data.remote.MarketRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SectorRepository @Inject constructor(
    private val marketRepository: MarketRepository
) {
    private val sectorConfigs = listOf(
        SectorConfig("BANKING", "HDFCBANK.NS", "HDFC Bank"),
        SectorConfig("IT", "TCS.NS", "TCS"),
        SectorConfig("AUTO", "MARUTI.NS", "Maruti Suzuki"),
        SectorConfig("ENERGY", "RELIANCE.NS", "Reliance Ind."),
        SectorConfig("FMCG", "HINDUNILVR.NS", "Hindustan Unilever"),
        SectorConfig("PHARMA", "SUNPHARMA.NS", "Sun Pharma"),
        SectorConfig("TELECOM", "BHARTIARTL.NS", "Bharti Airtel"),
        SectorConfig("PAINTS", "ASIANPAINT.NS", "Asian Paints")
    )

    suspend fun getLiveSectors(): Result<List<Sector>> = coroutineScope {
        try {
            val deferredList = sectorConfigs.map { config ->
                async {
                    val quoteResult = marketRepository.getQuote(config.symbol)
                    val result = quoteResult.getOrNull()
                    if (result != null) {
                        val price = result.meta.regularMarketPrice ?: 0.0
                        val prevClose = result.meta.chartPreviousClose ?: result.meta.previousClose ?: price
                        val change = if (prevClose > 0) price - prevClose else 0.0
                        val rawPercent = if (prevClose > 0) (change / prevClose) * 100 else 0.0
                        val changePercent = if (rawPercent.isNaN() || rawPercent.isInfinite()) 0.0 else rawPercent

                        Sector(
                            sectorName = config.sectorName,
                            symbol = config.symbol,
                            companyName = config.companyName,
                            price = price,
                            change = change,
                            changePercent = changePercent
                        )
                    } else {
                        Sector(
                            sectorName = config.sectorName,
                            symbol = config.symbol,
                            companyName = config.companyName,
                            price = 0.0,
                            change = 0.0,
                            changePercent = 0.0
                        )
                    }
                }
            }

            val sectors = deferredList.awaitAll()
            Result.success(sectors)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private data class SectorConfig(
        val sectorName: String,
        val symbol: String,
        val companyName: String
    )
}
