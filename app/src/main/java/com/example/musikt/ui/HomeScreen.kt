package com.example.musikt.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.musikt.MusicViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.media3.common.util.UnstableApi

private fun greeting(hour: Int): String = when (hour) {
    in 4..10 -> "Selamat pagi"
    in 11..14 -> "Selamat siang"
    in 15..17 -> "Selamat sore"
    else -> "Selamat malam"
}

@UnstableApi
@Composable
fun HomeScreen(vm: MusicViewModel, onScan: () -> Unit) {
    val songs by vm.songs.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val counts by vm.playCounts.collectAsStateWithLifecycle()
    val np = LocalNowPlaying.current
    val recent = remember(songs) { songs.sortedByDescending { it.dateAdded }.take(10) }
    val top = remember(songs, counts) {
        songs.filter { (counts[it.id] ?: 0) > 0 }.sortedByDescending { counts[it.id] ?: 0 }.take(5)
    }
    val last = remember(songs) { vm.lastPlayed(songs) }
    val date = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("id", "ID"))) }
    val hello = remember { greeting(LocalTime.now().hour) }
    val sizeText = remember(songs) {
        val gb = songs.sumOf { it.size } / 1_073_741_824.0
        if (gb >= 1) "%.1f GB".format(gb) else "%d MB".format((gb * 1024).toInt())
    }

    LazyColumn(
        Modifier.statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 200.dp),
    ) {
        item { ScreenHeader(date, hello, Icons.Rounded.Refresh, onScan) }
        if (songs.isEmpty()) {
            item { EmptyState(loading, onScan) }
            return@LazyColumn
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill("${songs.size} lagu", Icons.Rounded.MusicNote)
                Pill("${songs.map { it.album }.distinct().size} album", Icons.Rounded.Album)
                Pill(sizeText, Icons.Rounded.SdStorage)
            }
        }
        item {
            val isCurrent = last != null && np.id == last.id
            Box(
                Modifier.padding(top = 18.dp).fillMaxWidth().height(224.dp)
                    .shadow(16.dp, RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .clickable {
                        if (isCurrent) vm.togglePlay() else vm.play(songs, songs.indexOf(last).coerceAtLeast(0))
                    },
            ) {
                Cover(last, last?.seed ?: "hero", 0.dp, Modifier.fillMaxSize(), px = 600, showIcon = false)
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = .10f),
                            .45f to Color.Transparent,
                            1f to Color.Black.copy(alpha = .78f),
                        ),
                    ),
                )
                Text(
                    if (isCurrent && np.playing) "SEDANG DIPUTAR" else "LANJUTKAN",
                    Modifier.align(Alignment.TopStart).padding(18.dp)
                        .clip(CircleShape).background(Color.Black.copy(alpha = .35f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Color.White,
                )
                Row(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 20.dp, end = 16.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            last?.title ?: "", fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.ExtraBold,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            last?.subtitle ?: "", fontSize = 14.sp, color = Color.White.copy(alpha = .78f),
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    Box(
                        Modifier.size(56.dp).shadow(10.dp, CircleShape).clip(CircleShape).background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (isCurrent && np.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            if (isCurrent && np.playing) "Jeda" else "Putar", Modifier.size(32.dp), tint = Color(0xFF111111),
                        )
                    }
                }
            }
        }
        item {
            Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction("Putar Acak", Icons.Rounded.Shuffle, true, Modifier.weight(1f)) { vm.playShuffled(songs) }
                QuickAction("Putar Semua", Icons.Rounded.PlayArrow, false, Modifier.weight(1f)) { vm.play(songs, 0) }
            }
        }
        item { SectionHeader("Baru Ditambahkan") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(recent, key = { it.id }) { s ->
                    Column(Modifier.width(140.dp).clip(RoundedCornerShape(24.dp)).clickable { vm.play(recent, recent.indexOf(s)) }) {
                        Box {
                            Cover(s, s.seed, 24.dp, Modifier.size(140.dp))
                            if (np.id == s.id) {
                                Box(
                                    Modifier.align(Alignment.BottomStart).padding(10.dp).size(30.dp)
                                        .clip(CircleShape).background(Color.Black.copy(alpha = .55f)),
                                    contentAlignment = Alignment.Center,
                                ) { EqualizerBars(np.playing) }
                            }
                        }
                        Text(
                            s.title, Modifier.padding(top = 10.dp), fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            color = if (np.id == s.id) AccentSoft else Color.White,
                        )
                        Text(s.subtitle, color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (top.isNotEmpty()) {
            item { SectionHeader("Paling Sering Diputar") }
            items(top, key = { "top${it.id}" }) { s ->
                SongRow(s, { vm.play(top, top.indexOf(s)) }, rank = top.indexOf(s) + 1)
            }
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, primary: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(48.dp)
            .then(if (primary) Modifier.clip(CircleShape).background(Brush.linearGradient(listOf(AccentSoft, Accent))) else Modifier.glass(CircleShape))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null, Modifier.size(20.dp), tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun EmptyState(loading: Boolean, onScan: () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().padding(top = 100.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(96.dp).clip(CircleShape).background(Surface2), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.MusicNote, null, Modifier.size(44.dp), tint = AccentSoft)
        }
        Text(
            if (loading) "Memindai musik…" else "Belum ada musik",
            Modifier.padding(top = 22.dp), fontSize = 20.sp, fontWeight = FontWeight.Bold,
        )
        Text(
            "Salin file musik ke folder Music di HP, lalu pindai ulang.",
            Modifier.padding(top = 8.dp, start = 24.dp, end = 24.dp),
            color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
        if (!loading) {
            Row(
                Modifier.padding(top = 22.dp).height(46.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(AccentSoft, Accent))).clickable(onClick = onScan)
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Refresh, null, Modifier.size(20.dp), tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Pindai Ulang", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
