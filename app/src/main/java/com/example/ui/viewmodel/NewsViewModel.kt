package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NewsRepository
import com.example.data.SampleNewsProvider
import com.example.data.local.NusaReportDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.UserSettings
import com.example.data.model.BreakingAlert
import com.example.data.model.FeedSourceStatus
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.RegionalChannel
import com.example.data.model.VideoReport
import com.example.data.remote.WordPressServiceFactory
import com.example.notifications.NewsAlertScheduler
import com.example.notifications.NewsNotificationHelper
import com.example.ui.theme.BrandThemePreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewsUiState(
    val articles: List<NewsArticle> = SampleNewsProvider.fallbackArticles,
    val selectedCategory: NewsCategory = NewsCategory.TERKINI,
    val selectedVideoChannel: String = "Semua",
    val videos: List<VideoReport> = SampleNewsProvider.videoReports,
    val regionalChannels: List<RegionalChannel> = SampleNewsProvider.regionalChannels,
    val breakingAlerts: List<BreakingAlert> = SampleNewsProvider.breakingAlerts,
    val sourceStatus: FeedSourceStatus = FeedSourceStatus.LOADING,
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<NewsArticle> = emptyList(),
    val isSearching: Boolean = false,
    val selectedRegionFilter: String? = null,
    val likedArticleIds: Set<String> = emptySet(),
    val statusMessage: String? = null
)

class NewsViewModel(application: Application) : AndroidViewModel(application) {
    private val database = NusaReportDatabase.getInstance(application)
    private val repository = NewsRepository(
        api = WordPressServiceFactory.create(),
        bookmarkDao = database.bookmarkDao()
    )
    private val prefsRepo = PreferencesRepository(application)

    private val _uiState = MutableStateFlow(NewsUiState())
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    val settings: StateFlow<UserSettings> = prefsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    val savedArticles: StateFlow<List<NewsArticle>> = repository.savedArticlesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val savedArticleIds: StateFlow<Set<String>> = savedArticles
        .combine(_uiState) { saved, _ -> saved.map { it.id }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet()
        )

    init {
        NewsNotificationHelper.ensureChannel(application)
        viewModelScope.launch {
            val currentSettings = prefsRepo.getSettings()
            if (currentSettings.breakingAlertsEnabled) {
                NewsAlertScheduler.schedulePeriodicCheck(application)
            }
        }
        refreshNews()
    }

    fun refreshNews(showFeedback: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, sourceStatus = FeedSourceStatus.LOADING) }
            val result = repository.fetchLatestNews()
            if (result.isLiveFromWeb && result.articles.isNotEmpty()) {
                val newest = result.articles.first()
                val currentSettings = prefsRepo.getSettings()
                val previousId = currentSettings.lastSeenArticleId
                if (previousId.isBlank()) {
                    prefsRepo.setLastSeenArticleId(newest.id)
                } else if (previousId != newest.id) {
                    prefsRepo.setLastSeenArticleId(newest.id)
                    if (currentSettings.breakingAlertsEnabled) {
                        NewsNotificationHelper.showBreakingNewsNotification(
                            context = getApplication(),
                            article = newest,
                            isTestPreview = false
                        )
                    }
                }
            }
            _uiState.update {
                it.copy(
                    articles = result.articles,
                    sourceStatus = if (result.isLiveFromWeb) FeedSourceStatus.LIVE else FeedSourceStatus.FALLBACK_OFFLINE,
                    isRefreshing = false,
                    statusMessage = when {
                        showFeedback && result.isLiveFromWeb -> "Berita terbaru dimuat dari nusareport.com"
                        showFeedback -> "Menampilkan edisi pilihan (offline/cache)"
                        else -> null
                    }
                )
            }
        }
    }

    fun selectCategory(category: NewsCategory) {
        _uiState.update { it.copy(selectedCategory = category, selectedRegionFilter = null) }
    }

    fun selectRegionFilter(region: String?) {
        _uiState.update { it.copy(selectedRegionFilter = region, selectedCategory = NewsCategory.TERKINI) }
    }

    fun selectVideoChannel(channel: String) {
        _uiState.update { it.copy(selectedVideoChannel = channel) }
    }

    fun getFilteredArticles(state: NewsUiState = _uiState.value): List<NewsArticle> {
        val region = state.selectedRegionFilter
        val base = if (!region.isNullOrBlank()) {
            state.articles.filter { it.regionTag.equals(region, ignoreCase = true) }
                .ifEmpty { state.articles }
        } else {
            state.articles
        }
        return repository.filterByCategory(base, state.selectedCategory)
    }

    fun findArticleById(id: String): NewsArticle? {
        return _uiState.value.articles.firstOrNull { it.id == id }
            ?: savedArticles.value.firstOrNull { it.id == id }
            ?: SampleNewsProvider.fallbackArticles.firstOrNull { it.id == id }
    }

    fun toggleBookmark(article: NewsArticle) {
        viewModelScope.launch {
            val savedNow = repository.toggleBookmark(article)
            _uiState.update {
                it.copy(
                    statusMessage = if (savedNow) "Berita disimpan ke Tersimpan" else "Berita dihapus dari Tersimpan"
                )
            }
        }
    }

    fun removeBookmark(articleId: String) {
        viewModelScope.launch {
            repository.removeBookmark(articleId)
            _uiState.update { it.copy(statusMessage = "Berita dihapus dari Tersimpan") }
        }
    }

    fun toggleLike(articleId: String) {
        _uiState.update { state ->
            val updated = if (articleId in state.likedArticleIds) {
                state.likedArticleIds - articleId
            } else {
                state.likedArticleIds + articleId
            }
            state.copy(likedArticleIds = updated)
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        if (query.isBlank()) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            val results = repository.searchNews(query, _uiState.value.articles)
            _uiState.update { it.copy(searchResults = results, isSearching = false) }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { prefsRepo.setFontScale(scale) }
    }

    fun setBrandPreset(preset: BrandThemePreset) {
        viewModelScope.launch { prefsRepo.setBrandPreset(preset) }
    }

    fun setBreakingAlerts(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setBreakingAlerts(enabled)
            if (enabled) {
                NewsAlertScheduler.schedulePeriodicCheck(getApplication())
            } else {
                NewsAlertScheduler.cancelPeriodicCheck(getApplication())
            }
        }
    }

    fun checkForNewArticlesNow() {
        NewsAlertScheduler.triggerImmediateCheck(getApplication())
        _uiState.update {
            it.copy(statusMessage = "Memeriksa berita terbaru di nusareport.com…")
        }
    }

    fun sendTestNotification() {
        val sample = _uiState.value.articles.firstOrNull() ?: return
        val sent = NewsNotificationHelper.showBreakingNewsNotification(
            context = getApplication(),
            article = sample,
            isTestPreview = true
        )
        _uiState.update {
            it.copy(
                statusMessage = if (sent) {
                    "Notifikasi uji dikirim ke panel notifikasi HP"
                } else {
                    "Aktifkan izin notifikasi terlebih dahulu"
                }
            )
        }
    }

    fun showStatusMessage(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }
}
