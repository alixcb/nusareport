package com.example.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.PreferencesRepository
import com.example.data.remote.WordPressServiceFactory
import com.example.data.remote.toNewsArticle
import java.util.concurrent.TimeUnit

class LatestNewsWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = PreferencesRepository(applicationContext)
        val settings = prefs.getSettings()
        if (!settings.breakingAlertsEnabled) {
            return Result.success()
        }

        return try {
            val api = WordPressServiceFactory.create()
            val remotePosts = api.getLatestPosts(embed = 1, perPage = 3)
            val newestDto = remotePosts.firstOrNull() ?: return Result.success()
            val newestArticle = newestDto.toNewsArticle(index = 0)

            val previousId = settings.lastSeenArticleId
            if (previousId.isBlank()) {
                // First run: record current latest article without spamming on initial install
                prefs.setLastSeenArticleId(newestArticle.id)
            } else if (previousId != newestArticle.id) {
                prefs.setLastSeenArticleId(newestArticle.id)
                NewsNotificationHelper.showBreakingNewsNotification(
                    context = applicationContext,
                    article = newestArticle,
                    isTestPreview = false
                )
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

object NewsAlertScheduler {
    private const val PERIODIC_WORK_NAME = "nusareport_latest_news_poll"
    private const val IMMEDIATE_WORK_NAME = "nusareport_immediate_news_check"

    fun schedulePeriodicCheck(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<LatestNewsWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelPeriodicCheck(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(PERIODIC_WORK_NAME)
    }

    fun triggerImmediateCheck(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<LatestNewsWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
