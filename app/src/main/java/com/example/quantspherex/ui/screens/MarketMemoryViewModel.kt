package com.example.quantspherex.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MarketMemoryUiState(
    val searchQuery: String = "",
    val selectedFilter: String = "All",
    val events: List<MemoryEventData> = emptyList(),
    val filters: List<String> = listOf("All", "Policy", "Earnings", "RBI", "Global")
)

data class MemoryEventData(
    val id: Int,
    val year: String,
    val title: String,
    val description: String,
    val similarity: Int,
    val outcome: String,
    val movement: String,
    val isPositive: Boolean,
    val type: String
)

@HiltViewModel
class MarketMemoryViewModel @Inject constructor() : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow("All")
    
    private val allEvents = listOf(
        MemoryEventData(1, "2023", "Q2 Earnings Beat", "HDFC Bank reported a similar NIM improvement of 15 bps.", 92, "High Growth", "+4.2%", true, "Earnings"),
        MemoryEventData(2, "2022", "Macro Recovery", "Similar interest rate environment with banking liquidity surge.", 85, "Market Rally", "+3.8%", true, "Global"),
        MemoryEventData(3, "2021", "RBI Policy Shift", "Market reacted to RBI stance on banking transparency.", 78, "Stable Uptrend", "+6.5%", true, "RBI"),
        MemoryEventData(4, "2020", "Digital Transformation", "Rapid adoption of fintech services across retail sectors.", 74, "Volatility Spike", "-2.1%", false, "Policy"),
        MemoryEventData(5, "2019", "Global Trade Winds", "External factors impacting local banking liquidity.", 68, "Consolidation", "+1.2%", true, "Global")
    )

    private val _uiState = MutableStateFlow(MarketMemoryUiState())
    val uiState: StateFlow<MarketMemoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(_searchQuery, _selectedFilter) { query, filter ->
                val filtered = allEvents.filter { event ->
                    (filter == "All" || event.type == filter) &&
                    (event.title.contains(query, ignoreCase = true) || event.description.contains(query, ignoreCase = true))
                }
                MarketMemoryUiState(
                    searchQuery = query,
                    selectedFilter = filter,
                    events = filtered
                )
            }.collect {
                _uiState.value = it
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onFilterSelect(filter: String) {
        _selectedFilter.value = filter
    }
}
