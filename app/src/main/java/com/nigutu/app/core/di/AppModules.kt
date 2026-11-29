package com.nigutu.app.core.di

import android.content.Context
import androidx.room.Room
import com.nigutu.app.data.local.FavoriteDao
import com.nigutu.app.data.local.HistoryDao
import com.nigutu.app.data.local.NigutuDatabase
import com.nigutu.app.data.local.PlaylistDao
import com.nigutu.app.data.local.SongDao
import com.nigutu.app.data.repository.FavoritesRepositoryImpl
import com.nigutu.app.data.repository.HistoryRepositoryImpl
import com.nigutu.app.data.repository.MusicRepositoryImpl
import com.nigutu.app.data.repository.PlaylistRepositoryImpl
import com.nigutu.app.data.repository.SettingsRepositoryImpl
import com.nigutu.app.data.lyrics.DefaultLyricsRepository
import com.nigutu.app.domain.repository.FavoritesRepository
import com.nigutu.app.domain.repository.HistoryRepository
import com.nigutu.app.domain.repository.LyricsRepository
import com.nigutu.app.domain.repository.MusicRepository
import com.nigutu.app.domain.repository.PlaylistRepository
import com.nigutu.app.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NigutuDatabase =
        Room.databaseBuilder(context, NigutuDatabase::class.java, NigutuDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideSongDao(database: NigutuDatabase): SongDao = database.songDao()

    @Provides
    fun provideFavoriteDao(database: NigutuDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun providePlaylistDao(database: NigutuDatabase): PlaylistDao = database.playlistDao()

    @Provides
    fun provideHistoryDao(database: NigutuDatabase): HistoryDao = database.historyDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMusicRepository(impl: MusicRepositoryImpl): MusicRepository

    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(impl: PlaylistRepositoryImpl): PlaylistRepository

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository

    @Binds
    @Singleton
    abstract fun bindLyricsRepository(impl: DefaultLyricsRepository): LyricsRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
