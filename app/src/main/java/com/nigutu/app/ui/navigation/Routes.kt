package com.nigutu.app.ui.navigation

object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val SEARCH = "search"
    const val LIBRARY = "library"
    const val PLAYLISTS = "playlists"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val PLAYER = "player"
    const val QUEUE = "queue"

    const val PLAYLIST_DETAIL = "playlist/{playlistId}"
    fun playlistDetail(playlistId: Long): String = "playlist/$playlistId"

    const val ALBUM_DETAIL = "album/{albumId}"
    fun albumDetail(albumId: Long): String = "album/$albumId"
}
