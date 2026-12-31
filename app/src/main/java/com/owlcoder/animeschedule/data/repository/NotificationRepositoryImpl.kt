package com.owlcoder.animeschedule.data.repository

import kotlinx.coroutines.flow.Flow
import com.owlcoder.animeschedule.data.local.db.NotificationDao
import com.owlcoder.animeschedule.data.work.NotificationPoster
import com.owlcoder.animeschedule.domain.model.AppNotification
import com.owlcoder.animeschedule.domain.repository.NotificationRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.map
import com.owlcoder.animeschedule.data.mapper.toDomain

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val notificationDao: NotificationDao,
    private val poster: NotificationPoster,
) : NotificationRepository {

    override fun getAll(): Flow<List<AppNotification>> =
        notificationDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getUnreadCount(): Flow<Int> =
        notificationDao.getUnreadCount()

    // Reading an alert anywhere in the app also takes it out of the status bar.
    override suspend fun markRead(id: Int) {
        notificationDao.markRead(id)
        poster.cancel(id)
    }

    override suspend fun markRead(ids: List<Int>) {
        notificationDao.markReadBatch(ids)
        ids.forEach(poster::cancel)
    }

    override suspend fun setRead(id: Int, read: Boolean) {
        notificationDao.setRead(id, read)
        if (read) poster.cancel(id)
    }

    override suspend fun markAllRead() {
        val unread = notificationDao.getUnreadIds()
        notificationDao.markAllRead()
        unread.forEach(poster::cancel)
    }

    override suspend fun markAnimeRead(animeId: Int) =
        markRead(notificationDao.getUnreadIdsForAnime(animeId))

    override suspend fun deleteRead() = notificationDao.deleteRead()
}
