package com.nigutu.app.data.repository

import com.nigutu.app.core.di.IoDispatcher
import com.nigutu.app.core.model.Song
import com.nigutu.app.data.local.FavoriteDao
import com.nigutu.app.data.local.FavoriteEntity
import com.nigutu.app.data.local.toDomain
import com.nigutu.app.domain.repository.FavoritesRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoritesRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<Song>> =
        favoriteDao.observeFavoriteSongs().map { it.toDomain() }.flowOn(ioDispatcher)

    override fun observeFavoriteIds(): Flow<Set<Long>> =
        favoriteDao.observeFavoriteIds().map { it.toSet() }.flowOn(ioDispatcher)

    override fun observeIsFavorite(songId: Long): Flow<Boolean> =
        favoriteDao.observeIsFavorite(songId).flowOn(ioDispatcher)

    override suspend fun toggle(songId: Long): Boolean = withContext(ioDispatcher) {
        val alreadyFavorite = favoriteDao.isFavorite(songId)
        if (alreadyFavorite) {
            favoriteDao.remove(songId)
            false
        } else {
            favoriteDao.add(FavoriteEntity(songId = songId, addedAt = System.currentTimeMillis()))
            true
        }
    }
}
