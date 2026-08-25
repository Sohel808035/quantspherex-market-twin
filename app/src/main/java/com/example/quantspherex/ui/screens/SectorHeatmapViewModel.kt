package com.example.quantspherex.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quantspherex.data.sector.SectorRepository
import com.example.quantspherex.data.sector.SectorUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SectorHeatmapViewModel @Inject constructor(
    private val sectorRepository: SectorRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SectorUiState())
    val uiState: StateFlow<SectorUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    init {
        startHeatmapPolling()
    }

    private fun startHeatmapPolling() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                Log.d("QuantSphereX", "HEATMAP_REFRESH | Fetching live sector data")
                fetchSectorData()
                delay(30000) // 30 seconds auto-refresh
            }
        }
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            fetchSectorData()
        }
    }

    private suspend fun fetchSectorData() {
        _uiState.update { it.copy(isLoading = it.sectors.isEmpty(), error = null) }

        val result = sectorRepository.getLiveSectors()

        result.onSuccess { sectors ->
            val validSectors = sectors.filter { it.price > 0 }
            val avgChange = if (validSectors.isNotEmpty()) {
                validSectors.map { it.changePercent }.average()
            } else 0.0

            val mood = when {
                avgChange > 0.05 -> "Bullish"
                avgChange < -0.05 -> "Bearish"
                else -> "Neutral"
            }

            Log.d("QuantSphereX", "SECTOR_FETCH_SUCCESS | Total sectors: ${sectors.size}")
            Log.d("QuantSphereX", "MARKET_MOOD_UPDATED | Mood: $mood | AvgChange: ${String.format("%.2f", avgChange)}%")

            _uiState.update {
                it.copy(
                    isLoading = false,
                    sectors = sectors,
                    averageChangePercent = avgChange,
                    marketMood = mood,
                    error = if (sectors.isEmpty()) "Failed to load sector data" else null
                )
            }
        }.onFailure { err ->
            Log.e("QuantSphereX", "HEATMAP_FETCH_ERROR | ${err.message}")
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = err.message ?: "Network error fetching sector heatmap"
                )
            }
        }
    }
}
