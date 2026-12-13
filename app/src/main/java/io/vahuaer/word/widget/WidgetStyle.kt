package io.vahuaer.word.widget

import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import io.vahuaer.word.R

/**
 * Every home screen style is its own AppWidgetProvider so it shows up as a
 * separate, previewable entry in the launcher's widget picker.
 */
enum class WidgetStyle(
    val key: String,
    @LayoutRes val layoutRes: Int,
    @LayoutRes val plainLayoutRes: Int,
    @StringRes val labelRes: Int,
    @StringRes val descriptionRes: Int,
    val baseTextSizeSp: Float
) {
    CLASSIC(
        key = "classic",
        layoutRes = R.layout.widget_classic,
        plainLayoutRes = R.layout.widget_classic_plain,
        labelRes = R.string.widget_classic_name,
        descriptionRes = R.string.widget_classic_desc,
        baseTextSizeSp = 14f
    ),
    INK(
        key = "ink",
        layoutRes = R.layout.widget_ink,
        plainLayoutRes = R.layout.widget_ink_plain,
        labelRes = R.string.widget_ink_name,
        descriptionRes = R.string.widget_ink_desc,
        baseTextSizeSp = 15f
    ),
    MINIMAL(
        key = "minimal",
        layoutRes = R.layout.widget_minimal,
        plainLayoutRes = R.layout.widget_minimal_plain,
        labelRes = R.string.widget_minimal_name,
        descriptionRes = R.string.widget_minimal_desc,
        baseTextSizeSp = 16f
    ),
    GRADIENT(
        key = "gradient",
        layoutRes = R.layout.widget_gradient,
        plainLayoutRes = R.layout.widget_gradient_plain,
        labelRes = R.string.widget_gradient_name,
        descriptionRes = R.string.widget_gradient_desc,
        baseTextSizeSp = 15f
    ),
    PAPER(
        key = "paper",
        layoutRes = R.layout.widget_paper,
        plainLayoutRes = R.layout.widget_paper_plain,
        labelRes = R.string.widget_paper_name,
        descriptionRes = R.string.widget_paper_desc,
        baseTextSizeSp = 14f
    ),
    GLASS(
        key = "glass",
        layoutRes = R.layout.widget_glass,
        plainLayoutRes = R.layout.widget_glass_plain,
        labelRes = R.string.widget_glass_name,
        descriptionRes = R.string.widget_glass_desc,
        baseTextSizeSp = 15f
    ),
    TRANSPARENT(
        key = "transparent",
        layoutRes = R.layout.widget_transparent,
        plainLayoutRes = R.layout.widget_transparent_plain,
        labelRes = R.string.widget_transparent_name,
        descriptionRes = R.string.widget_transparent_desc,
        baseTextSizeSp = 16f
    )
}
