package com.expressivenotes.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.expressivenotes.app.ui.AppRoot
import com.expressivenotes.app.ui.theme.ExpressiveNotesTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val openNoteId = intent?.getLongExtra(EXTRA_OPEN_NOTE_ID, -1L) ?: -1L
        setContent {
            ExpressiveNotesTheme {
                AppRoot(initialNoteId = openNoteId)
            }
        }
    }

    companion object {
        /** Extra used by reminder notifications to open a specific note. */
        const val EXTRA_OPEN_NOTE_ID = "extra_open_note_id"
    }
}
