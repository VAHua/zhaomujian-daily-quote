package io.vahuaer.word.widget

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import io.vahuaer.word.data.SettingsStore
import io.vahuaer.word.work.RefreshWorker
import java.util.concurrent.TimeUnit

object WidgetScheduler {
    private const val PERIODIC_WORK = "quote_periodic_refresh"
    private const val IMMEDIATE_WORK = "quote_immediate_refresh"

    fun schedule(context: Context, intervalChanged: Boolean = false) {
        val minutes = SettingsStore(context).load().intervalMinutes.coerceAtLeast(15)
        val request = PeriodicWorkRequestBuilder<RefreshWorker>(
            minutes.toLong(),
            TimeUnit.MINUTES
        )
            .setConstraints(networkConstraints())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()

        // On a normal app start keep the existing schedule so opening the app
        // does not postpone the next background refresh. Only a settings
        // change replaces the work with the new interval.
        val policy = if (intervalChanged) {
            ExistingPeriodicWorkPolicy.UPDATE
        } else {
            ExistingPeriodicWorkPolicy.KEEP
        }
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK,
            policy,
            request
        )
    }

    fun refreshNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<RefreshWorker>()
            .setConstraints(networkConstraints())
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            IMMEDIATE_WORK,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    private fun networkConstraints(): Constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()
}
