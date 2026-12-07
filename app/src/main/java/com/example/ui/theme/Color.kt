package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.model.SectionId

@Immutable
data class DuljahPalette(
    val isDark: Boolean,
    val background: Color,
    val backgroundGlow: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val text: Color,
    val muted: Color,
    val gold: Color,
    val goldLight: Color,
    val goldDeep: Color,
    val onGold: Color,
    val emerald: Color,
    val emeraldSoft: Color,
    val featuredTop: Color,
    val featuredBottom: Color,
    val border: Color,
    val shadow: Color,
    val success: Color,
    val onSuccess: Color,
    val danger: Color,
)

@Immutable
data class SectionBadgeColors(
    val iconTint: Color,
    val iconAccent: Color,
    val iconBackground: Color,
)

val DarkDuljahPalette = DuljahPalette(
    isDark = true,
    background = Color(0xFF0C1612),
    backgroundGlow = Color(0xFF14251E),
    surface = Color(0xFF13221C),
    surfaceAlt = Color(0xFF1B2E26),
    text = Color(0xFFF3EEE3),
    muted = Color(0xFFA0B1A8),
    gold = Color(0xFFD2AA5B),
    goldLight = Color(0xFFE7C782),
    goldDeep = Color(0xFFA27C32),
    onGold = Color(0xFF191307),
    emerald = Color(0xFF39A87E),
    emeraldSoft = Color(0xFF1B3027),
    featuredTop = Color(0xFF182C23),
    featuredBottom = Color(0xFF12211B),
    border = Color(0xFF284035),
    shadow = Color(0xFF050A08),
    success = Color(0xFF4AC294),
    onSuccess = Color(0xFF071D14),
    danger = Color(0xFFE07A6B),
)

val LightDuljahPalette = DuljahPalette(
    isDark = false,
    background = Color(0xFFF6F1E5),
    backgroundGlow = Color(0xFFFCF9F0),
    surface = Color(0xFFFCFBF7),
    surfaceAlt = Color(0xFFECECE4),
    text = Color(0xFF12382A),
    muted = Color(0xFF5D6A63),
    gold = Color(0xFF9C7835),
    goldLight = Color(0xFFCFA962),
    goldDeep = Color(0xFF7E5E24),
    onGold = Color(0xFFFFFFFF),
    emerald = Color(0xFF0E4634),
    emeraldSoft = Color(0xFFE4EAE2),
    featuredTop = Color(0xFFFDFBF4),
    featuredBottom = Color(0xFFF3ECD8),
    border = Color(0xFFE6DEC9),
    shadow = Color(0xFF8C7A5B),
    success = Color(0xFF165E44),
    onSuccess = Color(0xFFFFFFFF),
    danger = Color(0xFFB84A39),
)

val ReadingPaperColor = Color(0xFFE8E0CC)
val ReadingPaperSoftColor = Color(0xFFDDD3BB)
val ReadingPaperBorderColor = Color(0xFFCBBD9F)

fun sectionBadgeColors(sectionId: SectionId, isDark: Boolean): SectionBadgeColors {
    return if (isDark) {
        when (sectionId) {
            SectionId.MORNING -> SectionBadgeColors(Color(0xFF52C298), Color(0xFFE2BE73), Color(0xFF1B2E26))
            SectionId.EVENING -> SectionBadgeColors(Color(0xFF52C298), Color(0xFFD9B263), Color(0xFF1B2E26))
            SectionId.NIGHT -> SectionBadgeColors(Color(0xFF58C79D), Color(0xFFE0BC6E), Color(0xFF1B2E26))
            SectionId.DAILY -> SectionBadgeColors(Color(0xFF58C79D), Color(0xFFD9B263), Color(0xFF1B2E26))
            SectionId.SAMMANI_WIRD -> SectionBadgeColors(Color(0xFF58C79D), Color(0xFFE0BC6E), Color(0xFF1B2E26))
            SectionId.SIR_AL_ASRAR -> SectionBadgeColors(Color(0xFF52C298), Color(0xFFE2BE73), Color(0xFF1B2E26))
            SectionId.NIGHT_SUPPLICATIONS -> SectionBadgeColors(Color(0xFF58C79D), Color(0xFFD9B263), Color(0xFF1B2E26))
            SectionId.OPENING_MORNING -> SectionBadgeColors(Color(0xFF52C298), Color(0xFFE0BC6E), Color(0xFF1B2E26))
            SectionId.SUPPLICATIONS -> SectionBadgeColors(Color(0xFF58C79D), Color(0xFFE2BE73), Color(0xFF1B2E26))
        }
    } else {
        when (sectionId) {
            SectionId.MORNING -> SectionBadgeColors(Color(0xFF144232), Color(0xFFB58A3E), Color(0xFFE4EAE2))
            SectionId.EVENING -> SectionBadgeColors(Color(0xFF144232), Color(0xFFA87D36), Color(0xFFE4EAE2))
            SectionId.NIGHT -> SectionBadgeColors(Color(0xFF144232), Color(0xFF8C9F6E), Color(0xFFE4EAE2))
            SectionId.DAILY -> SectionBadgeColors(Color(0xFF144232), Color(0xFFB58A3E), Color(0xFFE4EAE2))
            SectionId.SAMMANI_WIRD -> SectionBadgeColors(Color(0xFF144232), Color(0xFFB58A3E), Color(0xFFE4EAE2))
            SectionId.SIR_AL_ASRAR -> SectionBadgeColors(Color(0xFF144232), Color(0xFFC29747), Color(0xFFE4EAE2))
            SectionId.NIGHT_SUPPLICATIONS -> SectionBadgeColors(Color(0xFF144232), Color(0xFFA87D36), Color(0xFFE4EAE2))
            SectionId.OPENING_MORNING -> SectionBadgeColors(Color(0xFF144232), Color(0xFFB58A3E), Color(0xFFE4EAE2))
            SectionId.SUPPLICATIONS -> SectionBadgeColors(Color(0xFF144232), Color(0xFFC29747), Color(0xFFE4EAE2))
        }
    }
}
