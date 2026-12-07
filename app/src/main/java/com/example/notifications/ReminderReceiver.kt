package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.DuljahPreferencesRepository
import com.example.prayer.PrayerScheduleCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val slotName = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_SLOT)
        val slot = ReminderSlot.entries.firstOrNull { it.name == slotName } ?: ReminderSlot.MORNING

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appContext = context.applicationContext
                val repo = DuljahPreferencesRepository(appContext)
                val todayKey = PrayerScheduleCalculator.formatDateKey(System.currentTimeMillis())

                val (shouldNotify, updatedSettings) = repo.tryMarkReminderSentForDate(slot, todayKey)
                if (shouldNotify) {
                    val body = ReminderScheduler.bodyForSlot(slot, updatedSettings)
                    ReminderScheduler.showSlotNotification(appContext, slot, body)
                }
                ReminderScheduler.syncAll(appContext, updatedSettings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
