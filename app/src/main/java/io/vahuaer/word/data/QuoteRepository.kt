package io.vahuaer.word.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Hitokoto open API: https://hitokoto.cn
 * No key required. Returns a random sentence, optionally filtered by category.
 */
object QuoteRepository {
    private const val ENDPOINT = "https://v1.hitokoto.cn/"
    private const val TIMEOUT_MS = 8_000

    suspend fun fetch(categories: Set<String>): Quote = withContext(Dispatchers.IO) {
        val params = buildList {
            add("encode=json")
            add("charset=utf-8")
            categories.filter { it.isNotBlank() }.forEach { add("c=${URLEncoder.encode(it, "UTF-8")}") }
            // Keeps the public endpoint/CDN from returning the same cached
            // sentence to every widget when several are refreshed at once.
            add("_=${System.currentTimeMillis()}-${System.nanoTime()}")
        }
        val connection = (URL("$ENDPOINT?${params.joinToString("&")}").openConnection()
                as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "ZhaoMuJian/1.1.0 (Android)")
        }

        try {
            val code = connection.responseCode
            if (code !in 200..299) error("Hitokoto HTTP $code")
            val body = connection.inputStream
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val json = JSONObject(body)
            val text = json.cleanString("hitokoto")
            if (text.isBlank()) error("Hitokoto returned an empty sentence")
            Quote(
                text = text,
                source = json.cleanString("from"),
                author = json.cleanString("from_who"),
                fetchedAt = System.currentTimeMillis()
            )
        } finally {
            connection.disconnect()
        }
    }

    /**
     * Fetch up to three times until the sentence is not already used by
     * another widget in the same independent-mode batch.
     */
    suspend fun fetchDistinct(
        categories: Set<String>,
        usedTexts: MutableSet<String>
    ): Quote {
        var last: Quote? = null
        repeat(3) {
            val quote = fetch(categories)
            last = quote
            if (usedTexts.add(quote.text)) return quote
        }
        return last?.also { usedTexts.add(it.text) } ?: fetch(categories)
    }

    private fun JSONObject.cleanString(name: String): String {
        if (!has(name) || isNull(name)) return ""
        return optString(name).trim()
    }
}
