package com.nigutu.app.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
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
import com.nigutu.app.core.util.LibraryFilters
import com.nigutu.app.ui.components.AddToPlaylistSheet
import com.nigutu.app.ui.components.AlbumCard
import com.nigutu.app.ui.components.EmptyState
import com.nigutu.app.ui.components.NigutuArtwork
import com.nigutu.app.ui.components.SectionHeader
import com.nigutu.app.ui.components.SongRow

@Composable
fun HomeScreen(
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenAlbum: (Long) -> Unit,
    onOpenFavorites: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val recentlyAdded by viewModel.recentlyAdded.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    var playlistTarget by remember { mutableStateOf<Song?>(null) }

    val albums = remember(songs) { LibraryFilters.albums(songs) }
    val albumSource = remember(recentlyAdded, albums) {
        if (albums.isNotEmpty()) albums else LibraryFilters.albums(recentlyAdded)
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            HomeHeader(
                onOpenSearch = onOpenSearch,
                onOpenSettings = onOpenSettings,
                onOpenFavorites = onOpenFavorites,
            )
        }

        if (songs.isEmpty()) {
            item {
                EmptyState(
                    title = "Your library is empty",
                    message = "Add music to this device, then rescan. Nigutu plays the audio files already on your phone.",
                    actionLabel = "Rescan library",
                    onAction = viewModel::rescanLibrary,
                )
            }
        } else {
            val spotlight = playerState.let { state ->
                songs.firstOrNull { it.id == state.currentSongId }
            } ?: recentlyPlayed.firstOrNull() ?: songs.first()

            item {
                SpotlightCard(
                    song = spotlight,
                    isPlaying = playerState.isPlaying && playerState.currentSongId == spotlight.id,
                    onPlay = { viewModel.playSong(spotlight, songs) },
                )
            }

            if (recentlyPlayed.isNotEmpty()) {
                item { SectionHeader("Jump back in") }
                items(recentlyPlayed, key = { "recent-${it.id}" }) { song ->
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

            if (albumSource.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Recently added albums",
                        actionLabel = "Library",
                        onAction = onOpenLibrary,
                    )
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(albumSource.take(10), key = { it.id }) { album ->
                            AlbumCard(album = album, onClick = { onOpenAlbum(album.id) })
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "All songs",
                    actionLabel = "See all",
                    onAction = onOpenLibrary,
                )
            }
            items(songs.take(8), key = { "all-${it.id}" }) { song ->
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

    playlistTarget?.let { song ->
        AddToPlaylistSheet(
            songTitle = song.title,
            playlists = playlists,
            onSelect = { playlistId ->
                viewModel.addToPlaylist(playlistId, song.id)
                playlistTarget = null
            },
            onCreate = { name ->
                viewModel.createPlaylistWithSong(name, song.id)
                playlistTarget = null
            },
            onDismiss = { playlistTarget = null },
        )
    }
}

@Composable
private fun HomeHeader(
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFavorites: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 22.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Nigutu",
                style = MaterialTheme.typography.displayLarge,
            )
            Text(
                text = "Music, refined.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onOpenSearch) {
            Icon(Icons.Rounded.Search, contentDescription = "Search")
        }
        IconButton(onClick = onOpenFavorites) {
            Icon(Icons.Rounded.FavoriteBorder, contentDescription = "Favorites")
        }
        IconButton(onClick = onOpenSettings) {
            Icon(Icons.Rounded.Settings, contentDescription = "Settings")
        }
    }
}

@Composable
private fun SpotlightCard(
    song: Song,
    isPlaying: Boolean,
    onPlay: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NigutuArtwork(
            artworkUri = song.artworkUri,
            modifier = Modifier.size(84.dp),
            cornerRadius = 22.dp,
            fallbackText = song.title,
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isPlaying) "Now playing" else "Continue listening",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.IconButton(onClick = onPlay) {
                Icon(
                    imageVector = if (isPlaying) {
                        androidx.compose.material.icons.Icons.Rounded.Pause
                    } else {
                        androidx.compose.material.icons.Icons.Rounded.PlayArrow
                    },
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}
