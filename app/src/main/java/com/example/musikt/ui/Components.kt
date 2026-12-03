package com.example.musikt.ui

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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.geometry.CornerRadius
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
import com.example.musikt.data.ArtLoader
import com.example.musikt.data.Song
import com.example.musikt.data.formatSize

private val CoverPalette = listOf(
    0xFFFF6B8A to 0xFFB3123F, 0xFF7A72FF to 0xFF2A1F8F, 0xFF2DE08A to 0xFF0A7A5A,
    0xFFFFB340 to 0xFFD4560A, 0xFF38A6FF to 0xFF0A46C8, 0xFFD07BFF to 0xFF6A1FB0,
    0xFF22D3EE to 0xFF0E5E8A, 0xFFFF8A5B to 0xFF9C2A4B,
)

/** Info lagu yang sedang diputar, dibagikan ke semua daftar tanpa perlu dioper satu-satu. */
data class NowPlaying(val id: Long? = null, val playing: Boolean = false, val seed: String? = null)

val LocalNowPlaying = compositionLocalOf { NowPlaying() }

fun coverColors(seed: String): Pair<Color, Color> {
    val p = CoverPalette[(seed.hashCode() and 0x7fffffff) % CoverPalette.size]
    return Color(p.first) to Color(p.second)
}

fun Long.asClock(): String {
    val s = (this / 1000).coerceAtLeast(0)
    return "%d:%02d".format(s / 60, s % 60)
}

/** Sampul: gambar asli dari file musik, atau gradien + ikon nada jika tidak ada. */
@Composable
fun Cover(song: Song?, seed: String, radius: Dp, modifier: Modifier = Modifier, px: Int = 300, showIcon: Boolean = true) {
    val ctx = LocalContext.current
    val (c1, c2) = coverColors(seed)
    val bmp by produceState<Bitmap?>(null, song?.id, px) {
        value = if (song != null) ArtLoader.load(ctx, song, px) else null
    }
    Box(
        modifier.clip(RoundedCornerShape(radius)).background(Brush.linearGradient(listOf(c1, c2))),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                Color.White.copy(alpha = .16f), radius = size.minDimension * .42f,
                center = Offset(size.width * .92f, size.height * .95f),
            )
            drawCircle(
                Color.Black.copy(alpha = .14f), radius = size.minDimension * .30f,
                center = Offset(size.width * .05f, size.height * .08f),
            )
        }
        if (bmp == null && showIcon) {
            Icon(Icons.Rounded.MusicNote, null, Modifier.fillMaxSize(.42f), tint = Color.White.copy(alpha = .88f))
        }
        bmp?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
    }
}

@Composable
fun FormatBadge(text: String, modifier: Modifier = Modifier) {
    Text(
        text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC8C8D0), letterSpacing = .4.sp,
        modifier = modifier.clip(RoundedCornerShape(5.dp))
            .background(Color.White.copy(alpha = .12f)).padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

/** Tiga batang animasi kecil sebagai penanda lagu yang sedang diputar. */
@Composable
fun EqualizerBars(animate: Boolean, modifier: Modifier = Modifier, color: Color = Accent) {
    val t = rememberInfiniteTransition(label = "eq")
    val a by t.animateFloat(.35f, 1f, infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Reverse), label = "a")
    val b by t.animateFloat(1f, .3f, infiniteRepeatable(tween(430, easing = LinearEasing), RepeatMode.Reverse), label = "b")
    val c by t.animateFloat(.5f, .95f, infiniteRepeatable(tween(610, easing = LinearEasing), RepeatMode.Reverse), label = "c")
    Canvas(modifier.size(18.dp)) {
        val w = size.width / 5f
        val hs = if (animate) listOf(a, b, c) else listOf(.4f, .7f, .5f)
        hs.forEachIndexed { i, f ->
            val h = size.height * f
            drawRoundRect(
                color, topLeft = Offset(i * 2 * w, size.height - h), size = androidx.compose.ui.geometry.Size(w, h),
                cornerRadius = CornerRadius(w / 2, w / 2),
            )
        }
    }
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
fun Pill(text: String, icon: ImageVector? = null) {
    Row(
        Modifier.height(34.dp).glass(CircleShape).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(15.dp), tint = AccentSoft)
            Spacer(Modifier.width(6.dp))
        }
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
fun SongRow(song: Song, onClick: () -> Unit, modifier: Modifier = Modifier, rank: Int? = null) {
    val np = LocalNowPlaying.current
    val current = np.id == song.id
    Row(
        modifier.fillMaxWidth().padding(bottom = 4.dp).clip(RoundedCornerShape(18.dp))
            .background(if (current) Accent.copy(alpha = .14f) else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (rank != null) {
            Text(
                rank.toString(), Modifier.width(26.dp), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                color = if (current) Accent else TextSecondary, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
        Cover(song, song.seed, 14.dp, Modifier.size(54.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                song.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = if (current) AccentSoft else Color.White,
            )
            Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                FormatBadge(song.format, Modifier.padding(end = 7.dp))
                Text(
                    if (song.hasArtist) song.artist else formatSize(song.size),
                    color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        if (current) EqualizerBars(np.playing, Modifier.padding(end = 6.dp))
        else Text(song.durationMs.asClock(), color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(end = 6.dp))
    }
}

@Composable
fun GroupRow(songs: List<Song>, title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(bottom = 4.dp).clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cover(songs.firstOrNull(), title, 14.dp, Modifier.size(54.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
