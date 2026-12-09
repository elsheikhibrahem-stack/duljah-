package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.os.Bundle
import android.widget.RemoteViews
import com.example.R
import com.example.data.DuljahPreferencesRepository
import com.example.mushaf.model.MushafLastPosition
import com.example.mushaf.model.QuranJuzIndex
import com.example.prayer.PrayerScheduleCalculator
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.first
import org.json.JSONArray

class MushafProgressWidgetProvider : DuljahAppWidgetProvider() {
    override suspend fun createViews(context: Context, appWidgetId: Int, options: Bundle): RemoteViews {
        val preferences = DuljahPreferencesRepository(context)
        val position = preferences.mushafLastPositionFlow.first()
        val settings = preferences.settingsFlow.first()
        val isDark = DuljahWidgetTheme.isDark(context, settings.themeMode)
        val views = RemoteViews(context.packageName, R.layout.widget_mushaf_progress)
        val totalPages = 604
        val page = position.pageNumber.coerceIn(1, totalPages)
        val remainingPages = totalPages - page
        val percent = (page * 100.0 / totalPages).toInt().coerceIn(0, 100)
        val surahName = readSurahName(context, position.surahNumber)
        val juzNumber = QuranJuzIndex.forPosition(position.surahNumber, position.ayahNumber)

        views.setTextViewText(R.id.mushaf_widget_surah, surahName)
        views.setTextViewText(R.id.mushaf_widget_juz, "الجزء ${PrayerScheduleCalculator.toArabicIndic(juzNumber.toString())}")
        views.setTextViewText(R.id.mushaf_widget_page, "الصفحة ${PrayerScheduleCalculator.toArabicIndic(page.toString())}")
        views.setTextViewText(
            R.id.mushaf_widget_progress_text,
            "باقي ${PrayerScheduleCalculator.toArabicIndic(remainingPages.toString())} صفحة · ${PrayerScheduleCalculator.toArabicIndic(percent.toString())}٪",
        )
        views.setProgressBar(R.id.mushaf_widget_progress_light, 100, percent, false)
        views.setProgressBar(R.id.mushaf_widget_progress_dark, 100, percent, false)
        views.setViewVisibility(
            R.id.mushaf_widget_progress_light,
            if (isDark) android.view.View.GONE else android.view.View.VISIBLE,
        )
        views.setViewVisibility(
            R.id.mushaf_widget_progress_dark,
            if (isDark) android.view.View.VISIBLE else android.view.View.GONE,
        )
        views.setOnClickPendingIntent(
            R.id.mushaf_widget_root,
            DuljahWidgetIntents.openApp(context, DuljahWidgetIntents.ROUTE_MUSHAF, appWidgetId),
        )
        DuljahWidgetTheme.apply(
            views = views,
            isDark = isDark,
            rootId = R.id.mushaf_widget_root,
            primaryTextIds = intArrayOf(R.id.mushaf_widget_surah, R.id.mushaf_widget_juz, R.id.mushaf_widget_page),
            mutedTextIds = intArrayOf(R.id.mushaf_widget_progress_text),
            goldTextIds = intArrayOf(R.id.mushaf_widget_title),
        )
        setAdaptiveTextSize(views, options, intArrayOf(R.id.mushaf_widget_surah), 20f, 17f)
        return views
    }

    private fun readSurahName(context: Context, surahNumber: Int): String? = runCatching {
        val json = context.assets.open("mushaf/surah_index.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val surahs = JSONArray(json)
        (0 until surahs.length())
            .map { surahs.getJSONObject(it) }
            .firstOrNull { it.optInt("number") == surahNumber }
            ?.optString("name_arabic")
            ?.takeIf { it.isNotBlank() }
    }.getOrNull()
}
