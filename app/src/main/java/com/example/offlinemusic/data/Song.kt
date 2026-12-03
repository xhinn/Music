package com.example.offlinemusic.data

import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val path: String,
    val dateAdded: Long,
    val size: Long,
) {
    val uri: Uri get() = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
    val artUri: Uri get() = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), albumId)
    val format: String get() = path.substringAfterLast('.', "").uppercase().ifEmpty { "AUDIO" }
    val folder: String get() = path.substringBeforeLast('/', "").substringAfterLast('/').ifEmpty { "Penyimpanan" }
}

enum class GroupKind { Album, Artist, Folder }

data class SongGroup(val kind: GroupKind, val name: String)
