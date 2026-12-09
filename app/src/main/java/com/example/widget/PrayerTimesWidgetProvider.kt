package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.widget.RemoteViews
import com.example.R
import com.example.data.DuljahPreferencesRepository
import com.example.model.DuljahSettings
import com.example.model.ThemeMode
import com.example.prayer.NextPrayerCountdown
import com.example.prayer.PrayerScheduleCalculator
import com.example.prayer.PrayerType
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToInt

class PrayerTimesWidgetProvider : DuljahAppWidgetProvider() {
    override suspend fun createViews(context: Context, appWidgetId: Int, options: Bundle): RemoteViews {
        val settings = DuljahPreferencesRepository(context).settingsFlow.first()
        val now = System.currentTimeMillis()
        val timeZone = settings.resolvedTimeZone()
        val upcoming = PrayerScheduleCalculator.computeNextPrayer(now, settings, timeZone)
        val isDark = DuljahWidgetTheme.isDark(context, settings.themeMode)
        val percent = prayerProgressPercent(now, settings, upcoming)
        val layout = R.layout.widget_prayer_times
        val views = RemoteViews(context.packageName, layout)

        val prayerName = upcoming.prayer.arabicName + if (upcoming.isTomorrow) " · غدًا" else ""
        views.setTextViewText(R.id.prayer_widget_city, settings.cityName)
        views.setTextViewText(R.id.prayer_widget_name, prayerName)
        views.setTextViewText(
            R.id.prayer_widget_time,
            PrayerScheduleCalculator.formatClockTime(upcoming.targetMillis, timeZone),
        )
        views.setTextViewText(R.id.prayer_widget_progress_value, "${PrayerScheduleCalculator.toArabicIndic(percent.toString())}٪")
        views.setProgressBar(R.id.prayer_widget_progress_light, 100, percent, false)
        views.setProgressBar(R.id.prayer_widget_progress_dark, 100, percent, false)
        views.setViewVisibility(
            R.id.prayer_widget_progress_light,
            if (isDark) android.view.View.GONE else android.view.View.VISIBLE,
        )
        views.setViewVisibility(
            R.id.prayer_widget_progress_dark,
            if (isDark) android.view.View.VISIBLE else android.view.View.GONE,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val elapsedBase = SystemClock.elapsedRealtime() + upcoming.remainingMillis.coerceAtLeast(0L)
            views.setChronometer(R.id.prayer_widget_countdown, elapsedBase, "%s", true)
            views.setChronometerCountDown(R.id.prayer_widget_countdown, true)
        } else {
            views.setTextViewText(
                R.id.prayer_widget_countdown,
                PrayerScheduleCalculator.formatCountdown(upcoming.remainingMillis),
            )
        }
        views.setOnClickPendingIntent(
            R.id.prayer_widget_root,
            DuljahWidgetIntents.openApp(context, DuljahWidgetIntents.ROUTE_PRAYER, appWidgetId),
        )
        DuljahWidgetTheme.apply(
            views = views,
            isDark = isDark,
            rootId = R.id.prayer_widget_root,
            primaryTextIds = intArrayOf(R.id.prayer_widget_name, R.id.prayer_widget_time, R.id.prayer_widget_countdown),
            mutedTextIds = intArrayOf(
                R.id.prayer_widget_city,
                R.id.prayer_widget_label,
                R.id.prayer_widget_remaining_label,
            ),
            goldTextIds = intArrayOf(R.id.prayer_widget_title, R.id.prayer_widget_progress_value),
        )
        setAdaptiveTextSize(views, options, intArrayOf(R.id.prayer_widget_name, R.id.prayer_widget_time), 20f, 17f)
        setAdaptiveTextSize(views, options, intArrayOf(R.id.prayer_widget_countdown), 26f, 21f)
        scheduleRefresh(context, appWidgetId, upcoming.targetMillis)
        return views
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_REFRESH_AT_PRAYER -> {
                val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (id != AppWidgetManager.INVALID_APPWIDGET_ID) refresh(context, intArrayOf(id))
                else refreshAllPrayerWidgets(context)
            }
            ACTION_TIME_SET,
            ACTION_TIMEZONE_CHANGED,
            ACTION_DATE_CHANGED,
            ACTION_BOOT_COMPLETED,
            ACTION_PACKAGE_REPLACED -> refreshAllPrayerWidgets(context)
            ACTION_CONFIGURATION_CHANGED -> {
                refreshAllPrayerWidgets(context)
                DuljahWidgetRefresh.mushaf(context)
                DuljahWidgetRefresh.tasbih(context)
            }
            else -> super.onReceive(context, intent)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        appWidgetIds.forEach { cancelRefresh(context, it) }
        super.onDeleted(context, appWidgetIds)
    }

    private fun refreshAllPrayerWidgets(context: Context) {
        val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(
            ComponentName(context, PrayerTimesWidgetProvider::class.java),
        )
        refresh(context, ids)
    }

    private fun scheduleRefresh(context: Context, appWidgetId: Int, targetMillis: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val operation = alarmPendingIntent(context, appWidgetId) ?: return
        val triggerAt = targetMillis.coerceAtLeast(System.currentTimeMillis() + 1_000L)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, operation)
    }

    private fun cancelRefresh(context: Context, appWidgetId: Int) {
        val operation = alarmPendingIntent(context, appWidgetId) ?: return
        context.getSystemService(AlarmManager::class.java)?.cancel(operation)
        operation.cancel()
    }

    private fun alarmPendingIntent(context: Context, appWidgetId: Int): PendingIntent? {
        val intent = Intent(context, PrayerTimesWidgetProvider::class.java).apply {
            action = ACTION_REFRESH_AT_PRAYER
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            data = Uri.parse("duljah-widget://prayer-refresh/$appWidgetId")
        }
        return PendingIntent.getBroadcast(
            context,
            appWidgetId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        private const val ACTION_REFRESH_AT_PRAYER = "com.example.widget.action.PRAYER_REFRESH_AT_PRAYER"
        private const val ACTION_TIME_SET = "android.intent.action.TIME_SET"
        private const val ACTION_TIMEZONE_CHANGED = "android.intent.action.TIMEZONE_CHANGED"
        private const val ACTION_DATE_CHANGED = "android.intent.action.DATE_CHANGED"
        private const val ACTION_BOOT_COMPLETED = "android.intent.action.BOOT_COMPLETED"
        private const val ACTION_PACKAGE_REPLACED = "android.intent.action.MY_PACKAGE_REPLACED"
        private const val ACTION_CONFIGURATION_CHANGED = "android.intent.action.CONFIGURATION_CHANGED"
    }
}

internal fun prayerProgressPercent(
    nowMillis: Long,
    settings: DuljahSettings,
    nextPrayer: NextPrayerCountdown,
): Int {
    val timeZone = settings.resolvedTimeZone()
    val today = PrayerScheduleCalculator.calculateForTimestamp(nowMillis, settings, timeZone)
    val orderedPrayers = PrayerType.entries
    val index = orderedPrayers.indexOf(nextPrayer.prayer)
    val previousPrayerMillis = if (nextPrayer.isTomorrow) {
        today.ishaMillis
    } else if (index == 0) {
        val yesterday = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        PrayerScheduleCalculator.calculateForTimestamp(yesterday.timeInMillis, settings, timeZone).ishaMillis
    } else {
        today.timeFor(orderedPrayers[index - 1])
    }
    val interval = (nextPrayer.targetMillis - previousPrayerMillis).coerceAtLeast(1L)
    return (((nowMillis - previousPrayerMillis).toDouble() / interval.toDouble()) * 100.0)
        .roundToInt()
        .coerceIn(0, 100)
}
