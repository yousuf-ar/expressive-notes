package com.expressivenotes.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.expressivenotes.app.data.Note
import com.expressivenotes.app.data.NotesDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = NotesDatabase.get(application).noteDao()

    private val searchQuery = MutableStateFlow("")
    private val initialized = MutableStateFlow(false)
    private var lastDeleted: Note? = null

    /** True once the database has emitted its first list of notes. */
    val ready: StateFlow<Boolean> = initialized.asStateFlow()

    /** Current search query text. */
    val query: StateFlow<String> = searchQuery.asStateFlow()

    /** Notes filtered by [query], pinned first, then most recently updated. */
    val notes: StateFlow<List<Note>> =
        combine(dao.observeAll(), searchQuery) { all, q ->
            if (q.isBlank()) {
                all
            } else {
                all.filter {
                    it.title.contains(q, ignoreCase = true) ||
                        it.content.contains(q, ignoreCase = true)
                }
            }
        }
            .onEach { initialized.value = true }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setQuery(value: String) {
        searchQuery.value = value
    }

    /** Inserts a new note or updates an existing one, refreshing the timestamp. */
    fun save(note: Note) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val existing = if (note.id == 0L) null else dao.getById(note.id)
            dao.upsert(
                note.copy(
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now,
                ),
            )
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch { dao.upsert(note.copy(pinned = !note.pinned)) }
    }

    fun delete(note: Note) {
        lastDeleted = note
        viewModelScope.launch { dao.delete(note) }
    }
}
