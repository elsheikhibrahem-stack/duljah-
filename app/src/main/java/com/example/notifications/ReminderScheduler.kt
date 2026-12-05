package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.DuljahSettings
import java.util.Calendar
import java.util.TimeZone

enum class ReminderSlot(
    val requestCode: Int,
    val sectionIdKey: String,
    val notificationTitle: String,
    val notificationBody: String,
) {
    MORNING(
        requestCode = 1001,
        sectionIdKey = "morning",
        notificationTitle = "الغدوة تناديك",
        notificationBody = "بضع دقائق من أذكار الصباح تكفي لتبدأ بلطف.",
    ),
    EVENING(
        requestCode = 1002,
        sectionIdKey = "evening",
        notificationTitle = "حان وقت الروحة",
        notificationBody = "خذ نفسًا هادئًا واترك للمساء مساحة من الذكر.",
    ),
    NIGHT(
        requestCode = 1003,
        sectionIdKey = "night",
        notificationTitle = "دلجة هادئة",
        notificationBody = "اختم يومك بذكر يسير وسكينة قريبة.",
    ),
}

object ReminderScheduler {
    const val CHANNEL_ID = "duljah_daily_reminders"
    const val EXTRA_REMINDER_SLOT = "extra_reminder_slot"
    private const val DULJAH_ACCENT_COLOR = 0xFFC8A45D.toInt()
    private val TIME_REGEX = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun buildNotification(
        context: Context,
        title: String,
        body: String,
        sectionIdKey: String,
        requestCode: Int,
    ): Notification {
        ensureChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("open_section", sectionIdKey)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_duljah)
            .setColor(DULJAH_ACCENT_COLOR)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()
    }

    fun showSlotNotification(context: Context, slot: ReminderSlot) {
        if (!hasNotificationPermission(context)) return
        val notification = buildNotification(
            context = context,
            title = slot.notificationTitle,
            body = slot.notificationBody,
            sectionIdKey = slot.sectionIdKey,
            requestCode = slot.requestCode,
        )
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(slot.requestCode, notification)
    }

    fun showTestNotification(context: Context): Boolean {
        if (!hasNotificationPermission(context)) return false
        val notification = buildNotification(
            context = context,
            title = "تنبيه تجريبي من دُلْجَة",
            body = "تعمل التنبيهات الآن بشكل سليم وتظهر أيقونة دُلْجَة البيضاء في شريط الهاتف.",
            sectionIdKey = "morning",
            requestCode = 9001,
        )
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(9001, notification)
        return true
    }

    fun parseTimeOrDefault(input: String, fallbackHour: Int, fallbackMinute: Int): Pair<Int, Int> {
        val match = TIME_REGEX.matchEntire(input.trim()) ?: return fallbackHour to fallbackMinute
        val hour = match.groupValues[1].toIntOrNull() ?: fallbackHour
        val minute = match.groupValues[2].toIntOrNull() ?: fallbackMinute
        return hour to minute
    }

    fun syncAll(context: Context, settings: DuljahSettings) {
        ensureChannel(context)
        syncSlot(context, ReminderSlot.MORNING, settings.morningEnabled, settings.morningTime)
        syncSlot(context, ReminderSlot.EVENING, settings.eveningEnabled, settings.eveningTime)
        syncSlot(context, ReminderSlot.NIGHT, settings.nightEnabled, settings.nightTime)
    }

    private fun syncSlot(context: Context, slot: ReminderSlot, enabled: Boolean, time: String) {
        if (!enabled) {
            cancelSlot(context, slot)
            return
        }
        val (fallbackHour, fallbackMinute) = when (slot) {
            ReminderSlot.MORNING -> 6 to 30
            ReminderSlot.EVENING -> 17 to 30
            ReminderSlot.NIGHT -> 22 to 30
        }
        val (hour, minute) = parseTimeOrDefault(time, fallbackHour, fallbackMinute)
        scheduleDaily(context, slot, hour, minute)
    }

    private fun scheduleDaily(context: Context, slot: ReminderSlot, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_SLOT, slot.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            slot.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val now = Calendar.getInstance(TimeZone.getDefault())
        val trigger = Calendar.getInstance(TimeZone.getDefault()).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.cancel(pendingIntent)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    trigger.timeInMillis,
                    pendingIntent,
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    trigger.timeInMillis,
                    pendingIntent,
                )
            }
        } catch (_: SecurityException) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                trigger.timeInMillis,
                pendingIntent,
            )
        }
    }

    private fun cancelSlot(context: Context, slot: ReminderSlot) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_SLOT, slot.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            slot.requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
