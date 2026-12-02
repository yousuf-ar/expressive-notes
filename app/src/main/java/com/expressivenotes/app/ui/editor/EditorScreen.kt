@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)

package com.expressivenotes.app.ui.editor

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmAdd
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.core.content.ContextCompat
import com.expressivenotes.app.data.Attachment
import com.expressivenotes.app.data.Attachments
import com.expressivenotes.app.data.Note
import com.expressivenotes.app.data.Tag
import com.expressivenotes.app.ui.components.ColorPickerContent
import com.expressivenotes.app.ui.components.ConfirmDialog
import com.expressivenotes.app.ui.components.TagPickerContent
import com.expressivenotes.app.ui.components.formatDateTime
import com.expressivenotes.app.ui.components.formatDuration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import android.graphics.BitmapFactory

/**
 * The note editor: title, body text or checklist, voice recordings, drawings,
 * reminder, tags and color — with the expressive floating action toolbar at
 * the bottom. Notes save automatically when the editor is left.
 */
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    autoRecord: Boolean,
    onDone: () -> Unit,
    onOpenDrawing: () -> Unit,
) {
    val loaded by viewModel.loaded
    val title by viewModel.title
    val content by viewModel.content
    val type by viewModel.type
    val colorIndex by viewModel.colorIndex
    val pinned by viewModel.pinned
    val reminderAt by viewModel.reminderAt
    val allTags by viewModel.allTags.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val archivedNow by viewModel.isArchived

    var recordingOpen by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var pendingFile by remember { mutableStateOf<File?>(null) }
    var autoRecordHandled by remember { mutableStateOf(false) }

    var colorSheetOpen by remember { mutableStateOf(false) }
    var tagSheetOpen by remember { mutableStateOf(false) }
    var reminderSheetOpen by remember { mutableStateOf(false) }
    var tagToDelete by remember { mutableStateOf<Tag?>(null) }
    var editorMenuOpen by remember { mutableStateOf(false) }
    var showExactAlarmDialog by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) {
            scope.launch {
                snackbarHostState.showSnackbar("Enable notifications to receive reminders")
            }
        }
    }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startRecording(
                context,
                onStarted = { rec, file ->
                    recorder = rec
                    pendingFile = file
                    isRecording = true
                    elapsedSeconds = 0
                },
                onFailed = {
                    recordingOpen = false
                    scope.launch { snackbarHostState.showSnackbar("Couldn't start recording") }
                },
            )
        } else {
            recordingOpen = false
        }
    }

    fun startRecordingHere() {
        startRecording(
            context,
            onStarted = { rec, file ->
                recorder = rec
                pendingFile = file
                isRecording = true
                elapsedSeconds = 0
            },
            onFailed = {
                recordingOpen = false
                scope.launch { snackbarHostState.showSnackbar("Couldn't start recording") }
            },
        )
    }

    fun beginRecording() {
        recordingOpen = true
        if (
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            startRecordingHere()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun stopRecording(save: Boolean) {
        val rec = recorder
        recorder = null
        isRecording = false
        val file = pendingFile
        pendingFile = null
        if (rec != null && file != null) {
            val stopped = runCatching { rec.stop() }.isSuccess
            runCatching { rec.release() }
            if (save && stopped && file.length() > 0L) {
                viewModel.addAudioRecording(file.name, elapsedSeconds * 1000L)
            } else {
                file.delete()
            }
        } else {
            file?.delete()
        }
        recordingOpen = false
    }

    // If the user leaves while recording, stop and drop the in-flight file.
    DisposableEffect(Unit) {
        onDispose {
            val rec = recorder
            recorder = null
            isRecording = false
            if (rec != null) {
                runCatching { rec.stop() }
                runCatching { rec.release() }
            }
            pendingFile?.delete()
            pendingFile = null
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1_000)
            elapsedSeconds += 1
        }
    }

    LaunchedEffect(loaded, autoRecord) {
        if (loaded && autoRecord && !autoRecordHandled) {
            autoRecordHandled = true
            beginRecording()
        }
    }

    fun requestNotificationPermissionIfNeeded() {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                showExactAlarmDialog = true
            }
        }
    }

    BackHandler { viewModel.persist(); onDone() }

    // Re-sync attachments when returning from the drawing screen.
    LaunchedEffect(Unit) { viewModel.reloadAttachments() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.noteId == 0L) "New note" else "Edit note") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.persist(); onDone() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to notes")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.pinned.value = !pinned }) {
                        Icon(
                            if (pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (pinned) "Unpin note" else "Pin note",
                        )
                    }
                    IconButton(onClick = { reminderSheetOpen = true }) {
                        Icon(
                            if (reminderAt > 0L) Icons.Filled.AlarmOn else Icons.Filled.AlarmAdd,
                            contentDescription = "Set reminder",
                        )
                    }
                    IconButton(onClick = viewModel::switchType) {
                        Icon(
                            if (type == Note.TYPE_LIST) Icons.Filled.Notes else Icons.Filled.Checklist,
                            contentDescription = if (type == Note.TYPE_LIST) "Convert to text note" else "Convert to checklist",
                        )
                    }
                    IconButton(onClick = { viewModel.archiveAndClose(); onDone() }) {
                        Icon(
                            if (archivedNow) Icons.Filled.Unarchive else Icons.Filled.Archive,
                            contentDescription = if (archivedNow) "Unarchive note" else "Archive note",
                        )
                    }
                    IconButton(onClick = { viewModel.trashAndClose(); onDone() }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Move to trash")
                    }
                    IconButton(onClick = { editorMenuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(
                        expanded = editorMenuOpen,
                        onDismissRequest = { editorMenuOpen = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Share") },
                            leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                            onClick = {
                                editorMenuOpen = false
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    this.type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, viewModel.buildShareText())
                                }
                                context.startActivity(Intent.createChooser(send, "Share note"))
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Duplicate") },
                            leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null) },
                            onClick = {
                                editorMenuOpen = false
                                scope.launch {
                                    viewModel.duplicate()
                                    onDone()
                                }
                            },
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
        ) {
            if (!loaded) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingIndicator()
                }
            } else {
                Column(Modifier.weight(1f)) {
                    TextField(
                        value = title,
                        onValueChange = { viewModel.title.value = it },
                        placeholder = {
                            Text(
                                "Title",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                        },
                        textStyle = MaterialTheme.typography.headlineMedium,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (type == Note.TYPE_TEXT) {
                        TextField(
                            value = content,
                            onValueChange = { viewModel.content.value = it },
                            placeholder = {
                                Text(
                                    "Start writing…",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                )
                            },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                    } else {
                        ChecklistEditor(
                            items = viewModel.items,
                            onTextChange = viewModel::updateItemText,
                            onToggle = viewModel::toggleItemChecked,
                            onRemove = viewModel::removeItem,
                            onAdd = viewModel::addItem,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                    }

                    AttachmentsSection(
                        attachments = viewModel.attachments,
                        fileFor = viewModel::audioFile,
                        onDelete = viewModel::deleteAttachment,
                    )

                    if (reminderAt > 0L) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Filled.Alarm,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = formatDateTime(reminderAt),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = viewModel::clearReminder) {
                                Icon(Icons.Filled.AlarmOff, contentDescription = "Clear reminder")
                            }
                        }
                    }

                    if (viewModel.assignedTags.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            viewModel.assignedTags.forEach { tag ->
                                AssistChip(
                                    onClick = { tagSheetOpen = true },
                                    label = { Text(tag.name) },
                                )
                            }
                        }
                    }
                }

                if (recordingOpen) {
                    RecordingPanel(
                        isRecording = isRecording,
                        elapsedSeconds = elapsedSeconds,
                        onStart = { beginRecording() },
                        onStop = ::stopRecording,
                    )
                }

                HorizontalFloatingToolbar(
                    expanded = true,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 8.dp, bottom = 12.dp),
                    floatingActionButton = {
                        FloatingToolbarDefaults.VibrantFloatingActionButton(
                            onClick = { viewModel.persist(); onDone() },
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = "Save note")
                        }
                    },
                ) {
                    IconButton(onClick = { if (!isRecording) beginRecording() }) {
                        Icon(Icons.Filled.Mic, contentDescription = "Record voice note")
                    }
                    IconButton(onClick = onOpenDrawing) {
                        Icon(Icons.Filled.Brush, contentDescription = "Add drawing")
                    }
                    IconButton(onClick = viewModel::switchType) {
                        Icon(Icons.Filled.Checklist, contentDescription = "Toggle checklist")
                    }
                    IconButton(onClick = { colorSheetOpen = true }) {
                        Icon(Icons.Filled.Palette, contentDescription = "Note color")
                    }
                    IconButton(onClick = { tagSheetOpen = true }) {
                        Icon(Icons.Filled.Label, contentDescription = "Tags")
                    }
                }
            }
        }
    }

    // ------------------------------------------------------ sheets & dialogs

    if (colorSheetOpen) {
        ModalBottomSheet(onDismissRequest = { colorSheetOpen = false }) {
            Text(
                text = "Note color",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            ColorPickerContent(
                selected = colorIndex,
                onSelect = { viewModel.colorIndex.value = it },
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (tagSheetOpen) {
        ModalBottomSheet(onDismissRequest = { tagSheetOpen = false }) {
            TagPickerContent(
                tags = allTags,
                assignedIds = viewModel.assignedTags.map { it.id }.toSet(),
                onToggle = viewModel::toggleTag,
                onCreate = { name ->
                    scope.launch {
                        val tagId = viewModel.createTag(name)
                        viewModel.toggleTag(tagId)
                    }
                },
                onDelete = { tagToDelete = it },
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (reminderSheetOpen) {
        ReminderSheet(
            current = reminderAt,
            onSave = { millis ->
                viewModel.setReminder(millis)
                requestNotificationPermissionIfNeeded()
                checkExactAlarmPermission()
                reminderSheetOpen = false
            },
            onClear = {
                viewModel.clearReminder()
                reminderSheetOpen = false
            },
            onDismiss = { reminderSheetOpen = false },
        )
    }

    tagToDelete?.let { tag ->
        ConfirmDialog(
            title = "Delete \"${tag.name}\"?",
            text = "The tag is removed from all notes. Notes themselves stay.",
            confirmLabel = "Delete",
            onConfirm = { viewModel.deleteTag(tag) },
            onDismiss = { tagToDelete = null },
        )
    }

    if (showExactAlarmDialog) {
        AlertDialog(
            onDismissRequest = { showExactAlarmDialog = false },
            title = { Text("Allow exact alarms?") },
            text = {
                Text(
                    "For reliable reminders, allow Exact alarms for Expressive Notes " +
                        "in system settings. Without it, reminders may fire a few minutes late.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExactAlarmDialog = false
                    runCatching {
                        context.startActivity(
                            Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                .setData(android.net.Uri.parse("package:${context.packageName}")),
                        )
                    }
                }) { Text("Open settings") }
            },
            dismissButton = {
                TextButton(onClick = { showExactAlarmDialog = false }) { Text("Not now") }
            },
        )
    }
}

/** Configures and starts a MediaRecorder session; called on the main thread. */
private fun startRecording(
    context: android.content.Context,
    onStarted: (MediaRecorder, File) -> Unit,
    onFailed: () -> Unit,
) {
    val file = Attachments.newAudioFile(context)
    val rec: MediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
    } else {
        @Suppress("DEPRECATION") MediaRecorder()
    }
    runCatching {
        rec.setAudioSource(MediaRecorder.AudioSource.MIC)
        rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        rec.setAudioEncodingBitRate(128_000)
        rec.setAudioSamplingRate(44_100)
        rec.setOutputFile(file.absolutePath)
        rec.prepare()
        rec.start()
        onStarted(rec, file)
    }.onFailure {
        runCatching { rec.release() }
        file.delete()
        onFailed()
    }
}

/** Checklist rows with expressive checkboxes. */
@Composable
private fun ChecklistEditor(
    items: List<EditorItem>,
    onTextChange: (Int, String) -> Unit,
    onToggle: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        LazyColumn(Modifier.weight(1f)) {
            itemsIndexed(items) { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = item.checked,
                        onCheckedChange = { onToggle(index) },
                    )
                    TextField(
                        value = item.text,
                        onValueChange = { onTextChange(index, it) },
                        placeholder = { Text("List item") },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { onRemove(index) }) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Remove item",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        TextButton(
            onClick = onAdd,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Add item")
        }
    }
}

/** Voice recordings + drawing thumbnails attached to the note. */
@Composable
private fun AttachmentsSection(
    attachments: List<Attachment>,
    fileFor: (Attachment) -> File,
    onDelete: (Attachment) -> Unit,
) {
    if (attachments.isEmpty()) return
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        attachments.filter { it.kind == "audio" }.forEach { attachment ->
            AudioRow(
                attachment = attachment,
                file = fileFor(attachment),
                onDelete = { onDelete(attachment) },
            )
            Spacer(Modifier.height(8.dp))
        }
        val images = attachments.filter { it.kind == "image" }
        if (images.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                images.forEach { attachment ->
                    DrawingThumb(
                        attachment = attachment,
                        file = fileFor(attachment),
                        onDelete = { onDelete(attachment) },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AudioRow(
    attachment: Attachment,
    file: File,
    onDelete: () -> Unit,
) {
    var playing by remember { mutableStateOf(false) }
    var prepared by remember { mutableStateOf(false) }
    var positionMs by remember { mutableIntStateOf(0) }
    val player = remember(attachment.id) { MediaPlayer() }

    DisposableEffect(attachment.id) {
        onDispose {
            runCatching { player.release() }
        }
    }

    LaunchedEffect(playing, prepared) {
        while (playing && prepared) {
            positionMs = runCatching { player.currentPosition }.getOrDefault(0)
            delay(200)
        }
    }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = {
                runCatching {
                    if (!prepared) {
                        player.setDataSource(file.absolutePath)
                        player.prepare()
                        player.setOnCompletionListener {
                            playing = false
                            player.seekTo(0)
                            positionMs = 0
                        }
                        prepared = true
                    }
                    if (playing) {
                        player.pause()
                    } else {
                        player.start()
                    }
                    playing = !playing
                }
            }) {
                Icon(
                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (playing) "Pause recording" else "Play recording",
                )
            }
            Column(Modifier.weight(1f)) {
                Text("Voice note", style = MaterialTheme.typography.labelMedium)
                Text(
                    text = "${formatDuration(positionMs.toLong())} / ${formatDuration(attachment.durationMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = {
                runCatching { player.stop() }
                playing = false
                onDelete()
            }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete recording")
            }
        }
    }
}

@Composable
private fun DrawingThumb(
    attachment: Attachment,
    file: File,
    onDelete: () -> Unit,
) {
    val bitmap by produceState<android.graphics.Bitmap?>(initialValue = null, attachment.fileName) {
        value = withContext(Dispatchers.IO) {
            runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
        }
    }
    Box(
        modifier = Modifier
            .size(112.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "Drawing",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(28.dp),
        ) {
            Icon(
                Icons.Filled.Close,
                contentDescription = "Delete drawing",
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun RecordingPanel(
    isRecording: Boolean,
    elapsedSeconds: Int,
    onStart: () -> Unit,
    onStop: (Boolean) -> Unit,
) {
    val pulse = rememberInfiniteTransition(label = "recording-pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "recording-pulse-scale",
    )

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isRecording) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .graphicsLayer {
                            scaleX = pulse.value
                            scaleY = pulse.value
                        }
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Recording…", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = formatDuration(elapsedSeconds * 1000L),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = { onStop(false) }) { Text("Discard") }
                Button(onClick = { onStop(true) }) { Text("Save") }
            } else {
                Icon(
                    Icons.Filled.Mic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Voice note",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = onStart) { Text("Record") }
            }
        }
    }
}
