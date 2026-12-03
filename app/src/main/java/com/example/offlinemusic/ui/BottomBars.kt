package com.example.offlinemusic.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.offlinemusic.PlayerUi

private val AccentBrush = Brush.linearGradient(listOf(AccentSoft, Accent))

private fun Modifier.accentPill(): Modifier =
    this.shadow(10.dp, CircleShape, ambientColor = Accent, spotColor = Accent)
        .clip(CircleShape).background(AccentBrush)

/** Tab bar melayang: kapsul kaca (Beranda, Pustaka) + tombol bulat Cari. */
@Composable
fun FloatingBar(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 20.dp).height(64.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            Modifier.weight(1f).fillMaxHeight().glass(CircleShape).padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            NavItem(Icons.Filled.Home, "Beranda", selected == 0, Modifier.weight(1f)) { onSelect(0) }
            NavItem(Icons.Filled.LibraryMusic, "Pustaka", selected == 1, Modifier.weight(1f)) { onSelect(1) }
        }
        Box(
            Modifier.size(64.dp).then(if (selected == 2) Modifier.accentPill() else Modifier.glass(CircleShape))
                .clickable { onSelect(2) },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.Search, "Cari", Modifier.size(26.dp), tint = Color.White) }
    }
}

@Composable
private fun NavItem(icon: ImageVector, label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.fillMaxHeight().then(if (active) Modifier.accentPill() else Modifier.clip(CircleShape))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, label, Modifier.size(24.dp), tint = if (active) Color.White else Color(0xFFB4B4C0))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else Color(0xFFB4B4C0), maxLines = 1)
    }
}

@Composable
fun MiniPlayer(ui: PlayerUi, onOpen: () -> Unit, onToggle: () -> Unit, onNext: () -> Unit) {
    val song = ui.song ?: return
    val frac = if (ui.durationMs > 0) (ui.positionMs.toFloat() / ui.durationMs).coerceIn(0f, 1f) else 0f
    Box(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(64.dp)
            .shadow(12.dp, RoundedCornerShape(22.dp))
            .glass(RoundedCornerShape(22.dp)).clickable(onClick = onOpen),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 6.dp).fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
            Cover(song, song.album, 14.dp, Modifier.size(48.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(song.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.artist, fontSize = 13.sp, color = Color(0xFFB4B4C0), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onToggle) { Icon(if (ui.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (ui.isPlaying) "Jeda" else "Putar", Modifier.size(28.dp)) }
            IconButton(onNext) { Icon(Icons.Filled.SkipNext, "Berikutnya", Modifier.size(28.dp)) }
        }
        Box(
            Modifier.align(Alignment.BottomCenter).padding(horizontal = 14.dp).fillMaxWidth().height(3.dp)
                .clip(CircleShape).background(Color.White.copy(alpha = .14f)),
        ) {
            Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(Accent))
        }
    }
}
