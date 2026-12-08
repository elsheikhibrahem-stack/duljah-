package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.DuljahPreferencesRepository
import com.example.prayer.PrayerScheduleCalculator
import com.example.prayer.PrayerType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val kind = intent.getStringExtra(ReminderScheduler.EXTRA_ALERT_KIND)
            ?: ReminderScheduler.ALERT_KIND_WIRD

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appContext = context.applicationContext
                val repo = DuljahPreferencesRepository(appContext)
                val currentSettings = repo.settingsFlow.first()
                val cityTimeZone = currentSettings.resolvedTimeZone()
                val todayKey = PrayerScheduleCalculator.formatDateKey(
                    millis = System.currentTimeMillis(),
                    timeZone = cityTimeZone,
                )

                if (kind == ReminderScheduler.ALERT_KIND_PRAYER) {
                    val prayerKey = intent.getStringExtra(ReminderScheduler.EXTRA_PRAYER_KEY)
                    val prayer = PrayerType.fromKey(prayerKey)
                    if (prayer != null) {
                        val (shouldNotify, updatedSettings) = repo.tryMarkPrayerSentForDate(prayer, todayKey)
                        if (shouldNotify) {
                            val config = updatedSettings.alertConfigFor(prayer)
                            ReminderScheduler.triggerPrayerAlert(appContext, prayer, config, updatedSettings)
                        }
                        ReminderScheduler.syncAll(appContext, updatedSettings)
                    } else {
                        ReminderScheduler.syncAll(appContext, currentSettings)
                    }
                } else {
                    val slotName = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_SLOT)
                    val slot = ReminderSlot.entries.firstOrNull { it.name == slotName } ?: ReminderSlot.MORNING
                    val (shouldNotify, updatedSettings) = repo.tryMarkReminderSentForDate(slot, todayKey)
                    if (shouldNotify) {
                        val body = ReminderScheduler.bodyForSlot(slot, updatedSettings)
                        ReminderScheduler.showSlotNotification(appContext, slot, body)
                    }
                    ReminderScheduler.syncAll(appContext, updatedSettings)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
