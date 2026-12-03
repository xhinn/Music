package com.example.musikt

import android.app.Application
import android.content.ComponentName
import android.media.audiofx.Equalizer
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.musikt.data.LocalStore
import com.example.musikt.data.MediaRepository
import com.example.musikt.data.Song
import com.example.musikt.player.MusicService
import com.example.musikt.player.PlayerHolder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import androidx.media3.common.util.UnstableApi

data class PlayerUi(
    val song: Song? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val queue: List<Song> = emptyList(),
    val queueIndex: Int = 0,
)

data class EqBand(val hz: Int, val level: Int)

data class EqUi(
    val available: Boolean = false,
    val enabled: Boolean = true,
    val bands: List<EqBand> = emptyList(),
    val presets: List<String> = emptyList(),
    val preset: Int = -1,
    val minLevel: Int = 0,
    val maxLevel: Int = 0,
)

@UnstableApi
class MusicViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = MediaRepository(app)
    private val store = LocalStore(app)
    val player: ExoPlayer = PlayerHolder.get(app)

    // Menghubungkan UI ke MusicService supaya notifikasi & kontrol layar kunci aktif.
    private val controllerFuture =
        MediaController.Builder(app, SessionToken(app, ComponentName(app, MusicService::class.java))).buildAsync()

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()
    private val _favs = MutableStateFlow(store.favorites())
    val favorites: StateFlow<Set<Long>> = _favs.asStateFlow()
    private val _counts = MutableStateFlow(store.playCounts())
    val playCounts: StateFlow<Map<Long, Int>> = _counts.asStateFlow()
    private val _ui = MutableStateFlow(PlayerUi())
    val ui: StateFlow<PlayerUi> = _ui.asStateFlow()
    private val _sleep = MutableStateFlow<Long?>(null)
    val sleepLeftMs: StateFlow<Long?> = _sleep.asStateFlow()
    private val _eq = MutableStateFlow(EqUi())
    val eq: StateFlow<EqUi> = _eq.asStateFlow()

    private var byId: Map<Long, Song> = emptyMap()
    private var eqObj: Equalizer? = null
    private var sleepJob: Job? = null

    init {
        player.addListener(object : Player.Listener {
            override fun onEvents(p: Player, events: Player.Events) = refresh()
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val id = mediaItem?.mediaId?.toLongOrNull() ?: return
                store.lastId = id
                if (reason != Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT) bump(id)
            }
            override fun onAudioSessionIdChanged(audioSessionId: Int) = attachEq(audioSessionId)
        })
        attachEq(player.audioSessionId)
        viewModelScope.launch {
            while (isActive) {
                if (player.isPlaying) _ui.update { it.copy(positionMs = player.currentPosition) }
                delay(500)
            }
        }
        refresh()
    }

    // ---------- Pustaka ----------
    fun reload() {
        viewModelScope.launch {
            _loading.value = true
            val list = repo.loadSongs()
            byId = list.associateBy { it.id }
            _songs.value = list
            _loading.value = false
            refresh()
        }
    }

    fun lastPlayed(list: List<Song>): Song? = list.firstOrNull { it.id == store.lastId } ?: list.firstOrNull()

    private fun bump(id: Long) {
        val n = (_counts.value[id] ?: 0) + 1
        store.savePlayCount(id, n)
        _counts.value = _counts.value + (id to n)
    }

    fun toggleFavorite(id: Long) {
        val next = if (id in _favs.value) _favs.value - id else _favs.value + id
        store.saveFavorites(next)
        _favs.value = next
    }

    // ---------- Pemutar ----------
    private fun Song.toItem(): MediaItem = MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder().setTitle(title).setArtist(artist).setAlbumTitle(album).setArtworkUri(artUri).build(),
        )
        .build()

    fun play(list: List<Song>, index: Int) {
        if (list.isEmpty()) return
        player.setMediaItems(list.map { it.toItem() }, index.coerceIn(list.indices), 0L)
        player.prepare()
        player.play()
    }

    fun playShuffled(list: List<Song>) {
        if (list.isEmpty()) return
        player.shuffleModeEnabled = true
        play(list, list.indices.random())
    }

    fun togglePlay() {
        if (player.isPlaying) player.pause() else {
            if (player.playbackState == Player.STATE_IDLE) player.prepare()
            // Setelah lagu terakhir selesai, play() saja tidak melakukan apa-apa: ulang dari awal antrean.
            if (player.playbackState == Player.STATE_ENDED) player.seekToDefaultPosition(player.currentMediaItemIndex.coerceAtLeast(0))
            player.play()
        }
    }

    fun next() = player.seekToNextMediaItem()
    fun previous() { if (player.currentPosition > 3000) player.seekTo(0) else player.seekToPreviousMediaItem() }
    fun seekTo(ms: Long) = player.seekTo(ms)
    fun toggleShuffle() { player.shuffleModeEnabled = !player.shuffleModeEnabled }
    fun cycleRepeat() {
        player.repeatMode = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }
    fun jumpTo(index: Int) { player.seekTo(index, 0L); player.play() }

    private fun refresh() {
        val queue = ArrayList<Song>(player.mediaItemCount)
        for (i in 0 until player.mediaItemCount) {
            val id = player.getMediaItemAt(i).mediaId.toLongOrNull() ?: continue
            byId[id]?.let { queue.add(it) }
        }
        val curId = player.currentMediaItem?.mediaId?.toLongOrNull()
        val cur = if (curId != null) byId[curId] else null
        val dur = if (player.duration == C.TIME_UNSET) (cur?.durationMs ?: 0L) else player.duration
        _ui.value = PlayerUi(
            song = cur, isPlaying = player.isPlaying, positionMs = player.currentPosition, durationMs = dur,
            shuffle = player.shuffleModeEnabled, repeatMode = player.repeatMode,
            queue = queue, queueIndex = player.currentMediaItemIndex,
        )
    }

    // ---------- Timer tidur ----------
    fun startSleep(minutes: Int) {
        sleepJob?.cancel()
        val end = SystemClock.elapsedRealtime() + minutes * 60_000L
        sleepJob = viewModelScope.launch {
            while (true) {
                val left = end - SystemClock.elapsedRealtime()
                if (left <= 0) break
                _sleep.value = left
                delay(1000)
            }
            player.pause()
            _sleep.value = null
        }
    }

    fun cancelSleep() { sleepJob?.cancel(); _sleep.value = null }

    // ---------- Equalizer ----------
    private fun attachEq(session: Int) {
        eqObj?.release()
        eqObj = null
        if (session == C.AUDIO_SESSION_ID_UNSET) return
        try {
            val e = Equalizer(0, session)
            e.setEnabled(store.eqEnabled)
            val saved = store.eqLevels.split(",").mapNotNull { it.toShortOrNull() }
            if (saved.size == e.numberOfBands.toInt()) {
                saved.forEachIndexed { i, l -> e.setBandLevel(i.toShort(), l) }
            }
            eqObj = e
            publishEq(-1)
        } catch (t: Throwable) {
            _eq.value = EqUi()
        }
    }

    private fun publishEq(preset: Int) {
        val e = eqObj ?: return
        val range = e.bandLevelRange
        _eq.value = EqUi(
            available = true,
            enabled = e.getEnabled(),
            bands = (0 until e.numberOfBands.toInt()).map {
                EqBand(e.getCenterFreq(it.toShort()) / 1000, e.getBandLevel(it.toShort()).toInt())
            },
            presets = (0 until e.numberOfPresets.toInt()).map { e.getPresetName(it.toShort()) },
            preset = preset,
            minLevel = range[0].toInt(),
            maxLevel = range[1].toInt(),
        )
    }

    private fun saveEq() {
        val e = eqObj ?: return
        store.eqLevels = (0 until e.numberOfBands.toInt()).joinToString(",") { e.getBandLevel(it.toShort()).toString() }
    }

    fun setEqBand(index: Int, level: Int) {
        eqObj?.setBandLevel(index.toShort(), level.toShort()); saveEq(); publishEq(-1)
    }

    fun setEqPreset(index: Int) {
        eqObj?.usePreset(index.toShort()); saveEq(); publishEq(index)
    }

    fun setEqEnabled(on: Boolean) {
        eqObj?.setEnabled(on); store.eqEnabled = on; publishEq(_eq.value.preset)
    }

    override fun onCleared() {
        eqObj?.release()
        MediaController.releaseFuture(controllerFuture)
        super.onCleared()
    }
}
