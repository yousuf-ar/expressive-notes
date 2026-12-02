package com.expressivenotes.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single note.
 *
 * [colorIndex] selects one of six theme-derived container colors (0-5), so
 * note cards always harmonize with Dynamic Color on Android 12+ and with the
 * static expressive palette on older devices.
 */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val content: String,
    val colorIndex: Int = 0,
    val pinned: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
)
