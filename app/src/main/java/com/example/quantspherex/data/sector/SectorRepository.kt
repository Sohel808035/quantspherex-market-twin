package com.example.quantspherex.data.sector

import com.example.quantspherex.data.remote.MarketRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SectorRepository @Inject constructor(
    private val marketRepository: MarketRepository
) {
    private val lastKnownSectors = ConcurrentHashMap<String, Sector>()

    private val sectorConfigs = listOf(
        SectorConfig("BANKING", listOf("HDFCBANK.NS", "ICICIBANK.NS", "AXISBANK.NS", "SBIN.NS", "KOTAKBANK.NS")),
        SectorConfig("IT", listOf("TCS.NS", "INFY.NS", "WIPRO.NS", "HCLTECH.NS", "TECHM.NS")),
        SectorConfig("AUTO", listOf("MARUTI.NS", "TATAMOTORS.NS", "M&M.NS", "BAJAJ-AUTO.NS")),
        SectorConfig("ENERGY", listOf("RELIANCE.NS", "ONGC.NS", "NTPC.NS")),
        SectorConfig("FMCG", listOf("HINDUNILVR.NS", "ITC.NS", "NESTLEIND.NS")),
        SectorConfig("PHARMA", listOf("SUNPHARMA.NS", "DRREDDY.NS", "CIPLA.NS")),
        SectorConfig("TELECOM", listOf("BHARTIARTL.NS")),
        SectorConfig("PAINTS", listOf("ASIANPAINT.NS"))
    )

    suspend fun getLiveSectors(): Result<List<Sector>> = coroutineScope {
        try {
            val deferredSectors = sectorConfigs.map { config ->
                async {
                    val stockDeferreds = config.symbols.map { symbol ->
                        async {
                            val result = marketRepository.getQuote(symbol).getOrNull()
                            if (result != null) {
                                val price = result.meta.regularMarketPrice ?: 0.0
                                val prevClose = result.meta.chartPreviousClose ?: result.meta.previousClose ?: price
                                val change = if (prevClose > 0) price - prevClose else 0.0
                                val rawPercent = if (prevClose > 0) (change / prevClose) * 100 else 0.0
                                val pct = if (rawPercent.isNaN() || rawPercent.isInfinite()) 0.0 else rawPercent
                                Contributor(symbol.removeSuffix(".NS"), pct)
                            } else null
                        }
                    }
                    val contributors = stockDeferreds.awaitAll().filterNotNull()
                    
                    if (contributors.isNotEmpty()) {
                        val avgPct = contributors.map { it.changePercent }.average()
                        val sector = Sector(
                            sectorName = config.sectorName,
                            changePercent = avgPct,
                            stockCount = config.symbols.size,
                            topContributors = contributors.sortedByDescending { it.changePercent }.take(3)
                        )
                        lastKnownSectors[config.sectorName] = sector
                        sector
                    } else {
                        lastKnownSectors[config.sectorName] ?: Sector(
                            sectorName = config.sectorName,
                            changePercent = 0.0,
                            stockCount = config.symbols.size,
                            topContributors = emptyList()
                        )
                    }
                }
            }

            val sectors = deferredSectors.awaitAll()
            Result.success(sectors)
        } catch (e: Exception) {
            val cachedSectors = sectorConfigs.mapNotNull { lastKnownSectors[it.sectorName] }
            if (cachedSectors.isNotEmpty()) {
                Result.success(cachedSectors)
            } else {
                Result.failure(e)
            }
        }
    }

    private data class SectorConfig(
        val sectorName: String,
        val symbols: List<String>
    )
}
