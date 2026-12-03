package com.example.offlinemusic.data

import android.content.Context

/** Penyimpanan kecil di perangkat: favorit, jumlah putar, lagu terakhir, pengaturan equalizer. */
class LocalStore(context: Context) {
    private val sp = context.getSharedPreferences("music", Context.MODE_PRIVATE)

    fun favorites(): Set<Long> =
        (sp.getStringSet("fav", emptySet()) ?: emptySet()).mapNotNull { it.toLongOrNull() }.toSet()

    fun saveFavorites(ids: Set<Long>) {
        sp.edit().putStringSet("fav", ids.map { it.toString() }.toSet()).apply()
    }

    fun playCounts(): Map<Long, Int> {
        val out = HashMap<Long, Int>()
        for ((k, v) in sp.all) {
            if (k.startsWith("c_") && v is Int) k.removePrefix("c_").toLongOrNull()?.let { out[it] = v }
        }
        return out
    }

    fun savePlayCount(id: Long, n: Int) { sp.edit().putInt("c_$id", n).apply() }

    var lastId: Long
        get() = sp.getLong("last", -1L)
        set(v) { sp.edit().putLong("last", v).apply() }

    var eqEnabled: Boolean
        get() = sp.getBoolean("eq_on", true)
        set(v) { sp.edit().putBoolean("eq_on", v).apply() }

    var eqLevels: String
        get() = sp.getString("eq_levels", "") ?: ""
        set(v) { sp.edit().putString("eq_levels", v).apply() }
}
