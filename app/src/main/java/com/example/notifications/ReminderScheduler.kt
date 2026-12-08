package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.DuljahSettings
import com.example.prayer.PrayerAlertConfig
import com.example.prayer.PrayerAlertMode
import com.example.prayer.PrayerScheduleCalculator
import com.example.prayer.PrayerSoundCatalog
import com.example.prayer.PrayerType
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
        notificationTitle = "حان وقت أذكار الغدوة",
        notificationBody = "مضى الوقت المحدد بعد صلاة الفجر — حان وقت أذكار الغدوة.",
    ),
    EVENING(
        requestCode = 1002,
        sectionIdKey = "evening",
        notificationTitle = "حان وقت أذكار الروحة",
        notificationBody = "مضى الوقت المحدد بعد صلاة العصر — حان وقت أذكار الروحة.",
    ),
    NIGHT(
        requestCode = 1003,
        sectionIdKey = "night",
        notificationTitle = "دلجة هادئة",
        notificationBody = "اختم يومك بذكر يسير وسكينة قريبة.",
    ),
}

enum class ExactAlarmScheduleMode {
    EXACT,
    INEXACT_FALLBACK,
}

object ReminderScheduler {
    const val CHANNEL_ID = "duljah_daily_reminders"
    const val PRAYER_CHANNEL_ID = "duljah_prayer_alerts"
    const val EXTRA_REMINDER_SLOT = "extra_reminder_slot"
    const val EXTRA_ALERT_KIND = "extra_alert_kind"
    const val EXTRA_PRAYER_KEY = "extra_prayer_key"
    const val ALERT_KIND_WIRD = "wird"
    const val ALERT_KIND_PRAYER = "prayer"
    private const val DULJAH_ACCENT_COLOR = 0xFFC8A45D.toInt()
    private val TIME_REGEX = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
            if (manager.getNotificationChannel(PRAYER_CHANNEL_ID) == null) {
                val prayerChannel = NotificationChannel(
                    PRAYER_CHANNEL_ID,
                    context.getString(R.string.prayer_channel_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.prayer_channel_desc)
                    setSound(null, null)
                    enableVibration(true)
                }
                manager.createNotificationChannel(prayerChannel)
            }
        }
        AdhanPlaybackService.ensurePlaybackChannel(context)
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

    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            alarmManager?.canScheduleExactAlarms() == true
        } else {
            true
        }
    }

    fun resolveScheduleMode(canExact: Boolean): ExactAlarmScheduleMode =
        if (canExact) ExactAlarmScheduleMode.EXACT else ExactAlarmScheduleMode.INEXACT_FALLBACK

    fun buildExactAlarmSettingsIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        return Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun bodyForSlot(slot: ReminderSlot, settings: DuljahSettings): String = when (slot) {
        ReminderSlot.MORNING -> {
            val mins = PrayerScheduleCalculator.toArabicIndic(settings.ghadwahOffsetMinutes.toString())
            "مضت $mins دقيقة على صلاة الفجر في ${settings.cityName} — حان الآن وقت أذكار الغدوة."
        }
        ReminderSlot.EVENING -> {
            val mins = PrayerScheduleCalculator.toArabicIndic(settings.rawhahOffsetMinutes.toString())
            "مضت $mins دقيقة على صلاة العصر في ${settings.cityName} — حان الآن وقت أذكار الروحة."
        }
        ReminderSlot.NIGHT -> slot.notificationBody
    }

    fun titleForPrayer(prayer: PrayerType): String = "حان الآن موعد صلاة ${prayer.arabicName}"

    fun bodyForPrayer(prayer: PrayerType, settings: DuljahSettings, scheduledTimeLabel: String): String {
        return "صلاة ${prayer.arabicName} في ${settings.cityName} ($scheduledTimeLabel) · تقبّل الله طاعتكم."
    }

    fun buildNotification(
        context: Context,
        title: String,
        body: String,
        sectionIdKey: String?,
        requestCode: Int,
        channelId: String = CHANNEL_ID,
    ): Notification {
        ensureChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (!sectionIdKey.isNullOrBlank()) {
                putExtra("open_section", sectionIdKey)
            }
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val largeLogo = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.ic_duljah_logo)
        }.getOrNull()

        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_duljah)
            .apply {
                if (largeLogo != null) {
                    setLargeIcon(largeLogo)
                }
            }
            .setColor(DULJAH_ACCENT_COLOR)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()
    }

    fun showSlotNotification(
        context: Context,
        slot: ReminderSlot,
        customBody: String? = null,
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        val notification = buildNotification(
            context = context,
            title = slot.notificationTitle,
            body = customBody ?: slot.notificationBody,
            sectionIdKey = slot.sectionIdKey,
            requestCode = slot.requestCode,
            channelId = CHANNEL_ID,
        )
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(slot.requestCode, notification)
        return true
    }

    fun triggerPrayerAlert(
        context: Context,
        prayer: PrayerType,
        config: PrayerAlertConfig,
        settings: DuljahSettings,
    ) {
        if (config.mode == PrayerAlertMode.SILENT) return

        val cityTz = settings.resolvedTimeZone()
        val nowMillis = System.currentTimeMillis()
        val schedule = PrayerScheduleCalculator.calculateForTimestamp(nowMillis, settings, cityTz)
        val timeLabel = PrayerScheduleCalculator.formatClockTime(
            millis = schedule.timeFor(prayer),
            timeZone = cityTz,
        )
        val title = titleForPrayer(prayer)
        val body = bodyForPrayer(prayer, settings, timeLabel)

        when (config.mode) {
            PrayerAlertMode.ADHAN -> {
                val soundId = PrayerSoundCatalog.resolveAdhanIdForPrayer(prayer, config.adhanSoundId)
                val startedFgs = AdhanPlaybackService.startPlayback(
                    context = context,
                    soundId = soundId,
                    title = title,
                    body = body,
                    isShortAlert = false,
                )
                if (!startedFgs && hasNotificationPermission(context)) {
                    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    manager.notify(
                        prayer.requestCode,
                        buildNotification(context, title, body, null, prayer.requestCode, PRAYER_CHANNEL_ID),
                    )
                    playAlertSound(context)
                }
            }
            PrayerAlertMode.SHORT_ALERT -> {
                val soundId = PrayerSoundCatalog.resolveAlertId(config.alertSoundId)
                val startedFgs = AdhanPlaybackService.startPlayback(
                    context = context,
                    soundId = soundId,
                    title = title,
                    body = body,
                    isShortAlert = true,
                )
                if (!startedFgs && hasNotificationPermission(context)) {
                    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    manager.notify(
                        prayer.requestCode,
                        buildNotification(context, title, body, null, prayer.requestCode, PRAYER_CHANNEL_ID),
                    )
                    playAlertSound(context)
                }
            }
            PrayerAlertMode.VIBRATE -> {
                vibrateOnce(context)
                if (hasNotificationPermission(context)) {
                    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    manager.notify(
                        prayer.requestCode,
                        buildNotification(context, title, body, null, prayer.requestCode, PRAYER_CHANNEL_ID),
                    )
                }
            }
            PrayerAlertMode.SILENT -> Unit
        }
    }

    @SuppressLint("MissingPermission")
    private fun vibrateOnce(context: Context) {
        try {
            val pattern = longArrayOf(0L, 350L, 200L, 350L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(pattern, -1)
                }
            }
        } catch (_: Throwable) {
            // Safe no-op
        }
    }

    fun playAlertSound(context: Context) {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) ?: return
            val ringtone = RingtoneManager.getRingtone(context, uri) ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            }
            ringtone.play()
        } catch (_: Throwable) {
            // Safe no-op on headless/muted environments
        }
    }

    fun parseTimeOrDefault(input: String, fallbackHour: Int, fallbackMinute: Int): Pair<Int, Int> {
        val match = TIME_REGEX.matchEntire(input.trim()) ?: return fallbackHour to fallbackMinute
        val hour = match.groupValues[1].toIntOrNull() ?: fallbackHour
        val minute = match.groupValues[2].toIntOrNull() ?: fallbackMinute
        return hour to minute
    }

    fun syncAll(context: Context, settings: DuljahSettings) {
        ensureChannel(context)
        val nowMillis = System.currentTimeMillis()
        // 1. Ghadwah, Rawhah & Night wird reminders
        syncCalculatedSlot(context, ReminderSlot.MORNING, settings.morningEnabled, nowMillis, settings)
        syncCalculatedSlot(context, ReminderSlot.EVENING, settings.eveningEnabled, nowMillis, settings)
        syncFixedNightSlot(context, settings.nightEnabled, settings.nightTime)

        // 2. Five obligatory prayers ONLY (Sunrise is intentionally never scheduled)
        for (prayer in PrayerType.entries) {
            syncPrayer(context, prayer, nowMillis, settings)
        }
    }

    private fun syncPrayer(
        context: Context,
        prayer: PrayerType,
        nowMillis: Long,
        settings: DuljahSettings,
    ) {
        val config = settings.alertConfigFor(prayer)
        if (config.mode == PrayerAlertMode.SILENT) {
            cancelPrayer(context, prayer)
            return
        }
        val triggerMillis = PrayerScheduleCalculator.nextTriggerMillisForPrayer(
            nowMillis = nowMillis,
            prayer = prayer,
            settings = settings,
        )
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_ALERT_KIND, ALERT_KIND_PRAYER)
            putExtra(EXTRA_PRAYER_KEY, prayer.key)
        }
        scheduleBroadcastAtMillis(context, prayer.requestCode, intent, triggerMillis)
    }

    private fun cancelPrayer(context: Context, prayer: PrayerType) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_ALERT_KIND, ALERT_KIND_PRAYER)
            putExtra(EXTRA_PRAYER_KEY, prayer.key)
        }
        cancelBroadcast(context, prayer.requestCode, intent)
    }

    private fun syncCalculatedSlot(
        context: Context,
        slot: ReminderSlot,
        enabled: Boolean,
        nowMillis: Long,
        settings: DuljahSettings,
    ) {
        if (!enabled) {
            cancelSlot(context, slot)
            return
        }
        val triggerMillis = PrayerScheduleCalculator.nextTriggerMillisForSlot(
            nowMillis = nowMillis,
            slot = slot,
            settings = settings,
        )
        scheduleSlotAtMillis(context, slot, triggerMillis)
    }

    private fun syncFixedNightSlot(context: Context, enabled: Boolean, time: String) {
        if (!enabled) {
            cancelSlot(context, ReminderSlot.NIGHT)
            return
        }
        val (hour, minute) = parseTimeOrDefault(time, 22, 30)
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
        scheduleSlotAtMillis(context, ReminderSlot.NIGHT, trigger.timeInMillis)
    }

    private fun scheduleSlotAtMillis(context: Context, slot: ReminderSlot, triggerMillis: Long) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_ALERT_KIND, ALERT_KIND_WIRD)
            putExtra(EXTRA_REMINDER_SLOT, slot.name)
        }
        scheduleBroadcastAtMillis(context, slot.requestCode, intent, triggerMillis)
    }

    private fun scheduleBroadcastAtMillis(
        context: Context,
        requestCode: Int,
        intent: Intent,
        triggerMillis: Long,
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        alarmManager.cancel(pendingIntent)
        val useExact = canScheduleExactAlarms(context)
        try {
            if (useExact) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent,
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent,
                    )
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent,
                    )
                } else {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent,
                    )
                }
            }
        } catch (_: SecurityException) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent,
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent,
                )
            }
        }
    }

    private fun cancelSlot(context: Context, slot: ReminderSlot) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_ALERT_KIND, ALERT_KIND_WIRD)
            putExtra(EXTRA_REMINDER_SLOT, slot.name)
        }
        cancelBroadcast(context, slot.requestCode, intent)
    }

    private fun cancelBroadcast(context: Context, requestCode: Int, intent: Intent) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
