package com.owlcoder.animeschedule.data.local.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    suspend fun insertOnce(entity: NotificationEntity): Long
    @Query("SELECT * FROM notifications WHERE id = :id")
    suspend fun getById(id: Int): NotificationEntity?
    @Query("SELECT * FROM notifications ORDER BY createdAtEpochSeconds DESC")
    fun getAll(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>

    @Upsert
    suspend fun upsert(entity: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Int)

    @Query("UPDATE notifications SET isRead = :read WHERE id = :id")
    suspend fun setRead(id: Int, read: Boolean)

    @Query("UPDATE notifications SET isRead = 1 WHERE id IN (:ids)")
    suspend fun markReadIds(ids: List<Int>)

    @Transaction
    suspend fun markReadBatch(ids: List<Int>) {
        ids.distinct().chunked(400).forEach { markReadIds(it) }
    }

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM notifications")
    suspend fun deleteAll()

    @Query("DELETE FROM notifications WHERE isRead = 1")
    suspend fun deleteRead(): Int

    @Query("DELETE FROM notifications WHERE isRead = 1 AND createdAtEpochSeconds < :cutoff")
    suspend fun deleteReadOlderThan(cutoff: Long)

    @Query("DELETE FROM notifications WHERE isRead = 0 AND createdAtEpochSeconds < :cutoff")
    suspend fun deleteUnreadOlderThan(cutoff: Long)

    @Query("SELECT id FROM notifications")
    suspend fun getAllIds(): List<Int>

    @Query("SELECT id FROM notifications WHERE isRead = 0")
    suspend fun getUnreadIds(): List<Int>

    @Query("SELECT id FROM notifications WHERE animeId = :animeId AND isRead = 0")
    suspend fun getUnreadIdsForAnime(animeId: Int): List<Int>
}
