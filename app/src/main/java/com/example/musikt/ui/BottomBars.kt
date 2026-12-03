package com.example.musikt.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.musikt.PlayerUi

private val AccentBrush = Brush.linearGradient(listOf(AccentSoft, Accent))
private val NavIdle = Color(0xFFB4B4C0)

private fun Modifier.accentPill(): Modifier =
    this.shadow(8.dp, CircleShape, ambientColor = Accent, spotColor = Accent)
        .clip(CircleShape).background(AccentBrush)

/**
 * Dasar gradien di belakang mini player + tab bar. Konten yang di-scroll memudar ke warna latar
 * sebelum sampai ke bar, jadi teks tidak lagi bertumpuk dengan judul lagu di mini player.
 */
fun Modifier.dockScrim(): Modifier = this.background(
    Brush.verticalGradient(
        0f to Color.Transparent,
        .30f to Bg.copy(alpha = .94f),
        1f to Bg,
    ),
)

/** Tab bar melayang: kapsul padat (Beranda, Pustaka) + tombol bulat Cari. */
@Composable
fun FloatingBar(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 20.dp).height(64.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            Modifier.weight(1f).fillMaxHeight().shadow(10.dp, CircleShape).solid(CircleShape, Surface2).padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            NavItem(Icons.Rounded.Home, "Beranda", selected == 0, Modifier.weight(1f)) { onSelect(0) }
            NavItem(Icons.Rounded.LibraryMusic, "Pustaka", selected == 1, Modifier.weight(1f)) { onSelect(1) }
        }
        Box(
            Modifier.size(64.dp)
                .then(if (selected == 2) Modifier.accentPill() else Modifier.shadow(10.dp, CircleShape).solid(CircleShape, Surface2))
                .clickable { onSelect(2) },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.Search, "Cari", Modifier.size(26.dp), tint = Color.White) }
    }
}

@Composable
private fun NavItem(icon: ImageVector, label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val tint by animateColorAsState(if (active) Color.White else NavIdle, label = "navTint")
    Row(
        modifier.fillMaxHeight().then(if (active) Modifier.accentPill() else Modifier.clip(CircleShape))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, label, Modifier.size(24.dp), tint = tint)
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = tint, maxLines = 1)
    }
}

@Composable
fun MiniPlayer(ui: PlayerUi, onOpen: () -> Unit, onToggle: () -> Unit, onNext: () -> Unit) {
    val song = ui.song ?: return
    val frac = if (ui.durationMs > 0) (ui.positionMs.toFloat() / ui.durationMs).coerceIn(0f, 1f) else 0f
    Box(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(66.dp)
            .shadow(14.dp, RoundedCornerShape(24.dp))
            .solid(RoundedCornerShape(24.dp), Surface2).clickable(onClick = onOpen),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 9.dp, end = 10.dp, bottom = 3.dp).fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Cover(song, song.seed, 15.dp, Modifier.size(48.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(song.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.subtitle, fontSize = 13.sp, color = NavIdle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color.White).clickable(onClick = onToggle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (ui.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    if (ui.isPlaying) "Jeda" else "Putar", Modifier.size(26.dp), tint = Color(0xFF111111),
                )
            }
            Box(Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onNext), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.SkipNext, "Berikutnya", Modifier.size(28.dp))
            }
        }
        Box(
            Modifier.align(Alignment.BottomCenter).padding(horizontal = 18.dp, vertical = 6.dp).fillMaxWidth().height(3.dp)
                .clip(CircleShape).background(Color.White.copy(alpha = .12f)),
        ) {
            Box(Modifier.fillMaxWidth(frac).fillMaxHeight().clip(CircleShape).background(AccentBrush))
        }
    }
}

/** Navigasi samping untuk layar lebar (tablet): pengganti tab bar melayang. */
@Composable
fun SideRail(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxHeight().width(104.dp).background(Surface1)
            .statusBarsPadding().navigationBarsPadding().padding(vertical = 24.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RailItem(Icons.Rounded.Home, "Beranda", selected == 0) { onSelect(0) }
        RailItem(Icons.Rounded.LibraryMusic, "Pustaka", selected == 1) { onSelect(1) }
        RailItem(Icons.Rounded.Search, "Cari", selected == 2) { onSelect(2) }
    }
}

@Composable
private fun RailItem(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    val tint by animateColorAsState(if (active) Color.White else NavIdle, label = "railTint")
    Column(
        Modifier.fillMaxWidth().height(72.dp)
            .then(if (active) Modifier.clip(RoundedCornerShape(20.dp)).background(AccentBrush) else Modifier.clip(RoundedCornerShape(20.dp)))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, label, Modifier.size(26.dp), tint = tint)
        Text(label, Modifier.padding(top = 4.dp), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = tint, maxLines = 1)
    }
}
