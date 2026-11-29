package com.nigutu.app.ui.search

import androidx.lifecycle.viewModelScope
import com.nigutu.app.core.model.Album
import com.nigutu.app.core.model.Artist
import com.nigutu.app.core.model.Song
import com.nigutu.app.core.util.LibraryFilters
import com.nigutu.app.domain.repository.FavoritesRepository
import com.nigutu.app.domain.repository.MusicRepository
import com.nigutu.app.domain.repository.PlaylistRepository
import com.nigutu.app.playback.PlayerController
import com.nigutu.app.ui.common.SongActionsViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class SearchResults(
    val query: String = "",
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
) {
    val isEmpty: Boolean get() = songs.isEmpty() && albums.isEmpty() && artists.isEmpty()
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    playerController: PlayerController,
    favoritesRepository: FavoritesRepository,
    playlistRepository: PlaylistRepository,
    musicRepository: MusicRepository,
) : SongActionsViewModel(playerController, favoritesRepository, playlistRepository) {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    val allSongs: StateFlow<List<Song>> = musicRepository.observeSongs().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val results: StateFlow<SearchResults> = combine(_query, allSongs) { query, songs ->
        if (query.isBlank()) {
            SearchResults(query = query)
        } else {
            SearchResults(
                query = query,
                songs = LibraryFilters.songs(songs, query),
                albums = LibraryFilters.searchAlbums(LibraryFilters.albums(songs), query),
                artists = LibraryFilters.searchArtists(LibraryFilters.artists(songs), query),
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchResults(),
    )

    fun onQueryChange(value: String) {
        _query.value = value
    }
}
