package com.example.musikt.data

import android.content.Context
import android.provider.MediaStore.Audio.Media
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaRepository(private val context: Context) {

    /** Membaca semua lagu di perangkat lewat MediaStore (tanpa internet). */
    suspend fun loadSongs(): List<Song> = withContext(Dispatchers.IO) {
        val out = mutableListOf<Song>()
        val projection = arrayOf(
            Media._ID, Media.TITLE, Media.ARTIST, Media.ALBUM, Media.ALBUM_ID,
            Media.DURATION, Media.DATA, Media.DATE_ADDED, Media.SIZE,
        )
        val selection = "${Media.IS_MUSIC} != 0 AND ${Media.DURATION} >= 30000"
        context.contentResolver.query(
            Media.EXTERNAL_CONTENT_URI, projection, selection, null, "${Media.TITLE} COLLATE NOCASE ASC",
        )?.use { c ->
            val iId = c.getColumnIndexOrThrow(Media._ID)
            val iTitle = c.getColumnIndexOrThrow(Media.TITLE)
            val iArtist = c.getColumnIndexOrThrow(Media.ARTIST)
            val iAlbum = c.getColumnIndexOrThrow(Media.ALBUM)
            val iAlbumId = c.getColumnIndexOrThrow(Media.ALBUM_ID)
            val iDur = c.getColumnIndexOrThrow(Media.DURATION)
            val iData = c.getColumnIndexOrThrow(Media.DATA)
            val iAdded = c.getColumnIndexOrThrow(Media.DATE_ADDED)
            val iSize = c.getColumnIndexOrThrow(Media.SIZE)
            while (c.moveToNext()) {
                out.add(
                    Song(
                        id = c.getLong(iId),
                        title = cleanTitle(c.getString(iTitle) ?: "Tanpa judul"),
                        artist = c.getString(iArtist)?.takeUnless { it == "<unknown>" } ?: Song.UNKNOWN_ARTIST,
                        album = c.getString(iAlbum)?.takeUnless { it == "<unknown>" } ?: "Album tidak dikenal",
                        albumId = c.getLong(iAlbumId),
                        durationMs = c.getLong(iDur),
                        path = c.getString(iData) ?: "",
                        dateAdded = c.getLong(iAdded),
                        size = c.getLong(iSize),
                    ),
                )
            }
        }
        out
    }
}
