package com.example.offlinemusic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.offlinemusic.MusicViewModel
import androidx.media3.common.util.UnstableApi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetHost(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color(0xFF1C1C22), contentColor = Color.White) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp).navigationBarsPadding()) {
            Text(title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(bottom = 12.dp))
            content()
        }
    }
}

@UnstableApi
@Composable
fun EqualizerSheet(vm: MusicViewModel, onDismiss: () -> Unit) {
    val eq by vm.eq.collectAsStateWithLifecycle()
    SheetHost("Equalizer", onDismiss) {
        if (!eq.available) {
            Text("Equalizer tidak tersedia di perangkat ini.", color = TextSecondary)
            return@SheetHost
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Aktifkan", Modifier.weight(1f), fontSize = 16.sp)
            Switch(eq.enabled, { vm.setEqEnabled(it) }, colors = SwitchDefaults.colors(checkedTrackColor = Accent))
        }
        if (eq.presets.isNotEmpty()) {
            LazyRow(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(eq.presets.size) { i ->
                    val on = i == eq.preset
                    Text(
                        eq.presets[i], fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        color = if (on) Color.Black else Color.White,
                        modifier = Modifier.clickable { vm.setEqPreset(i) }
                            .then(if (on) Modifier.background(Color.White, androidx.compose.foundation.shape.CircleShape) else Modifier.glass(androidx.compose.foundation.shape.CircleShape))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }
        eq.bands.forEachIndexed { i, b ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(if (b.hz >= 1000) "${b.hz / 1000} kHz" else "${b.hz} Hz", Modifier.width(64.dp), fontSize = 13.sp, color = TextSecondary)
                Slider(
                    value = b.level.toFloat(), onValueChange = { vm.setEqBand(i, it.toInt()) },
                    valueRange = eq.minLevel.toFloat()..eq.maxLevel.toFloat(), enabled = eq.enabled,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Accent, inactiveTrackColor = Color.White.copy(alpha = .18f)),
                )
            }
        }
    }
}

@UnstableApi
@Composable
fun SleepSheet(vm: MusicViewModel, onDismiss: () -> Unit) {
    val left by vm.sleepLeftMs.collectAsStateWithLifecycle()
    SheetHost("Timer Tidur", onDismiss) {
        left?.let {
            Text("Musik berhenti dalam ${it.asClock()}", color = AccentSoft, modifier = Modifier.padding(bottom = 8.dp))
        }
        listOf(15, 30, 45, 60).forEach { m ->
            Text(
                "$m menit", fontSize = 17.sp,
                modifier = Modifier.fillMaxWidth().clickable { vm.startSleep(m); onDismiss() }.padding(vertical = 14.dp),
            )
        }
        if (left != null) {
            Text(
                "Matikan timer", fontSize = 17.sp, color = AccentSoft, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth().clickable { vm.cancelSleep(); onDismiss() }.padding(vertical = 14.dp),
            )
        }
    }
}

@UnstableApi
@Composable
fun QueueSheet(vm: MusicViewModel, onDismiss: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    SheetHost("Antrean", onDismiss) {
        LazyColumn(Modifier.heightIn(max = 480.dp)) {
            itemsIndexed(ui.queue, key = { i, s -> "$i-${s.id}" }) { i, s ->
                val current = i == ui.queueIndex
                Row(
                    Modifier.fillMaxWidth().clickable { vm.jumpTo(i) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Cover(s, s.album, 10.dp, Modifier.size(44.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (current) AccentSoft else Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(s.artist, fontSize = 13.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(s.durationMs.asClock(), fontSize = 13.sp, color = TextSecondary)
                }
            }
        }
    }
}
