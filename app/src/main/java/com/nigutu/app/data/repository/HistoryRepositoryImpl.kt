package com.nigutu.app.data.repository

import com.nigutu.app.core.di.IoDispatcher
import com.nigutu.app.core.model.Song
import com.nigutu.app.data.local.HistoryDao
import com.nigutu.app.data.local.HistoryEntity
import com.nigutu.app.data.local.toDomain
import com.nigutu.app.domain.repository.HistoryRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val historyDao: HistoryDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : HistoryRepository {

    override fun observeRecentlyPlayed(limit: Int): Flow<List<Song>> =
        historyDao.observeRecentlyPlayed(limit).map { it.toDomain() }.flowOn(ioDispatcher)

    override fun observePlayCount(): Flow<Int> =
        historyDao.observePlayCount().flowOn(ioDispatcher)

    override suspend fun record(songId: Long) = withContext(ioDispatcher) {
        historyDao.record(
            HistoryEntity(songId = songId, playedAt = System.currentTimeMillis()),
        )
        Unit
    }

    override suspend fun clear() = withContext(ioDispatcher) {
        historyDao.clear()
    }
}
