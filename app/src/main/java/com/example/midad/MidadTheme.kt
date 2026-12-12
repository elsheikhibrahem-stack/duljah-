package com.example.midad

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.example.R

val MidadLiteraryFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold),
)

val MidadUiFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Bold),
)

@Immutable
data class MidadPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val goldAccent: Color,
    val oliveAccent: Color,
    val onAccent: Color,
    val border: Color,
    val danger: Color,
    val cardToneWarmPaper: Color,
    val cardToneSand: Color,
    val cardToneOliveMist: Color,
    val cardToneAmber: Color,
    val cardToneStone: Color,
) {
    fun colorForTone(tone: ReflectionCardTone): Color = when (tone) {
        ReflectionCardTone.WARM_PAPER -> cardToneWarmPaper
        ReflectionCardTone.SAND -> cardToneSand
        ReflectionCardTone.OLIVE_MIST -> cardToneOliveMist
        ReflectionCardTone.AMBER -> cardToneAmber
        ReflectionCardTone.STONE -> cardToneStone
    }
}

val MidadLightWarmPalette = MidadPalette(
    isDark = false,
    background = Color(0xFFF6F4EC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEFECE1),
    textPrimary = Color(0xFF144734),
    textMuted = Color(0xFF8C9B94),
    goldAccent = Color(0xFF9A7B3E),
    oliveAccent = Color(0xFF144734),
    onAccent = Color(0xFFFFFFFF),
    border = Color(0xFFE1E8E2),
    danger = Color(0xFFB5483A),
    cardToneWarmPaper = Color(0xFFF6F4EC),
    cardToneSand = Color(0xFFF6EFE1),
    cardToneOliveMist = Color(0xFFEAF2EC),
    cardToneAmber = Color(0xFFFBF2DC),
    cardToneStone = Color(0xFFEEECE7),
)

val MidadDarkCharcoalPalette = MidadPalette(
    isDark = true,
    background = Color(0xFF101A16),
    surface = Color(0xFF17241F),
    surfaceVariant = Color(0xFF1F2E28),
    textPrimary = Color(0xFFEAEFE9),
    textMuted = Color(0xFF6C8078),
    goldAccent = Color(0xFFCFA960),
    oliveAccent = Color(0xFF388E73),
    onAccent = Color(0xFFF6F4EC),
    border = Color(0xFF2A3932),
    danger = Color(0xFFE07D6E),
    cardToneWarmPaper = Color(0xFF101A16),
    cardToneSand = Color(0xFF23201B),
    cardToneOliveMist = Color(0xFF1A2520),
    cardToneAmber = Color(0xFF262116),
    cardToneStone = Color(0xFF22252A),
)

val LocalMidadPalette = staticCompositionLocalOf { MidadLightWarmPalette }

object MidadThemeTokens {
    val palette: MidadPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalMidadPalette.current
}

val MidadTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = MidadLiteraryFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 36.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = MidadLiteraryFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 32.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = MidadUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = MidadUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = MidadUiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 27.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = MidadUiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = MidadUiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = MidadUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = MidadUiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
)

@Composable
fun MidadTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val target = if (darkTheme) MidadDarkCharcoalPalette else MidadLightWarmPalette
    val spec = tween<Color>(durationMillis = 250)

    val bg by animateColorAsState(target.background, spec, label = "midad_bg")
    val surf by animateColorAsState(target.surface, spec, label = "midad_surf")
    val surfVar by animateColorAsState(target.surfaceVariant, spec, label = "midad_surfvar")
    val text by animateColorAsState(target.textPrimary, spec, label = "midad_text")
    val muted by animateColorAsState(target.textMuted, spec, label = "midad_muted")
    val gold by animateColorAsState(target.goldAccent, spec, label = "midad_gold")
    val olive by animateColorAsState(target.oliveAccent, spec, label = "midad_olive")
    val border by animateColorAsState(target.border, spec, label = "midad_border")

    val palette = target.copy(
        background = bg,
        surface = surf,
        surfaceVariant = surfVar,
        textPrimary = text,
        textMuted = muted,
        goldAccent = gold,
        oliveAccent = olive,
        border = border,
    )

    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = olive,
            onPrimary = target.onAccent,
            secondary = gold,
            onSecondary = target.onAccent,
            background = bg,
            onBackground = text,
            surface = surf,
            onSurface = text,
            surfaceVariant = surfVar,
            onSurfaceVariant = muted,
            outline = border,
        )
    } else {
        lightColorScheme(
            primary = olive,
            onPrimary = target.onAccent,
            secondary = gold,
            onSecondary = target.onAccent,
            background = bg,
            onBackground = text,
            surface = surf,
            onSurface = text,
            surfaceVariant = surfVar,
            onSurfaceVariant = muted,
            outline = border,
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalMidadPalette provides palette,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = MidadTypography,
            content = content,
        )
    }
}
