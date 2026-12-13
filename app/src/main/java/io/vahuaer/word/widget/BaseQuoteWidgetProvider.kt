package io.vahuaer.word.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import io.vahuaer.word.data.QuoteStore
import io.vahuaer.word.data.SettingsStore
import io.vahuaer.word.data.WidgetQuoteStore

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
            ACTION_TAP, ACTION_REFRESH -> {
                val widgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    -1
                )
                WidgetTapCoordinator.onTap(context, widgetId, style)
            }

            Intent.ACTION_CONFIGURATION_CHANGED -> {
                WidgetRenderer.updateAll(context)
            }
        }
    }

    companion object {
        const val ACTION_TAP = "io.vahuaer.word.action.TAP"

        // Kept so pending intents created by older widget versions still work.
        const val ACTION_REFRESH = "io.vahuaer.word.action.REFRESH"
        private const val STALE_THRESHOLD_MS = 30 * 60 * 1000L
    }
}
