package com.expressivenotes.app.data

import java.io.File
import java.util.UUID

/**
 * File storage for note attachments (voice recordings and drawings).
 * All bytes live in the app-private `attachments` directory; the database
 * only stores the generated file name.
 */
object Attachments {

    private const val DIR_NAME = "attachments"

    fun dir(context: android.content.Context): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun file(context: android.content.Context, fileName: String): File =
        File(dir(context), fileName)

    fun newAudioFile(context: android.content.Context): File =
        newFile(context, "voice", "m4a")

    fun newImageFile(context: android.content.Context): File =
        newFile(context, "drawing", "png")

    fun delete(context: android.content.Context, fileName: String) {
        runCatching { file(context, fileName).delete() }
    }

    private fun newFile(context: android.content.Context, prefix: String, ext: String): File {
        val dir = dir(context)
        return File(dir, "${prefix}_${UUID.randomUUID().toString().take(8)}.$ext")
    }
}
