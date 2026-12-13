package io.vahuaer.word.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context

/**
 * Ask the launcher to pin a widget. Supported by most launchers on Android 8+.
 * Returns false when the launcher does not support one-tap pinning.
 */
fun requestPinWidget(context: Context, style: WidgetStyle): Boolean {
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) return false
    val provider = ComponentName(context, providerFor(style))
    return manager.requestPinAppWidget(provider, null, null)
}
