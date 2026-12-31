package com.owlcoder.animeschedule.data.repository

import com.owlcoder.animeschedule.data.mapper.toPlaceholderDetail
import com.owlcoder.animeschedule.data.local.db.AiringEpisodeDao
import com.owlcoder.animeschedule.data.api.mal.MalApiService
import android.util.Log
import com.owlcoder.animeschedule.core.result.AppError
import com.owlcoder.animeschedule.core.result.AppResult
import com.owlcoder.animeschedule.data.api.alternative.AlternativeAnimeDataSource
import com.owlcoder.animeschedule.data.api.anilist.AniListRemoteDataSource
import com.owlcoder.animeschedule.data.local.db.AnimeDetailDao
import com.owlcoder.animeschedule.data.local.db.AnimeDetailEntity
import com.owlcoder.animeschedule.data.local.db.MalListEntryDao
import com.owlcoder.animeschedule.data.local.offline.OfflineCatalogDataSource
import com.owlcoder.animeschedule.data.provider.ProviderCall
import com.owlcoder.animeschedule.data.provider.ProviderCallException
import com.owlcoder.animeschedule.data.provider.ProviderOperation
import com.owlcoder.animeschedule.data.provider.ProviderOrchestrator
import com.owlcoder.animeschedule.data.provider.ProviderResult
import com.owlcoder.animeschedule.domain.model.AnimeDetail
import com.owlcoder.animeschedule.domain.model.CharacterDetail
import com.owlcoder.animeschedule.domain.repository.AnimeDetailRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import com.owlcoder.animeschedule.data.api.alternative.toInternalId
import com.owlcoder.animeschedule.data.mapper.toDomain
import com.owlcoder.animeschedule.data.mapper.toEntity
import com.owlcoder.animeschedule.data.provider.requireProviderData
import com.owlcoder.animeschedule.data.mapper.toDetailEntity

private const val DETAIL_CACHE_TTL_SECONDS = 60 * 60L
private const val TAG = "AnimeDetailRepository"

@Singleton
class AnimeDetailRepositoryImpl @Inject constructor(
    private val animeDetailDao: AnimeDetailDao,
    private val malListEntryDao: MalListEntryDao,
    private val airingEpisodeDao: AiringEpisodeDao,
    private val malApiService: MalApiService,
    private val aniListDataSource: AniListRemoteDataSource,
    private val alternativeDataSource: AlternativeAnimeDataSource,
    private val providerOrchestrator: ProviderOrchestrator,
    private val offlineCatalogDataSource: OfflineCatalogDataSource
) : AnimeDetailRepository {

    /**
     * Emits what the device already has and keeps following it. A missing row is fetched before the
     * first emission, except for a title on the user's list, which is shown from the list entry at
     * once. A stale or incomplete row is shown immediately and refreshed in the background.
     */
    override fun getAnimeDetail(animeId: Int, isMalId: Boolean): Flow<AppResult<AnimeDetail>> = channelFlow {
        val cached = findCached(animeId, isMalId)
        val tracked = if (cached == null && isMalId) malListEntryDao.getByAnimeId(animeId) else null
        if (tracked != null) send(AppResult.Success(tracked.toPlaceholderDetail()))
        when {
            cached == null -> refreshDetail(animeId, isMalId, null)
            cached.isStale() || cached.isIncomplete() -> launch { refreshDetail(animeId, isMalId, cached) }
        }

        val resolved = findCached(animeId, isMalId)
        if (resolved == null) {
            if (tracked != null) {
                malListEntryDao.observeByMalId(animeId).collect { entry ->
                    send(AppResult.Success((entry ?: tracked).toPlaceholderDetail(listed = entry != null)))
                }
            } else {
                // The offline catalog is keyed by catalog id, so it cannot answer for a MAL id.
                send(if (isMalId) AppResult.Error(AppError.NoCache) else offlineCatalogDataSource.getDetail(animeId))
            }
            return@channelFlow
        }

        // mal_list_entries is keyed by MAL id, so prefer the id stored on the detail row.
        val malEntry = resolved.malId?.let { malListEntryDao.observeByMalId(it) }
            ?: malListEntryDao.observeByAnimeId(animeId)

        combine(animeDetailDao.getById(resolved.animeId), malEntry) { entity, malEntity ->
            AppResult.Success((entity ?: resolved).toDomain(malEntity?.toDomain())) as AppResult<AnimeDetail>
        }.collect { send(it) }
    }

    override suspend fun getCharacterDetail(characterId: Int): AppResult<CharacterDetail> =
        when (val result = aniListDataSource.getCharacterDetail(characterId)) {
            is AppResult.Success -> AppResult.Success(
                CharacterDetail(
                    id = result.data.id,
                    name = result.data.name?.full ?: "",
                    nativeName = result.data.name?.native,
                    imageUrl = result.data.image?.large,
                    description = result.data.description
                )
            )
            is AppResult.Error -> AppResult.Error(result.error)
        }

    private suspend fun findCached(animeId: Int, isMalId: Boolean): AnimeDetailEntity? =
        if (isMalId) animeDetailDao.getByMalId(animeId) else animeDetailDao.getByIdOnce(animeId)

    private fun AnimeDetailEntity.isStale(): Boolean =
        Instant.now().epochSecond - cachedAtEpochSeconds > DETAIL_CACHE_TTL_SECONDS

    /** Rows saved from a search or season list carry no studios, cast or relations. */
    private fun AnimeDetailEntity.isIncomplete(): Boolean =
        studiosJson == null && charactersJson == null && relationsJson == null

    /** Best-effort refresh: a failure leaves whatever is cached untouched. */
    private suspend fun refreshDetail(animeId: Int, isMalId: Boolean, cached: AnimeDetailEntity?) {
        try {
            val fresh = fetchDetail(animeId, isMalId, cached) ?: return
            animeDetailDao.upsert(fresh.keeping(cached))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Log.w(TAG, "Detail refresh failed for $animeId", error)
        }
    }

    /** A backup source knows less than the main one and must not erase what is already stored. */
    private fun AnimeDetailEntity.keeping(old: AnimeDetailEntity?): AnimeDetailEntity = if (old == null) this else copy(
        malId = malId ?: old.malId,
        titleRomaji = titleRomaji ?: old.titleRomaji,
        titleEnglish = titleEnglish ?: old.titleEnglish,
        titleNative = titleNative ?: old.titleNative,
        coverImageUrl = coverImageUrl ?: old.coverImageUrl,
        coverColor = coverColor ?: old.coverColor,
        bannerImageUrl = bannerImageUrl ?: old.bannerImageUrl,
        description = description ?: old.description,
        genres = genres.ifEmpty { old.genres },
        averageScore = averageScore ?: old.averageScore,
        meanScore = meanScore ?: old.meanScore,
        episodes = episodes ?: old.episodes,
        duration = duration ?: old.duration,
        season = season ?: old.season,
        seasonYear = seasonYear ?: old.seasonYear,
        studiosJson = studiosJson ?: old.studiosJson,
        charactersJson = charactersJson ?: old.charactersJson,
        relationsJson = relationsJson ?: old.relationsJson,
        trailerSite = trailerSite ?: old.trailerSite,
        trailerId = trailerId ?: old.trailerId,
    )

    private suspend fun fetchDetail(animeId: Int, isMalId: Boolean, cached: AnimeDetailEntity?): AnimeDetailEntity? {
        val nowEpoch = Instant.now().epochSecond
        // Unknown until the first answer when all we have is a MyAnimeList id.
        val storedId = cached?.animeId ?: animeId.takeUnless { isMalId }
        val malId = if (isMalId) animeId else cached?.malId ?: airingEpisodeDao.malIdFor(animeId)

        val result = providerOrchestrator.firstSuccessful(
            operation = ProviderOperation.DETAIL,
            calls = listOfNotNull(
                ProviderCall("AniList") { fetchFromAniList(storedId, malId, nowEpoch) },
                ProviderCall("AnimeSchedule") {
                    val item = storedId?.let { alternativeDataSource.getByAniListId(it) }
                        ?: malId?.let { alternativeDataSource.getByMalId(it) }
                        ?: throw ProviderCallException("AnimeSchedule", message = "anime not found", notFound = true)
                    item.toDetailEntity(cached?.animeId ?: item.toInternalId(), nowEpoch)
                },
                malId?.let { id ->
                    ProviderCall("MyAnimeList") {
                        // Negative ids mark rows AniList cannot resolve, like the other backup sources.
                        malApiService.getAnimeDetail(id).toDetailEntity(cached?.animeId ?: -id, nowEpoch)
                    }
                }
            )
        )
        val entity = (result as? ProviderResult.Success)?.value ?: return null
        return if (isMalId) entity.copy(malId = animeId) else entity
    }

    /** [storedId] is null when the title is known only by its MyAnimeList id. */
    private suspend fun fetchFromAniList(storedId: Int?, malId: Int?, nowEpoch: Long): AnimeDetailEntity {
        // Kitsu/AnimeSchedule records use negative internal ids that AniList cannot resolve.
        val byId = storedId?.takeIf { it > 0 }?.let { aniListDataSource.getAnimeDetail(it) }
        // Only a definitive "not found" justifies a second lookup; after a network failure it
        // would just fail again.
        val notFound = byId == null || (byId is AppResult.Error && byId.error == AppError.NoCache)
        val media = when {
            byId is AppResult.Success -> byId.data
            notFound && malId != null ->
                aniListDataSource.getAnimeDetailByMalId(malId).requireProviderData("AniList")
            byId != null -> byId.requireProviderData("AniList")
            else -> throw ProviderCallException("AniList", message = "no AniList or MAL id", notFound = true)
        }
        val entity = media.toEntity(nowEpoch)
        // Keep the primary key the caller already navigates with.
        return entity.copy(animeId = storedId ?: entity.animeId, malId = media.idMal ?: malId)
    }
}
