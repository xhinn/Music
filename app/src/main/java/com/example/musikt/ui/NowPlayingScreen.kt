package com.example.musikt.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.example.musikt.MusicViewModel
import androidx.media3.common.util.UnstableApi

private val Grey = TextSecondary
private val ToolTint = Color(0xFFD8D8E0)

@UnstableApi
@Composable
fun NowPlayingScreen(vm: MusicViewModel, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val ui by vm.ui.collectAsStateWithLifecycle()
    val favs by vm.favorites.collectAsStateWithLifecycle()
    val sleepLeft by vm.sleepLeftMs.collectAsStateWithLifecycle()
    val song = ui.song
    val (glow, _) = coverColors(song?.seed ?: "x")
    var sheet by remember { mutableIntStateOf(0) }
    var drag by remember { mutableStateOf<Float?>(null) }
    val duration = ui.durationMs.coerceAtLeast(1L)
    val position = drag ?: ui.positionMs.toFloat()
    // Sampul sedikit mengecil saat jeda dan membesar saat diputar.
    val coverScale by animateFloatAsState(if (ui.isPlaying) 1f else .9f, tween(350), label = "coverScale")

    val header: @Composable () -> Unit = {
            Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.KeyboardArrowDown, "Tutup", Modifier.size(30.dp))
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SEDANG DIPUTAR", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, color = Grey)
                    if (ui.queue.isNotEmpty()) {
                        Text("${ui.queueIndex + 1} dari ${ui.queue.size}", fontSize = 12.sp, color = Grey)
                    }
                }
                Spacer(Modifier.width(40.dp))
            }
    }
    val coverBlock: @Composable (Modifier) -> Unit = { coverModifier ->
        Cover(
                song, song?.seed ?: "x", 32.dp,
                coverModifier.aspectRatio(1f)
                    .graphicsLayer { scaleX = coverScale; scaleY = coverScale }
                    .shadow(28.dp, RoundedCornerShape(32.dp), ambientColor = glow, spotColor = glow),
                px = 700,
            )
    }
    val controls: @Composable () -> Unit = {
            Spacer(Modifier.height(30.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        song?.title ?: "", fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            song?.artist ?: "", fontSize = 16.sp, color = Grey, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false),
                        )
                        if (song != null) FormatBadge(song.format, Modifier.padding(start = 8.dp))
                    }
                }
                if (song != null) {
                    val fav = song.id in favs
                    Box(
                        Modifier.size(46.dp).solid(CircleShape, Surface2).clickable { vm.toggleFavorite(song.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            if (fav) "Hapus favorit" else "Favorit", tint = if (fav) Accent else Color.White,
                        )
                    }
                }
            }
            Slider(
                value = position.coerceIn(0f, duration.toFloat()),
                onValueChange = { drag = it },
                onValueChangeFinished = { drag?.let { vm.seekTo(it.toLong()) }; drag = null },
                valueRange = 0f..duration.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White, activeTrackColor = Accent, inactiveTrackColor = Color.White.copy(alpha = .18f),
                ),
                modifier = Modifier.padding(top = 14.dp),
            )
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                Text(position.toLong().asClock(), Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Grey)
                Text("-" + (duration - position.toLong()).asClock(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Grey)
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(vm::toggleShuffle) { Icon(Icons.Rounded.Shuffle, "Acak", tint = if (ui.shuffle) Accent else Grey) }
                IconButton(vm::previous, Modifier.size(56.dp)) { Icon(Icons.Rounded.SkipPrevious, "Sebelumnya", Modifier.size(40.dp)) }
                Box(
                    Modifier.size(76.dp).shadow(18.dp, CircleShape, ambientColor = glow, spotColor = glow)
                        .clip(CircleShape).background(Color.White).clickable(onClick = vm::togglePlay),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (ui.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        if (ui.isPlaying) "Jeda" else "Putar", Modifier.size(40.dp), tint = Color(0xFF111111),
                    )
                }
                IconButton(vm::next, Modifier.size(56.dp)) { Icon(Icons.Rounded.SkipNext, "Berikutnya", Modifier.size(40.dp)) }
                IconButton(vm::cycleRepeat) {
                    Icon(
                        if (ui.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, "Ulangi",
                        tint = if (ui.repeatMode == Player.REPEAT_MODE_OFF) Grey else Accent,
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ToolButton(Icons.Rounded.Equalizer, "Equalizer", false, Modifier.weight(1f)) { sheet = 1 }
                ToolButton(Icons.Rounded.Bedtime, "Timer tidur", sleepLeft != null, Modifier.weight(1f)) { sheet = 2 }
                ToolButton(Icons.Rounded.QueueMusic, "Antrean", false, Modifier.weight(1f)) { sheet = 3 }
            }
            sleepLeft?.let {
                Text("Musik berhenti dalam ${it.asClock()}", fontSize = 12.sp, color = AccentSoft, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 12.dp))
            }
            Spacer(Modifier.height(8.dp))
    }

    BoxWithConstraints(
        Modifier.fillMaxSize().background(Bg)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(glow.copy(alpha = .50f), Color.Transparent),
                        center = Offset(size.width / 2, size.height * .20f), radius = size.width * 1.15f,
                    ),
                )
            }
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        // Tablet landscape: sampul di kiri, kontrol di kanan. Lainnya: satu kolom di tengah.
        val twoPane = maxWidth >= 700.dp && maxWidth > maxHeight
        if (twoPane) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 48.dp)) {
                header()
                Row(Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f).fillMaxHeight().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                        coverBlock(Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.width(48.dp))
                    Column(
                        Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                    ) { controls() }
                }
            }
        } else {
            Column(
                Modifier.align(Alignment.TopCenter).widthIn(max = 520.dp).fillMaxSize()
                    .statusBarsPadding().navigationBarsPadding()
                    .verticalScroll(rememberScrollState()).padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                header()
                Spacer(Modifier.height(14.dp))
                coverBlock(Modifier.fillMaxWidth())
                controls()
            }
        }
    }
    when (sheet) {
        1 -> EqualizerSheet(vm) { sheet = 0 }
        2 -> SleepSheet(vm) { sheet = 0 }
        3 -> QueueSheet(vm) { sheet = 0 }
    }
}

@Composable
private fun ToolButton(icon: ImageVector, label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val tint = if (active) AccentSoft else ToolTint
    Column(
        modifier.height(62.dp).solid(RoundedCornerShape(20.dp), Surface2).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, label, Modifier.size(22.dp), tint = tint)
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = tint, maxLines = 1, modifier = Modifier.padding(top = 4.dp))
    }
}
