package com.owlcoder.animeschedule.data.mapper

import kotlin.math.roundToInt
import java.util.Locale
import com.owlcoder.animeschedule.domain.model.AnimeDetail
import com.owlcoder.animeschedule.data.local.db.AnimeDetailEntity
import com.owlcoder.animeschedule.data.api.mal.dto.MalAnimeNode
import com.owlcoder.animeschedule.data.local.db.MalListEntryEntity
import com.owlcoder.animeschedule.domain.model.MalListEntry
import com.owlcoder.animeschedule.domain.model.WatchStatus

fun MalAnimeNode.toEntity(): MalListEntryEntity {
    val listStatus = myListStatus
    return MalListEntryEntity(
        animeId = id,
        malId = id,
        title = title,
        coverImageUrl = mainPicture?.large ?: mainPicture?.medium,
        totalEpisodes = numEpisodes,
        status = listStatus?.status ?: "plan_to_watch",
        numEpisodesWatched = listStatus?.numEpisodesWatched ?: 0,
        score = listStatus?.score ?: 0,
        updatedAt = listStatus?.updatedAt
    )
}

fun MalListEntryEntity.toDomain(): MalListEntry = MalListEntry(
    animeId = animeId,
    title = title,
    coverImageUrl = coverImageUrl,
    status = WatchStatus.fromMal(status),
    episodesWatched = numEpisodesWatched,
    score = score,
    totalEpisodes = totalEpisodes,
    updatedAt = updatedAt
)

/** Public MyAnimeList record, used when the main catalog cannot be reached. */
fun MalAnimeNode.toDetailEntity(internalId: Int, nowEpoch: Long): AnimeDetailEntity {
    val score = mean?.let { (it * 10).roundToInt() }
    return AnimeDetailEntity(
        animeId = internalId,
        malId = id,
        titleRomaji = title,
        titleEnglish = alternativeTitles?.en?.takeIf { it.isNotBlank() },
        titleNative = alternativeTitles?.ja?.takeIf { it.isNotBlank() },
        coverImageUrl = mainPicture?.large ?: mainPicture?.medium,
        coverColor = null,
        bannerImageUrl = null,
        description = synopsis?.takeIf { it.isNotBlank() },
        genres = genres.map { it.name },
        averageScore = score,
        meanScore = score,
        episodes = numEpisodes?.takeIf { it > 0 },
        duration = averageEpisodeDuration?.takeIf { it > 0 }?.let { (it + 30) / 60 },
        status = when (status) {
            "finished_airing" -> "FINISHED"
            "currently_airing" -> "RELEASING"
            "not_yet_aired" -> "NOT_YET_RELEASED"
            else -> null
        },
        format = mediaType?.takeUnless { it == "unknown" }?.uppercase(Locale.ROOT),
        season = null,
        seasonYear = startDate?.take(4)?.toIntOrNull(),
        nextAiringEpisode = null,
        nextAiringAt = null,
        studiosJson = null,
        charactersJson = null,
        relationsJson = null,
        trailerSite = null,
        trailerId = null,
        siteUrl = "https://myanimelist.net/anime/$id",
        cachedAtEpochSeconds = nowEpoch
    )
}

/** What My List knows about a title, shown until its details arrive. */
fun MalListEntryEntity.toPlaceholderDetail(listed: Boolean = true): AnimeDetail = AnimeDetail(
    animeId = -malId, malId = malId, titleRomaji = title, titleEnglish = null, titleNative = null,
    coverImageUrl = coverImageUrl, coverColor = null, bannerImageUrl = null, description = null,
    genres = emptyList(), averageScore = null, meanScore = null, episodes = totalEpisodes?.takeIf { it > 0 },
    duration = null, status = null, format = null, season = null, seasonYear = null,
    nextAiringEpisode = null, nextAiringAt = null, studios = emptyList(), characters = emptyList(),
    relations = emptyList(), trailerSite = null, trailerId = null,
    siteUrl = "https://myanimelist.net/anime/$malId",
    malListEntry = toDomain().takeIf { listed },
)
