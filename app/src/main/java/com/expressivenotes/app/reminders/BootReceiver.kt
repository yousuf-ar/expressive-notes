package com.expressivenotes.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.expressivenotes.app.data.NotesDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Re-arms all future note alarms after the device reboots (alarms do not
 * survive a restart).
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = NotesDatabase.get(context).noteDao()
                val now = System.currentTimeMillis()
                dao.getUpcomingReminders(now).forEach { note ->
                    ReminderScheduler.schedule(context, note.id, note.reminderAt)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
