package com.expressivenotes.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.expressivenotes.app.data.Attachments
import com.expressivenotes.app.data.Note
import com.expressivenotes.app.data.NoteTagCrossRef
import com.expressivenotes.app.data.NoteWithDetails
import com.expressivenotes.app.data.NotesDatabase
import com.expressivenotes.app.data.Tag
import com.expressivenotes.app.reminders.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The three top-level note sections, mapped to the drawer entries. */
enum class Section { NOTES, ARCHIVED, TRASH }

/** How the note list is ordered. Manual ordering is edited in the reorder screen. */
enum class SortMode(val label: String) {
    MODIFIED("Date modified"),
    CREATED("Date created"),
    TITLE("Title"),
    COLOR("Color"),
    MANUAL("Manual"),
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = NotesDatabase.get(application).noteDao()
    private val context = application.applicationContext

    val section = MutableStateFlow(Section.NOTES)
    val query = MutableStateFlow("")
    val tagFilter = MutableStateFlow<Long?>(null)
    val sortMode = MutableStateFlow(SortMode.MODIFIED)
    val listView = MutableStateFlow(false)

    val tags: StateFlow<List<Tag>> = dao.observeTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Active (not trashed, not archived) notes in pinned-first manual order. */
    val activeNotes: StateFlow<List<Note>> = dao.observeActiveManual()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val initialized = MutableStateFlow(false)

    /** True once the database has emitted its first list of notes. */
    val ready: StateFlow<Boolean> = initialized.asStateFlow()

    /** Notes of the current section, filtered by search + tag and sorted. */
    val notes: StateFlow<List<NoteWithDetails>> =
        combine(
            dao.observeAllWithDetails(),
            section,
            query,
            tagFilter,
            sortMode,
        ) { all, activeSection, q, tagId, sort ->
            val filtered = all.filter { details ->
                val note = details.note
                val inSection = when (activeSection) {
                    Section.NOTES -> !note.trashed && !note.archived
                    Section.ARCHIVED -> !note.trashed && note.archived
                    Section.TRASH -> note.trashed
                }
                val inTag = tagId == null || details.tags.any { it.id == tagId }
                val matchesQuery = q.isBlank() || matchesSearch(q, details)
                inSection && inTag && matchesQuery
            }
            sortNotes(filtered, activeSection, sort)
        }
            .onEach { initialized.value = true }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) { purgeOldTrash() }
    }

    fun setQuery(value: String) { query.value = value }

    fun setSection(value: Section) { section.value = value }

    fun setTagFilter(id: Long?) { tagFilter.value = id }

    fun setSortMode(mode: SortMode) { sortMode.value = mode }

    fun toggleListView() { listView.value = !listView.value }

    private fun matchesSearch(q: String, details: NoteWithDetails): Boolean =
        details.note.title.contains(q, ignoreCase = true) ||
            details.note.content.contains(q, ignoreCase = true) ||
            details.items.any { it.text.contains(q, ignoreCase = true) } ||
            details.tags.any { it.name.contains(q, ignoreCase = true) }

    private fun sortNotes(
        list: List<NoteWithDetails>,
        activeSection: Section,
        sort: SortMode,
    ): List<NoteWithDetails> {
        val bySort: Comparator<NoteWithDetails> = when (sort) {
            SortMode.MODIFIED -> compareByDescending { it.note.updatedAt }
            SortMode.CREATED -> compareByDescending { it.note.createdAt }
            SortMode.TITLE -> compareBy { it.note.title.lowercase() }
            SortMode.COLOR -> compareBy { it.note.colorIndex }
            SortMode.MANUAL -> compareBy<NoteWithDetails> { it.note.sortOrder }
                .thenByDescending { it.note.updatedAt }
        }
        return if (activeSection == Section.NOTES) {
            list.sortedWith(compareByDescending<NoteWithDetails> { it.note.pinned }.then(bySort))
        } else {
            list.sortedWith(bySort)
        }
    }

    // ------------------------------------------------------------- actions

    /** Creates an empty note and returns its row id. */
    suspend fun createNote(type: Int): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val min = dao.minSortOrder() ?: 0L
        dao.insert(
            Note(
                title = "",
                content = "",
                type = type,
                createdAt = now,
                updatedAt = now,
                sortOrder = min - 1L,
            ),
        )
    }

    fun togglePin(note: Note) = setPinned(listOf(note.id), !note.pinned)

    fun setPinned(ids: List<Long>, pinned: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { dao.setPinned(ids, pinned) }
    }

    fun setColor(ids: List<Long>, colorIndex: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.setColor(ids, colorIndex, System.currentTimeMillis())
        }
    }

    /** Moves notes to the trash (cancelling any linked alarms). */
    fun moveToTrash(ids: List<Long>) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.moveToTrash(ids, System.currentTimeMillis())
            ids.forEach { ReminderScheduler.cancel(context, it) }
        }
    }

    fun restoreFromTrash(ids: List<Long>) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.restoreFromTrash(ids)
            val now = System.currentTimeMillis()
            dao.getByIds(ids)
                .filter { it.reminderAt > now && !it.archived }
                .forEach { ReminderScheduler.schedule(context, it.id, it.reminderAt) }
        }
    }

    fun setArchived(ids: List<Long>, archived: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            dao.setArchived(ids, archived)
            dao.getByIds(ids).forEach { note ->
                if (archived) {
                    ReminderScheduler.cancel(context, note.id)
                } else if (note.reminderAt > now) {
                    ReminderScheduler.schedule(context, note.id, note.reminderAt)
                }
            }
        }
    }

    fun emptyTrash() {
        viewModelScope.launch(Dispatchers.IO) { deleteCompletely(dao.getTrashedIds()) }
    }

    fun deleteNotesCompletely(ids: List<Long>) {
        viewModelScope.launch(Dispatchers.IO) { deleteCompletely(ids) }
    }

    fun updateSortOrder(pairs: List<Pair<Long, Long>>) {
        viewModelScope.launch(Dispatchers.IO) {
            NotesDatabase.get(context).withTransaction {
                pairs.forEach { (id, order) -> dao.setSortOrder(id, order) }
            }
        }
    }

    fun bulkAddTag(tagId: Long, noteIds: List<Long>) {
        viewModelScope.launch(Dispatchers.IO) {
            NotesDatabase.get(context).withTransaction {
                noteIds.forEach { noteId ->
                    if (!dao.hasTag(noteId, tagId)) dao.insertRef(NoteTagCrossRef(noteId, tagId))
                }
            }
        }
    }

    suspend fun createTag(name: String): Long = withContext(Dispatchers.IO) {
        val colorIndex = tags.value.size % 6
        dao.insertTag(Tag(name = name.trim(), colorIndex = colorIndex))
    }

    fun deleteTag(tag: Tag) {
        viewModelScope.launch(Dispatchers.IO) {
            NotesDatabase.get(context).withTransaction {
                dao.deleteRefsForTag(tag.id)
                dao.deleteTag(tag.id)
            }
            if (tagFilter.value == tag.id) tagFilter.value = null
        }
    }

    /** Deletes notes, their checklist items, tag links and attachment files. */
    private suspend fun deleteCompletely(ids: List<Long>) {
        if (ids.isEmpty()) return
        val attachments = dao.getAttachmentsForNotes(ids)
        NotesDatabase.get(context).withTransaction {
            dao.deleteItemsForNotes(ids)
            dao.deleteRefsForNotes(ids)
            dao.deleteAttachmentsForNotes(ids)
            dao.deleteNotesByIds(ids)
        }
        attachments.forEach { Attachments.delete(context, it.fileName) }
    }

    /** Purges notes that have been in the trash for more than 30 days. */
    private suspend fun purgeOldTrash() {
        val cutoff = System.currentTimeMillis() - TRASH_RETENTION_MS
        val ids = dao.getTrashedIds()
        if (ids.isEmpty()) return
        val expired = dao.getByIds(ids).filter { it.trashedAt in 1 until cutoff }.map { it.id }
        if (expired.isNotEmpty()) deleteCompletely(expired)
    }

    companion object {
        const val TRASH_RETENTION_MS = 30L * 24 * 60 * 60 * 1000
    }
}
