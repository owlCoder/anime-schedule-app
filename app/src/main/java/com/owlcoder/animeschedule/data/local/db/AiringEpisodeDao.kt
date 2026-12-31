package com.owlcoder.animeschedule.data.local.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AiringEpisodeDao {
    @Query("SELECT * FROM airing_episodes WHERE airingAtEpochSeconds >= :from AND airingAtEpochSeconds <= :to ORDER BY airingAtEpochSeconds ASC")
    fun getAiringEpisodesInRange(from: Long, to: Long): Flow<List<AiringEpisodeEntity>>

    @Upsert
    suspend fun upsertAll(episodes: List<AiringEpisodeEntity>)

    @Query("DELETE FROM airing_episodes WHERE airingAtEpochSeconds >= :from AND airingAtEpochSeconds <= :to")
    suspend fun deleteInRange(from: Long, to: Long)

    @Query("SELECT malId FROM airing_episodes WHERE animeId = :animeId AND malId IS NOT NULL LIMIT 1")
    suspend fun malIdFor(animeId: Int): Int?

    /** A fetched range is complete, so broadcasts that are no longer in it were cancelled or moved. */
    @Transaction
    suspend fun replaceRange(from: Long, to: Long, episodes: List<AiringEpisodeEntity>) {
        deleteInRange(from, to)
        upsertAll(episodes)
    }

    /** Deletes only episodes that aired before the cutoff; future episodes are never touched. */
    @Query("DELETE FROM airing_episodes WHERE airingAtEpochSeconds < :olderThanEpoch")
    suspend fun deleteAiredBefore(olderThanEpoch: Long)

}
