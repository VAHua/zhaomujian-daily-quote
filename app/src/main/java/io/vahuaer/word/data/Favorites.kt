package io.vahuaer.word.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class FavoriteQuote(
    val quote: Quote,
    val savedAt: Long
) {
    fun savedLabel(): String {
        val formatter = java.text.SimpleDateFormat("M月d日", java.util.Locale.CHINA)
        return formatter.format(java.util.Date(savedAt))
    }
}

/**
 * Local-only favorites. Nothing leaves the device.
 */
class FavoriteStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("favorite_quotes", Context.MODE_PRIVATE)

    fun load(): List<FavoriteQuote> {
        val raw = prefs.getString(KEY_ITEMS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            val result = ArrayList<FavoriteQuote>(array.length())
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val text = item.optString("text")
                if (text.isBlank()) continue
                result += FavoriteQuote(
                    quote = Quote(
                        text = text,
                        source = item.optString("source"),
                        author = item.optString("author"),
                        fetchedAt = item.optLong("saved_at")
                    ),
                    savedAt = item.optLong("saved_at")
                )
            }
            result.sortedByDescending { it.savedAt }
        }.getOrDefault(emptyList())
    }

    /** Adds without removing an existing favorite. Returns true when newly added. */
    fun add(quote: Quote): Boolean {
        val items = load().toMutableList()
        if (items.any { it.quote.text == quote.text }) return false
        items.add(
            0,
            FavoriteQuote(
                quote = quote,
                savedAt = System.currentTimeMillis()
            )
        )
        save(items)
        return true
    }

    /** Returns true when the quote is now favorited, false when it was removed. */
    fun toggle(quote: Quote): Boolean {
        val items = load().toMutableList()
        val index = items.indexOfFirst { it.quote.text == quote.text }
        val nowFavorite = if (index >= 0) {
            items.removeAt(index)
            false
        } else {
            items.add(
                0,
                FavoriteQuote(
                    quote = quote,
                    savedAt = System.currentTimeMillis()
                )
            )
            true
        }
        save(items)
        return nowFavorite
    }

    fun remove(text: String) {
        val items = load().filterNot { it.quote.text == text }
        save(items)
    }

    fun contains(text: String): Boolean = load().any { it.quote.text == text }

    private fun save(items: List<FavoriteQuote>) {
        val array = JSONArray()
        items.take(MAX_ITEMS).forEach { favorite ->
            array.put(
                JSONObject()
                    .put("text", favorite.quote.text)
                    .put("source", favorite.quote.source)
                    .put("author", favorite.quote.author)
                    .put("saved_at", favorite.savedAt)
            )
        }
        prefs.edit().putString(KEY_ITEMS, array.toString()).apply()
    }

    private companion object {
        const val KEY_ITEMS = "items"
        const val MAX_ITEMS = 200
    }
}
