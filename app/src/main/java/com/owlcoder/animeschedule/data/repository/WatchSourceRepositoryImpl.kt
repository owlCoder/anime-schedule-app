package com.owlcoder.animeschedule.data.repository

import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.flow.first
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import com.owlcoder.animeschedule.data.local.db.WatchSourceDao
import com.owlcoder.animeschedule.data.local.db.WatchSourceEntity
import com.owlcoder.animeschedule.data.mapper.toDomain
import com.owlcoder.animeschedule.data.mapper.toEntity
import com.owlcoder.animeschedule.domain.model.WatchSource
import com.owlcoder.animeschedule.domain.repository.WatchSourceRepository
import javax.inject.Inject
import javax.inject.Singleton

private fun faviconUrl(domain: String) = "https://www.google.com/s2/favicons?domain=$domain&sz=64"

/** Legal, licensed streaming services offered as a starting point — users can add any
 *  other source themselves from Settings. */
private val defaultSources = listOf(
    WatchSourceEntity(
        name = "Crunchyroll",
        urlTemplate = "https://www.crunchyroll.com/search?q={query}",
        faviconUrl = faviconUrl("crunchyroll.com"),
        sortOrder = 0,
        openExternally = true
    ),
    WatchSourceEntity(
        name = "Netflix",
        urlTemplate = "https://www.netflix.com/search?q={query}",
        faviconUrl = faviconUrl("netflix.com"),
        sortOrder = 1,
        openExternally = true
    )
)

private val SEEDED = booleanPreferencesKey("watch_sources_seeded")

@Singleton
class WatchSourceRepositoryImpl @Inject constructor(
    private val dao: WatchSourceDao,
    private val dataStore: DataStore<Preferences>
) : WatchSourceRepository {

    private val seeding = Mutex()

    override fun getAll(): Flow<List<WatchSource>> =
        dao.getAll()
            .onStart { seedDefaultsIfEmpty() }
            .map { list -> list.map { it.toDomain() } }

    /** Offers the starting sources once; an emptied list is the user's choice and stays empty. */
    private suspend fun seedDefaultsIfEmpty() = seeding.withLock {
        if (dataStore.data.first()[SEEDED] == true) return@withLock
        if (dao.nextSortOrder() == 0) {
            defaultSources.forEach { dao.insert(it) }
        }
        markSeeded()
    }

    private suspend fun markSeeded() {
        dataStore.edit { it[SEEDED] = true }
    }

    override suspend fun add(name: String, urlTemplate: String, faviconUrl: String?, openExternally: Boolean) {
        dao.insert(
            WatchSourceEntity(
                name = name,
                urlTemplate = urlTemplate,
                faviconUrl = faviconUrl,
                sortOrder = dao.nextSortOrder(),
                openExternally = openExternally
            )
        )
    }

    override suspend fun update(source: WatchSource) {
        dao.update(source.toEntity())
    }

    override suspend fun delete(source: WatchSource) {
        markSeeded()
        dao.delete(source.toEntity())
    }
}
