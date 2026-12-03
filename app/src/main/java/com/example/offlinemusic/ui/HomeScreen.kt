package com.example.offlinemusic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.offlinemusic.MusicViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.media3.common.util.UnstableApi

@UnstableApi
@Composable
fun HomeScreen(vm: MusicViewModel, onScan: () -> Unit) {
    val songs by vm.songs.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val counts by vm.playCounts.collectAsStateWithLifecycle()
    val recent = remember(songs) { songs.sortedByDescending { it.dateAdded }.take(10) }
    val top = remember(songs, counts) {
        songs.filter { (counts[it.id] ?: 0) > 0 }.sortedByDescending { counts[it.id] ?: 0 }.take(5)
    }
    val last = remember(songs) { vm.lastPlayed(songs) }
    val date = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("id", "ID"))) }
    val sizeText = remember(songs) {
        val gb = songs.sumOf { it.size } / 1_073_741_824.0
        if (gb >= 1) "%.1f GB".format(gb) else "%d MB".format((gb * 1024).toInt())
    }

    LazyColumn(
        Modifier.statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 200.dp),
    ) {
        item { ScreenHeader(date, "Beranda", Icons.Filled.Refresh, onScan) }
        if (songs.isEmpty()) {
            item { EmptyState(loading) }
            return@LazyColumn
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill("${songs.size} lagu")
                Pill("${songs.map { it.album }.distinct().size} album")
                Pill(sizeText)
            }
        }
        item {
            Box(
                Modifier.padding(top = 18.dp).fillMaxWidth().height(204.dp).clip(RoundedCornerShape(30.dp))
                    .clickable { vm.play(songs, songs.indexOf(last).coerceAtLeast(0)) },
            ) {
                Cover(last, last?.album ?: "hero", 0.dp, Modifier.fillMaxWidth().height(204.dp), px = 600)
                Row(
                    Modifier.align(Alignment.BottomCenter).padding(12.dp).fillMaxWidth().height(64.dp)
                        .glass(RoundedCornerShape(22.dp)).padding(start = 16.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("LANJUTKAN", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = Color(0xFFC8C8F5))
                        Text(last?.title ?: "", fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.PlayArrow, "Putar", tint = Color(0xFF111111))
                    }
                }
            }
        }
        item { SectionHeader("Baru Ditambahkan") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(recent, key = { it.id }) { s ->
                    Column(Modifier.width(136.dp).clickable { vm.play(recent, recent.indexOf(s)) }) {
                        Cover(s, s.album, 24.dp, Modifier.size(136.dp))
                        Text(s.title, Modifier.padding(top = 10.dp), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(s.artist, color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (top.isNotEmpty()) {
            item { SectionHeader("Paling Sering Diputar") }
            items(top, key = { "top${it.id}" }) { s -> SongRow(s, { vm.play(top, top.indexOf(s)) }) }
        }
    }
}

@Composable
fun EmptyState(loading: Boolean) {
    Column(Modifier.fillMaxWidth().padding(top = 120.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (loading) "Memindai musik…" else "Belum ada musik", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(
            "Salin file musik ke folder Music di HP, lalu tekan tombol pindai ulang.",
            Modifier.padding(top = 8.dp, start = 24.dp, end = 24.dp),
            color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
    }
}
