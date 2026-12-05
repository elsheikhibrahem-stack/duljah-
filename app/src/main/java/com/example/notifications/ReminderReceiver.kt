package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.DuljahPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val slotName = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_SLOT)
        val slot = ReminderSlot.entries.firstOrNull { it.name == slotName } ?: ReminderSlot.MORNING

        ReminderScheduler.showSlotNotification(context, slot)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = DuljahPreferencesRepository(context.applicationContext)
                val settings = repo.settingsFlow.first()
                val shouldReschedule = when (slot) {
                    ReminderSlot.MORNING -> settings.morningEnabled
                    ReminderSlot.EVENING -> settings.eveningEnabled
                    ReminderSlot.NIGHT -> settings.nightEnabled
                }
                if (shouldReschedule) {
                    ReminderScheduler.syncAll(context.applicationContext, settings)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
