package com.example.offlinemusic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.offlinemusic.MusicViewModel
import com.example.offlinemusic.data.GroupKind
import com.example.offlinemusic.data.Song
import com.example.offlinemusic.data.SongGroup
import kotlinx.coroutines.launch
import androidx.media3.common.util.UnstableApi

private fun initial(t: String): Char = t.firstOrNull()?.uppercaseChar()?.takeIf { it in 'A'..'Z' } ?: '#'

@UnstableApi
@Composable
fun LibraryScreen(vm: MusicViewModel, onScan: () -> Unit, onOpenGroup: (SongGroup) -> Unit) {
    val songs by vm.songs.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val sorted = remember(songs) { songs.sortedBy { it.title.lowercase() } }
    val albums = remember(songs) { songs.groupBy { it.album }.toSortedMap(String.CASE_INSENSITIVE_ORDER).entries.toList() }
    val artists = remember(songs) { songs.groupBy { it.artist }.toSortedMap(String.CASE_INSENSITIVE_ORDER).entries.toList() }
    val folders = remember(songs) { songs.groupBy { it.folder }.toSortedMap(String.CASE_INSENSITIVE_ORDER).entries.toList() }
    val state = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            state = state,
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 200.dp),
        ) {
            item { ScreenHeader("${songs.size} lagu", "Pustaka", Icons.Filled.Refresh, onScan) }
            item {
                Column(Modifier.padding(bottom = 14.dp)) {
                    Segmented(listOf("Lagu", "Album", "Artis", "Folder"), tab) { tab = it }
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                    Text(if (tab == 0) "Urutkan: A–Z" else "Urutan: A–Z", color = TextSecondary, fontSize = 14.sp)
                }
            }
            when (tab) {
                0 -> itemsIndexed(sorted, key = { _, s -> s.id }) { i, s ->
                    SongRow(s, { vm.play(sorted, i) }, Modifier.padding(end = 18.dp))
                }
                1 -> items(albums, key = { it.key }) { e ->
                    GroupRow(e.value, e.key, "${e.value.first().artist} · ${e.value.size} lagu", { onOpenGroup(SongGroup(GroupKind.Album, e.key)) })
                }
                2 -> items(artists, key = { it.key }) { e ->
                    GroupRow(e.value, e.key, "${e.value.size} lagu", { onOpenGroup(SongGroup(GroupKind.Artist, e.key)) })
                }
                else -> items(folders, key = { it.key }) { e ->
                    GroupRow(e.value, e.key, "${e.value.size} lagu", { onOpenGroup(SongGroup(GroupKind.Folder, e.key)) })
                }
            }
        }
        if (tab == 0 && sorted.isNotEmpty()) {
            Column(Modifier.align(Alignment.TopEnd).padding(top = 230.dp, end = 4.dp)) {
                (('A'..'Z') + '#').forEach { letter ->
                    Text(
                        letter.toString(), color = AccentSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp).clickable {
                            val idx = sorted.indexOfFirst { initial(it.title) == letter }
                            if (idx >= 0) scope.launch { state.animateScrollToItem(idx + 3) }
                        },
                    )
                }
            }
        }
    }
}
