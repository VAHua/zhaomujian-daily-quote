package io.vahuaer.word.ui

import android.app.Application
import android.appwidget.AppWidgetManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.vahuaer.word.BuildConfig
import io.vahuaer.word.data.AppUpdate
import io.vahuaer.word.data.FavoriteStore
import io.vahuaer.word.data.Quote
import io.vahuaer.word.data.QuoteAlignment
import io.vahuaer.word.data.QuoteRepository
import io.vahuaer.word.data.QuoteStore
import io.vahuaer.word.data.SettingsStore
import io.vahuaer.word.data.UpdateRepository
import io.vahuaer.word.data.UpdateStore
import io.vahuaer.word.data.WidgetQuoteStore
import io.vahuaer.word.data.WidgetSettings
import io.vahuaer.word.widget.WidgetRenderer
import io.vahuaer.word.widget.WidgetScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val quoteStore = QuoteStore(application)
    private val settingsStore = SettingsStore(application)
    private val favoriteStore = FavoriteStore(application)
    private val updateStore = UpdateStore(application)
    private val cachedAtStart = quoteStore.load()

    var favorites by mutableStateOf(favoriteStore.load())
        private set

    var quote by mutableStateOf(cachedAtStart ?: Quote.fallback())
        private set

    var settings by mutableStateOf(settingsStore.load())
        private set

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var updateChecking by mutableStateOf(false)
        private set

    var latestRelease by mutableStateOf<AppUpdate?>(null)
        private set

    var updateError by mutableStateOf<String?>(null)
        private set

    var showUpdateDialog by mutableStateOf(false)
        private set

    var lastUpdateCheckAt by mutableStateOf(updateStore.lastCheckedAt())
        private set

    init {
        if (cachedAtStart == null || isStale(cachedAtStart.fetchedAt)) {
            refresh()
        }
        autoCheckForUpdates(force = true)
    }

    fun refresh() {
        if (loading) return
        loading = true
        viewModelScope.launch {
            try {
                val fetched = QuoteRepository.fetch(settings.categories)
                quoteStore.save(fetched)
                quote = fetched
                error = null
                if (settings.syncWidgets) {
                    WidgetRenderer.updateAll(getApplication())
                } else {
                    refreshIndependentWidgets()
                }
            } catch (_: Exception) {
                error = "网络不太顺畅，先看看手边的句子"
            } finally {
                loading = false
            }
        }
    }

    /** Called when the app returns to the foreground: pick up background refreshes. */
    fun onResumed() {
        favorites = favoriteStore.load()
        val latest = quoteStore.load()
        if (latest != null && latest.fetchedAt > quote.fetchedAt) {
            quote = latest
        }
        if (isStale(quote.fetchedAt)) {
            refresh()
        }
        autoCheckForUpdates(force = false)
    }

    /** Manual check, triggered from the update panel or dialog retry button. */
    fun checkForUpdates() {
        runUpdateCheck(manual = true)
    }

    fun dismissUpdateDialog() {
        showUpdateDialog = false
        val latest = latestRelease ?: return
        if (UpdateRepository.isNewer(latest.version, BuildConfig.VERSION_NAME)) {
            updateStore.saveDismissedVersion(latest.version)
        }
    }

    private fun autoCheckForUpdates(force: Boolean) {
        if (!force) {
            val elapsed = System.currentTimeMillis() - lastUpdateCheckAt
            if (elapsed in 0 until AUTO_RESUME_CHECK_INTERVAL_MS) return
        }
        runUpdateCheck(manual = false)
    }

    private fun runUpdateCheck(manual: Boolean) {
        if (updateChecking) {
            if (manual) showUpdateDialog = true
            return
        }
        if (manual) showUpdateDialog = true
        updateChecking = true
        updateError = null
        viewModelScope.launch {
            try {
                val found = UpdateRepository.fetchLatest()
                latestRelease = found
                updateError = null
                val newer = UpdateRepository.isNewer(found.version, BuildConfig.VERSION_NAME)
                if (newer && !manual && updateStore.dismissedVersion() != found.version) {
                    showUpdateDialog = true
                }
            } catch (_: Exception) {
                updateError = "无法连接 GitHub Release，请检查网络后重试"
                if (manual) showUpdateDialog = true
            } finally {
                updateChecking = false
                val checkedAt = System.currentTimeMillis()
                lastUpdateCheckAt = checkedAt
                updateStore.saveLastCheckedAt(checkedAt)
            }
        }
    }

    fun setInterval(minutes: Int) {
        updateSettings(settings.copy(intervalMinutes = minutes), reschedule = true)
    }

    fun toggleCategory(code: String) {
        val next = if (settings.categories.contains(code)) {
            settings.categories - code
        } else {
            settings.categories + code
        }
        updateSettings(settings.copy(categories = next))
    }

    fun showAllCategories() {
        updateSettings(settings.copy(categories = emptySet()))
    }

    fun setShowSource(show: Boolean) {
        updateSettings(settings.copy(showSource = show))
    }

    fun setShowDate(show: Boolean) {
        updateSettings(settings.copy(showDate = show))
    }

    fun setTransparentTextColor(color: Int) {
        updateSettings(settings.copy(transparentTextColor = color))
    }

    fun setQuoteAlignment(alignment: QuoteAlignment) {
        updateSettings(settings.copy(quoteAlignment = alignment))
    }

    fun setQuoteTextSize(sizeSp: Int) {
        updateSettings(settings.copy(quoteTextSizeSp = sizeSp))
    }

    fun setMetaTextSize(sizeSp: Int) {
        updateSettings(settings.copy(metaTextSizeSp = sizeSp))
    }

    fun setTextShadow(enabled: Boolean) {
        updateSettings(settings.copy(textShadow = enabled))
    }

    fun setSyncWidgets(sync: Boolean) {
        val wasSynced = settings.syncWidgets
        updateSettings(settings.copy(syncWidgets = sync))
        if (wasSynced && !sync) {
            refreshIndependentWidgets()
        }
    }

    fun toggleFavorite(): Boolean {
        val nowFavorite = favoriteStore.toggle(quote)
        favorites = favoriteStore.load()
        return nowFavorite
    }

    fun removeFavorite(text: String) {
        favoriteStore.remove(text)
        favorites = favoriteStore.load()
    }

    fun isFavorite(text: String): Boolean = favorites.any { it.quote.text == text }

    fun clearError() {
        error = null
    }

    /**
     * Fills every widget with its own sentence when independent mode is
     * enabled. Runs in the app process so the change is visible immediately,
     * instead of waiting for the next WorkManager window.
     */
    private fun refreshIndependentWidgets() {
        val app = getApplication<Application>()
        viewModelScope.launch {
            val currentSettings = settingsStore.load()
            if (currentSettings.syncWidgets) return@launch
            val targets = WidgetRenderer.allWidgetTargets(app)
            if (targets.isEmpty()) return@launch
            val manager = AppWidgetManager.getInstance(app)
            val perWidget = WidgetQuoteStore(app)
            val usedTexts = mutableSetOf<String>()
            targets.forEach { (widgetId, style) ->
                try {
                    val fetched = QuoteRepository.fetchDistinct(
                        currentSettings.categories,
                        usedTexts
                    )
                    perWidget.save(widgetId, fetched)
                    withContext(Dispatchers.Main) {
                        WidgetRenderer.render(app, manager, widgetId, style, fetched)
                    }
                } catch (_: Exception) {
                    // Keep the current sentence for this widget.
                }
            }
        }
    }

    private fun updateSettings(next: WidgetSettings, reschedule: Boolean = false) {
        settings = next
        settingsStore.save(next)
        if (reschedule) {
            WidgetScheduler.schedule(getApplication(), intervalChanged = true)
        }
        WidgetRenderer.updateAll(getApplication())
    }

    private fun isStale(fetchedAt: Long): Boolean {
        val maxAgeMinutes = settings.intervalMinutes.coerceAtLeast(15)
        return System.currentTimeMillis() - fetchedAt > maxAgeMinutes * 60_000L
    }

    private companion object {
        const val AUTO_RESUME_CHECK_INTERVAL_MS = 30 * 60 * 1000L
    }
}
