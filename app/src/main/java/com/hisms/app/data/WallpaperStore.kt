package com.hisms.app.data

import android.content.Context
import android.net.Uri
import java.io.File

/** A picture the user chose as the chat background. It is copied into the app's own storage. */
object WallpaperStore {
    fun file(context: Context): File = File(context.filesDir, "chat_wallpaper.jpg")

    fun importFrom(context: Context, uri: Uri): Boolean = try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            file(context).outputStream().use { output -> input.copyTo(output) }
        }
        true
    } catch (e: Exception) {
        false
    }

    fun remove(context: Context) {
        file(context).delete()
    }
}
