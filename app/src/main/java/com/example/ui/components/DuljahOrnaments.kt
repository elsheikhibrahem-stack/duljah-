package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SectionId
import com.example.ui.theme.DuljahThemeTokens
import com.example.ui.theme.SectionBadgeColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OrnateCornerFiligree(
    color: Color,
    mirrorHorizontal: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(72.dp)) {
        val sx = if (mirrorHorizontal) -1f else 1f
        scale(scaleX = sx, scaleY = 1f, pivot = Offset(size.width / 2f, size.height / 2f)) {
            val w = size.width
            val h = size.height
            val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

            // Outer graceful vine arc
            val mainArc = Path().apply {
                moveTo(w * 0.06f, h * 0.08f)
                cubicTo(w * 0.45f, h * 0.05f, w * 0.78f, h * 0.22f, w * 0.88f, h * 0.56f)
            }
            drawPath(mainArc, color = color.copy(alpha = 0.42f), style = stroke)

            // Inner spiral curl
            val curl = Path().apply {
                moveTo(w * 0.14f, h * 0.14f)
                cubicTo(w * 0.36f, h * 0.18f, w * 0.50f, h * 0.36f, w * 0.42f, h * 0.54f)
                cubicTo(w * 0.36f, h * 0.66f, w * 0.22f, h * 0.58f, w * 0.26f, h * 0.44f)
            }
            drawPath(curl, color = color.copy(alpha = 0.34f), style = stroke)

            // Vertical descending tendril
            val tendril = Path().apply {
                moveTo(w * 0.10f, h * 0.14f)
                cubicTo(w * 0.06f, h * 0.44f, h * 0.18f, h * 0.72f, w * 0.44f, h * 0.86f)
            }
            drawPath(tendril, color = color.copy(alpha = 0.30f), style = stroke)

            // Botanical leaf petals
            drawDiamondLeaf(Offset(w * 0.58f, h * 0.22f), 5.5.dp.toPx(), color.copy(alpha = 0.36f))
            drawDiamondLeaf(Offset(w * 0.22f, h * 0.60f), 5.dp.toPx(), color.copy(alpha = 0.32f))
            drawCircle(color = color.copy(alpha = 0.40f), radius = 2.2.dp.toPx(), center = Offset(w * 0.72f, h * 0.36f))
        }
    }
}

private fun DrawScope.drawDiamondLeaf(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + radius * 0.7f, center.y, center.x, center.y + radius)
        quadraticTo(center.x - radius * 0.7f, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}

@Composable
fun OrnateFlankedLine(
    lineColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        FlankBracket(
            color = lineColor,
            isLeadingSlot = true,
            modifier = Modifier
                .weight(1f)
                .height(22.dp),
        )
        Box(modifier = Modifier.padding(horizontal = 8.dp)) {
            content()
        }
        FlankBracket(
            color = lineColor,
            isLeadingSlot = false,
            modifier = Modifier
                .weight(1f)
                .height(22.dp),
        )
    }
}

@Composable
private fun FlankBracket(
    color: Color,
    isLeadingSlot: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val isRtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
        val bracketOnLeftEdge = if (isLeadingSlot) isRtl else !isRtl
        val sx = if (bracketOnLeftEdge) -1f else 1f
        scale(scaleX = sx, scaleY = 1f, pivot = Offset(size.width / 2f, size.height / 2f)) {
            val midY = size.height / 2f
            val endX = size.width - 4.dp.toPx()
            val startX = 2.dp.toPx()

            // Tapering horizontal rule
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, color.copy(alpha = 0.65f)),
                    startX = startX,
                    endX = endX - 10.dp.toPx(),
                ),
                start = Offset(startX, midY),
                end = Offset(endX - 10.dp.toPx(), midY),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Ornate calligraphic bracket curve
            val curve = Path().apply {
                moveTo(endX, midY - 7.5.dp.toPx())
                cubicTo(
                    endX - 6.dp.toPx(),
                    midY - 3.dp.toPx(),
                    endX - 8.dp.toPx(),
                    midY,
                    endX - 11.dp.toPx(),
                    midY,
                )
                cubicTo(
                    endX - 8.dp.toPx(),
                    midY,
                    endX - 6.dp.toPx(),
                    midY + 3.dp.toPx(),
                    endX,
                    midY + 7.5.dp.toPx(),
                )
            }
            drawPath(
                path = curve,
                color = color.copy(alpha = 0.78f),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            // Tiny diamond finial
            drawDiamondLeaf(
                center = Offset(endX - 11.dp.toPx(), midY),
                radius = 2.6.dp.toPx(),
                color = color.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
fun OrnateSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = colors.text,
        )
        Spacer(modifier = Modifier.width(8.dp))
        IslamicRosetteGlyph(
            strokeColor = colors.emerald,
            accentColor = colors.gold,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(2.dp),
        ) {
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        colors.emerald.copy(alpha = 0.55f),
                        colors.gold.copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                ),
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun IslamicRosetteGlyph(
    strokeColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val outerR = size.minDimension * 0.46f
        val innerR = outerR * 0.64f
        val stroke = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round)

        // Two overlapping rotated squares forming classic 8-point Rub el Hizb
        for (offsetAngle in listOf(0.0, PI / 4.0)) {
            val path = Path()
            for (i in 0 until 4) {
                val angle = offsetAngle + i * (PI / 2.0)
                val px = c.x + (outerR * cos(angle)).toFloat()
                val py = c.y + (outerR * sin(angle)).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, color = strokeColor, style = stroke)
        }
        drawCircle(color = accentColor.copy(alpha = 0.25f), radius = innerR * 0.65f, center = c)
        drawCircle(color = accentColor, radius = outerR * 0.20f, center = c)
    }
}

@Composable
fun OrnateMushafIcon(modifier: Modifier = Modifier) {
    val colors = DuljahThemeTokens.colors
    Canvas(modifier = modifier.size(54.dp)) {
        val w = size.width
        val h = size.height

        // Cream page spine on the right side (Arabic book spine visual)
        drawRoundRect(
            color = colors.surface,
            topLeft = Offset(w * 0.14f, h * 0.08f),
            size = Size(w * 0.72f, h * 0.84f),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        )

        // Rich metallic gold cover
        val coverLeft = w * 0.18f
        val coverTop = h * 0.06f
        val coverW = w * 0.68f
        val coverH = h * 0.86f
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(colors.goldLight, colors.gold, colors.goldDeep),
                start = Offset(coverLeft, coverTop),
                end = Offset(coverLeft + coverW, coverTop + coverH),
            ),
            topLeft = Offset(coverLeft, coverTop),
            size = Size(coverW, coverH),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
        )

        // Spine edge line
        drawLine(
            color = colors.goldDeep,
            start = Offset(coverLeft + 4.dp.toPx(), coverTop + 2.dp.toPx()),
            end = Offset(coverLeft + 4.dp.toPx(), coverTop + coverH - 2.dp.toPx()),
            strokeWidth = 1.2.dp.toPx(),
        )

        // Inner filigree frame
        val inset = 5.5.dp.toPx()
        drawRoundRect(
            color = colors.featuredTop.copy(alpha = 0.82f),
            topLeft = Offset(coverLeft + inset + 2.dp.toPx(), coverTop + inset),
            size = Size(coverW - inset * 2f - 2.dp.toPx(), coverH - inset * 2f),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = Stroke(width = 1.dp.toPx()),
        )

        // Central gilded rosette medallion
        val medCenter = Offset(coverLeft + coverW * 0.54f, coverTop + coverH * 0.50f)
        val medRadius = coverW * 0.24f
        drawCircle(
            color = colors.featuredTop.copy(alpha = 0.88f),
            radius = medRadius,
            center = medCenter,
            style = Stroke(width = 1.1.dp.toPx()),
        )
        drawCircle(
            color = colors.featuredTop.copy(alpha = 0.55f),
            radius = medRadius * 0.58f,
            center = medCenter,
        )
        // Corner dots inside cover frame
        val cornerOffsets = listOf(
            Offset(coverLeft + inset + 5.dp.toPx(), coverTop + inset + 4.dp.toPx()),
            Offset(coverLeft + coverW - inset - 4.dp.toPx(), coverTop + inset + 4.dp.toPx()),
            Offset(coverLeft + inset + 5.dp.toPx(), coverTop + coverH - inset - 4.dp.toPx()),
            Offset(coverLeft + coverW - inset - 4.dp.toPx(), coverTop + coverH - inset - 4.dp.toPx()),
        )
        cornerOffsets.forEach { pt ->
            drawCircle(color = colors.featuredTop.copy(alpha = 0.85f), radius = 1.4.dp.toPx(), center = pt)
        }
    }
}

@Composable
fun EmeraldTasbihIcon(
    beadColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(30.dp)) {
        val w = size.width
        val h = size.height

        // Prayer bead loop points arranged organically
        val beads = listOf(
            Offset(w * 0.52f, h * 0.22f),
            Offset(w * 0.68f, h * 0.30f),
            Offset(w * 0.72f, h * 0.48f),
            Offset(w * 0.64f, h * 0.66f),
            Offset(w * 0.48f, h * 0.79f),
            Offset(w * 0.31f, h * 0.72f),
            Offset(w * 0.24f, h * 0.54f),
            Offset(w * 0.30f, h * 0.36f),
            Offset(w * 0.40f, h * 0.24f),
        )

        // Delicate connecting cord
        val cord = Path().apply {
            moveTo(beads.first().x, beads.first().y)
            beads.drop(1).forEach { lineTo(it.x, it.y) }
            close()
        }
        drawPath(cord, color = beadColor.copy(alpha = 0.45f), style = Stroke(width = 1.2.dp.toPx()))

        // Imam bead & golden tassel at top right
        drawLine(
            color = accentColor,
            start = Offset(w * 0.56f, h * 0.18f),
            end = Offset(w * 0.66f, h * 0.08f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(color = accentColor, radius = 2.4.dp.toPx(), center = Offset(w * 0.55f, h * 0.18f))

        beads.forEach { pt ->
            drawCircle(color = beadColor, radius = 2.6.dp.toPx(), center = pt)
            drawCircle(
                color = Color.White.copy(alpha = 0.28f),
                radius = 0.8.dp.toPx(),
                center = Offset(pt.x - 0.7.dp.toPx(), pt.y - 0.7.dp.toPx()),
            )
        }
    }
}

@Composable
fun IslamicLanternIcon(
    tint: Color,
    accentTint: Color,
    filled: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Top ring
        drawCircle(
            color = tint,
            radius = w * 0.08f,
            center = Offset(w * 0.5f, h * 0.12f),
            style = stroke,
        )
        // Dome cap
        val dome = Path().apply {
            moveTo(w * 0.30f, h * 0.30f)
            quadraticTo(w * 0.50f, h * 0.16f, w * 0.70f, h * 0.30f)
            close()
        }
        if (filled) drawPath(dome, color = tint) else drawPath(dome, color = tint, style = stroke)

        // Lantern body
        val body = Path().apply {
            moveTo(w * 0.30f, h * 0.30f)
            lineTo(w * 0.24f, h * 0.58f)
            lineTo(w * 0.34f, h * 0.80f)
            lineTo(w * 0.66f, h * 0.80f)
            lineTo(w * 0.76f, h * 0.58f)
            lineTo(w * 0.70f, h * 0.30f)
            close()
        }
        if (filled) {
            drawPath(body, color = tint.copy(alpha = 0.22f))
        }
        drawPath(body, color = tint, style = stroke)

        // Glowing flame/diamond center
        drawDiamondLeaf(
            center = Offset(w * 0.50f, h * 0.54f),
            radius = w * 0.14f,
            color = if (filled) tint else accentTint,
        )

        // Pedestal base
        val base = Path().apply {
            moveTo(w * 0.32f, h * 0.80f)
            lineTo(w * 0.26f, h * 0.90f)
            lineTo(w * 0.74f, h * 0.90f)
            lineTo(w * 0.68f, h * 0.80f)
        }
        drawPath(base, color = tint, style = stroke)
    }
}

@Composable
fun SectionEmblem(
    sectionId: SectionId,
    badge: SectionBadgeColors,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(30.dp)) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h / 2f)
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (sectionId) {
            SectionId.MORNING -> {
                // Radiant morning sun: deep emerald rays & warm gold orb
                val innerR = w * 0.27f
                val outerR = w * 0.44f
                for (i in 0 until 8) {
                    val angle = i * (PI / 4.0)
                    val sx = c.x + (innerR * cos(angle)).toFloat()
                    val sy = c.y + (innerR * sin(angle)).toFloat()
                    val ex = c.x + (outerR * cos(angle)).toFloat()
                    val ey = c.y + (outerR * sin(angle)).toFloat()
                    drawLine(
                        color = badge.iconTint,
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = 1.9.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
                drawCircle(color = badge.iconAccent, radius = w * 0.19f, center = c)
                drawCircle(color = badge.iconTint, radius = w * 0.19f, center = c, style = Stroke(width = 1.6.dp.toPx()))
            }

            SectionId.EVENING -> {
                // Sunset horizon: golden half-sun dipping over deep emerald horizon lines
                val horizonY = h * 0.64f
                drawArc(
                    color = badge.iconAccent,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.26f, horizonY - w * 0.24f),
                    size = Size(w * 0.48f, w * 0.48f),
                )
                drawArc(
                    color = badge.iconTint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.26f, horizonY - w * 0.24f),
                    size = Size(w * 0.48f, w * 0.48f),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                )
                for (deg in listOf(-135.0, -90.0, -45.0)) {
                    val rad = deg * PI / 180.0
                    drawLine(
                        color = badge.iconTint,
                        start = Offset(c.x + (w * 0.28f * cos(rad)).toFloat(), horizonY + (w * 0.28f * sin(rad)).toFloat()),
                        end = Offset(c.x + (w * 0.39f * cos(rad)).toFloat(), horizonY + (w * 0.39f * sin(rad)).toFloat()),
                        strokeWidth = 1.7.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
                drawLine(
                    color = badge.iconTint,
                    start = Offset(w * 0.14f, horizonY),
                    end = Offset(w * 0.86f, horizonY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = badge.iconAccent.copy(alpha = 0.75f),
                    start = Offset(w * 0.28f, h * 0.78f),
                    end = Offset(w * 0.72f, h * 0.78f),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            SectionId.NIGHT -> {
                // Crisp crescent with olive-gold tint & deep emerald outline
                val crescent = Path().apply {
                    moveTo(w * 0.58f, h * 0.16f)
                    cubicTo(w * 0.26f, h * 0.18f, w * 0.18f, h * 0.56f, w * 0.36f, h * 0.76f)
                    cubicTo(w * 0.52f, h * 0.90f, w * 0.78f, h * 0.82f, w * 0.84f, h * 0.64f)
                    cubicTo(w * 0.62f, h * 0.74f, w * 0.40f, h * 0.60f, w * 0.44f, h * 0.36f)
                    cubicTo(w * 0.46f, h * 0.26f, w * 0.52f, h * 0.20f, w * 0.58f, h * 0.16f)
                    close()
                }
                drawPath(crescent, color = badge.iconAccent.copy(alpha = 0.42f))
                drawPath(crescent, color = badge.iconTint, style = stroke)
            }

            SectionId.DAILY -> {
                // 8-point Islamic geometric star with gold center
                for (offsetAngle in listOf(0.0, PI / 4.0)) {
                    val sq = Path()
                    val r = w * 0.38f
                    for (i in 0 until 4) {
                        val angle = offsetAngle + i * (PI / 2.0)
                        val px = c.x + (r * cos(angle)).toFloat()
                        val py = c.y + (r * sin(angle)).toFloat()
                        if (i == 0) sq.moveTo(px, py) else sq.lineTo(px, py)
                    }
                    sq.close()
                    drawPath(sq, color = badge.iconTint, style = stroke)
                }
                drawCircle(color = badge.iconAccent, radius = w * 0.13f, center = c)
            }

            SectionId.SAMMANI_WIRD -> {
                // Open book with two balanced pages and gold ribbon
                val book = Path().apply {
                    moveTo(w * 0.50f, h * 0.28f)
                    quadraticTo(w * 0.32f, h * 0.20f, w * 0.14f, h * 0.26f)
                    lineTo(w * 0.14f, h * 0.76f)
                    quadraticTo(w * 0.32f, h * 0.70f, w * 0.50f, h * 0.78f)
                    quadraticTo(w * 0.68f, h * 0.70f, w * 0.86f, h * 0.76f)
                    lineTo(w * 0.86f, h * 0.26f)
                    quadraticTo(w * 0.68f, h * 0.20f, w * 0.50f, h * 0.28f)
                    close()
                }
                drawPath(book, color = badge.iconAccent.copy(alpha = 0.22f))
                drawPath(book, color = badge.iconTint, style = stroke)
                drawLine(
                    color = badge.iconTint,
                    start = Offset(w * 0.50f, h * 0.28f),
                    end = Offset(w * 0.50f, h * 0.78f),
                    strokeWidth = 1.6.dp.toPx(),
                )
                drawLine(
                    color = badge.iconAccent,
                    start = Offset(w * 0.50f, h * 0.78f),
                    end = Offset(w * 0.50f, h * 0.89f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            SectionId.SIR_AL_ASRAR -> {
                // Ornate gilded fanous lantern
                drawCircle(color = badge.iconTint, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.14f), style = stroke)
                val body = Path().apply {
                    moveTo(w * 0.32f, h * 0.30f)
                    quadraticTo(w * 0.50f, h * 0.18f, w * 0.68f, h * 0.30f)
                    lineTo(w * 0.75f, h * 0.58f)
                    lineTo(w * 0.64f, h * 0.82f)
                    lineTo(w * 0.36f, h * 0.82f)
                    lineTo(w * 0.25f, h * 0.58f)
                    close()
                }
                drawPath(body, color = badge.iconAccent.copy(alpha = 0.30f))
                drawPath(body, color = badge.iconTint, style = stroke)
                drawDiamondLeaf(Offset(w * 0.50f, h * 0.55f), w * 0.12f, badge.iconAccent)
            }

            SectionId.NIGHT_SUPPLICATIONS -> {
                // Crescent + twin golden night stars
                val crescent = Path().apply {
                    moveTo(w * 0.52f, h * 0.20f)
                    cubicTo(w * 0.24f, h * 0.24f, w * 0.18f, h * 0.60f, w * 0.36f, h * 0.76f)
                    cubicTo(w * 0.50f, h * 0.88f, w * 0.72f, h * 0.82f, w * 0.78f, h * 0.66f)
                    cubicTo(w * 0.58f, h * 0.72f, w * 0.40f, h * 0.58f, w * 0.42f, h * 0.38f)
                    close()
                }
                drawPath(crescent, color = badge.iconTint.copy(alpha = 0.18f))
                drawPath(crescent, color = badge.iconTint, style = stroke)
                drawDiamondLeaf(Offset(w * 0.70f, h * 0.30f), w * 0.11f, badge.iconAccent)
                drawDiamondLeaf(Offset(w * 0.82f, h * 0.46f), w * 0.07f, badge.iconAccent)
            }

            SectionId.OPENING_MORNING -> {
                // Radiant dawn dome + golden star crest
                val arch = Path().apply {
                    moveTo(w * 0.20f, h * 0.78f)
                    lineTo(w * 0.20f, h * 0.50f)
                    cubicTo(w * 0.20f, h * 0.28f, w * 0.50f, h * 0.16f, w * 0.50f, h * 0.16f)
                    cubicTo(w * 0.50f, h * 0.16f, w * 0.80f, h * 0.28f, w * 0.80f, h * 0.50f)
                    lineTo(w * 0.80f, h * 0.78f)
                    close()
                }
                drawPath(arch, color = badge.iconAccent.copy(alpha = 0.22f))
                drawPath(arch, color = badge.iconTint, style = stroke)
                drawCircle(color = badge.iconAccent, radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.52f))
            }

            SectionId.SUPPLICATIONS -> {
                // Sunburst over crescent cradle (before sunrise & before sunset)
                drawLine(
                    color = badge.iconTint,
                    start = Offset(w * 0.16f, h * 0.58f),
                    end = Offset(w * 0.84f, h * 0.58f),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawArc(
                    color = badge.iconAccent,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.30f, h * 0.38f),
                    size = Size(w * 0.40f, w * 0.40f),
                )
                drawArc(
                    color = badge.iconTint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.30f, h * 0.38f),
                    size = Size(w * 0.40f, w * 0.40f),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
                drawDiamondLeaf(Offset(w * 0.50f, h * 0.22f), w * 0.08f, badge.iconAccent)
                drawArc(
                    color = badge.iconTint,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.24f, h * 0.52f),
                    size = Size(w * 0.52f, w * 0.34f),
                    style = stroke,
                )
            }
        }
    }
}

@Composable
fun IslamicBookmarkRibbonIcon(
    tint: Color,
    accentTint: Color,
    filled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Classic Islamic arched bookmark ribbon with swallowtail notch
        val ribbon = Path().apply {
            moveTo(w * 0.22f, h * 0.22f)
            quadraticTo(w * 0.50f, h * 0.04f, w * 0.78f, h * 0.22f)
            lineTo(w * 0.78f, h * 0.90f)
            lineTo(w * 0.50f, h * 0.72f)
            lineTo(w * 0.22f, h * 0.90f)
            close()
        }

        if (filled) {
            drawPath(
                path = ribbon,
                brush = Brush.verticalGradient(
                    colors = listOf(tint, tint.copy(alpha = 0.85f)),
                ),
            )
            // Inner gold filigree border
            val inner = Path().apply {
                moveTo(w * 0.30f, h * 0.26f)
                quadraticTo(w * 0.50f, h * 0.13f, w * 0.70f, h * 0.26f)
                lineTo(w * 0.70f, h * 0.78f)
                lineTo(w * 0.50f, h * 0.64f)
                lineTo(w * 0.30f, h * 0.78f)
                close()
            }
            drawPath(
                path = inner,
                color = accentTint.copy(alpha = 0.55f),
                style = Stroke(width = 0.9.dp.toPx(), join = StrokeJoin.Round),
            )
        } else {
            drawPath(path = ribbon, color = tint, style = stroke)
        }

        // Small Rub-el-Hizb inspired diamond star motif in the center
        drawDiamondLeaf(
            center = Offset(w * 0.50f, h * 0.43f),
            radius = w * 0.12f,
            color = accentTint,
        )
    }
}

@Composable
fun MushafAyahHeadRibbon(
    fillTopColor: Color,
    fillBottomColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cornerRadius = (w * 0.20f).coerceAtLeast(1.5f)
        val notchDepth = h * 0.20f

        val ribbon = Path().apply {
            moveTo(0f, cornerRadius)
            quadraticTo(0f, 0f, cornerRadius, 0f)
            lineTo(w - cornerRadius, 0f)
            quadraticTo(w, 0f, w, cornerRadius)
            lineTo(w, h)
            lineTo(w * 0.5f, h - notchDepth)
            lineTo(0f, h)
            close()
        }

        drawPath(
            path = ribbon,
            brush = Brush.verticalGradient(
                colors = listOf(fillTopColor, fillBottomColor),
            ),
        )
        drawPath(
            path = ribbon,
            color = borderColor,
            style = Stroke(
                width = 0.85.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

