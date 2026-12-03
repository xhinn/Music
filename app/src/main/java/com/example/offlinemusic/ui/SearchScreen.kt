package com.example.offlinemusic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.offlinemusic.MusicViewModel
import com.example.offlinemusic.data.GroupKind
import com.example.offlinemusic.data.Song
import com.example.offlinemusic.data.SongGroup
import androidx.media3.common.util.UnstableApi

private typealias Entry = Map.Entry<String, List<Song>>

@UnstableApi
@Composable
fun SearchScreen(vm: MusicViewModel, onOpenGroup: (SongGroup) -> Unit) {
    val songs by vm.songs.collectAsStateWithLifecycle()
    var q by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val query = q.trim().lowercase()

    val artists = remember(songs) { songs.groupBy { it.artist }.toSortedMap(String.CASE_INSENSITIVE_ORDER).entries.toList() }
    val albums = remember(songs) { songs.groupBy { it.album }.toSortedMap(String.CASE_INSENSITIVE_ORDER).entries.toList() }
    val folders = remember(songs) { songs.groupBy { it.folder }.toSortedMap(String.CASE_INSENSITIVE_ORDER).entries.toList() }

    val songHits = remember(songs, query) {
        if (query.isEmpty()) emptyList() else songs.filter {
            it.title.lowercase().contains(query) || it.artist.lowercase().contains(query) || it.album.lowercase().contains(query)
        }
    }
    val artistHits = remember(artists, query) { artists.filter { it.key.lowercase().contains(query) } }
    val albumHits = remember(albums, query) { albums.filter { it.key.lowercase().contains(query) } }
    val folderHits = remember(folders, query) { folders.filter { it.key.lowercase().contains(query) } }

    LazyColumn(
        Modifier.statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 200.dp),
    ) {
        item {
            Column {
                ScreenHeader("", "Cari")
                SearchField(q) { q = it }
                Spacer(Modifier.height(14.dp))
                ChipRow(listOf("Semua", "Lagu", "Album", "Artis", "Folder"), filter) { filter = it }
            }
        }
        if (query.isEmpty()) {
            item { SectionHeader("Artis") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(artists.sortedByDescending { it.value.size }.take(12), key = { it.key }) { e ->
                        Column(
                            Modifier.width(76.dp).clickable { onOpenGroup(SongGroup(GroupKind.Artist, e.key)) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Cover(e.value.first(), e.key, 36.dp, Modifier.size(72.dp))
                            Text(e.key, Modifier.padding(top = 8.dp), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            item { SectionHeader("Folder") }
            folders.chunked(2).forEach { pair ->
                item {
                    Row(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { e -> FolderCard(e.key, e.value.size, Modifier.weight(1f)) { onOpenGroup(SongGroup(GroupKind.Folder, e.key)) } }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            val showSongs = filter == 0 || filter == 1
            val showAlbums = filter == 0 || filter == 2
            val showArtists = filter == 0 || filter == 3
            val showFolders = filter == 0 || filter == 4
            val empty = (!showSongs || songHits.isEmpty()) && (!showAlbums || albumHits.isEmpty()) &&
                (!showArtists || artistHits.isEmpty()) && (!showFolders || folderHits.isEmpty())
            if (empty) item { Text("Tidak ada hasil untuk \"$q\"", Modifier.padding(top = 32.dp).fillMaxWidth(), color = TextSecondary, textAlign = TextAlign.Center) }
            if (showSongs && songHits.isNotEmpty()) {
                item { SectionHeader("Lagu") }
                itemsIndexed(songHits.take(30), key = { _, s -> "s${s.id}" }) { i, s -> SongRow(s, { vm.play(songHits, i) }) }
            }
            if (showAlbums) groupSection("Album", albumHits, GroupKind.Album, onOpenGroup)
            if (showArtists) groupSection("Artis", artistHits, GroupKind.Artist, onOpenGroup)
            if (showFolders) groupSection("Folder", folderHits, GroupKind.Folder, onOpenGroup)
        }
    }
}

private fun LazyListScope.groupSection(title: String, hits: List<Entry>, kind: GroupKind, onOpen: (SongGroup) -> Unit) {
    if (hits.isEmpty()) return
    item { SectionHeader(title) }
    items(hits.take(20), key = { "${kind.name}${it.key}" }) { e ->
        GroupRow(e.value, e.key, "${e.value.size} lagu", { onOpen(SongGroup(kind, e.key)) })
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    BasicTextField(
        value = value, onValueChange = onChange, singleLine = true,
        textStyle = TextStyle(color = Color.White, fontSize = 17.sp),
        cursorBrush = SolidColor(Color.White),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().height(50.dp).glass(CircleShape).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Search, null, tint = TextSecondary)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text("Cari di perangkat", color = TextSecondary, fontSize = 17.sp)
                    inner()
                }
                if (value.isNotEmpty()) {
                    Icon(Icons.Filled.Close, "Hapus", Modifier.size(20.dp).clickable { onChange("") }, tint = TextSecondary)
                }
            }
        },
    )
}

@Composable
private fun FolderCard(name: String, count: Int, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.height(92.dp).glass(RoundedCornerShape(22.dp)).clickable(onClick = onClick).padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(Icons.Filled.Folder, null, tint = AccentSoft)
        Column {
            Text(name, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("$count lagu", fontSize = 13.sp, color = TextSecondary)
        }
    }
}
