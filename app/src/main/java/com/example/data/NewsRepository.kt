package com.example.data

import com.example.data.local.BookmarkDao
import com.example.data.local.toBookmarkEntity
import com.example.data.local.toNewsArticle
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.remote.NusaReportWordPressApi
import com.example.data.remote.toNewsArticle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class FetchNewsResult(
    val articles: List<NewsArticle>,
    val isLiveFromWeb: Boolean
)

class NewsRepository(
    private val api: NusaReportWordPressApi,
    private val bookmarkDao: BookmarkDao
) {
    val savedArticlesFlow: Flow<List<NewsArticle>> =
        bookmarkDao.observeAll().map { entities -> entities.map { it.toNewsArticle() } }

    suspend fun fetchLatestNews(): FetchNewsResult {
        return try {
            val remote = api.getLatestPosts(embed = 1, perPage = 20)
            if (remote.isNotEmpty()) {
                val mapped = remote.mapIndexed { index, dto -> dto.toNewsArticle(index) }
                FetchNewsResult(articles = mapped, isLiveFromWeb = true)
            } else {
                FetchNewsResult(articles = SampleNewsProvider.fallbackArticles, isLiveFromWeb = false)
            }
        } catch (_: Exception) {
            FetchNewsResult(articles = SampleNewsProvider.fallbackArticles, isLiveFromWeb = false)
        }
    }

    suspend fun searchNews(query: String, localArticles: List<NewsArticle>): List<NewsArticle> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()
        return try {
            val remote = api.getLatestPosts(embed = 1, perPage = 15, search = trimmed)
            if (remote.isNotEmpty()) {
                remote.mapIndexed { index, dto -> dto.toNewsArticle(index) }
            } else {
                filterLocally(localArticles, trimmed)
            }
        } catch (_: Exception) {
            filterLocally(localArticles, trimmed)
        }
    }

    private fun filterLocally(articles: List<NewsArticle>, query: String): List<NewsArticle> {
        val q = query.lowercase()
        return articles.filter {
            it.title.lowercase().contains(q) ||
                it.summary.lowercase().contains(q) ||
                it.categoryDisplay.lowercase().contains(q) ||
                it.regionTag.lowercase().contains(q) ||
                it.tags.any { tag -> tag.lowercase().contains(q) }
        }
    }

    fun filterByCategory(articles: List<NewsArticle>, category: NewsCategory): List<NewsArticle> {
        return when (category) {
            NewsCategory.TERKINI -> articles
            NewsCategory.POPULER -> articles.sortedByDescending { it.viewCount }
            else -> articles.filter { it.category == category }.ifEmpty { articles.take(4) }
        }
    }

    suspend fun toggleBookmark(article: NewsArticle): Boolean {
        return if (bookmarkDao.exists(article.id)) {
            bookmarkDao.deleteById(article.id)
            false
        } else {
            bookmarkDao.insert(article.toBookmarkEntity())
            true
        }
    }

    suspend fun removeBookmark(articleId: String) {
        bookmarkDao.deleteById(articleId)
    }
}
