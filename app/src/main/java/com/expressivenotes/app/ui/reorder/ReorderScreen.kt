@file:OptIn(ExperimentalFoundationApi::class)

package com.expressivenotes.app.ui.reorder

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import com.expressivenotes.app.data.Note
import com.expressivenotes.app.ui.HomeViewModel
import com.expressivenotes.app.ui.noteColors
import kotlinx.coroutines.launch

/**
 * Manual sort editor: long-press the drag handle and drag rows to define the
 * custom order used by the "Manual" sort mode on the home screen. Pinned
 * notes always appear above the manual order and are not draggable here.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReorderScreen(
    viewModel: HomeViewModel,
    onDone: () -> Unit,
) {
    val activeNotes by viewModel.activeNotes.collectAsState()
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val order = remember(activeNotes) { mutableStateListOf<Note>() }
    var draggingId by remember { mutableStateOf<Long?>(null) }
    val dragOffset = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(activeNotes) {
        order.clear()
        order.addAll(activeNotes.filter { !it.pinned })
    }

    fun persistOrder() {
        scope.launch {
            viewModel.updateSortOrder(
                order.mapIndexed { index, note -> note.id to index.toLong() },
            )
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Reorder notes") },
            navigationIcon = {
                IconButton(onClick = {
                    persistOrder()
                    onDone()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to notes")
                }
            },
        )

        Text(
            text = "Hold the handle and drag to rearrange. Pinned notes always stay on top.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val pinnedNotes = activeNotes.filter { it.pinned }
            if (pinnedNotes.isNotEmpty()) {
                items(pinnedNotes, key = { "pinned-${it.id}" }) { note ->
                    ReorderRow(note = note, draggable = false)
                }
            }
            items(order, key = { it.id }) { note ->
                val isDragging = draggingId == note.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            translationY = if (isDragging) dragOffset.floatValue else 0f
                        },
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDragging) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .pointerInput(note.id) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = { _ ->
                                            draggingId = note.id
                                            dragOffset.floatValue = 0f
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            val id = draggingId
                                            if (id != null) {
                                                val currentIdx = order
                                                    .indexOfFirst { it.id == id }
                                                if (currentIdx >= 0) {
                                                    dragOffset.floatValue += amount.y
                                                    val info = listState.layoutInfo
                                                        .visibleItemsInfo
                                                        .firstOrNull {
                                                            (it.key as? Long) == id
                                                        }
                                                    if (info != null) {
                                                        val start =
                                                            info.offset + dragOffset.floatValue
                                                        val end = start + info.size
                                                        val hovered = listState.layoutInfo
                                                            .visibleItemsInfo
                                                            .firstOrNull { other ->
                                                                val otherId = other.key as? Long
                                                                otherId != id &&
                                                                    otherId != null &&
                                                                    order.any { it.id == otherId } &&
                                                                    (other.offset + other.size / 2f) > start &&
                                                                    (other.offset + other.size / 2f) < end
                                                            }
                                                        if (hovered != null) {
                                                            val targetId = hovered.key as Long
                                                            val targetIdx = order
                                                                .indexOfFirst { it.id == targetId }
                                                            if (targetIdx >= 0) {
                                                                val moved = order.removeAt(currentIdx)
                                                                order.add(targetIdx, moved)
                                                                dragOffset.floatValue +=
                                                                    info.size *
                                                                        (currentIdx - targetIdx)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            draggingId = null
                                            dragOffset.floatValue = 0f
                                            persistOrder()
                                        },
                                        onDragCancel = {
                                            draggingId = null
                                            dragOffset.floatValue = 0f
                                        },
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Filled.DragHandle,
                                contentDescription = "Drag to reorder",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        val (container, _) = noteColors(note.colorIndex)
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(
                                    container,
                                    RoundedCornerShape(4.dp),
                                ),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = note.title.ifBlank { "Untitled" },
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                        )
                        if (note.type == 1) {
                            Text(
                                text = "List",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Static row used for pinned notes (they keep their top position). */
@Composable
private fun ReorderRow(note: Note, draggable: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.width(40.dp))
            Icon(
                Icons.Filled.PushPin,
                contentDescription = "Pinned",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = note.title.ifBlank { "Untitled" },
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
