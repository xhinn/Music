package com.example.offlinemusic.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.offlinemusic.data.ArtLoader
import com.example.offlinemusic.data.Song

private val CoverPalette = listOf(
    0xFFFF6B8A to 0xFFB3123F, 0xFF7A72FF to 0xFF2A1F8F, 0xFF2DE08A to 0xFF0A7A5A,
    0xFFFFB340 to 0xFFD4560A, 0xFF38A6FF to 0xFF0A46C8, 0xFFD07BFF to 0xFF6A1FB0,
)

fun coverColors(seed: String): Pair<Color, Color> {
    val p = CoverPalette[(seed.hashCode() and 0x7fffffff) % CoverPalette.size]
    return Color(p.first) to Color(p.second)
}

fun Long.asClock(): String {
    val s = (this / 1000).coerceAtLeast(0)
    return "%d:%02d".format(s / 60, s % 60)
}

/** Sampul: gambar asli dari file musik, atau gradien + bentuk jika tidak ada. */
@Composable
fun Cover(song: Song?, seed: String, radius: Dp, modifier: Modifier = Modifier, px: Int = 300) {
    val ctx = LocalContext.current
    val (c1, c2) = coverColors(seed)
    val bmp by produceState<Bitmap?>(null, song?.id, px) {
        value = if (song != null) ArtLoader.load(ctx, song, px) else null
    }
    Box(modifier.clip(RoundedCornerShape(radius)).background(Brush.linearGradient(listOf(c1, c2)))) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                Color.White.copy(alpha = .22f), radius = size.minDimension * .39f,
                center = Offset(size.width * .88f, size.height * .88f),
            )
            drawCircle(
                Color.Black.copy(alpha = .30f), radius = size.minDimension * .15f,
                center = Offset(size.width * .29f, size.height * .29f),
            )
        }
        bmp?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
    }
}

@Composable
fun FormatBadge(text: String) {
    Text(
        text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC8C8D0),
        modifier = Modifier.padding(start = 6.dp).clip(RoundedCornerShape(5.dp))
            .background(Color.White.copy(alpha = .12f)).padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
fun ScreenHeader(caption: String, title: String, icon: ImageVector? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(caption, color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(title, fontSize = 36.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
        }
        if (icon != null) {
            Box(Modifier.size(44.dp).glass(CircleShape).clickable(onClick = onAction), contentAlignment = Alignment.Center) {
                Icon(icon, "Aksi", tint = AccentSoft, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, action: String? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 12.dp), verticalAlignment = Alignment.Bottom) {
        Text(title, Modifier.weight(1f), fontSize = 21.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.4).sp)
        if (action != null) Text(action, color = AccentSoft, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun Pill(text: String) {
    Box(Modifier.height(34.dp).glass(CircleShape).padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ChipRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { i, o ->
            val on = i == selected
            Box(
                Modifier.height(34.dp)
                    .then(if (on) Modifier.clip(CircleShape).background(Color.White) else Modifier.glass(CircleShape))
                    .clickable { onSelect(i) }.padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(o, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (on) Color.Black else Color.White)
            }
        }
    }
}

@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().height(40.dp).glass(CircleShape).padding(3.dp)) {
        options.forEachIndexed { i, o ->
            val on = i == selected
            Box(
                Modifier.weight(1f).fillMaxHeight().clip(CircleShape)
                    .background(if (on) Color.White.copy(alpha = .2f) else Color.Transparent)
                    .clickable { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) {
                Text(o, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (on) Color.White else TextSecondary)
            }
        }
    }
}

@Composable
fun SongRow(song: Song, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = .05f)).clickable(onClick = onClick).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cover(song, song.album, 14.dp, Modifier.size(52.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(song.title, Modifier.weight(1f, fill = false), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                FormatBadge(song.format)
            }
            Text(song.artist, color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 3.dp))
        }
        Text(song.durationMs.asClock(), color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp, end = 6.dp))
    }
}

@Composable
fun GroupRow(songs: List<Song>, title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = .05f)).clickable(onClick = onClick).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cover(songs.firstOrNull(), title, 14.dp, Modifier.size(52.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = TextSecondary, fontSize = 13.sp, maxLines = 1, modifier = Modifier.padding(top = 3.dp))
        }
    }
}
