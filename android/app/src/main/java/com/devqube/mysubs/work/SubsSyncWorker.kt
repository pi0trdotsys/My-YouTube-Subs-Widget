package com.devqube.mysubs.work

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.devqube.mysubs.data.ConfigRepository
import com.devqube.mysubs.data.YouTubeRepository
import com.devqube.mysubs.notify.Notifications
import com.devqube.mysubs.widget.SubsWidget

/**
 * Cyklicznie odpytuje YouTube o liczbę subskrybentów, wykrywa przyrost,
 * pokazuje powiadomienie o nowych subskrybentach i odświeża widget.
 */
class SubsSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = ConfigRepository(applicationContext)
        val config = repo.get()

        if (!config.hasChannel) {
            // Brak skonfigurowanego kanału — nic do pobrania, ale odśwież widget (np. po zmianie stylu).
            SubsWidget().updateAll(applicationContext)
            return Result.success()
        }

        val stats = YouTubeRepository().fetchStats(config.channelId, config.apiKey).getOrElse {
            return Result.retry()
        }

        val previous = repo.lastKnownCount()
        val current = stats.subscriberCount
        val title = stats.title.ifBlank { config.channelTitle }

        repo.save(config.copy(count = current, channelTitle = title))

        // Powiadom tylko o realnym przyroście (pomijamy pierwszy pomiar, gdy previous == 0).
        if (config.notifyOnNewSub && previous in 1 until current) {
            Notifications.notifyNewSubscribers(
                context = applicationContext,
                delta = current - previous,
                total = current,
                channelTitle = title,
            )
        }

        repo.setLastKnownCount(current)
        SubsWidget().updateAll(applicationContext)
        return Result.success()
    }
}
