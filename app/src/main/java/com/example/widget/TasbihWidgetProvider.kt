package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.RemoteViews
import com.example.R
import com.example.data.DuljahPreferencesRepository
import com.example.ui.viewmodel.DuljahViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TasbihWidgetProvider : DuljahAppWidgetProvider() {
    override suspend fun createViews(context: Context, appWidgetId: Int, options: Bundle): RemoteViews {
        val preferences = DuljahPreferencesRepository(context)
        val settings = preferences.settingsFlow.first()
        val tasbih = preferences.tasbihStateFlow.first()
        val isDark = DuljahWidgetTheme.isDark(context, settings.themeMode)
        val views = RemoteViews(context.packageName, R.layout.widget_tasbih)

        views.setTextViewText(R.id.tasbih_widget_phrase, tasbih.phrase)
        views.setTextViewText(
            R.id.tasbih_widget_count,
            com.example.prayer.PrayerScheduleCalculator.toArabicIndic(tasbih.currentCount.toString()),
        )
        views.setTextViewText(
            R.id.tasbih_widget_rounds,
            "الجولات ${com.example.prayer.PrayerScheduleCalculator.toArabicIndic(tasbih.rounds.toString())}",
        )
        views.setOnClickPendingIntent(
            R.id.tasbih_widget_root,
            DuljahWidgetIntents.openApp(context, DuljahWidgetIntents.ROUTE_TASBIH, appWidgetId),
        )
        views.setOnClickPendingIntent(R.id.tasbih_widget_count, incrementPendingIntent(context, appWidgetId))
        views.setOnClickPendingIntent(R.id.tasbih_widget_reset, resetPendingIntent(context, appWidgetId))
        DuljahWidgetTheme.apply(
            views = views,
            isDark = isDark,
            rootId = R.id.tasbih_widget_root,
            primaryTextIds = intArrayOf(R.id.tasbih_widget_count, R.id.tasbih_widget_phrase),
            mutedTextIds = intArrayOf(R.id.tasbih_widget_rounds, R.id.tasbih_widget_hint),
            goldTextIds = intArrayOf(R.id.tasbih_widget_title, R.id.tasbih_widget_reset),
            highlightedBackgroundIds = intArrayOf(R.id.tasbih_widget_count_surface),
            resetBackgroundIds = intArrayOf(R.id.tasbih_widget_reset),
        )
        setAdaptiveTextSize(views, options, intArrayOf(R.id.tasbih_widget_count), 42f, 36f)
        setAdaptiveTextSize(views, options, intArrayOf(R.id.tasbih_widget_phrase), 16f, 14f)
        return views
    }

    private fun incrementPendingIntent(context: Context, appWidgetId: Int): PendingIntent {
        val intent = Intent(context, TasbihIncrementReceiver::class.java).apply {
            action = TasbihIncrementReceiver.ACTION_INCREMENT
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            data = Uri.parse("duljah-widget://tasbih-increment/$appWidgetId")
        }
        return PendingIntent.getBroadcast(
            context,
            appWidgetId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun resetPendingIntent(context: Context, appWidgetId: Int): PendingIntent {
        val intent = Intent(context, TasbihResetConfirmationActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            data = Uri.parse("duljah-widget://tasbih-reset-confirm/$appWidgetId")
        }
        return PendingIntent.getActivity(
            context,
            appWidgetId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

}

class TasbihIncrementReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_INCREMENT) return
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        DuljahAppWidgetProvider.widgetScope.launch {
            try {
                DuljahPreferencesRepository(appContext).tapTasbih(DuljahViewModel.FREE_TASBIH_ID)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_INCREMENT = "com.example.widget.action.TASBIH_INCREMENT"
    }
}
