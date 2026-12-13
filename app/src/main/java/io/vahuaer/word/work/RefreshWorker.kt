package io.vahuaer.word.work

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import io.vahuaer.word.data.QuoteRepository
import io.vahuaer.word.data.QuoteStore
import io.vahuaer.word.data.SettingsStore
import io.vahuaer.word.data.WidgetQuoteStore
import io.vahuaer.word.widget.WidgetRenderer

class RefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val appContext = applicationContext
        val settings = SettingsStore(appContext).load()

        if (settings.syncWidgets) {
            return try {
                val quote = QuoteRepository.fetch(settings.categories)
                QuoteStore(appContext).save(quote)
                WidgetRenderer.updateAll(appContext)
                Result.success()
            } catch (_: Exception) {
                retryOrStop()
            }
        }

        // Independent mode: every widget keeps its own sentence.
        val manager = AppWidgetManager.getInstance(appContext)
        val perWidget = WidgetQuoteStore(appContext)
        val targets = WidgetRenderer.allWidgetTargets(appContext)
        if (targets.isEmpty()) return Result.success()
        var updatedAny = false
        val usedTexts = mutableSetOf<String>()

        targets.forEach { (widgetId, style) ->
            try {
                val quote = QuoteRepository.fetchDistinct(
                    settings.categories,
                    usedTexts
                )
                perWidget.save(widgetId, quote)
                WidgetRenderer.render(
                    appContext,
                    manager,
                    widgetId,
                    style,
                    quote
                )
                updatedAny = true
            } catch (_: Exception) {
                // Keep the existing sentence for this widget and continue.
            }
        }

        return when {
            updatedAny -> Result.success()
            else -> retryOrStop()
        }
    }

    private fun retryOrStop(): Result =
        if (runAttemptCount < 2) Result.retry() else Result.success()
}
