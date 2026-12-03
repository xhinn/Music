package com.example.musikt.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.musikt.MusicViewModel
import com.example.musikt.data.GroupKind
import com.example.musikt.data.SongGroup
import androidx.media3.common.util.UnstableApi

/** Daftar lagu dalam satu album / artis / folder. */
@UnstableApi
@Composable
fun DetailScreen(vm: MusicViewModel, group: SongGroup, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val all by vm.songs.collectAsStateWithLifecycle()
    val list = remember(all, group) {
        all.filter {
            when (group.kind) {
                GroupKind.Album -> it.album == group.name
                GroupKind.Artist -> it.artist == group.name
                GroupKind.Folder -> it.folder == group.name
            }
        }
    }
    AppBackground(Modifier.pointerInput(Unit) { detectTapGestures { } }, tint = coverColors(group.name).first) {
        Column(Modifier.align(Alignment.TopCenter).widthIn(max = 760.dp).fillMaxSize().statusBarsPadding()) {
            IconButton(onBack, Modifier.padding(start = 8.dp, top = 4.dp)) { Icon(Icons.Rounded.ArrowBack, "Kembali") }
            LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 200.dp)) {
                item {
                    Column(Modifier.fillMaxWidth().padding(bottom = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Cover(list.firstOrNull(), group.name, 28.dp, Modifier.size(200.dp), px = 600)
                        Text(group.name, Modifier.padding(top = 16.dp), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                        Text("${list.size} lagu", color = TextSecondary, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                        Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ActionButton("Putar", Icons.Rounded.PlayArrow, true) { vm.play(list, 0) }
                            ActionButton("Acak", Icons.Rounded.Shuffle, false) { vm.playShuffled(list) }
                        }
                    }
                }
                itemsIndexed(list, key = { _, s -> s.id }) { i, s -> SongRow(s, { vm.play(list, i) }) }
            }
        }
    }
}

@Composable
private fun ActionButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, primary: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.height(46.dp)
            .then(if (primary) Modifier.clip(CircleShape).background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(AccentSoft, Accent))) else Modifier.glass(CircleShape))
            .clickable(onClick = onClick).padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, null, Modifier.size(20.dp), tint = Color.White)
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}
