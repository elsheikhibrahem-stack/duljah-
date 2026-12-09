package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.ComponentName
import android.net.Uri
import android.os.Bundle
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.model.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Sends the standard AppWidget update broadcast to one provider. */
object DuljahWidgetRefresh {
    fun prayer(context: Context) = updateProvider(context, PrayerTimesWidgetProvider::class.java)
    fun mushaf(context: Context) = updateProvider(context, MushafProgressWidgetProvider::class.java)
    fun tasbih(context: Context) = updateProvider(context, TasbihWidgetProvider::class.java)

    fun all(context: Context) {
        prayer(context)
        mushaf(context)
        tasbih(context)
    }

    private fun updateProvider(context: Context, provider: Class<out AppWidgetProvider>) {
        val appContext = context.applicationContext
        val ids = AppWidgetManager.getInstance(appContext).getAppWidgetIds(
            ComponentName(appContext, provider),
        )
        if (ids.isEmpty()) return
        appContext.sendBroadcast(
            Intent(appContext, provider)
                .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        )
    }
}

internal object DuljahWidgetIntents {
    const val EXTRA_OPEN_ROUTE = "open_route"
    const val ROUTE_PRAYER = "prayer"
    const val ROUTE_MUSHAF = "mushaf"
    const val ROUTE_TASBIH = "tasbih"

    fun openApp(context: Context, route: String, widgetId: Int): android.app.PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_ROUTE, route)
            data = Uri.parse("duljah-widget://open/$route/$widgetId")
        }
        return android.app.PendingIntent.getActivity(
            context,
            widgetId,
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

internal object DuljahWidgetTheme {
    private val LIGHT_TEXT = 0xFF12382A.toInt()
    private val DARK_TEXT = 0xFFF3EEE3.toInt()
    private val LIGHT_MUTED = 0xFF5D6A63.toInt()
    private val DARK_MUTED = 0xFFA0B1A8.toInt()
    private val LIGHT_GOLD = 0xFF9C7835.toInt()
    private val DARK_GOLD = 0xFFE7C782.toInt()

    fun isDark(context: Context, themeMode: ThemeMode): Boolean = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
    }

    fun apply(
        views: RemoteViews,
        isDark: Boolean,
        rootId: Int,
        primaryTextIds: IntArray,
        mutedTextIds: IntArray = intArrayOf(),
        goldTextIds: IntArray = intArrayOf(),
        highlightedBackgroundIds: IntArray = intArrayOf(),
        resetBackgroundIds: IntArray = intArrayOf(),
    ) {
        val background = if (isDark) R.drawable.widget_card_dark else R.drawable.widget_card_light
        val highlight = if (isDark) R.drawable.widget_highlight_dark else R.drawable.widget_highlight_light
        val reset = if (isDark) R.drawable.widget_reset_dark else R.drawable.widget_reset_light
        val primaryColor = if (isDark) DARK_TEXT else LIGHT_TEXT
        val mutedColor = if (isDark) DARK_MUTED else LIGHT_MUTED
        val goldColor = if (isDark) DARK_GOLD else LIGHT_GOLD
        views.setInt(rootId, "setBackgroundResource", background)
        primaryTextIds.forEach { views.setTextColor(it, primaryColor) }
        mutedTextIds.forEach { views.setTextColor(it, mutedColor) }
        goldTextIds.forEach { views.setTextColor(it, goldColor) }
        highlightedBackgroundIds.forEach { views.setInt(it, "setBackgroundResource", highlight) }
        resetBackgroundIds.forEach { views.setInt(it, "setBackgroundResource", reset) }
    }
}

abstract class DuljahAppWidgetProvider : AppWidgetProvider() {
    protected abstract suspend fun createViews(
        context: Context,
        appWidgetId: Int,
        options: Bundle,
    ): RemoteViews

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        refresh(context, appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        refresh(context, intArrayOf(appWidgetId))
    }

    protected fun refresh(context: Context, widgetIds: IntArray) {
        if (widgetIds.isEmpty()) return
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        widgetScope.launch {
            try {
                val manager = AppWidgetManager.getInstance(appContext)
                widgetIds.forEach { id ->
                    val options = manager.getAppWidgetOptions(id) ?: Bundle()
                    val remoteViews = createViews(appContext, id, options)
                    manager.updateAppWidget(id, remoteViews)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    protected fun currentSize(options: Bundle): Pair<Int, Int> =
        options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180) to
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 140)

    protected fun setAdaptiveTextSize(
        views: RemoteViews,
        options: Bundle,
        viewIds: IntArray,
        regularSizeSp: Float,
        compactSizeSp: Float,
    ) {
        val (width, height) = currentSize(options)
        val size = if (width < 130 || height < 160) compactSizeSp else regularSizeSp
        viewIds.forEach { views.setTextViewTextSize(it, android.util.TypedValue.COMPLEX_UNIT_SP, size) }
    }

    companion object {
        internal val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}
