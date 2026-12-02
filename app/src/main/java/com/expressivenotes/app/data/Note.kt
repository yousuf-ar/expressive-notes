package com.expressivenotes.app.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * A single note (schema v2).
 *
 * Notes move through three sections: active -> archived -> trash. Nothing is
 * ever hard-deleted immediately: [trashed] notes keep their [trashedAt]
 * timestamp and are purged automatically after 30 days.
 *
 * [type] selects the note kind: 0 = text note (uses [content]), 1 = checklist
 * (items live in the [ChecklistItem] table). Kept as an Int so the schema
 * migration from v1 stays a plain `INTEGER NOT NULL DEFAULT 0` column.
 *
 * [reminderAt] is the epoch-millis timestamp of a linked alarm (0 = none);
 * [sortOrder] drives the Manual sort mode. Both default to 0 for rows
 * migrated from v1.
 */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val content: String,
    val colorIndex: Int = 0,
    val pinned: Boolean = false,
    @ColumnInfo(defaultValue = "0") val type: Int = 0,
    @ColumnInfo(defaultValue = "0") val archived: Boolean = false,
    @ColumnInfo(defaultValue = "0") val trashed: Boolean = false,
    @ColumnInfo(defaultValue = "0") val trashedAt: Long = 0L,
    @ColumnInfo(defaultValue = "0") val reminderAt: Long = 0L,
    @ColumnInfo(defaultValue = "0") val sortOrder: Long = 0L,
    val createdAt: Long,
    val updatedAt: Long,
) {
    companion object {
        const val TYPE_TEXT = 0
        const val TYPE_LIST = 1
    }
}

/** A user-created tag that can be applied to any number of notes. */
@Entity(tableName = "tags")
data class Tag(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val colorIndex: Int = 0,
)

/** One checkbox line of a checklist note, ordered by [position]. */
@Entity(tableName = "checklist_items")
data class ChecklistItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val noteId: Long,
    val text: String,
    val checked: Boolean = false,
    val position: Int = 0,
)

/**
 * A binary attachment of a note: a voice recording ("audio", AAC in an .m4a
 * file) or a hand-drawn sketch ("image", saved as PNG). The bytes live in the
 * app-private attachments directory; only the file name is stored here.
 */
@Entity(tableName = "attachments")
data class Attachment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val noteId: Long,
    val kind: String,
    val fileName: String,
    val durationMs: Long = 0L,
    val createdAt: Long = 0L,
)

/** Join table for the many-to-many note <-> tag relationship. */
@Entity(tableName = "note_tag_cross_ref", primaryKeys = ["noteId", "tagId"])
data class NoteTagCrossRef(
    val noteId: Long,
    val tagId: Long,
)

/** A note together with its tags, checklist items and attachments. */
data class NoteWithDetails(
    @Embedded val note: Note,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NoteTagCrossRef::class,
            parentColumn = "noteId",
            entityColumn = "tagId",
        ),
    )
    val tags: List<Tag>,
    @Relation(parentColumn = "id", entityColumn = "noteId")
    val items: List<ChecklistItem>,
    @Relation(parentColumn = "id", entityColumn = "noteId")
    val attachments: List<Attachment>,
)
