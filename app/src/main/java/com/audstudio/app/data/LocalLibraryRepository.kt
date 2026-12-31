package com.audstudio.app.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.audstudio.app.model.LocalSong

/**
 * Scans all music/audio songs stored on the user's phone via Android MediaStore.
 * Requires READ_MEDIA_AUDIO (Android 13+) or READ_EXTERNAL_STORAGE (Android 8–12).
 */
class LocalLibraryRepository(private val context: Context) {

    fun loadAllSongs(): List<LocalSong> {
        val result = mutableListOf<LocalSong>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val duration = cursor.getLong(durCol)
                    if (duration < 5000L) continue // skip short notification tones
                    val title = cursor.getString(titleCol).orEmpty().ifBlank { "Unknown Track" }
                    val artistRaw = cursor.getString(artistCol).orEmpty()
                    val artist = if (artistRaw.isBlank() || artistRaw == "<unknown>") "Local Audio" else artistRaw
                    val album = cursor.getString(albumCol).orEmpty()
                    val uri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        id
                    )
                    result.add(
                        LocalSong(
                            id = id,
                            title = title,
                            artist = artist,
                            album = album,
                            durationMs = duration,
                            contentUri = uri.toString()
                        )
                    )
                }
            }
        }
        return result
    }
}
