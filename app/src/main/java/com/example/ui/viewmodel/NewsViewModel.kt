package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.NewsArticleEntity
import com.example.data.repository.NewsRepository
import com.example.data.repository.SyncResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NewsUiState(
    val articles: List<NewsArticleEntity> = emptyList(),
    val selectedCategory: String = "All",
    val isRefreshing: Boolean = false,
    val statusMessage: String? = null,
    val savedCount: Int = 0
)

class NewsViewModel(
    private val newsRepository: NewsRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow("All")
    private val isRefreshing = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NewsUiState> = combine(
        newsRepository.articles,
        selectedCategory,
        isRefreshing,
        statusMessage
    ) { allArticles, category, refreshing, status ->
        val filtered = when (category) {
            "All" -> allArticles
            "Saved" -> allArticles.filter { it.isBookmarked }
            else -> allArticles.filter { it.category.equals(category, ignoreCase = true) }
        }
        NewsUiState(
            articles = filtered,
            selectedCategory = category,
            isRefreshing = refreshing,
            statusMessage = status,
            savedCount = allArticles.count { it.isBookmarked }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NewsUiState()
    )

    init {
        refreshNews(force = false)
    }

    fun refreshNews(force: Boolean = true) {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            statusMessage.value = null
            when (val result = newsRepository.refreshNews(force)) {
                is SyncResult.Success -> statusMessage.value = null
                is SyncResult.Cached -> statusMessage.value = null
                is SyncResult.Error -> statusMessage.value = result.message
            }
            isRefreshing.value = false
        }
    }

    fun selectCategory(category: String) {
        selectedCategory.value = category
    }

    fun toggleBookmark(article: NewsArticleEntity) {
        viewModelScope.launch {
            newsRepository.toggleBookmark(article)
        }
    }

    class Factory(
        private val newsRepository: NewsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NewsViewModel(newsRepository) as T
        }
    }
}
