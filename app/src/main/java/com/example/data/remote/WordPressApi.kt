package com.example.data.remote

import android.text.Html
import com.example.R
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class WpRendered(
    @Json(name = "rendered") val rendered: String = ""
)

@JsonClass(generateAdapter = true)
data class WpMediaDetails(
    @Json(name = "source_url") val sourceUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class WpTerm(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "name") val name: String = "",
    @Json(name = "slug") val slug: String = ""
)

@JsonClass(generateAdapter = true)
data class WpAuthor(
    @Json(name = "name") val name: String = "Redaksi NusaReport"
)

@JsonClass(generateAdapter = true)
data class WpEmbedded(
    @Json(name = "wp:featuredmedia") val featuredMedia: List<WpMediaDetails>? = null,
    @Json(name = "wp:term") val terms: List<List<WpTerm>>? = null,
    @Json(name = "author") val authors: List<WpAuthor>? = null
)

@JsonClass(generateAdapter = true)
data class WpPostDto(
    @Json(name = "id") val id: Long,
    @Json(name = "date") val date: String = "",
    @Json(name = "link") val link: String = "https://nusareport.com",
    @Json(name = "title") val title: WpRendered = WpRendered(),
    @Json(name = "excerpt") val excerpt: WpRendered = WpRendered(),
    @Json(name = "content") val content: WpRendered = WpRendered(),
    @Json(name = "_embedded") val embedded: WpEmbedded? = null
)

interface NusaReportWordPressApi {
    @GET("wp-json/wp/v2/posts")
    suspend fun getLatestPosts(
        @Query("_embed") embed: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("search") search: String? = null
    ): List<WpPostDto>
}

object WordPressServiceFactory {
    private const val BASE_URL = "https://nusareport.com/"

    fun create(): NusaReportWordPressApi {
        val client = OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .build()

        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(NusaReportWordPressApi::class.java)
    }
}

fun WpPostDto.toNewsArticle(index: Int): NewsArticle {
    val cleanTitle = stripHtml(title.rendered).ifBlank { "Berita NusaReport" }
    val cleanExcerpt = stripHtml(excerpt.rendered)
    val paragraphs = extractParagraphs(content.rendered)
        .ifEmpty { if (cleanExcerpt.isNotBlank()) listOf(cleanExcerpt) else listOf("Simak laporan selengkapnya di nusareport.com.") }

    val termCategories = embedded?.terms?.firstOrNull().orEmpty()
    val firstCat = termCategories.firstOrNull()?.name ?: "Terkini"
    val mappedCategory = NewsCategory.fromSlugOrLabel(firstCat)
    val authorName = embedded?.authors?.firstOrNull()?.name ?: "Redaksi NusaReport"
    val imageUrl = embedded?.featuredMedia?.firstOrNull()?.sourceUrl
    val tags = embedded?.terms?.getOrNull(1)?.map { it.name }?.take(4).orEmpty()

    val fallbackRes = when (mappedCategory) {
        NewsCategory.EKONOMI, NewsCategory.PERTANIAN -> R.drawable.img_news_economy_1797307915480
        NewsCategory.PENDIDIKAN, NewsCategory.BUDAYA -> R.drawable.img_news_education_1797307917792
        NewsCategory.INFRASTRUKTUR -> R.drawable.img_news_infra_1797307918420
        else -> R.drawable.img_news_hero_1797307914823
    }

    val totalWords = paragraphs.sumOf { it.split("\\s+".toRegex()).size }
    val readTime = (totalWords / 180).coerceAtLeast(2)

    return NewsArticle(
        id = "wp_$id",
        title = cleanTitle,
        summary = cleanExcerpt.ifBlank { paragraphs.firstOrNull().orEmpty().take(160) },
        contentParagraphs = paragraphs,
        category = mappedCategory,
        categoryDisplay = firstCat.uppercase(),
        author = authorName,
        publishedAt = formatWpDate(date),
        readTimeMinutes = readTime,
        imageUrl = imageUrl,
        fallbackImageRes = fallbackRes,
        articleUrl = link,
        viewCount = 1500 + (20 - index).coerceAtLeast(0) * 185,
        isBreaking = index == 0,
        isHeadline = index < 3,
        regionTag = if (cleanTitle.contains("Bungo", true)) "Muara Bungo" else if (cleanTitle.contains("Jambi", true)) "Jambi" else "Nasional",
        tags = if (tags.isNotEmpty()) tags else listOf(firstCat, "NusaReport")
    )
}

private fun stripHtml(raw: String): String {
    if (raw.isBlank()) return ""
    return Html.fromHtml(raw, Html.FROM_HTML_MODE_COMPACT)
        .toString()
        .replace('\u00A0', ' ')
        .trim()
}

private fun extractParagraphs(rawHtml: String): List<String> {
    if (rawHtml.isBlank()) return emptyList()
    return rawHtml
        .split(Regex("</p>|<br\\s*/?>", RegexOption.IGNORE_CASE))
        .map { stripHtml(it) }
        .filter { it.length > 24 }
}

private fun formatWpDate(isoDate: String): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        input.timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        val parsed = input.parse(isoDate) ?: return "Baru saja"
        val output = SimpleDateFormat("d MMM yyyy • HH:mm 'WIB'", Locale("id", "ID"))
        output.format(parsed)
    } catch (_: Exception) {
        "Baru saja"
    }
}
