package io.vahuaer.word.widget

import android.appwidget.AppWidgetProvider

class ClassicWidgetReceiver : BaseQuoteWidgetProvider() {
    override val style = WidgetStyle.CLASSIC
}

class InkWidgetReceiver : BaseQuoteWidgetProvider() {
    override val style = WidgetStyle.INK
}

class MinimalWidgetReceiver : BaseQuoteWidgetProvider() {
    override val style = WidgetStyle.MINIMAL
}

class GradientWidgetReceiver : BaseQuoteWidgetProvider() {
    override val style = WidgetStyle.GRADIENT
}

class PaperWidgetReceiver : BaseQuoteWidgetProvider() {
    override val style = WidgetStyle.PAPER
}

class GlassWidgetReceiver : BaseQuoteWidgetProvider() {
    override val style = WidgetStyle.GLASS
}

class TransparentWidgetReceiver : BaseQuoteWidgetProvider() {
    override val style = WidgetStyle.TRANSPARENT
}

typealias WidgetProviderClass = Class<out AppWidgetProvider>

val widgetProviders: List<Pair<WidgetProviderClass, WidgetStyle>> = listOf(
    ClassicWidgetReceiver::class.java to WidgetStyle.CLASSIC,
    InkWidgetReceiver::class.java to WidgetStyle.INK,
    MinimalWidgetReceiver::class.java to WidgetStyle.MINIMAL,
    GradientWidgetReceiver::class.java to WidgetStyle.GRADIENT,
    PaperWidgetReceiver::class.java to WidgetStyle.PAPER,
    GlassWidgetReceiver::class.java to WidgetStyle.GLASS,
    TransparentWidgetReceiver::class.java to WidgetStyle.TRANSPARENT
)

fun providerFor(style: WidgetStyle): WidgetProviderClass =
    widgetProviders.first { (_, candidate) -> candidate == style }.first
