package com.expressivenotes.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.expressivenotes.app.ui.drawing.DrawingScreen
import com.expressivenotes.app.ui.editor.EditorScreen
import com.expressivenotes.app.ui.home.HomeScreen
import com.expressivenotes.app.ui.reorder.ReorderScreen

/** Navigation destinations, ordered by "depth" for directional transitions. */
private enum class Dest(val depth: Int) {
    HOME(0),
    REORDER(1),
    DRAWING(2),
    EDITOR(2),
}

/** Sentinel values for closed screens. */
private const val CLOSED_NOTE = -1L

/**
 * App navigation: home (list), note editor, drawing pad and manual reorder
 * screen, with expressive slide + fade transitions (the expressive motion
 * scheme drives the springs).
 */
@Composable
fun AppRoot(
    initialNoteId: Long = CLOSED_NOTE,
    viewModel: HomeViewModel = viewModel(),
) {
    var editorNoteId by rememberSaveable { mutableLongStateOf(initialNoteId) }
    var editorAutoRecord by rememberSaveable { mutableStateOf(false) }
    var drawingNoteId by rememberSaveable { mutableLongStateOf(CLOSED_NOTE) }
    var drawingFromEditor by rememberSaveable { mutableStateOf(false) }
    var reorderOpen by rememberSaveable { mutableStateOf(false) }

    val dest = when {
        drawingNoteId != CLOSED_NOTE -> Dest.DRAWING
        editorNoteId != CLOSED_NOTE -> Dest.EDITOR
        reorderOpen -> Dest.REORDER
        else -> Dest.HOME
    }

    AnimatedContent(
        targetState = dest,
        transitionSpec = {
            if (targetState.depth >= initialState.depth) {
                // Pushing deeper: the new screen slides in from the right.
                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 4 } + fadeOut())
            } else {
                // Popping back: the screen slides back in from the left.
                (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                    (slideOutHorizontally { it / 3 } + fadeOut())
            }
        },
        label = "navigation",
    ) { current ->
        when (current) {
            Dest.HOME -> HomeScreen(
                viewModel = viewModel,
                onOpenEditor = { noteId, autoRecord ->
                    editorAutoRecord = autoRecord
                    editorNoteId = noteId
                },
                onOpenDrawing = { noteId ->
                    drawingFromEditor = false
                    drawingNoteId = noteId
                },
                onOpenReorder = { reorderOpen = true },
            )
            Dest.EDITOR -> EditorScreen(
                viewModel = viewModel(
                    key = "editor-$editorNoteId",
                    factory = com.expressivenotes.app.ui.editor.EditorViewModel.Factory(
                        editorNoteId,
                        editorAutoRecord,
                    ),
                ),
                autoRecord = editorAutoRecord,
                onDone = { editorNoteId = CLOSED_NOTE },
                onOpenDrawing = {
                    drawingFromEditor = true
                    drawingNoteId = editorNoteId
                },
            )
            Dest.DRAWING -> DrawingScreen(
                noteId = drawingNoteId,
                onDone = { drawingNoteId = CLOSED_NOTE },
            )
            Dest.REORDER -> ReorderScreen(
                viewModel = viewModel,
                onDone = { reorderOpen = false },
            )
        }
    }
}
