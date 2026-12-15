package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.R
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val contentJoined: String,
    val categorySlug: String,
    val categoryDisplay: String,
    val author: String,
    val publishedAt: String,
    val readTimeMinutes: Int,
    val imageUrl: String?,
    val fallbackImageRes: Int,
    val articleUrl: String,
    val viewCount: Int,
    val regionTag: String,
    val pullQuote: String?,
    val dataHighlight: String?,
    val tagsJoined: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY savedAtMillis DESC")
    fun observeAll(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :articleId")
    suspend fun deleteById(articleId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE id = :articleId)")
    suspend fun exists(articleId: String): Boolean
}

@Database(entities = [BookmarkEntity::class], version = 1, exportSchema = false)
abstract class NusaReportDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        @Volatile
        private var INSTANCE: NusaReportDatabase? = null

        fun getInstance(context: Context): NusaReportDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NusaReportDatabase::class.java,
                    "nusareport_bookmarks.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

private const val PARAGRAPH_SEP = "\n|||\n"

fun NewsArticle.toBookmarkEntity(): BookmarkEntity = BookmarkEntity(
    id = id,
    title = title,
    summary = summary,
    contentJoined = contentParagraphs.joinToString(PARAGRAPH_SEP),
    categorySlug = category.slug,
    categoryDisplay = categoryDisplay,
    author = author,
    publishedAt = publishedAt,
    readTimeMinutes = readTimeMinutes,
    imageUrl = imageUrl,
    fallbackImageRes = fallbackImageRes,
    articleUrl = articleUrl,
    viewCount = viewCount,
    regionTag = regionTag,
    pullQuote = pullQuote,
    dataHighlight = dataHighlight,
    tagsJoined = tags.joinToString(",")
)

fun BookmarkEntity.toNewsArticle(): NewsArticle {
    val safeFallback = if (fallbackImageRes != 0) fallbackImageRes else R.drawable.img_news_hero_1797307914823
    return NewsArticle(
        id = id,
        title = title,
        summary = summary,
        contentParagraphs = contentJoined.split(PARAGRAPH_SEP).filter { it.isNotBlank() },
        category = NewsCategory.entries.firstOrNull { it.slug == categorySlug } ?: NewsCategory.TERKINI,
        categoryDisplay = categoryDisplay,
        author = author,
        publishedAt = publishedAt,
        readTimeMinutes = readTimeMinutes,
        imageUrl = imageUrl,
        fallbackImageRes = safeFallback,
        articleUrl = articleUrl,
        viewCount = viewCount,
        regionTag = regionTag,
        pullQuote = pullQuote,
        dataHighlight = dataHighlight,
        tags = tagsJoined.split(",").filter { it.isNotBlank() }
    )
}
