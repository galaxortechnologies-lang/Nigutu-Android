package com.nigutu.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {

    @Insert
    suspend fun record(entry: HistoryEntity)

    @Query(
        """
        SELECT s.* FROM songs AS s
        INNER JOIN (
            SELECT songId, MAX(playedAt) AS lastPlayed
            FROM history
            GROUP BY songId
        ) AS h ON s.id = h.songId
        ORDER BY h.lastPlayed DESC
        LIMIT :limit
        """,
    )
    fun observeRecentlyPlayed(limit: Int): Flow<List<SongEntity>>

    @Query("SELECT COUNT(*) FROM history")
    fun observePlayCount(): Flow<Int>

    @Query("DELETE FROM history")
    suspend fun clear()
}
