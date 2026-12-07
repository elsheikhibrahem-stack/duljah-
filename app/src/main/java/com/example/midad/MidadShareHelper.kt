package com.example.midad

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream

object MidadShareHelper {

    fun shareReflectionAsText(context: Context, entry: ReflectionEntry) {
        val shareBody = MidadFormatting.formatShareText(entry)
        if (shareBody.isBlank()) return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, entry.title.ifBlank { entry.category.label })
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة النص"))
    }

    fun exportAndShareReflectionCard(
        context: Context,
        entry: ReflectionEntry,
        palette: MidadPalette,
    ): Boolean {
        return try {
            val bitmap = renderArtisticCardBitmap(context, entry, palette)
            val cacheDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val outFile = File(cacheDir, "midad_card_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 96, stream)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile,
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "مشاركة البطاقة الفنية"))
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun renderArtisticCardBitmap(
        context: Context,
        entry: ReflectionEntry,
        palette: MidadPalette,
    ): Bitmap {
        val width = 1080
        val outerPadding = 56f
        val innerPadding = 96f
        val contentWidth = (width - innerPadding * 2).toInt()

        val literaryTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.amiri)
        }.getOrNull() ?: Typeface.SERIF

        val uiTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic)
        }.getOrNull() ?: Typeface.SANS_SERIF

        val bgArgb = palette.colorForTone(entry.cardTone).toArgb()
        val inkArgb = palette.textPrimary.toArgb()
        val mutedArgb = palette.textMuted.toArgb()
        val goldArgb = palette.goldAccent.toArgb()
        val oliveArgb = palette.oliveAccent.toArgb()

        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = oliveArgb
            textSize = 32f
            typeface = Typeface.create(uiTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkArgb
            textSize = 56f
            typeface = Typeface.create(literaryTypeface, Typeface.BOLD)
        }

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkArgb
            textSize = 40f
            typeface = uiTypeface
        }

        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedArgb
            textSize = 28f
            typeface = uiTypeface
        }

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldArgb
            textSize = 34f
            typeface = Typeface.create(literaryTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val titleText = entry.title.trim()
        val bodyText = entry.content.trim()

        val titleLayout = if (titleText.isNotEmpty()) {
            StaticLayout.Builder.obtain(titleText, 0, titleText.length, titlePaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(10f, 1.0f)
                .build()
        } else {
            null
        }

        val bodyLayout = if (bodyText.isNotEmpty()) {
            StaticLayout.Builder.obtain(bodyText, 0, bodyText.length, bodyPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
                .setLineSpacing(16f, 1.0f)
                .build()
        } else {
            null
        }

        val tagsText = if (entry.tags.isNotEmpty()) {
            entry.tags.joinToString("  ·  ") { "#$it" }
        } else {
            ""
        }
        val tagsLayout = if (tagsText.isNotEmpty()) {
            StaticLayout.Builder.obtain(tagsText, 0, tagsText.length, metaPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .build()
        } else {
            null
        }

        var calculatedHeight = 240f
        if (titleLayout != null) calculatedHeight += titleLayout.height + 38f
        if (bodyLayout != null) calculatedHeight += bodyLayout.height + 48f
        if (tagsLayout != null) calculatedHeight += tagsLayout.height + 36f
        calculatedHeight += 150f

        val height = calculatedHeight.toInt().coerceIn(960, 2400)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background
        canvas.drawColor(bgArgb)

        // Outer and inner decorative border frames
        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = goldArgb
            alpha = 180
        }
        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
            color = oliveArgb
            alpha = 120
        }
        canvas.drawRoundRect(
            RectF(outerPadding, outerPadding, width - outerPadding, height - outerPadding),
            34f,
            34f,
            outerBorderPaint,
        )
        val innerOffset = outerPadding + 16f
        canvas.drawRoundRect(
            RectF(innerOffset, innerOffset, width - innerOffset, height - innerOffset),
            24f,
            24f,
            innerBorderPaint,
        )

        var y = innerOffset + 76f

        // Category label
        canvas.drawText(entry.category.label, width / 2f, y, badgePaint)
        y += 40f

        // Divider rule
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldArgb
            strokeWidth = 2.5f
            alpha = 150
        }
        canvas.drawLine(width / 2f - 110f, y, width / 2f + 110f, y, dividerPaint)
        y += 48f

        // Title
        if (titleLayout != null) {
            canvas.save()
            canvas.translate(innerPadding, y)
            titleLayout.draw(canvas)
            canvas.restore()
            y += titleLayout.height + 36f
        }

        // Body
        if (bodyLayout != null) {
            canvas.save()
            canvas.translate(innerPadding, y)
            bodyLayout.draw(canvas)
            canvas.restore()
            y += bodyLayout.height + 42f
        }

        // Tags
        if (tagsLayout != null) {
            canvas.save()
            canvas.translate(innerPadding, y)
            tagsLayout.draw(canvas)
            canvas.restore()
        }

        // Footer watermark & date
        val footerY = height - innerOffset - 44f
        canvas.drawText("مِداد", width / 2f, footerY, brandPaint)

        return bitmap
    }
}
