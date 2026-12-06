package com.example.mushaf.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.roundToInt

/**
 * High-contrast color inversion matrix tuned for transparent-background Madinah Mushaf PNGs:
 * - Charcoal ink (36, 32, 28) -> crisp bright white (~244..253)
 * - White paper / highlights (255) -> pure black (0)
 * - Warm gold/tan medallions & Surah banners -> cool slate-blue (#345B7C)
 */
val MushafNightColorMatrixValues: FloatArray = floatArrayOf(
    -1.18f, 0f, 0f, 0f, 286f,
    0f, -1.18f, 0f, 0f, 286f,
    0f, 0f, -1.18f, 0f, 286f,
    0f, 0f, 0f, 1.15f, 0f,
)

val MushafNightColorFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(MushafNightColorMatrixValues)
)

val MushafLightPaperColor = Color(0xFFFDFBF5)

@Composable
fun MushafOrnateSideBorder(
    isNightMode: Boolean,
    isLeftSide: Boolean,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (isNightMode) Color.Black else MushafLightPaperColor
    val slateFill = if (isNightMode) Color(0xFF4F79A4) else Color(0xFFD2B486)
    val darkAccent = if (isNightMode) Color(0xFF162535) else Color(0xFF7D5D38)
    val lineColor = if (isNightMode) Color(0xFFEAF2FA) else Color(0xFF5E4528)
    val innerGlow = if (isNightMode) Color(0xFF9BBCE0) else Color(0xFFF5EBDC)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 2f || h <= 2f) return@Canvas

        drawRect(color = bgColor, size = size)

        val outerMargin = (w * 0.10f).coerceAtLeast(1f)
        val innerStripX = outerMargin
        val innerStripW = (w - outerMargin * 2f).coerceAtLeast(2f)

        // Subtle tinted strip backing
        drawRect(
            color = darkAccent.copy(alpha = if (isNightMode) 0.55f else 0.18f),
            topLeft = Offset(innerStripX, 0f),
            size = Size(innerStripW, h),
        )

        val strokeThin = (w * 0.045f).coerceIn(0.8f, 1.8f)
        val strokeMed = (w * 0.06f).coerceIn(1.0f, 2.2f)

        // Outer & inner vertical double frame rules
        val outerRuleX = if (isLeftSide) outerMargin else w - outerMargin
        val secondRuleX = if (isLeftSide) outerMargin + w * 0.10f else w - outerMargin - w * 0.10f
        val innerEdgeX = if (isLeftSide) w - outerMargin else outerMargin
        val innerSecondX = if (isLeftSide) w - outerMargin - w * 0.10f else outerMargin + w * 0.10f

        drawLine(lineColor, Offset(outerRuleX, 0f), Offset(outerRuleX, h), strokeWidth = strokeMed)
        drawLine(innerGlow, Offset(secondRuleX, 0f), Offset(secondRuleX, h), strokeWidth = strokeThin)
        drawLine(lineColor, Offset(innerEdgeX, 0f), Offset(innerEdgeX, h), strokeWidth = strokeMed)
        drawLine(innerGlow, Offset(innerSecondX, 0f), Offset(innerSecondX, h), strokeWidth = strokeThin)

        // Repeating pointed Islamic arabesque medallions along the vertical strip
        val patternLeft = outerMargin + w * 0.12f
        val patternRight = w - outerMargin - w * 0.12f
        val patternW = (patternRight - patternLeft).coerceAtLeast(2f)
        val centerX = (patternLeft + patternRight) / 2f

        val desiredTileH = (patternW * 2.15f).coerceAtLeast(18f)
        val count = (h / desiredTileH).roundToInt().coerceAtLeast(8)
        val tileH = h / count.toFloat()

        for (i in 0 until count) {
            val topY = i * tileH
            val midY = topY + tileH * 0.5f
            val botY = topY + tileH

            // Interlacing ogee / pointed medallion path
            val outerOgee = Path().apply {
                moveTo(centerX, topY + tileH * 0.04f)
                cubicTo(
                    patternRight, topY + tileH * 0.24f,
                    patternRight, botY - tileH * 0.24f,
                    centerX, botY - tileH * 0.04f,
                )
                cubicTo(
                    patternLeft, botY - tileH * 0.24f,
                    patternLeft, topY + tileH * 0.24f,
                    centerX, topY + tileH * 0.04f,
                )
                close()
            }
            drawPath(path = outerOgee, color = slateFill)
            drawPath(path = outerOgee, color = lineColor, style = Stroke(width = strokeThin))

            // Inner contrasting dark diamond/petal core
            val insetX = patternW * 0.24f
            val insetY = tileH * 0.22f
            val innerPetal = Path().apply {
                moveTo(centerX, topY + insetY)
                quadraticTo(patternRight - insetX * 0.4f, midY, centerX, botY - insetY)
                quadraticTo(patternLeft + insetX * 0.4f, midY, centerX, topY + insetY)
                close()
            }
            drawPath(path = innerPetal, color = bgColor)
            drawPath(path = innerPetal, color = innerGlow, style = Stroke(width = strokeThin * 0.85f))

            // Tiny central star/dot
            drawCircle(
                color = lineColor,
                radius = (patternW * 0.10f).coerceAtLeast(1.2f),
                center = Offset(centerX, midY),
            )

            // Corner half-rosettes on the tile seam
            val seamRadius = (patternW * 0.18f).coerceAtLeast(1.5f)
            drawCircle(
                color = slateFill,
                radius = seamRadius,
                center = Offset(patternLeft, topY),
            )
            drawCircle(
                color = lineColor,
                radius = seamRadius,
                center = Offset(patternLeft, topY),
                style = Stroke(width = strokeThin * 0.8f),
            )
            drawCircle(
                color = slateFill,
                radius = seamRadius,
                center = Offset(patternRight, topY),
            )
            drawCircle(
                color = lineColor,
                radius = seamRadius,
                center = Offset(patternRight, topY),
                style = Stroke(width = strokeThin * 0.8f),
            )
        }
    }
}
