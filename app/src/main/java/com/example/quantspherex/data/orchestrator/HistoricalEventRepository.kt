package com.example.quantspherex.data.orchestrator

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoricalEventRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val gson = Gson()
    private var cachedEvents: List<MarketEvent>? = null

    private fun loadEvents(): List<MarketEvent> {
        if (cachedEvents != null) return cachedEvents!!
        
        return try {
            val jsonString = context.assets.open("historical_events.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<MarketEvent>>() {}.type
            val events: List<MarketEvent> = gson.fromJson(jsonString, listType)
            cachedEvents = events
            events
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Finds the two most similar historical market events based on OCR text, company, and sector.
     * Uses token overlap, company match, and sector match for scoring.
     */
    fun getSimilarEvents(ocrText: String, company: String, sector: String): List<MarketEvent> {
        val allEvents = loadEvents()
        if (allEvents.isEmpty()) return emptyList()

        val normalizedOcr = ocrText.lowercase().split(Regex("\\s+")).toSet()
        val lowerCompany = company.lowercase()
        val lowerSector = sector.lowercase()

        return allEvents.map { event ->
            var score = 0.0

            // 1. Token Overlap (Similarity)
            val eventTokens = (event.summary.lowercase() + " " + event.keywords.joinToString(" ")).split(Regex("\\s+")).toSet()
            val overlap = normalizedOcr.intersect(eventTokens).size
            score += overlap.toDouble()

            // 2. Company Match (High weight)
            if (event.company.lowercase() == lowerCompany || lowerCompany.contains(event.company.lowercase())) {
                score += 10.0
            }

            // 3. Sector Match (Medium weight)
            if (event.sector.lowercase() == lowerSector) {
                score += 5.0
            }

            event to score
        }
        .sortedByDescending { it.second }
        .take(2)
        .map { it.first }
    }
}
