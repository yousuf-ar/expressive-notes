package com.expressivenotes.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.expressivenotes.app.ui.editor.NoteEditorScreen
import com.expressivenotes.app.ui.notes.NotesListScreen

/** Sentinel id used when composing a brand-new note. */
private const val NEW_NOTE_ID = -1L

/**
 * Two-screen app: notes list and note editor, with expressive slide + fade
 * transitions between them (the expressive motion scheme makes the springs).
 */
@Composable
fun AppRoot(viewModel: NotesViewModel = viewModel()) {
    var editingNoteId by rememberSaveable { mutableStateOf<Long?>(null) }

    AnimatedContent(
        targetState = editingNoteId,
        transitionSpec = {
            if (targetState != null) {
                // Pushing into the editor: it slides in from the right.
                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 4 } + fadeOut())
            } else {
                // Returning to the list: it slides back in from the left.
                (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                    (slideOutHorizontally { it / 3 } + fadeOut())
            }
        },
        label = "navigation",
    ) { noteId ->
        if (noteId == null) {
            NotesListScreen(
                viewModel = viewModel,
                onNoteClick = { editingNoteId = it.id },
                onNewNote = { editingNoteId = NEW_NOTE_ID },
            )
        } else {
            NoteEditorScreen(
                viewModel = viewModel,
                noteId = noteId.takeIf { it != NEW_NOTE_ID },
                onDone = { editingNoteId = null },
            )
        }
    }
}
