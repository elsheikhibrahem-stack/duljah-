package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.model.SectionId

@Immutable
data class DuljahPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val text: Color,
    val muted: Color,
    val gold: Color,
    val onGold: Color,
    val border: Color,
    val success: Color,
    val onSuccess: Color,
    val danger: Color,
)

@Immutable
data class SectionBadgeColors(
    val iconTint: Color,
    val iconBackground: Color,
)

val DarkDuljahPalette = DuljahPalette(
    isDark = true,
    background = Color(0xFF111820),
    surface = Color(0xFF19232C),
    surfaceAlt = Color(0xFF202D36),
    text = Color(0xFFF7F3EA),
    muted = Color(0xFFA8B0B2),
    gold = Color(0xFFD6AB64),
    onGold = Color(0xFF1A140B),
    border = Color(0xFF2A3842),
    success = Color(0xFF91AC79),
    onSuccess = Color(0xFF0F190C),
    danger = Color(0xFFE07A6B),
)

val LightDuljahPalette = DuljahPalette(
    isDark = false,
    background = Color(0xFFF8F5EF),
    surface = Color(0xFFFFFDF9),
    surfaceAlt = Color(0xFFF0EBE2),
    text = Color(0xFF25312D),
    muted = Color(0xFF6B706B),
    gold = Color(0xFF8B6C42),
    onGold = Color(0xFFFFFFFF),
    border = Color(0xFFE8E0D4),
    success = Color(0xFF687851),
    onSuccess = Color(0xFFFFFFFF),
    danger = Color(0xFFB84A39),
)

fun sectionBadgeColors(sectionId: SectionId, isDark: Boolean): SectionBadgeColors {
    return if (isDark) {
        when (sectionId) {
            SectionId.MORNING -> SectionBadgeColors(Color(0xFFCFA06A), Color(0xFF292117))
            SectionId.EVENING -> SectionBadgeColors(Color(0xFFD1937B), Color(0xFF2B201C))
            SectionId.NIGHT -> SectionBadgeColors(Color(0xFFDE9B75), Color(0xFF2D211B))
            SectionId.DAILY -> SectionBadgeColors(Color(0xFFA6ABD1), Color(0xFF212333))
            SectionId.SAMMANI_WIRD -> SectionBadgeColors(Color(0xFFD6AB64), Color(0xFF292218))
            SectionId.SIR_AL_ASRAR -> SectionBadgeColors(Color(0xFFA0B37E), Color(0xFF1F2B1D))
            SectionId.NIGHT_SUPPLICATIONS -> SectionBadgeColors(Color(0xFF8CA8C4), Color(0xFF1B2835))
            SectionId.OPENING_MORNING -> SectionBadgeColors(Color(0xFFCBB89D), Color(0xFF27241F))
            SectionId.SUPPLICATIONS -> SectionBadgeColors(Color(0xFFE0AF64), Color(0xFF2B2418))
        }
    } else {
        when (sectionId) {
            SectionId.MORNING -> SectionBadgeColors(Color(0xFF875E36), Color(0xFFF0E1CC))
            SectionId.EVENING -> SectionBadgeColors(Color(0xFF915C46), Color(0xFFF0DED6))
            SectionId.NIGHT -> SectionBadgeColors(Color(0xFF9E6140), Color(0xFFF3E1D4))
            SectionId.DAILY -> SectionBadgeColors(Color(0xFF666B8E), Color(0xFFE4E4F0))
            SectionId.SAMMANI_WIRD -> SectionBadgeColors(Color(0xFF8F693F), Color(0xFFEFE3D0))
            SectionId.SIR_AL_ASRAR -> SectionBadgeColors(Color(0xFF616E49), Color(0xFFE3E9D7))
            SectionId.NIGHT_SUPPLICATIONS -> SectionBadgeColors(Color(0xFF566E85), Color(0xFFDCE7EF))
            SectionId.OPENING_MORNING -> SectionBadgeColors(Color(0xFF75624B), Color(0xFFE8E2D7))
            SectionId.SUPPLICATIONS -> SectionBadgeColors(Color(0xFF9F6E27), Color(0xFFF3E7CE))
        }
    }
}
