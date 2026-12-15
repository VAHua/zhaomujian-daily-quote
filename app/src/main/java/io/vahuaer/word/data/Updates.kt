package io.vahuaer.word.data

import android.content.Context
import io.vahuaer.word.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdate(
    val version: String,
    val tagName: String,
    val name: String,
    val notes: String,
    val releaseUrl: String,
    val apkUrl: String?,
    val publishedAt: String
) {
    val downloadUrl: String
        get() = apkUrl?.takeIf { it.isNotBlank() } ?: releaseUrl
}

/**
 * Checks the latest public GitHub Release. No token is required; the app only
 * reads the release metadata and opens the APK asset (or release page) in the
 * browser when the user chooses to download it.
 */
object UpdateRepository {
    const val RELEASES_PAGE = "https://github.com/VAHua/zhaomujian-daily-quote/releases"
    private const val LATEST_API =
        "https://api.github.com/repos/VAHua/zhaomujian-daily-quote/releases/latest"
    private const val TIMEOUT_MS = 8_000

    suspend fun fetchLatest(): AppUpdate = withContext(Dispatchers.IO) {
        val connection = (URL(LATEST_API).openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty(
                "User-Agent",
                "ZhaoMuJian/${BuildConfig.VERSION_NAME} (Android)"
            )
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) error("GitHub HTTP $code")
            val body = connection.inputStream
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            parseLatest(body)
        } finally {
            connection.disconnect()
        }
    }

    internal fun parseLatest(body: String): AppUpdate {
        val json = JSONObject(body)
        val tag = json.optText("tag_name")
        if (tag.isBlank()) error("GitHub release has no tag")
        val version = normalizeVersion(tag)
        if (version.isBlank()) error("GitHub release tag is invalid")

        var apkUrl: String? = null
        val assets = json.optJSONArray("assets")
        if (assets != null) {
            for (index in 0 until assets.length()) {
                val asset = assets.optJSONObject(index) ?: continue
                val name = asset.optText("name")
                val url = asset.optText("browser_download_url")
                if (url.isNotBlank() && name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = url
                    break
                }
            }
        }

        val releaseUrl = json.optText("html_url").ifBlank { RELEASES_PAGE }
        return AppUpdate(
            version = version,
            tagName = tag,
            name = json.optText("name"),
            notes = formatReleaseNotes(json.optText("body")),
            releaseUrl = releaseUrl,
            apkUrl = apkUrl,
            publishedAt = json.optText("published_at")
        )
    }

    private fun JSONObject.optText(name: String): String {
        if (!has(name) || isNull(name)) return ""
        return optString(name).trim()
    }

    fun normalizeVersion(raw: String): String {
        return raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
            .trim()
    }

    /** Returns true when [latestVersion] is strictly newer than [currentVersion]. */
    fun isNewer(latestVersion: String, currentVersion: String): Boolean {
        return compareVersions(latestVersion, currentVersion) > 0
    }

    fun compareVersions(a: String, b: String): Int {
        val left = normalizeVersion(a)
            .split('.')
            .map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
        val right = normalizeVersion(b)
            .split('.')
            .map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
        val count = maxOf(left.size, right.size)
        for (index in 0 until count) {
            val diff = (left.getOrNull(index) ?: 0) - (right.getOrNull(index) ?: 0)
            if (diff != 0) return diff
        }
        return 0
    }

    internal fun formatReleaseNotes(raw: String): String {
        val cleaned = raw.lineSequence()
            .map { line ->
                val trimmed = line.trim()
                val withoutHeading = trimmed.trimStart('#').trim()
                val withoutStyle = withoutHeading
                    .replace("**", "")
                    .replace("__", "")
                    .replace("`", "")
                when {
                    withoutStyle.startsWith("- ") -> "· " + withoutStyle.removePrefix("- ")
                    withoutStyle.startsWith("* ") -> "· " + withoutStyle.removePrefix("* ")
                    else -> withoutStyle
                }
            }
            .filter { it.isNotBlank() }
            .joinToString("\n")
        val text = cleaned.ifBlank { "前往 GitHub Release 查看更新说明。" }
        return if (text.length > 800) text.take(800).trimEnd() + "…" else text
    }
}

class UpdateStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("app_update", Context.MODE_PRIVATE)

    fun lastCheckedAt(): Long = prefs.getLong(KEY_LAST_CHECKED_AT, 0L)

    fun saveLastCheckedAt(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_CHECKED_AT, timestamp).apply()
    }

    fun dismissedVersion(): String? =
        prefs.getString(KEY_DISMISSED_VERSION, null)?.takeIf { it.isNotBlank() }

    fun saveDismissedVersion(version: String) {
        prefs.edit().putString(KEY_DISMISSED_VERSION, version).apply()
    }

    private companion object {
        const val KEY_LAST_CHECKED_AT = "last_checked_at"
        const val KEY_DISMISSED_VERSION = "dismissed_version"
    }
}
