package com.nigutu.app.ui.favorites

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nigutu.app.core.model.Song
import com.nigutu.app.core.util.Formatting
import com.nigutu.app.ui.components.AddToPlaylistSheet
import com.nigutu.app.ui.components.EmptyState
import com.nigutu.app.ui.components.SongRow

@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    var playlistTarget by remember { mutableStateOf<Song?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 20.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Spacer(Modifier.weight(1f))
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.padding(6.dp))
                Text("Favorites", style = MaterialTheme.typography.displayLarge)
            }
            Text(
                text = Formatting.songCount(favorites.size),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (favorites.isEmpty()) {
            EmptyState(
                title = "No favorites yet",
                message = "Tap the heart on any song to keep it here.",
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp)) {
                items(favorites, key = { it.id }) { song ->
                    SongRow(
                        song = song,
                        isFavorite = song.id in favoriteIds,
                        isCurrent = playerState.currentSongId == song.id,
                        onClick = { viewModel.playSong(song, favorites) },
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
