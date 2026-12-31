package com.owlcoder.animeschedule

import android.Manifest
import android.app.NotificationManager
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.owlcoder.animeschedule.data.local.db.AnimeScheduleDatabase
import com.owlcoder.animeschedule.data.local.db.NotificationEntity
import com.owlcoder.animeschedule.data.repository.NotificationRepositoryImpl
import com.owlcoder.animeschedule.data.work.NotificationPoster
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Reading an alert inside the app must also remove it from the status bar. */
class NotificationDismissTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val database = Room.inMemoryDatabaseBuilder(context, AnimeScheduleDatabase::class.java).build()
    private val poster = NotificationPoster(context)
    private val repository = NotificationRepositoryImpl(database.notificationDao(), poster)

    private fun row(id: Int, animeId: Int) = NotificationEntity(id, animeId, "Fixture $id", 1, null, 100, false, 100)

    private fun awaitShown(vararg ids: Int) {
        val expected = ids.toSet()
        val deadline = System.currentTimeMillis() + 5_000
        fun shown() = manager.activeNotifications.map { it.id }.filter { it in 901..903 }.toSet()
        while (shown() != expected && System.currentTimeMillis() < deadline) Thread.sleep(100)
        assertEquals(expected, shown())
    }

    @Before fun post() = runBlocking {
        instrumentation.uiAutomation.grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
        for (row in listOf(row(901, 11), row(902, 22), row(903, 33))) {
            database.notificationDao().insertOnce(row)
            poster.post(row)
        }
        awaitShown(901, 902, 903)
    }

    @After fun cleanup() {
        (901..903).forEach(poster::cancel)
        database.close()
    }

    @Test fun openingAnAnimeClearsOnlyItsAlert() = runBlocking {
        repository.markAnimeRead(11)
        awaitShown(902, 903)
    }

    @Test fun markingOneReadClearsIt() = runBlocking {
        repository.markRead(902)
        awaitShown(901, 903)
    }

    @Test fun markingAllReadClearsEveryAlert() = runBlocking {
        repository.markAllRead()
        awaitShown()
    }
}
