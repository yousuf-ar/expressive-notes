package com.expressivenotes.app.ui.editor

import android.app.Application
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.expressivenotes.app.data.Attachment
import com.expressivenotes.app.data.Attachments
import com.expressivenotes.app.data.ChecklistItem
import com.expressivenotes.app.data.Note
import com.expressivenotes.app.data.NoteTagCrossRef
import com.expressivenotes.app.data.NotesDatabase
import com.expressivenotes.app.data.Tag
import com.expressivenotes.app.reminders.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** One editable checklist row in the editor (DB ids are re-generated on save). */
data class EditorItem(
    val id: Long,
    val text: String,
    val checked: Boolean,
)

/**
 * Editor state holder. The note row is created immediately (even for brand
 * new notes) so voice recordings and drawings can attach to it right away;
 * empty notes are discarded on exit, matching Google Keep behavior.
 */
class EditorViewModel(
    application: Application,
    initialNoteId: Long?,
    val autoRecord: Boolean = false,
) : AndroidViewModel(application) {

    private val dao = NotesDatabase.get(application).noteDao()
    private val context = application.applicationContext

    /** The note row id. Available after loading finishes. */
    var noteId = 0L
        private set

    val loaded = mutableStateOf(false)
    val title = mutableStateOf("")
    val content = mutableStateOf("")
    val type = mutableIntStateOf(Note.TYPE_TEXT)
    val colorIndex = mutableIntStateOf(0)
    val pinned = mutableStateOf(false)
    val reminderAt = mutableLongStateOf(0L)
    val isArchived = mutableStateOf(false)

    val items = mutableStateListOf<EditorItem>()
    val attachments = mutableStateListOf<Attachment>()
    val assignedTags = mutableStateListOf<Tag>()

    val allTags: StateFlow<List<Tag>> = dao.observeTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var createdAt = 0L
    private var sortOrder = 0L
    private var archived = false
    private var trashed = false

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val id = initialNoteId ?: run {
                val now = System.currentTimeMillis()
                val min = dao.minSortOrder() ?: 0L
                dao.insert(
                    Note(
                        title = "",
                        content = "",
                        type = Note.TYPE_TEXT,
                        createdAt = now,
                        updatedAt = now,
                        sortOrder = min - 1L,
                    ),
                )
            }
            val note = dao.getById(id)
            if (note == null) {
                loaded.value = true
                return@launch
            }
            noteId = note.id
            createdAt = note.createdAt
            sortOrder = note.sortOrder
            archived = note.archived
            trashed = note.trashed
            title.value = note.title
            content.value = note.content
            type.intValue = note.type
            colorIndex.intValue = note.colorIndex
            pinned.value = note.pinned
            reminderAt.longValue = note.reminderAt
            isArchived.value = note.archived

            items.clear()
            dao.getItemsFor(noteId).forEach { item ->
                items.add(EditorItem(item.id, item.text, item.checked))
            }
            if (type.intValue == Note.TYPE_LIST && items.isEmpty()) {
                items.add(EditorItem(0L, "", false))
            }
            attachments.clear()
            attachments.addAll(
                dao.getAttachmentsFor(noteId).sortedBy { it.createdAt },
            )
            refreshAssignedTags()
            loaded.value = true
        }
    }

    /** Whether leaving the editor should discard the note entirely. */
    fun isEmpty(): Boolean {
        val bodyFilled = if (type.intValue == Note.TYPE_TEXT) {
            content.value.isNotBlank()
        } else {
            items.any { it.text.isNotBlank() }
        }
        return title.value.isBlank() && !bodyFilled &&
            attachments.isEmpty() && reminderAt.longValue == 0L
    }

    // ------------------------------------------------------------ checklist

    fun updateItemText(index: Int, text: String) {
        if (index in items.indices) items[index] = items[index].copy(text = text)
    }

    fun toggleItemChecked(index: Int) {
        if (index in items.indices) {
            items[index] = items[index].copy(checked = !items[index].checked)
        }
    }

    fun removeItem(index: Int) {
        if (index in items.indices) {
            items.removeAt(index)
            if (items.isEmpty()) items.add(EditorItem(0L, "", false))
        }
    }

    fun addItem() {
        items.add(EditorItem(0L, "", false))
    }

    /** Converts between the text and checklist note kinds, carrying content over. */
    fun switchType() {
        if (type.intValue == Note.TYPE_TEXT) {
            val lines = content.value.lines().filter { it.isNotBlank() }
            items.clear()
            lines.forEach { items.add(EditorItem(0L, it, false)) }
            if (items.isEmpty()) items.add(EditorItem(0L, "", false))
            content.value = ""
            type.intValue = Note.TYPE_LIST
        } else {
            content.value = items
                .map { it.text }
                .filter { it.isNotBlank() }
                .joinToString("\n")
            items.clear()
            type.intValue = Note.TYPE_TEXT
        }
    }

    // ----------------------------------------------------------- attachments

    fun addAudioRecording(fileName: String, durationMs: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val id = dao.insertAttachment(
                Attachment(
                    noteId = noteId,
                    kind = "audio",
                    fileName = fileName,
                    durationMs = durationMs,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            attachments.add(
                Attachment(
                    id = id,
                    noteId = noteId,
                    kind = "audio",
                    fileName = fileName,
                    durationMs = durationMs,
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    fun addDrawing(fileName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val id = dao.insertAttachment(
                Attachment(noteId = noteId, kind = "image", fileName = fileName, createdAt = now),
            )
            attachments.add(
                Attachment(id = id, noteId = noteId, kind = "image", fileName = fileName, createdAt = now),
            )
        }
    }

    fun deleteAttachment(attachment: Attachment) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteAttachment(attachment.id)
            Attachments.delete(context, attachment.fileName)
            attachments.remove(attachment)
        }
    }

    fun audioFile(attachment: Attachment): File = Attachments.file(context, attachment.fileName)

    /**
     * Re-reads attachments from the database. Called when the editor regains
     * composition after the drawing screen may have added a file.
     */
    fun reloadAttachments() {
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = dao.getAttachmentsFor(noteId).sortedBy { it.createdAt }
            attachments.clear()
            attachments.addAll(fresh)
        }
    }

    // ------------------------------------------------------------------ tags

    fun toggleTag(tagId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            NotesDatabase.get(context).withTransaction {
                if (dao.hasTag(noteId, tagId)) dao.deleteRef(noteId, tagId)
                else dao.insertRef(NoteTagCrossRef(noteId, tagId))
            }
            refreshAssignedTags()
        }
    }

    suspend fun createTag(name: String): Long = withContext(Dispatchers.IO) {
        val colorIndexForNew = allTags.value.size % 6
        dao.insertTag(Tag(name = name.trim(), colorIndex = colorIndexForNew))
    }

    fun deleteTag(tag: Tag) {
        viewModelScope.launch(Dispatchers.IO) {
            NotesDatabase.get(context).withTransaction {
                dao.deleteRefsForTag(tag.id)
                dao.deleteTag(tag.id)
            }
            refreshAssignedTags()
        }
    }

    private suspend fun refreshAssignedTags() {
        val fresh = dao.getTagsFor(noteId)
        assignedTags.clear()
        assignedTags.addAll(fresh)
    }

    // -------------------------------------------------------------- reminder

    fun setReminder(epochMillis: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            reminderAt.longValue = epochMillis
            dao.setReminder(noteId, epochMillis, System.currentTimeMillis())
            if (epochMillis > System.currentTimeMillis()) {
                ReminderScheduler.schedule(context, noteId, epochMillis)
            } else {
                ReminderScheduler.cancel(context, noteId)
            }
        }
    }

    fun clearReminder() = setReminder(0L)

    // ------------------------------------------------------- save / discard

    /** Saves the note and its checklist items. Called when the editor closes. */
    fun persist() {
        viewModelScope.launch(Dispatchers.IO) { persistSuspend() }
    }

    private suspend fun persistSuspend() {
        if (!loaded.value || noteId == 0L) return
        if (isEmpty()) {
            discardSuspend()
            return
        }
        val now = System.currentTimeMillis()
        val note = Note(
            id = noteId,
            title = title.value.trim(),
            content = if (type.intValue == Note.TYPE_TEXT) content.value else "",
            colorIndex = colorIndex.intValue,
            pinned = pinned.value,
            type = type.intValue,
            archived = archived,
            trashed = trashed,
            trashedAt = if (trashed) System.currentTimeMillis() else 0L,
            reminderAt = reminderAt.longValue,
            sortOrder = sortOrder,
            createdAt = createdAt,
            updatedAt = now,
        )
        NotesDatabase.get(context).withTransaction {
            dao.upsert(note)
            dao.deleteItemsFor(noteId)
            if (type.intValue == Note.TYPE_LIST) {
                dao.insertItems(
                    items
                        .filter { it.text.isNotBlank() }
                        .mapIndexed { index, item ->
                            ChecklistItem(
                                noteId = noteId,
                                text = item.text,
                                checked = item.checked,
                                position = index,
                            )
                        },
                )
            }
        }
    }

    /**
     * Deletes the note and everything attached to it — used when the editor
     * closes on an empty note or when a drawing is cancelled.
     */
    suspend fun discardIfEmpty() = withContext(Dispatchers.IO) {
        if (loaded.value && noteId != 0L && isEmpty()) discardSuspend()
    }

    private suspend fun discardSuspend() {
        val attachmentsToDelete = dao.getAttachmentsFor(noteId)
        NotesDatabase.get(context).withTransaction {
            dao.deleteItemsFor(noteId)
            dao.deleteRefsForNote(noteId)
            dao.deleteAttachmentsForNotes(listOf(noteId))
            dao.deleteNotesByIds(listOf(noteId))
        }
        attachmentsToDelete.forEach { Attachments.delete(context, it.fileName) }
        ReminderScheduler.cancel(context, noteId)
    }

    /** Persists the note, then archives/unarchives it and closes. */
    fun archiveAndClose() {
        viewModelScope.launch(Dispatchers.IO) {
            persistSuspend()
            val target = !archived
            dao.setArchived(listOf(noteId), target)
            if (target) {
                ReminderScheduler.cancel(context, noteId)
            } else if (reminderAt.longValue > System.currentTimeMillis()) {
                ReminderScheduler.schedule(context, noteId, reminderAt.longValue)
            }
        }
    }

    /** Persists the note, then moves it to the trash and closes. */
    fun trashAndClose() {
        viewModelScope.launch(Dispatchers.IO) {
            persistSuspend()
            dao.moveToTrash(listOf(noteId), System.currentTimeMillis())
            ReminderScheduler.cancel(context, noteId)
        }
    }

    /** Builds the plain-text representation used by the share sheet. */
    fun buildShareText(): String = buildString {
        if (title.value.isNotBlank()) appendLine(title.value.trim())
        if (type.intValue == Note.TYPE_LIST) {
            items.filter { it.text.isNotBlank() }.forEach { item ->
                appendLine(if (item.checked) "☑ ${item.text}" else "☐ ${item.text}")
            }
        } else if (content.value.isNotBlank()) {
            append(content.value)
        }
    }.trim()

    /** Copies the note (with checklist items and attachment files). Returns the new id. */
    suspend fun duplicate(): Long? = withContext(Dispatchers.IO) {
        val source = dao.getById(noteId) ?: return@withContext null
        val sourceItems = dao.getItemsFor(noteId)
        val sourceAttachments = dao.getAttachmentsFor(noteId)
        val now = System.currentTimeMillis()
        val min = dao.minSortOrder() ?: 0L
        val newId = dao.insert(
            source.copy(
                id = 0L,
                title = if (source.title.isBlank()) "" else "${source.title} (copy)",
                pinned = false,
                reminderAt = 0L,
                createdAt = now,
                updatedAt = now,
                sortOrder = min - 1L,
            ),
        )
        if (sourceItems.isNotEmpty()) {
            dao.insertItems(sourceItems.map { it.copy(id = 0L, noteId = newId) })
        }
        sourceAttachments.forEach { attachment ->
            val sourceFile = Attachments.file(context, attachment.fileName)
            if (sourceFile.exists()) {
                val copy = if (attachment.kind == "audio") {
                    Attachments.newAudioFile(context)
                } else {
                    Attachments.newImageFile(context)
                }
                runCatching { sourceFile.copyTo(copy, overwrite = true) }.getOrNull() ?: return@forEach
                dao.insertAttachment(
                    attachment.copy(id = 0L, noteId = newId, fileName = copy.name, createdAt = now),
                )
            }
        }
        newId
    }

    class Factory(
        private val noteId: Long?,
        private val autoRecord: Boolean,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            val app = extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                ?: throw IllegalStateException("Application not available in CreationExtras")
            return EditorViewModel(app, noteId, autoRecord) as T
        }
    }
}
