package com.nigutu.app.ui.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nigutu.app.core.model.Song
import com.nigutu.app.core.util.Formatting
import com.nigutu.app.core.util.LibraryFilters
import com.nigutu.app.ui.components.AddToPlaylistSheet
import com.nigutu.app.ui.components.AlbumCard
import com.nigutu.app.ui.components.EmptyState
import com.nigutu.app.ui.components.NigutuArtwork
import com.nigutu.app.ui.components.SongRow

@Composable
fun ExploreScreen(
    onOpenAlbum: (Long) -> Unit,
    viewModel: ExploreViewModel = hiltViewModel(),
) {
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val albums = remember(songs) { LibraryFilters.albums(songs) }
    val artists = remember(songs) { LibraryFilters.artists(songs) }

    if (songs.isEmpty()) {
        EmptyState(
            title = "Nothing to explore yet",
            message = "Albums and artists appear here once Nigutu can read audio from this device.",
            modifier = Modifier.fillMaxSize(),
        )
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text("Explore", style = MaterialTheme.typography.displayLarge)
                Text(
                    text = "${albums.size} albums · ${artists.size} artists · ${songs.size} songs",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
            }
        }
        items(albums, key = { it.id }) { album ->
            AlbumCard(
                album = album,
                onClick = { onOpenAlbum(album.id) },
                modifier = Modifier.fillMaxWidth(),
                width = null,
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(Modifier.height(8.dp))
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("Artists", style = MaterialTheme.typography.headlineMedium)
        }
        items(artists, key = { it.name }, span = { GridItemSpan(maxLineSpan) }) { artist ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NigutuArtwork(
                    artworkUri = null,
                    modifier = Modifier.size(48.dp),
                    cornerRadius = 24.dp,
                    fallbackText = artist.name,
                )
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = artist.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${Formatting.songCount(artist.songCount)} · ${artist.albumCount} albums",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun AlbumDetailScreen(
    albumId: Long,
    onBack: () -> Unit,
    viewModel: AlbumDetailViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    val albumSongs = remember(songs, albumId) { LibraryFilters.songsOfAlbum(songs, albumId) }
    val album = remember(albumSongs) { LibraryFilters.albums(albumSongs).firstOrNull() }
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

        if (albumSongs.isEmpty()) {
            EmptyState(
                title = "Album not found",
                message = "This album is no longer in your library.",
                modifier = Modifier.fillMaxSize(),
            )
            return@Column
        }

        LazyColumn(contentPadding = PaddingValues(bottom = 28.dp)) {
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    NigutuArtwork(
                        artworkUri = album?.artworkUri,
                        modifier = Modifier.size(132.dp),
                        cornerRadius = 26.dp,
                        fallbackText = album?.name.orEmpty(),
                    )
                    Spacer(Modifier.size(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = album?.name.orEmpty(),
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = album?.artist.orEmpty(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.playAll(albumSongs) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                            ),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.size(6.dp))
                            Text("Play album")
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            items(albumSongs, key = { it.id }) { song ->
                SongRow(
                    song = song,
                    isFavorite = song.id in favoriteIds,
                    isCurrent = playerState.currentSongId == song.id,
                    onClick = { viewModel.playSong(song, albumSongs) },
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
            onSelect = { id -> viewModel.addToPlaylist(id, song.id); playlistTarget = null },
            onCreate = { name -> viewModel.createPlaylistWithSong(name, song.id); playlistTarget = null },
            onDismiss = { playlistTarget = null },
        )
    }
}
