package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.NewsArticle

object NewsNotificationHelper {
    const val CHANNEL_ID = "nusareport_breaking_news"
    const val EXTRA_ARTICLE_ID = "extra_open_article_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Berita Terbaru NusaReport",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi otomatis saat admin mempublikasikan berita terbaru di nusareport.com"
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showBreakingNewsNotification(
        context: Context,
        article: NewsArticle,
        isTestPreview: Boolean = false
    ): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) {
            return false
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_ARTICLE_ID, article.id)
        }

        val requestCode = article.id.hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val labelPrefix = if (isTestPreview) "UJI NOTIFIKASI • " else "BARU • "
        val notificationTitle = "$labelPrefix${article.categoryDisplay}"
        val summaryText = article.summary.ifBlank { "Ketuk untuk membaca laporan selengkapnya di NusaReport." }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_nusareport)
            .setContentTitle(notificationTitle)
            .setContentText(article.title)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(article.title)
                    .bigText(summaryText)
                    .setSummaryText("nusareport.com")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setColor(0xFF0B2E59.toInt())
            .build()

        return try {
            val notificationId = if (isTestPreview) 9001 else (article.id.hashCode() and 0x7FFFFFFF)
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
