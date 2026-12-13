package io.vahuaer.word.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.widget.Toast
import io.vahuaer.word.data.FavoriteStore
import io.vahuaer.word.data.Quote
import io.vahuaer.word.data.QuoteRepository
import io.vahuaer.word.data.QuoteStore
import io.vahuaer.word.data.SettingsStore
import io.vahuaer.word.data.WidgetQuoteStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * RemoteViews only has a single click callback. A tap waits for a short
 * double-tap window before refreshing; a second tap in that window favorites
 * the sentence currently shown by that widget instead.
 */
object WidgetTapCoordinator {
    private const val DOUBLE_TAP_WINDOW_MS = 300L
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val pendingTaps = mutableMapOf<Int, PendingTap>()

    private data class PendingTap(val token: Any, val job: Job)

    fun onTap(context: Context, widgetId: Int, style: WidgetStyle) {
        if (widgetId == -1) return

        val appContext = context.applicationContext
        val previous = pendingTaps.remove(widgetId)

        if (previous != null) {
            // Second tap inside the window: cancel refresh, favorite instead.
            previous.job.cancel()
            favoriteCurrentQuote(appContext, widgetId)
            return
        }

        val token = Any()
        val job = scope.launch {
            delay(DOUBLE_TAP_WINDOW_MS)
            val state = pendingTaps.remove(widgetId)
            if (state?.token === token) {
                try {
                    WidgetRefreshActions.refreshFromTap(appContext, widgetId, style)
                } catch (_: Exception) {
                    Toast.makeText(
                        appContext,
                        "刷新失败，请检查网络",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        pendingTaps[widgetId] = PendingTap(token, job)
    }

    private fun favoriteCurrentQuote(context: Context, widgetId: Int) {
        val settings = SettingsStore(context).load()
        val quote: Quote? = if (settings.syncWidgets) {
            QuoteStore(context).load()
        } else {
            WidgetQuoteStore(context).load(widgetId) ?: QuoteStore(context).load()
        }

        if (quote == null) {
            Toast.makeText(context, "还没有可收藏的句子", Toast.LENGTH_SHORT).show()
            return
        }

        val added = FavoriteStore(context).add(quote)
        Toast.makeText(
            context,
            if (added) "已收藏这句话" else "这句话已经在收藏夹里了",
            Toast.LENGTH_SHORT
        ).show()
    }
}

object WidgetRefreshActions {
    suspend fun refreshFromTap(
        context: Context,
        widgetId: Int,
        style: WidgetStyle
    ) {
        val settings = SettingsStore(context).load()
        val quote = QuoteRepository.fetch(settings.categories)

        if (settings.syncWidgets) {
            QuoteStore(context).save(quote)
            WidgetRenderer.updateAll(context)
        } else if (widgetId != -1) {
            WidgetQuoteStore(context).save(widgetId, quote)
            WidgetRenderer.render(
                context,
                AppWidgetManager.getInstance(context),
                widgetId,
                style,
                quote
            )
        }
    }
}
