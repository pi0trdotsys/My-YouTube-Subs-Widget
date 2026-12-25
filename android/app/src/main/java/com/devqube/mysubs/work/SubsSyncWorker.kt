package com.devqube.mysubs.work

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.devqube.mysubs.data.ConfigRepository
import com.devqube.mysubs.data.SyncException
import com.devqube.mysubs.data.SyncProblem
import com.devqube.mysubs.data.YouTubeRepository
import com.devqube.mysubs.notify.Notifications
import com.devqube.mysubs.widget.SubsWidget

/**
 * Cyklicznie odpytuje YouTube o liczbę subskrybentów, wykrywa przyrost,
 * pokazuje powiadomienie o nowych subskrybentach i odświeża widget.
 */
class SubsSyncWorker @JvmOverloads constructor(
    appContext: Context,
    params: WorkerParameters,
    private val youTube: YouTubeRepository = YouTubeRepository(),
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = ConfigRepository(applicationContext)
        val config = repo.get()

        if (!config.hasChannel) {
            // Brak skonfigurowanego kanału — nic do pobrania, ale odśwież widget (np. po zmianie stylu).
            SubsWidget().updateAll(applicationContext)
            return Result.success()
        }

        val stats = youTube.fetchStats(config.channelId, config.apiKey).getOrElse {
            val problem = (it as? SyncException)?.problem ?: SyncProblem.CONNECTION
            repo.saveProblem(config, problem)
            // Złego klucza ani ID nie naprawi ponawianie; po poprawce w aplikacji sprawdzamy od razu, a poza tym co 15 minut.
            return if (problem == SyncProblem.CONNECTION) Result.retry() else Result.success()
        }

        // Pobieranie potrafi trwać kilkanaście sekund, więc od tej chwili liczą się ustawienia zapisane teraz, a nie `config`.
        val saved = repo.saveStats(config.channelId, stats)
        if (saved != null && saved.gained > 0 && saved.config.notifyOnNewSub) {
            Notifications.notifyNewSubscribers(
                context = applicationContext,
                delta = saved.gained,
                total = saved.config.count,
                channelTitle = saved.config.channelTitle,
            )
        }

        SubsWidget().updateAll(applicationContext)
        return Result.success()
    }
}
