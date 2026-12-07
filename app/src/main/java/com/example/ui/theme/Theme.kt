package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.model.ThemeMode

private val LocalDuljahPalette = staticCompositionLocalOf { DarkDuljahPalette }

object DuljahThemeTokens {
    val colors: DuljahPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalDuljahPalette.current
}

private val DuljahShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

fun resolveUseDarkTheme(themeMode: ThemeMode, isSystemDark: Boolean): Boolean = when (themeMode) {
    ThemeMode.SYSTEM -> isSystemDark
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
}

@Composable
fun DuljahTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = resolveUseDarkTheme(themeMode = themeMode, isSystemDark = systemDark)
    val palette = if (useDark) DarkDuljahPalette else LightDuljahPalette

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.gold,
            onPrimary = palette.onGold,
            secondary = palette.emerald,
            onSecondary = palette.onSuccess,
            background = palette.background,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.surfaceAlt,
            onSurfaceVariant = palette.muted,
            outline = palette.border,
            error = palette.danger,
            onError = palette.text,
        )
    } else {
        lightColorScheme(
            primary = palette.gold,
            onPrimary = palette.onGold,
            secondary = palette.emerald,
            onSecondary = palette.onSuccess,
            background = palette.background,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.surfaceAlt,
            onSurfaceVariant = palette.muted,
            outline = palette.border,
            error = palette.danger,
            onError = palette.onGold,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !palette.isDark
                isAppearanceLightNavigationBars = !palette.isDark
            }
        }
    }

    CompositionLocalProvider(LocalDuljahPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DuljahTypography,
            shapes = DuljahShapes,
            content = content,
        )
    }
}
