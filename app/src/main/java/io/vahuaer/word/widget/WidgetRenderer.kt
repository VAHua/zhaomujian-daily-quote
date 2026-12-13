package io.vahuaer.word.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import io.vahuaer.word.R
import io.vahuaer.word.data.Quote
import io.vahuaer.word.data.QuoteAlignment
import io.vahuaer.word.data.QuoteStore
import io.vahuaer.word.data.SettingsStore
import io.vahuaer.word.data.WidgetQuoteStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WidgetRenderer {

    fun render(
        context: Context,
        manager: AppWidgetManager,
        widgetId: Int,
        style: WidgetStyle,
        quote: Quote
    ) {
        val settings = SettingsStore(context).load()
        val layoutRes = if (settings.textShadow) style.layoutRes else style.plainLayoutRes
        val views = RemoteViews(context.packageName, layoutRes)

        val options = manager.getAppWidgetOptions(widgetId)
        val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
            .takeIf { it > 0 } ?: 250
        val height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 120)
            .takeIf { it > 0 } ?: 120
        val isTransparent = style == WidgetStyle.TRANSPARENT
        val tiny = height < 84
        val compact = width < 210 || height < 100

        val baseTextSize = if (settings.quoteTextSizeSp > 0) {
            settings.quoteTextSizeSp.toFloat()
        } else {
            style.baseTextSizeSp
        }
        val textSize = when {
            width >= 320 -> baseTextSize + 1f
            tiny -> (baseTextSize - 2f).coerceAtLeast(11f)
            compact -> (baseTextSize - 1.5f).coerceAtLeast(11f)
            else -> baseTextSize
        }
        val metaTextSize = if (settings.metaTextSizeSp > 0) {
            settings.metaTextSizeSp.toFloat()
        } else {
            9f
        }
        val maxLines = if (isTransparent) {
            when {
                height < 56 -> 1
                height < 100 -> 2
                height < 150 -> 3
                height < 190 -> 4
                else -> 6
            }
        } else {
            when {
                height < 60 -> 1
                tiny -> 2
                compact -> 2
                height >= 190 -> 6
                height >= 150 -> 4
                else -> 3
            }
        }

        if (tiny) {
            val padding = (6 * context.resources.displayMetrics.density).toInt()
            views.setViewPadding(R.id.widget_root, padding, padding, padding, padding)
        }

        val alignment = when (settings.quoteAlignment) {
            QuoteAlignment.START -> Gravity.START
            QuoteAlignment.CENTER -> Gravity.CENTER_HORIZONTAL
            QuoteAlignment.END -> Gravity.END
        }
        val textGravity = Gravity.CENTER_VERTICAL or alignment

        views.setTextViewText(R.id.tv_quote, quote.text)
        views.setTextViewTextSize(
            R.id.tv_quote,
            TypedValue.COMPLEX_UNIT_SP,
            textSize
        )
        views.setTextViewTextSize(
            R.id.tv_author,
            TypedValue.COMPLEX_UNIT_SP,
            if (tiny) (metaTextSize - 1f).coerceAtLeast(7f) else metaTextSize
        )
        views.setInt(R.id.tv_quote, "setMaxLines", maxLines)
        views.setInt(R.id.tv_quote, "setGravity", textGravity)

        val attribution = quote.attribution()
        val dateText = if (quote.fetchedAt <= 0L) {
            "离线句子"
        } else {
            "更新 " + SimpleDateFormat("M/d HH:mm", Locale.CHINA)
                .format(Date(quote.fetchedAt))
        }

        if (isTransparent) {
            val textColor = settings.transparentTextColor
            views.setTextColor(R.id.tv_quote, textColor)
            views.setTextColor(R.id.tv_author, withAlpha(textColor, 0.76f))
            views.setTextColor(R.id.tv_date, withAlpha(textColor, 0.6f))

            views.setTextViewText(R.id.tv_author, attribution)
            views.setViewVisibility(
                R.id.tv_author,
                if (settings.showSource) View.VISIBLE else View.GONE
            )
            views.setInt(R.id.tv_author, "setGravity", textGravity)

            views.setTextViewText(R.id.tv_date, dateText)
            views.setViewVisibility(
                R.id.tv_date,
                if (settings.showDate) View.VISIBLE else View.GONE
            )
            views.setInt(
                R.id.tv_date,
                "setGravity",
                Gravity.END or Gravity.CENTER_VERTICAL
            )
        } else {
            views.setViewVisibility(
                R.id.row_top,
                if (tiny) View.GONE else View.VISIBLE
            )

            val authorVisible = settings.showSource && !tiny
            views.setTextViewText(R.id.tv_author, attribution)
            views.setViewVisibility(
                R.id.tv_author,
                if (authorVisible) View.VISIBLE else View.GONE
            )
            views.setViewVisibility(
                R.id.row_bottom,
                if (authorVisible) View.VISIBLE else View.GONE
            )
            views.setInt(R.id.tv_author, "setGravity", textGravity)

            views.setTextViewText(R.id.tv_date, dateText)
            views.setViewVisibility(
                R.id.tv_date,
                if (settings.showDate && !compact) View.VISIBLE else View.GONE
            )
        }

        // No refresh icon anymore: tapping anywhere on the widget fetches a
        // new sentence and updates every widget instance.
        views.setOnClickPendingIntent(R.id.widget_root, refresh(context, widgetId, style))

        manager.updateAppWidget(widgetId, views)
    }

    fun updateAll(context: Context) {
        val settings = SettingsStore(context).load()
        val shared = QuoteStore(context).load() ?: Quote.fallback()
        val perWidget = WidgetQuoteStore(context)
        val manager = AppWidgetManager.getInstance(context)
        widgetProviders.forEach { (provider, style) ->
            val ids = manager.getAppWidgetIds(ComponentName(context, provider))
            ids.forEach { id ->
                val quote = if (settings.syncWidgets) {
                    shared
                } else {
                    perWidget.load(id) ?: shared
                }
                render(context, manager, id, style, quote)
            }
        }
    }

    fun renderAllCached(context: Context, ids: IntArray, manager: AppWidgetManager, style: WidgetStyle) {
        val settings = SettingsStore(context).load()
        val shared = QuoteStore(context).load() ?: Quote.fallback()
        val perWidget = WidgetQuoteStore(context)
        ids.forEach { id ->
            val quote = if (settings.syncWidgets) {
                shared
            } else {
                perWidget.load(id) ?: shared
            }
            render(context, manager, id, style, quote)
        }
    }

    fun allWidgetTargets(context: Context): List<Pair<Int, WidgetStyle>> {
        val manager = AppWidgetManager.getInstance(context)
        return widgetProviders.flatMap { (provider, style) ->
            manager.getAppWidgetIds(ComponentName(context, provider))
                .map { id -> id to style }
        }
    }

    private fun refresh(
        context: Context,
        widgetId: Int,
        style: WidgetStyle
    ): PendingIntent {
        val provider = providerFor(style)
        val intent = Intent(context, provider).apply {
            action = BaseQuoteWidgetProvider.ACTION_REFRESH
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        }
        return PendingIntent.getBroadcast(
            context,
            widgetId + 100_000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun withAlpha(color: Int, factor: Float): Int {
        val alpha = (Color.alpha(color) * factor).toInt()
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }
}
