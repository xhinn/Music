package com.example.musikt.data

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

    /** Dipakai untuk warna sampul pengganti, supaya tiap lagu punya warna berbeda. */
    val seed: String get() = title
    val hasArtist: Boolean get() = artist != UNKNOWN_ARTIST

    /** Baris kedua di daftar: nama artis, atau info file jika artis tidak ada. */
    val subtitle: String get() = if (hasArtist) artist else "$format · ${formatSize(size)}"

    companion object {
        const val UNKNOWN_ARTIST = "Artis tidak dikenal"
    }
}

fun formatSize(bytes: Long): String {
    val mb = bytes / 1_048_576.0
    return if (mb >= 1) "%.1f MB".format(mb) else "%d KB".format(bytes / 1024)
}

private val siteTag = Regex("^[A-Za-z0-9]+\\.(to|com|net|app|io|org|cc|me|co|id)[_\\-\\s]+", RegexOption.IGNORE_CASE)
private val qualityTail = Regex("[_\\-\\s]+\\d{1,3}[_\\-\\s]+\\d{2,3}k(bps)?$", RegexOption.IGNORE_CASE)
private val kbpsTail = Regex("[_\\-\\s]*[\\(\\[]?\\d{2,3}\\s?kbps[\\)\\]]?$", RegexOption.IGNORE_CASE)

/** Merapikan judul dari nama file unduhan: buang tag situs, garis bawah, dan sufiks kualitas. */
fun cleanTitle(raw: String): String {
    var t = raw.trim()
    t = t.replace(Regex("\\.(mp3|m4a|aac|flac|wav|ogg|opus)$", RegexOption.IGNORE_CASE), "")
    t = siteTag.replace(t, "")
    t = qualityTail.replace(t, "")
    t = kbpsTail.replace(t, "")
    t = t.replace('_', ' ').replace(Regex("\\s{2,}"), " ").trim(' ', '-', '.')
    return t.ifEmpty { raw.trim() }
}

enum class GroupKind { Album, Artist, Folder }

data class SongGroup(val kind: GroupKind, val name: String)
