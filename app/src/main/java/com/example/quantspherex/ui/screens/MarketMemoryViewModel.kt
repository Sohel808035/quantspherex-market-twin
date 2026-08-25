package com.example.quantspherex.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quantspherex.data.remote.MarketRepository
import com.example.quantspherex.data.remote.YahooNewsItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MarketMemoryUiState(
    val searchQuery: String = "",
    val selectedFilter: String = "All",
    val isLoading: Boolean = true,
    val articles: List<NewsArticleItem> = emptyList(),
    val error: String? = null,
    val filters: List<String> = listOf("All", "NIFTY", "Banking", "Earnings", "Global")
)

data class NewsArticleItem(
    val id: String,
    val title: String,
    val publisher: String,
    val timeAgo: String,
    val link: String,
    val relatedTickers: List<String>
)

@OptIn(FlowPreview::class)
@HiltViewModel
class MarketMemoryViewModel @Inject constructor(
    private val marketRepository: MarketRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow("All")
    private val _uiState = MutableStateFlow(MarketMemoryUiState())
    val uiState: StateFlow<MarketMemoryUiState> = _uiState.asStateFlow()

    init {
        // Debounce search query + combine with filter tab
        viewModelScope.launch {
            combine(
                _searchQuery.debounce(300),
                _selectedFilter
            ) { query, filter ->
                Pair(query, filter)
            }.collect { (query, filter) ->
                fetchLiveNews(query, filter)
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onFilterSelect(filter: String) {
        _selectedFilter.value = filter
    }

    fun refresh() {
        fetchLiveNews(_searchQuery.value, _selectedFilter.value)
    }

    private fun fetchLiveNews(query: String, filter: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, searchQuery = query, selectedFilter = filter, error = null) }

            // Determine search term based on query or selected filter
            val searchTerm = when {
                query.isNotBlank() -> query
                filter == "NIFTY" -> "^NSEI"
                filter == "Banking" -> "BANKNIFTY"
                filter == "Earnings" -> "Q2 Earnings India"
                filter == "Global" -> "Global Stock Markets"
                else -> "India Stock Market"
            }

            Log.d("QuantSphereX", "FETCHING_LIVE_NEWS | SearchTerm: $searchTerm")
            val result = marketRepository.getLiveNews(searchTerm)

            result.onSuccess { rawList ->
                val articles = rawList.mapIndexed { index, item ->
                    NewsArticleItem(
                        id = item.uuid ?: "news_$index",
                        title = item.title ?: "Market Update",
                        publisher = item.publisher ?: "Market Wire",
                        timeAgo = formatTimeAgo(item.providerPublishTime),
                        link = item.link ?: "https://google.com/finance",
                        relatedTickers = item.relatedTickers?.take(3) ?: emptyList()
                    )
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        articles = articles,
                        error = if (articles.isEmpty()) "No news found for '$searchTerm'" else null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = err.message ?: "Failed to fetch live news"
                    )
                }
            }
        }
    }

    private fun formatTimeAgo(timestampSeconds: Long?): String {
        if (timestampSeconds == null || timestampSeconds <= 0) return "Recently"
        val nowSeconds = System.currentTimeMillis() / 1000
        val diff = nowSeconds - timestampSeconds
        return when {
            diff < 60 -> "Just now"
            diff < 3600 -> "${diff / 60}m ago"
            diff < 86400 -> "${diff / 3600}h ago"
            else -> "${diff / 86400}d ago"
        }
    }
}
