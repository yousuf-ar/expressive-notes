package com.expressivenotes.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    // ---------------------------------------------------------------- notes

    @Transaction
    @Query("SELECT * FROM notes")
    fun observeAllWithDetails(): Flow<List<NoteWithDetails>>

    /** Active notes (not trashed, not archived) in pinned-first manual order. */
    @Query(
        "SELECT * FROM notes WHERE trashed = 0 AND archived = 0 " +
            "ORDER BY pinned DESC, sortOrder ASC, updatedAt DESC",
    )
    fun observeActiveManual(): Flow<List<Note>>

    @Insert
    suspend fun insert(note: Note): Long

    @Upsert
    suspend fun upsert(note: Note)

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Long): Note?

    @Query("SELECT * FROM notes WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<Note>

    @Query("UPDATE notes SET trashed = 1, trashedAt = :now, pinned = 0 WHERE id IN (:ids)")
    suspend fun moveToTrash(ids: List<Long>, now: Long)

    @Query("UPDATE notes SET trashed = 0, trashedAt = 0 WHERE id IN (:ids)")
    suspend fun restoreFromTrash(ids: List<Long>)

    @Query("UPDATE notes SET archived = :archived WHERE id IN (:ids)")
    suspend fun setArchived(ids: List<Long>, archived: Boolean)

    @Query("UPDATE notes SET pinned = :pinned WHERE id IN (:ids)")
    suspend fun setPinned(ids: List<Long>, pinned: Boolean)

    @Query("UPDATE notes SET colorIndex = :colorIndex, updatedAt = :now WHERE id IN (:ids)")
    suspend fun setColor(ids: List<Long>, colorIndex: Int, now: Long)

    @Query("UPDATE notes SET reminderAt = :at, updatedAt = :now WHERE id = :id")
    suspend fun setReminder(id: Long, at: Long, now: Long)

    @Query("UPDATE notes SET sortOrder = :order WHERE id = :id")
    suspend fun setSortOrder(id: Long, order: Long)

    @Query("SELECT MIN(sortOrder) FROM notes WHERE trashed = 0")
    suspend fun minSortOrder(): Long?

    @Query("SELECT id FROM notes WHERE trashed = 1")
    suspend fun getTrashedIds(): List<Long>

    @Query(
        "SELECT * FROM notes WHERE reminderAt > :now AND trashed = 0 AND archived = 0",
    )
    suspend fun getUpcomingReminders(now: Long): List<Note>

    @Delete
    suspend fun deleteNotes(notes: List<Note>)

    @Query("DELETE FROM notes WHERE id IN (:ids)")
    suspend fun deleteNotesByIds(ids: List<Long>)

    // ------------------------------------------------------ checklist items

    @Insert
    suspend fun insertItems(items: List<ChecklistItem>)

    @Query("SELECT * FROM checklist_items WHERE noteId = :noteId ORDER BY position ASC")
    suspend fun getItemsFor(noteId: Long): List<ChecklistItem>

    @Query("DELETE FROM checklist_items WHERE noteId = :noteId")
    suspend fun deleteItemsFor(noteId: Long)

    @Query("DELETE FROM checklist_items WHERE noteId IN (:ids)")
    suspend fun deleteItemsForNotes(ids: List<Long>)

    // ---------------------------------------------------------- attachments

    @Insert
    suspend fun insertAttachment(attachment: Attachment): Long

    @Query("SELECT * FROM attachments WHERE noteId = :noteId")
    suspend fun getAttachmentsFor(noteId: Long): List<Attachment>

    @Query("SELECT * FROM attachments WHERE noteId IN (:ids)")
    suspend fun getAttachmentsForNotes(ids: List<Long>): List<Attachment>

    @Query("DELETE FROM attachments WHERE id = :id")
    suspend fun deleteAttachment(id: Long)

    @Query("DELETE FROM attachments WHERE noteId IN (:ids)")
    suspend fun deleteAttachmentsForNotes(ids: List<Long>)

    // ----------------------------------------------------------------- tags

    @Query("SELECT * FROM tags ORDER BY name COLLATE NOCASE ASC")
    fun observeTags(): Flow<List<Tag>>

    @Query("SELECT * FROM tags WHERE id = :id")
    suspend fun getTag(id: Long): Tag?

    @Insert
    suspend fun insertTag(tag: Tag): Long

    @Query("DELETE FROM tags WHERE id = :id")
    suspend fun deleteTag(id: Long)

    @Query(
        "SELECT tags.* FROM tags INNER JOIN note_tag_cross_ref ON tags.id = note_tag_cross_ref.tagId " +
            "WHERE note_tag_cross_ref.noteId = :noteId ORDER BY name COLLATE NOCASE ASC",
    )
    suspend fun getTagsFor(noteId: Long): List<Tag>

    @Query(
        "SELECT EXISTS(SELECT 1 FROM note_tag_cross_ref WHERE noteId = :noteId AND tagId = :tagId)",
    )
    suspend fun hasTag(noteId: Long, tagId: Long): Boolean

    @Insert
    suspend fun insertRef(ref: NoteTagCrossRef)

    @Query("DELETE FROM note_tag_cross_ref WHERE noteId = :noteId AND tagId = :tagId")
    suspend fun deleteRef(noteId: Long, tagId: Long)

    @Query("DELETE FROM note_tag_cross_ref WHERE noteId = :noteId")
    suspend fun deleteRefsForNote(noteId: Long)

    @Query("DELETE FROM note_tag_cross_ref WHERE noteId IN (:ids)")
    suspend fun deleteRefsForNotes(ids: List<Long>)

    @Query("DELETE FROM note_tag_cross_ref WHERE tagId = :tagId")
    suspend fun deleteRefsForTag(tagId: Long)
}
