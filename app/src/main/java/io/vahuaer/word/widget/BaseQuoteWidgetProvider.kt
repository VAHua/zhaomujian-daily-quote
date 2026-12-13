package io.vahuaer.word.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import io.vahuaer.word.data.QuoteRepository
import io.vahuaer.word.data.QuoteStore
import io.vahuaer.word.data.SettingsStore
import io.vahuaer.word.data.WidgetQuoteStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

abstract class BaseQuoteWidgetProvider : AppWidgetProvider() {

    abstract val style: WidgetStyle

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        WidgetRenderer.renderAllCached(context, appWidgetIds, appWidgetManager, style)

        val settings = SettingsStore(context).load()
        val perWidget = WidgetQuoteStore(context)
        val missingIndependentQuote = !settings.syncWidgets &&
            appWidgetIds.any { perWidget.load(it) == null }
        val cached = QuoteStore(context).load()
        val stale = cached == null ||
            System.currentTimeMillis() - cached.fetchedAt > STALE_THRESHOLD_MS
        if (missingIndependentQuote || stale) {
            WidgetScheduler.refreshNow(context)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        WidgetQuoteStore(context).remove(appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        WidgetRenderer.render(
            context,
            appWidgetManager,
            appWidgetId,
            style,
            QuoteStore(context).load() ?: io.vahuaer.word.data.Quote.fallback()
        )
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH -> {
                val pendingResult = goAsync()
                val widgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    -1
                )
                refreshFromNetwork(context, widgetId, pendingResult)
            }

            Intent.ACTION_CONFIGURATION_CHANGED -> {
                WidgetRenderer.updateAll(context)
            }
        }
    }

    private fun refreshFromNetwork(
        context: Context,
        widgetId: Int,
        pendingResult: BroadcastReceiver.PendingResult
    ) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val settings = SettingsStore(context).load()
                val quote = QuoteRepository.fetch(settings.categories)
                if (settings.syncWidgets) {
                    QuoteStore(context).save(quote)
                    withContext(Dispatchers.Main) {
                        WidgetRenderer.updateAll(context)
                    }
                } else if (widgetId != -1) {
                    WidgetQuoteStore(context).save(widgetId, quote)
                    withContext(Dispatchers.Main) {
                        WidgetRenderer.render(
                            context,
                            AppWidgetManager.getInstance(context),
                            widgetId,
                            style,
                            quote
                        )
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "刷新失败，请检查网络", Toast.LENGTH_SHORT).show()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_REFRESH = "io.vahuaer.word.action.REFRESH"
        private const val STALE_THRESHOLD_MS = 30 * 60 * 1000L
    }
}
