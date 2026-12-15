package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class NewsCategory(val slug: String, val label: String, val isFeaturedTab: Boolean = true) {
    TERKINI("terkini", "TERKINI"),
    POPULER("populer", "POPULER"),
    POLITIK("politik", "POLITIK"),
    HUKUM("hukum", "HUKUM"),
    EKONOMI("ekonomi", "EKONOMI"),
    PENDIDIKAN("pendidikan", "PENDIDIKAN"),
    PERTANIAN("pertanian", "PERTANIAN"),
    INFRASTRUKTUR("infrastruktur", "INFRASTRUKTUR"),
    KESEHATAN("kesehatan", "KESEHATAN"),
    BUDAYA("budaya", "BUDAYA");

    companion object {
        fun fromSlugOrLabel(value: String): NewsCategory {
            val normalized = value.lowercase()
            return when {
                normalized.contains("politik") || normalized.contains("pemerintah") -> POLITIK
                normalized.contains("hukum") || normalized.contains("kriminal") -> HUKUM
                normalized.contains("ekonomi") || normalized.contains("bisnis") || normalized.contains("inflasi") -> EKONOMI
                normalized.contains("pendidik") || normalized.contains("kampus") -> PENDIDIKAN
                normalized.contains("tani") || normalized.contains("pangan") || normalized.contains("sawit") -> PERTANIAN
                normalized.contains("infra") || normalized.contains("jalan") || normalized.contains("jembatan") -> INFRASTRUKTUR
                normalized.contains("sehat") || normalized.contains("medis") -> KESEHATAN
                normalized.contains("budaya") || normalized.contains("seni") || normalized.contains("wisata") -> BUDAYA
                else -> TERKINI
            }
        }
    }
}

data class NewsArticle(
    val id: String,
    val title: String,
    val summary: String,
    val contentParagraphs: List<String>,
    val category: NewsCategory,
    val categoryDisplay: String,
    val author: String,
    val publishedAt: String,
    val readTimeMinutes: Int,
    val imageUrl: String? = null,
    @DrawableRes val fallbackImageRes: Int = R.drawable.img_news_hero_1797307914823,
    val articleUrl: String,
    val viewCount: Int = 1240,
    val isBreaking: Boolean = false,
    val isHeadline: Boolean = false,
    val regionTag: String = "Nasional",
    val pullQuote: String? = null,
    val dataHighlight: String? = null,
    val tags: List<String> = emptyList()
)

data class VideoReport(
    val id: String,
    val title: String,
    val channel: String,
    val duration: String,
    val publishedAt: String,
    val viewsLabel: String,
    @DrawableRes val thumbnailRes: Int,
    val description: String,
    val videoUrl: String,
    val isLive: Boolean = false
)

data class RegionalChannel(
    val name: String,
    val province: String,
    val slug: String,
    val activeCount: Int
)

data class BreakingAlert(
    val id: String,
    val headline: String,
    val timeAgo: String,
    val category: String,
    val articleId: String
)

enum class FeedSourceStatus {
    LIVE,
    FALLBACK_OFFLINE,
    LOADING
}
