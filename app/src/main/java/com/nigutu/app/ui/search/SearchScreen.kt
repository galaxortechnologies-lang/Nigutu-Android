package com.nigutu.app.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.nigutu.app.ui.components.AddToPlaylistSheet
import com.nigutu.app.ui.components.AlbumCard
import com.nigutu.app.ui.components.EmptyState
import com.nigutu.app.ui.components.SectionHeader
import com.nigutu.app.ui.components.SongRow

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val query by viewModel.query.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val allSongs by viewModel.allSongs.collectAsStateWithLifecycle()

    var playlistTarget by remember { mutableStateOf<Song?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Songs, albums, artists") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
            )
        }

        when {
            query.isBlank() -> {
                EmptyState(
                    title = "Search your library",
                    message = "${allSongs.size} songs indexed on this device. Type a title, artist or album.",
                    modifier = Modifier.fillMaxSize(),
                )
            }

            results.isEmpty -> {
                EmptyState(
                    title = "No matches",
                    message = "Nothing in your library matches \"$query\".",
                    modifier = Modifier.fillMaxSize(),
                )
            }

            else -> {
                LazyColumn(contentPadding = PaddingValues(bottom = 28.dp)) {
                    if (results.songs.isNotEmpty()) {
                        item { SectionHeader("Songs") }
                        items(results.songs, key = { it.id }) { song ->
                            SongRow(
                                song = song,
                                isFavorite = song.id in favoriteIds,
                                isCurrent = playerState.currentSongId == song.id,
                                onClick = { viewModel.playSong(song, results.songs) },
                                onToggleFavorite = { viewModel.toggleFavorite(song.id) },
                                onPlayNext = { viewModel.playNext(song) },
                                onAddToQueue = { viewModel.addToQueue(song) },
                                onAddToPlaylist = { playlistTarget = song },
                                onShare = { viewModel.shareSong(context, song) },
                            )
                        }
                    }
                    if (results.albums.isNotEmpty()) {
                        item { SectionHeader("Albums") }
                        items(results.albums, key = { "album-${it.id}" }) { album ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                AlbumCard(
                                    album = album,
                                    onClick = { viewModel.playAll(allSongs.filter { s -> s.albumId == album.id }) },
                                    width = 120.dp,
                                )
                            }
                        }
                    }
                    if (results.artists.isNotEmpty()) {
                        item { SectionHeader("Artists") }
                        items(results.artists, key = { "artist-${it.name}" }) { artist ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                            ) {
                                Text(artist.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${artist.songCount} songs",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.height(4.dp))
                                Spacer(Modifier.size(1.dp))
                            }
                        }
                    }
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
