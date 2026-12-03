package com.example.musikt.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.musikt.MusicViewModel
import com.example.musikt.data.SongGroup
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.media3.common.util.UnstableApi

@UnstableApi
@Composable
fun App(vm: MusicViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    var group by remember { mutableStateOf<SongGroup?>(null) }
    // Hanya berubah saat lagu / status putar berganti (bukan tiap 500 ms saat posisi bergerak),
    // sehingga daftar lagu tidak ikut tergambar ulang terus-menerus.
    val nowPlaying by remember(vm) {
        vm.ui.map { NowPlaying(it.song?.id, it.isPlaying, it.song?.seed) }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(NowPlaying())
    val tint by animateColorAsState(
        nowPlaying.seed?.let { coverColors(it).first } ?: Accent, label = "bgTint",
    )

    CompositionLocalProvider(LocalNowPlaying provides nowPlaying) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Tablet / layar lebar: navigasi di samping, konten dibatasi lebarnya dan di tengah.
            val wide = maxWidth >= 600.dp
            val screens: @Composable () -> Unit = {
                Box(Modifier.fillMaxSize()) {
                    Box(Modifier.align(Alignment.TopCenter).widthIn(max = 760.dp).fillMaxSize()) {
                        when (tab) {
                            0 -> HomeScreen(vm, onScan = vm::reload)
                            1 -> LibraryScreen(vm, onScan = vm::reload, onOpenGroup = { group = it })
                            else -> SearchScreen(vm, onOpenGroup = { group = it })
                        }
                    }
                }
            }
            if (wide) {
                Row(Modifier.fillMaxSize()) {
                    SideRail(tab, onSelect = { tab = it; group = null })
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        AppBackground(tint = tint) { screens() }
                        group?.let { g -> DetailScreen(vm, g, onBack = { group = null }) }
                        Dock(
                            vm, tab, onSelect = {}, onOpenPlayer = { showPlayer = true },
                            Modifier.align(Alignment.BottomCenter).widthIn(max = 760.dp), showTabs = false,
                        )
                    }
                }
            } else {
                Box(Modifier.fillMaxSize()) {
                    AppBackground(tint = tint) { screens() }
                    group?.let { g -> DetailScreen(vm, g, onBack = { group = null }) }
                    Dock(vm, tab, onSelect = { tab = it; group = null }, onOpenPlayer = { showPlayer = true }, Modifier.align(Alignment.BottomCenter))
                }
            }
            AnimatedVisibility(showPlayer, enter = slideInVertically { it }, exit = slideOutVertically { it }) {
                NowPlayingScreen(vm, onClose = { showPlayer = false })
            }
        }
    }
}

/** Mini player + tab bar di atas gradien pudar, supaya daftar yang di-scroll tidak menimpa teks bar. */
@UnstableApi
@Composable
private fun Dock(vm: MusicViewModel, tab: Int, onSelect: (Int) -> Unit, onOpenPlayer: () -> Unit, modifier: Modifier, showTabs: Boolean = true) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    Column(
        modifier.fillMaxWidth().dockScrim().padding(top = 36.dp).navigationBarsPadding().padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (ui.song != null) MiniPlayer(ui, onOpen = onOpenPlayer, onToggle = vm::togglePlay, onNext = vm::next)
        if (showTabs) FloatingBar(tab, onSelect)
    }
}

@Composable
fun PermissionScreen(onGrant: () -> Unit) {
    AppBackground {
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(96.dp).clip(CircleShape).background(Accent), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.MusicNote, null, Modifier.size(48.dp), tint = Color.White)
            }
            Text("Izinkan akses musik", Modifier.padding(top = 28.dp), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "Aplikasi perlu membaca file musik di HP kamu. Semua tetap offline dan tidak ada data yang dikirim ke mana pun.",
                Modifier.padding(top = 10.dp), color = TextSecondary, fontSize = 15.sp, textAlign = TextAlign.Center,
            )
            Button(
                onGrant, Modifier.padding(top = 28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White),
            ) { Text("Beri Izin", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) }
            Text(
                "Jika dialog tidak muncul, aktifkan izin di Pengaturan > Aplikasi > Musikt.",
                Modifier.padding(top = 16.dp), color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center,
            )
        }
    }
}
