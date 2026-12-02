package com.expressivenotes.app.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.expressivenotes.app.MainActivity
import com.expressivenotes.app.R
import com.expressivenotes.app.data.Note
import com.expressivenotes.app.data.NotesDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * Fires when a note alarm goes off: posts a high-priority notification that
 * opens the note, with "Snooze 1 hour" and "Done" actions.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getLongExtra(EXTRA_NOTE_ID, -1L)
        if (noteId <= 0L) return
        val action = intent.action ?: ""

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = NotesDatabase.get(context).noteDao()
                when (action) {
                    ACTION_SNOOZE -> {
                        val newTime = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)
                        dao.setReminder(noteId, newTime, System.currentTimeMillis())
                        ReminderScheduler.schedule(context, noteId, newTime)
                    }
                    ACTION_DONE -> {
                        dao.setReminder(noteId, 0L, System.currentTimeMillis())
                        ReminderScheduler.cancel(context, noteId)
                    }
                    else -> notifyForNote(context, noteId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun notifyForNote(context: Context, noteId: Long) {
        val dao = NotesDatabase.get(context).noteDao()
        val note = dao.getById(noteId) ?: return
        if (note.trashed || note.archived || note.reminderAt <= 0L) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        createChannel(context)

        val openIntent = Intent(context, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_OPEN_NOTE_ID, noteId)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val openPending = PendingIntent.getActivity(
            context,
            noteId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val snoozePending = PendingIntent.getBroadcast(
            context,
            noteId.toInt(),
            Intent(context, ReminderReceiver::class.java)
                .setAction(ACTION_SNOOZE)
                .putExtra(EXTRA_NOTE_ID, noteId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val donePending = PendingIntent.getBroadcast(
            context,
            (noteId + 1_000_000L).toInt(),
            Intent(context, ReminderReceiver::class.java)
                .setAction(ACTION_DONE)
                .putExtra(EXTRA_NOTE_ID, noteId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val body = note.content.ifBlank {
            if (note.type == Note.TYPE_LIST) "Checklist" else ""
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(note.title.ifBlank { "Reminder" })
            .setContentText(body.ifBlank { "You set a reminder for this note" })
            .setStyle(NotificationCompat.BigTextStyle().bigText(body.ifBlank { "You set a reminder for this note" }))
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .addAction(0, "Snooze 1 hour", snoozePending)
            .addAction(0, "Done", donePending)
            .build()

        NotificationManagerCompat.from(context).notify(noteId.toInt(), notification)
    }

    private fun createChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Note reminders",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Alarms you linked to notes"
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val EXTRA_NOTE_ID = "extra_note_id"
        const val ACTION_SNOOZE = "com.expressivenotes.app.action.SNOOZE"
        const val ACTION_DONE = "com.expressivenotes.app.action.DONE"

        private const val CHANNEL_ID = "note_reminders"
    }
}
