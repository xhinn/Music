package com.example.offlinemusic.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.LruCache
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Collections

/** Memuat sampul album dari file lagu / MediaStore. Hasil null = pakai sampul gradien. */
object ArtLoader {
    private val cache = LruCache<Long, Bitmap>(60)
    private val missing: MutableSet<Long> = Collections.synchronizedSet(HashSet())

    suspend fun load(context: Context, song: Song, px: Int): Bitmap? {
        val base = if (song.albumId > 0) song.albumId else -song.id
        val key = base * 2 + if (px >= 500) 1 else 0
        cache.get(key)?.let { return it }
        if (key in missing) return null
        return withContext(Dispatchers.IO) {
            try {
                val bmp = if (Build.VERSION.SDK_INT >= 29) {
                    context.contentResolver.loadThumbnail(song.uri, Size(px, px), null)
                } else {
                    context.contentResolver.openInputStream(song.artUri)?.use { BitmapFactory.decodeStream(it) }
                }
                if (bmp != null) cache.put(key, bmp) else missing.add(key)
                bmp
            } catch (e: Exception) {
                missing.add(key)
                null
            }
        }
    }
}
