package com.nigutu.app.data.repository

import com.nigutu.app.core.di.IoDispatcher
import com.nigutu.app.core.model.Song
import com.nigutu.app.core.util.LibraryFilters
import com.nigutu.app.data.local.SongDao
import com.nigutu.app.data.local.toDomain
import com.nigutu.app.data.local.toEntity
import com.nigutu.app.data.scanner.MediaStoreScanner
import com.nigutu.app.domain.repository.MusicRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepositoryImpl @Inject constructor(
    private val songDao: SongDao,
    private val scanner: MediaStoreScanner,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : MusicRepository {

    override fun observeSongs(): Flow<List<Song>> =
        songDao.observeAll().map { it.toDomain() }.flowOn(ioDispatcher)

    override fun observeRecentlyAdded(limit: Int): Flow<List<Song>> =
        songDao.observeRecentlyAdded(limit).map { it.toDomain() }.flowOn(ioDispatcher)

    override fun search(query: String): Flow<List<Song>> =
        observeSongs().map { LibraryFilters.songs(it, query) }

    override suspend fun refresh(): Result<Int> = withContext(ioDispatcher) {
        runCatching {
            val scanned = scanner.scan()
            if (scanned.isNotEmpty()) {
                songDao.upsertAll(scanned.map { it.toEntity() })
                // Only prune when MediaStore actually returned songs, so a transient
                // permission or storage failure cannot wipe the cached library.
                songDao.deleteMissing(scanned.map { it.id })
            }
            scanned.size
        }
    }

    override suspend fun song(id: Long): Song? = withContext(ioDispatcher) {
        songDao.byId(id)?.toDomain()
    }
}
