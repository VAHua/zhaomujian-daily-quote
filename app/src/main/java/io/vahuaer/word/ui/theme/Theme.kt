package io.vahuaer.word.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LocalSpineColors = staticCompositionLocalOf { SpineStillLightColors }
private val LocalSpineTypography = staticCompositionLocalOf { SpineStillTypography }

object SpineTheme {
    val colors: SpineColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSpineColors.current

    val type: SpineTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalSpineTypography.current
}

private fun SpineColors.toColorScheme(dark: Boolean): ColorScheme {
    fun build(
        primary: Color,
        onPrimary: Color,
        primaryContainer: Color,
        onPrimaryContainer: Color,
        background: Color,
        onBackground: Color,
        surface: Color,
        onSurface: Color,
        surfaceVariant: Color,
        onSurfaceVariant: Color,
        outline: Color,
        outlineVariant: Color,
        surfaceContainer: Color,
        surfaceContainerLow: Color,
        surfaceContainerHigh: Color
    ): ColorScheme = if (dark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = graphite,
            onSecondary = canvas,
            secondaryContainer = well,
            onSecondaryContainer = ink,
            tertiary = graphite,
            onTertiary = canvas,
            tertiaryContainer = well,
            onTertiaryContainer = ink,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            outlineVariant = outlineVariant,
            surfaceContainer = surfaceContainer,
            surfaceContainerLow = surfaceContainerLow,
            surfaceContainerHigh = surfaceContainerHigh,
            surfaceContainerHighest = surfaceContainerHigh,
            surfaceContainerLowest = background,
            surfaceTint = background,
            inverseSurface = ink,
            inverseOnSurface = onInk,
            inversePrimary = graphite,
            scrim = Color.Black
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = graphite,
            onSecondary = canvas,
            secondaryContainer = well,
            onSecondaryContainer = ink,
            tertiary = graphite,
            onTertiary = canvas,
            tertiaryContainer = well,
            onTertiaryContainer = ink,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            outlineVariant = outlineVariant,
            surfaceContainer = surfaceContainer,
            surfaceContainerLow = surfaceContainerLow,
            surfaceContainerHigh = surfaceContainerHigh,
            surfaceContainerHighest = surfaceContainerHigh,
            surfaceContainerLowest = background,
            surfaceTint = background,
            inverseSurface = ink,
            inverseOnSurface = onInk,
            inversePrimary = graphite,
            scrim = Color.Black
        )
    }
    return build(
        primary = ink,
        onPrimary = onInk,
        primaryContainer = well,
        onPrimaryContainer = ink,
        background = canvas,
        onBackground = ink,
        surface = canvas,
        onSurface = ink,
        surfaceVariant = well,
        onSurfaceVariant = graphite,
        outline = graphite,
        outlineVariant = silver,
        surfaceContainer = canvas,
        surfaceContainerLow = canvas,
        surfaceContainerHigh = well
    )
}

private val MaterialTypography: Typography = run {
    val type = SpineStillTypography
    Typography(
        displayLarge = type.display,
        displayMedium = type.screenTitle,
        displaySmall = type.screenTitle,
        headlineLarge = type.display,
        headlineMedium = type.screenTitle,
        headlineSmall = type.rowTitle,
        titleLarge = type.rowTitle,
        titleMedium = type.rowTitle,
        titleSmall = type.label,
        bodyLarge = type.body,
        bodyMedium = type.body,
        bodySmall = type.bodySmall,
        labelLarge = type.label,
        labelMedium = type.labelSmall,
        labelSmall = type.data
    )
}

@Composable
fun AWordTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) SpineStillDarkColors else SpineStillLightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            (view.context as? Activity)?.window?.let { window ->
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    CompositionLocalProvider(
        LocalSpineColors provides colors,
        LocalSpineTypography provides SpineStillTypography
    ) {
        MaterialTheme(
            colorScheme = colors.toColorScheme(darkTheme),
            typography = MaterialTypography,
            content = content
        )
    }
}
