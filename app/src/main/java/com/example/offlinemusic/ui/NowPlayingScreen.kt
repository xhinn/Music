package com.example.offlinemusic.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.example.offlinemusic.MusicViewModel
import androidx.media3.common.util.UnstableApi

private val Grey = Color(0xFF9A9AB8)

@UnstableApi
@Composable
fun NowPlayingScreen(vm: MusicViewModel, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val ui by vm.ui.collectAsStateWithLifecycle()
    val favs by vm.favorites.collectAsStateWithLifecycle()
    val sleepLeft by vm.sleepLeftMs.collectAsStateWithLifecycle()
    val song = ui.song
    val (glow, _) = coverColors(song?.album ?: "x")
    var sheet by remember { mutableIntStateOf(0) }
    var drag by remember { mutableStateOf<Float?>(null) }
    val duration = ui.durationMs.coerceAtLeast(1L)
    val position = drag ?: ui.positionMs.toFloat()

    Box(
        Modifier.fillMaxSize().background(Color(0xFF0B0A1C))
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(glow.copy(alpha = .55f), Color.Transparent),
                        center = Offset(size.width / 2, size.height * .22f), radius = size.width * 1.1f,
                    ),
                )
            }
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.fillMaxWidth().height(40.dp).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
                Box(Modifier.width(40.dp).height(5.dp).clip(CircleShape).background(Color.White.copy(alpha = .3f)))
            }
            Spacer(Modifier.height(10.dp))
            Cover(
                song, song?.album ?: "x", 30.dp,
                Modifier.fillMaxWidth().aspectRatio(1f).shadow(24.dp, RoundedCornerShape(30.dp)), px = 700,
            )
            Row(Modifier.fillMaxWidth().padding(top = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(song?.title ?: "", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(song?.artist ?: "", fontSize = 17.sp, color = Color(0xFFC4C0FF), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        if (song != null) FormatBadge(song.format)
                    }
                }
                if (song != null) {
                    val fav = song.id in favs
                    Box(Modifier.size(44.dp).glass(CircleShape).clickable { vm.toggleFavorite(song.id) }, contentAlignment = Alignment.Center) {
                        Icon(if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, if (fav) "Hapus favorit" else "Favorit", tint = AccentSoft)
                    }
                }
            }
            Slider(
                value = position.coerceIn(0f, duration.toFloat()),
                onValueChange = { drag = it },
                onValueChangeFinished = { drag?.let { vm.seekTo(it.toLong()) }; drag = null },
                valueRange = 0f..duration.toFloat(),
                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White, inactiveTrackColor = Color.White.copy(alpha = .18f)),
                modifier = Modifier.padding(top = 12.dp),
            )
            Row(Modifier.fillMaxWidth()) {
                Text(position.toLong().asClock(), Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFB8B8D8))
                Text("-" + (duration - position.toLong()).asClock(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFB8B8D8))
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(vm::toggleShuffle) { Icon(Icons.Filled.Shuffle, "Acak", tint = if (ui.shuffle) AccentSoft else Grey) }
                IconButton(vm::previous, Modifier.size(56.dp)) { Icon(Icons.Filled.SkipPrevious, "Sebelumnya", Modifier.size(40.dp)) }
                Box(
                    Modifier.size(80.dp).shadow(16.dp, CircleShape, ambientColor = Color(0xFF7A72FF), spotColor = Color(0xFF7A72FF))
                        .clip(CircleShape).background(Color.White).clickable(onClick = vm::togglePlay),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(if (ui.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (ui.isPlaying) "Jeda" else "Putar", Modifier.size(38.dp), tint = Color(0xFF14122E))
                }
                IconButton(vm::next, Modifier.size(56.dp)) { Icon(Icons.Filled.SkipNext, "Berikutnya", Modifier.size(40.dp)) }
                IconButton(vm::cycleRepeat) {
                    Icon(
                        if (ui.repeatMode == Player.REPEAT_MODE_ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat, "Ulangi",
                        tint = if (ui.repeatMode == Player.REPEAT_MODE_OFF) Grey else AccentSoft,
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 12.dp).height(60.dp).glass(CircleShape),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceAround,
            ) {
                IconButton({ sheet = 1 }) { Icon(Icons.Filled.Equalizer, "Equalizer", tint = Color(0xFFC8C8E8)) }
                IconButton({ sheet = 2 }) { Icon(Icons.Filled.Bedtime, "Timer tidur", tint = if (sleepLeft != null) AccentSoft else Color(0xFFC8C8E8)) }
                IconButton({ sheet = 3 }) { Icon(Icons.Filled.QueueMusic, "Antrean", tint = Color(0xFFC8C8E8)) }
            }
            sleepLeft?.let { Text("Timer tidur: ${it.asClock()}", fontSize = 12.sp, color = AccentSoft, modifier = Modifier.padding(bottom = 12.dp)) }
        }
    }
    when (sheet) {
        1 -> EqualizerSheet(vm) { sheet = 0 }
        2 -> SleepSheet(vm) { sheet = 0 }
        3 -> QueueSheet(vm) { sheet = 0 }
    }
}
