package io.vahuaer.word.data

import android.content.Context

class QuoteStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("quote_cache", Context.MODE_PRIVATE)

    fun load(): Quote? {
        val text = prefs.getString(KEY_TEXT, null) ?: return null
        if (text.isBlank()) return null
        return Quote(
            text = text,
            source = prefs.getString(KEY_SOURCE, "").orEmpty(),
            author = prefs.getString(KEY_AUTHOR, "").orEmpty(),
            fetchedAt = prefs.getLong(KEY_FETCHED_AT, 0L)
        )
    }

    fun save(quote: Quote) {
        prefs.edit()
            .putString(KEY_TEXT, quote.text)
            .putString(KEY_SOURCE, quote.source)
            .putString(KEY_AUTHOR, quote.author)
            .putLong(KEY_FETCHED_AT, quote.fetchedAt)
            .apply()
    }

    private companion object {
        const val KEY_TEXT = "text"
        const val KEY_SOURCE = "source"
        const val KEY_AUTHOR = "author"
        const val KEY_FETCHED_AT = "fetched_at"
    }
}

/**
 * Per-widget quote cache used when widgets are configured to show
 * independent sentences instead of one synced sentence.
 */
class WidgetQuoteStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("widget_quotes", Context.MODE_PRIVATE)

    fun load(widgetId: Int): Quote? {
        val text = prefs.getString(key(widgetId, "text"), null) ?: return null
        if (text.isBlank()) return null
        return Quote(
            text = text,
            source = prefs.getString(key(widgetId, "source"), "").orEmpty(),
            author = prefs.getString(key(widgetId, "author"), "").orEmpty(),
            fetchedAt = prefs.getLong(key(widgetId, "fetched_at"), 0L)
        )
    }

    fun save(widgetId: Int, quote: Quote) {
        prefs.edit()
            .putString(key(widgetId, "text"), quote.text)
            .putString(key(widgetId, "source"), quote.source)
            .putString(key(widgetId, "author"), quote.author)
            .putLong(key(widgetId, "fetched_at"), quote.fetchedAt)
            .apply()
    }

    fun remove(widgetIds: IntArray) {
        val editor = prefs.edit()
        widgetIds.forEach { id ->
            editor.remove(key(id, "text"))
            editor.remove(key(id, "source"))
            editor.remove(key(id, "author"))
            editor.remove(key(id, "fetched_at"))
        }
        editor.apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private fun key(widgetId: Int, field: String) = "widget_${widgetId}_$field"
}

class SettingsStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("quote_settings", Context.MODE_PRIVATE)

    fun load(): WidgetSettings {
        val categories = prefs.getStringSet(KEY_CATEGORIES, WidgetSettings().categories)
            ?.toSet()
            ?: WidgetSettings().categories
        return WidgetSettings(
            intervalMinutes = prefs.getInt(KEY_INTERVAL, 180),
            categories = categories,
            showSource = prefs.getBoolean(KEY_SHOW_SOURCE, true),
            showDate = prefs.getBoolean(KEY_SHOW_DATE, true),
            transparentTextColor = prefs.getInt(
                KEY_TRANSPARENT_COLOR,
                0xFFFFFFFF.toInt()
            ),
            quoteAlignment = runCatching {
                QuoteAlignment.valueOf(
                    prefs.getString(KEY_QUOTE_ALIGNMENT, QuoteAlignment.START.name)
                        ?: QuoteAlignment.START.name
                )
            }.getOrDefault(QuoteAlignment.START),
            quoteTextSizeSp = prefs.getInt(KEY_QUOTE_TEXT_SIZE, 0),
            metaTextSizeSp = prefs.getInt(KEY_META_TEXT_SIZE, 0),
            textShadow = prefs.getBoolean(KEY_TEXT_SHADOW, true),
            syncWidgets = prefs.getBoolean(KEY_SYNC_WIDGETS, true)
        )
    }

    fun save(settings: WidgetSettings) {
        prefs.edit()
            .putInt(KEY_INTERVAL, settings.intervalMinutes)
            .putStringSet(KEY_CATEGORIES, settings.categories)
            .putBoolean(KEY_SHOW_SOURCE, settings.showSource)
            .putBoolean(KEY_SHOW_DATE, settings.showDate)
            .putInt(KEY_TRANSPARENT_COLOR, settings.transparentTextColor)
            .putString(KEY_QUOTE_ALIGNMENT, settings.quoteAlignment.name)
            .putInt(KEY_QUOTE_TEXT_SIZE, settings.quoteTextSizeSp)
            .putInt(KEY_META_TEXT_SIZE, settings.metaTextSizeSp)
            .putBoolean(KEY_TEXT_SHADOW, settings.textShadow)
            .putBoolean(KEY_SYNC_WIDGETS, settings.syncWidgets)
            .apply()
    }

    private companion object {
        const val KEY_INTERVAL = "interval"
        const val KEY_CATEGORIES = "categories"
        const val KEY_SHOW_SOURCE = "show_source"
        const val KEY_SHOW_DATE = "show_date"
        const val KEY_TRANSPARENT_COLOR = "transparent_color"
        const val KEY_QUOTE_ALIGNMENT = "quote_alignment"
        const val KEY_QUOTE_TEXT_SIZE = "quote_text_size"
        const val KEY_META_TEXT_SIZE = "meta_text_size"
        const val KEY_TEXT_SHADOW = "text_shadow"
        const val KEY_SYNC_WIDGETS = "sync_widgets"
    }
}
