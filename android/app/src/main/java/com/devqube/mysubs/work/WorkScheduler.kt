package com.devqube.mysubs.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WorkScheduler {

    private const val PERIODIC_NAME = "subs_sync_periodic"
    private const val ONE_SHOT_NAME = "subs_sync_once"

    // WorkManager wymusza minimalny odstęp 15 minut dla pracy cyklicznej.
    private const val INTERVAL_MINUTES = 15L

    private val networkConstraint = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /** Rejestruje cykliczne odpytywanie (jeśli jeszcze nie działa). */
    fun ensureScheduled(context: Context) {
        val request = PeriodicWorkRequestBuilder<SubsSyncWorker>(INTERVAL_MINUTES, TimeUnit.MINUTES)
            .setConstraints(networkConstraint)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    /** Natychmiastowe, jednorazowe odświeżenie (np. przycisk „Odśwież teraz”). */
    fun runOnce(context: Context) {
        val request = OneTimeWorkRequestBuilder<SubsSyncWorker>()
            .setConstraints(networkConstraint)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            ONE_SHOT_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }
}
