package com.nigutu.app.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nigutu.app.core.model.Song
import com.nigutu.app.core.util.Formatting
import com.nigutu.app.core.util.SongSort
import com.nigutu.app.ui.components.AddToPlaylistSheet
import com.nigutu.app.ui.components.EmptyState
import com.nigutu.app.ui.components.SongRow

@Composable
fun LibraryScreen(
    onOpenFavorites: () -> Unit,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val sort by viewModel.sort.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    var playlistTarget by remember { mutableStateOf<Song?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Library", style = MaterialTheme.typography.displayLarge)
                Text(
                    text = "${Formatting.songCount(songs.size)} · ${Formatting.totalLength(songs.sumOf { it.durationMs })}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = viewModel::rescan) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Rescan library")
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable(onClick = onOpenFavorites)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text("Favorites", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(SongSort.entries.toList(), key = { it.name }) { option ->
                val selected = option == sort
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                        )
                        .clickable { viewModel.setSort(option) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }

        if (songs.isEmpty()) {
            EmptyState(
                title = "No songs yet",
                message = "Nigutu could not find audio on this device. Add music, then rescan.",
                modifier = Modifier.fillMaxSize(),
                actionLabel = "Rescan",
                onAction = viewModel::rescan,
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)) {
                items(songs, key = { it.id }) { song ->
                    SongRow(
                        song = song,
                        isFavorite = song.id in favoriteIds,
                        isCurrent = playerState.currentSongId == song.id,
                        onClick = { viewModel.playSong(song, songs) },
                        onToggleFavorite = { viewModel.toggleFavorite(song.id) },
                        onPlayNext = { viewModel.playNext(song) },
                        onAddToQueue = { viewModel.addToQueue(song) },
                        onAddToPlaylist = { playlistTarget = song },
                        onShare = { viewModel.shareSong(context, song) },
                    )
                }
            }
        }
    }

    playlistTarget?.let { song ->
        AddToPlaylistSheet(
            songTitle = song.title,
            playlists = playlists,
            onSelect = { id -> viewModel.addToPlaylist(id, song.id); playlistTarget = null },
            onCreate = { name -> viewModel.createPlaylistWithSong(name, song.id); playlistTarget = null },
            onDismiss = { playlistTarget = null },
        )
    }
}
