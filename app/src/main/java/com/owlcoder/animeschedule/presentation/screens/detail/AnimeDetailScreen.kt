package com.owlcoder.animeschedule.presentation.screens.detail

import com.owlcoder.animeschedule.presentation.components.AppSystemBarAppearance
import androidx.compose.animation.fadeOut
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.lazy.rememberLazyListState
import com.owlcoder.animeschedule.presentation.components.GroupedRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Tv
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.owlcoder.animeschedule.domain.model.shareText
import com.owlcoder.animeschedule.domain.model.CharacterDetail
import com.owlcoder.animeschedule.R
import com.owlcoder.animeschedule.domain.model.AnimeDetail
import com.owlcoder.animeschedule.domain.model.isWebUrl
import com.owlcoder.animeschedule.domain.model.Character
import com.owlcoder.animeschedule.domain.model.MalListEntry
import com.owlcoder.animeschedule.domain.model.RelatedAnime
import com.owlcoder.animeschedule.domain.model.WatchSource
import com.owlcoder.animeschedule.domain.model.WatchStatus
import com.owlcoder.animeschedule.presentation.components.AppButton
import com.owlcoder.animeschedule.presentation.components.AppButtonVariant
import com.owlcoder.animeschedule.presentation.components.AppErrorState
import com.owlcoder.animeschedule.presentation.components.AppLoadingState
import com.owlcoder.animeschedule.presentation.components.rememberSkeletonShimmer
import com.owlcoder.animeschedule.presentation.components.AppMaterial
import com.owlcoder.animeschedule.presentation.components.AppMaterialSurface
import com.owlcoder.animeschedule.presentation.components.AppSheet
import com.owlcoder.animeschedule.presentation.components.ContinuousRoundedShape
import com.owlcoder.animeschedule.presentation.components.ErrorBanner
import com.owlcoder.animeschedule.presentation.components.FaviconImage
import com.owlcoder.animeschedule.presentation.components.GlassIconButton
import com.owlcoder.animeschedule.presentation.components.InsetGroup
import com.owlcoder.animeschedule.presentation.components.InsetListRow
import com.owlcoder.animeschedule.presentation.components.IosMotion
import com.owlcoder.animeschedule.presentation.components.ListStatusBottomSheet
import com.owlcoder.animeschedule.presentation.components.LocalMotionPolicy
import com.owlcoder.animeschedule.presentation.components.LocalToast
import com.owlcoder.animeschedule.presentation.components.MediaThumbnail
import com.owlcoder.animeschedule.presentation.screens.settings.AuthViewModel
import com.owlcoder.animeschedule.ui.theme.PillShape
import java.util.Locale
import kotlinx.coroutines.launch
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.owlcoder.animeschedule.presentation.components.displayName
import com.owlcoder.animeschedule.presentation.components.iosTween
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.net.toUri

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnimeDetailScreen(
    onBack: () -> Unit,
    onAnimeClick: (Int) -> Unit = {},
    onWatchSourceClick: (String) -> Unit = {},
    viewModel: DetailViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val characterOverlay by viewModel.characterOverlay.collectAsStateWithLifecycle()
    var showTools by remember { mutableStateOf(false) }
    val clipboard = androidx.compose.ui.platform.LocalClipboard.current
    val clipboardScope = androidx.compose.runtime.rememberCoroutineScope()
    val titleCopied = stringResource(R.string.detail_title_copied)
    val synopsisCopied = stringResource(R.string.detail_synopsis_copied)
    val linkCopied = stringResource(R.string.detail_link_copied)
    val characterShareLabel = stringResource(R.string.detail_character_share)
    val decodedSynopsis = rememberDescription(uiState.detail?.description)
    val progressShareLabel = stringResource(R.string.detail_share_progress)
    var showStatusSheet by remember { mutableStateOf(false) }
    var finaleOverrideEntry by remember { mutableStateOf<MalListEntry?>(null) }
    val context = LocalContext.current
    val toast = LocalToast.current
    val savedMsg = stringResource(R.string.toast_status_saved)
    val markedMsg = stringResource(R.string.toast_episode_marked)
    val removedMsg = stringResource(R.string.toast_removed_from_list)
    val errorMsg = stringResource(R.string.toast_update_error)
    val shareLabel = stringResource(R.string.detail_share)

    LaunchedEffect(Unit) {
        viewModel.updateEvent.collect { event ->
            when (event) {
                DetailViewModel.UpdateEvent.Success -> toast.success(savedMsg)
                DetailViewModel.UpdateEvent.Incremented -> {
                    toast.success(markedMsg)
                    val detail = uiState.detail
                    val entry = detail?.malListEntry
                    val total = detail?.episodes
                    if (entry != null && total != null && entry.episodesWatched + 1 >= total) {
                        finaleOverrideEntry = entry.copy(
                            episodesWatched = maxOf(total, entry.episodesWatched),
                            status = WatchStatus.COMPLETED,
                        )
                        showStatusSheet = true
                    }
                }
                DetailViewModel.UpdateEvent.Removed -> toast.success(removedMsg)
                DetailViewModel.UpdateEvent.Error -> toast.error(errorMsg)
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        when {
            uiState.isLoading -> DetailLoadingState(Modifier.fillMaxSize().padding(innerPadding), onBack = onBack)
            uiState.errorRes != null || uiState.detail == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .navigationBarsPadding(),
            ) {
                GlassIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 10.dp, top = 6.dp),
                )
                AppErrorState(
                    title = stringResource(uiState.errorRes ?: R.string.error_load_details),
                    message = stringResource(R.string.error_details_message),
                    retryLabel = stringResource(R.string.common_retry),
                    onRetry = viewModel::reload,
                    secondaryLabel = stringResource(R.string.common_back),
                    onSecondary = onBack,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 72.dp),
                )
            }
            else -> {
                val detail = uiState.detail ?: return@Scaffold
                val sortedRelations = remember(detail.relations) { sortRelatedAnime(detail.relations) }
                val listState = rememberLazyListState()
                val heroGone = with(androidx.compose.ui.platform.LocalDensity.current) { 180.dp.toPx() }
                val collapsed by remember(listState, heroGone) {
                    derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > heroGone }
                }
                // Over the artwork the status icons are white; over the page they follow the theme.
                AppSystemBarAppearance(statusBarOnImagery = !collapsed)
                Box(Modifier.fillMaxSize().padding(innerPadding)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                    contentPadding = PaddingValues(bottom = 56.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    item(key = "hero", contentType = "hero") {
                        DetailHero(detail = detail, onBack = onBack, onShare = {
                            val title = detail.titleRomaji ?: detail.titleEnglish.orEmpty()
                            val link = detail.siteUrl?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
                                ?: detail.malId?.let { "https://myanimelist.net/anime/$it" }
                                ?: detail.animeId.takeIf { it > 0 }?.let { "https://anilist.co/anime/$it" }
                            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_SUBJECT, title)
                                putExtra(android.content.Intent.EXTRA_TEXT, listOfNotNull(title, link).joinToString("\n"))
                            }
                            context.startActivity(android.content.Intent.createChooser(send, shareLabel))
                        })
                    }

                    item(key = "actions", contentType = "actions") {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            DetailActions(
                                detail = detail,
                                isLoggedIn = uiState.isLoggedIn,
                                isIncrementing = uiState.isIncrementing,
                                onLogin = { authViewModel.launchMalLogin(context) },
                                onAdd = { showStatusSheet = true },
                                onEdit = { showStatusSheet = true },
                                onIncrement = viewModel::incrementEpisode,
                            )
                            AppButton(stringResource(R.string.detail_tools), { showTools = true }, Modifier.fillMaxWidth().testTag("detail-tools"), variant = AppButtonVariant.Secondary, icon = Icons.Default.Tune)
                            detail.malListEntry?.let { ProgressPanel(detail, it) }
                        }
                    }

                    if (detail.genres.isNotEmpty()) {
                        item(key = "genres", contentType = "chips") {
                            FlowRow(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                detail.genres.forEach { MetadataPill(it) }
                            }
                        }
                    }

                    if (uiState.watchSources.isNotEmpty()) {
                        item(key = "watch-sources", contentType = "section") {
                            WatchSourcesSection(
                                sources = uiState.watchSources,
                                animeTitle = detail.titleRomaji ?: detail.titleEnglish.orEmpty(),
                                context = context,
                                onWatchSourceClick = onWatchSourceClick,
                            )
                        }
                    }

                    decodedSynopsis.takeIf { it.isNotBlank() }?.let { synopsis ->
                            item(key = "synopsis", contentType = "section") {
                                SynopsisSection(synopsis)
                            }
                        }

                    if (detail.characters.isNotEmpty()) {
                        item(key = "characters", contentType = "horizontal-list") {
                            HorizontalSection(title = stringResource(R.string.detail_characters)) {
                                items(
                                    items = detail.characters,
                                    key = { "character-${it.id}" },
                                    contentType = { "character" },
                                ) { character ->
                                    CharacterCard(character) { viewModel.openCharacter(character.id) }
                                }
                            }
                        }
                    }

                    if (sortedRelations.isNotEmpty()) {
                        item(key = "related", contentType = "horizontal-list") {
                            HorizontalSection(title = stringResource(R.string.detail_related)) {
                                items(
                                    items = sortedRelations,
                                    key = { "related-${it.animeId}" },
                                    contentType = { "related" },
                                ) { related ->
                                    RelatedAnimeCard(related) {
                                        if (related.mediaType == null || related.mediaType == "ANIME") {
                                            onAnimeClick(related.animeId)
                                        } else {
                                            val path = related.mediaType.lowercase()
                                            val uri = "https://anilist.co/$path/${related.animeId}".toUri()
                                            androidx.browser.customtabs.CustomTabsIntent.Builder()
                                                .build()
                                                .launchUrl(context, uri)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                androidx.compose.animation.AnimatedVisibility(collapsed, enter = fadeIn(), exit = fadeOut()) {
                    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))) {
                        Row(
                            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), onBack)
                            Text(
                                detail.titleRomaji ?: detail.titleEnglish.orEmpty(),
                                Modifier.weight(1f).padding(end = 48.dp),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
                }
            }
        }
    }

    uiState.detail?.takeIf { showStatusSheet }?.let { detail ->
        ListStatusBottomSheet(
            animeId = detail.malId ?: detail.malListEntry?.animeId ?: detail.animeId,
            animeTitle = detail.titleRomaji ?: detail.titleEnglish.orEmpty(),
            totalEpisodes = detail.episodes,
            currentEntry = finaleOverrideEntry ?: detail.malListEntry,
            onDismiss = {
                showStatusSheet = false
                finaleOverrideEntry = null
            },
            onConfirm = { _, update -> viewModel.updateListEntry(update) },
            onRemove = { viewModel.removeListEntry() },
        )
    }

    uiState.detail?.takeIf { showTools }?.let { detail ->
        DetailToolsSheet(detail, { showTools = false }, { id -> showTools = false; viewModel.openCharacter(id) }, { value ->
            clipboardScope.launch {
                clipboard.setClipEntry(androidx.compose.ui.platform.ClipEntry(android.content.ClipData.newPlainText("Anime title", value)))
                toast.success(titleCopied)
            }
        }, onRelated = { id -> showTools = false; onAnimeClick(id) }, onCopySynopsis = { value ->
            clipboardScope.launch {
                clipboard.setClipEntry(androidx.compose.ui.platform.ClipEntry(android.content.ClipData.newPlainText("Anime synopsis", value)))
                toast.success(synopsisCopied)
            }
        }, onCopyLink = { value ->
            clipboardScope.launch {
                clipboard.setClipEntry(androidx.compose.ui.platform.ClipEntry(android.content.ClipData.newPlainText("Anime link", value)))
                toast.success(linkCopied)
            }
        }, onShareProgress = { value ->
            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, value)
            }
            context.startActivity(android.content.Intent.createChooser(send, progressShareLabel))
        })
    }

    if (characterOverlay.isVisible) {
        CharacterOverlaySheet(state = characterOverlay, onDismiss = viewModel::dismissCharacterOverlay, onRetry = viewModel::retryCharacter, onShare = { character ->
            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, character.shareText())
            }
            context.startActivity(android.content.Intent.createChooser(send, characterShareLabel))
        })
    }
}

@Composable
private fun DetailHero(detail: AnimeDetail, onBack: () -> Unit, onShare: () -> Unit) {
    val title = detail.titleRomaji ?: detail.titleEnglish.orEmpty()
    val motion = LocalMotionPolicy.current
    var revealed by remember(detail.animeId) { mutableStateOf(false) }
    LaunchedEffect(detail.animeId) { revealed = true }
    val facts = listOfNotNull(
        (detail.averageScore ?: detail.meanScore)?.let { Icons.Default.Star to formatCommunityScore(it) },
        detail.episodes?.let { Icons.Default.PlayCircle to "$it ep" },
        com.owlcoder.animeschedule.presentation.screens.discovery.discoveryFormatLabel(detail.format)?.let { Icons.Default.Tv to it },
        detail.seasonYear?.let { Icons.Default.CalendarMonth to it.toString() },
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(232.dp)) {
            AsyncImage(
                model = detail.bannerImageUrl ?: detail.coverImageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.45f),
                        0.45f to Color.Transparent,
                        1f to MaterialTheme.colorScheme.background,
                    ),
                ),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                onClick = onBack,
                onImagery = true,
            )
            Spacer(Modifier.weight(1f))
            GlassIconButton(
                icon = Icons.Default.Share,
                contentDescription = stringResource(R.string.detail_share),
                onClick = onShare,
                onImagery = true,
            )
        }
        AnimatedVisibility(
            visible = revealed,
            modifier = Modifier.fillMaxWidth().padding(top = 116.dp),
            enter = fadeIn(animationSpec = motion.iosTween(IosMotion.Standard)) +
                slideInVertically(
                    animationSpec = motion.iosTween(IosMotion.Standard),
                    initialOffsetY = { if (motion.animationsEnabled) it / 8 else 0 },
                ),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MediaThumbnail.Large(
                    url = detail.coverImageUrl,
                    contentDescription = title,
                    modifier = Modifier
                        .size(width = 140.dp, height = 198.dp)
                        .shadow(18.dp, MaterialTheme.shapes.small, clip = false),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                detail.titleEnglish
                    ?.takeIf { it != detail.titleRomaji && it.isNotBlank() }
                    ?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                if (facts.isNotEmpty()) Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp).height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    facts.forEachIndexed { index, (icon, value) ->
                        if (index > 0) Box(Modifier.width(0.5.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(icon, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailActions(
    detail: AnimeDetail,
    isLoggedIn: Boolean,
    isIncrementing: Boolean,
    onLogin: () -> Unit,
    onAdd: () -> Unit,
    onEdit: () -> Unit,
    onIncrement: () -> Unit,
) {
    val incrementDescription = stringResource(R.string.notification_increment)
    when {
        !isLoggedIn -> Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            AppButton(
                label = stringResource(R.string.detail_login_cta),
                icon = Icons.Default.Login,
                onClick = onLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp),
                variant = AppButtonVariant.Primary,
            )
        }
        detail.malListEntry == null && detail.malId == null -> Text(
            text = stringResource(R.string.detail_tracking_unavailable),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().testTag("detail-tracking-unavailable"),
        )
        detail.malListEntry == null -> AppButton(
            label = stringResource(R.string.detail_add_to_list),
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth(),
            icon = Icons.Default.Add,
            variant = AppButtonVariant.Primary,
        )
        else -> Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppButton(
                label = stringResource(R.string.detail_status),
                onClick = onEdit,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = Icons.Default.Edit,
                variant = AppButtonVariant.Secondary,
            )
            AppButton(
                label = if (isIncrementing) "…" else "1",
                icon = Icons.Default.Add,
                onClick = onIncrement,
                modifier = Modifier.widthIn(min = 88.dp).fillMaxHeight().semantics {
                    contentDescription = incrementDescription
                },
                enabled = detail.malListEntry.status == WatchStatus.WATCHING && !isIncrementing,
                variant = AppButtonVariant.Primary,
            )
        }
    }
}

@Composable
private fun ProgressPanel(detail: AnimeDetail, entry: MalListEntry) {
    val total = detail.episodes ?: entry.totalEpisodes
    val progress = total?.takeIf { it > 0 }
        ?.let { (entry.episodesWatched.toFloat() / it.toFloat()).coerceIn(0f, 1f) }

    InsetGroup(title = entry.status.displayName()) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${entry.episodesWatched}/${total ?: "?"} ${stringResource(R.string.detail_episodes).lowercase()}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (entry.score > 0) {
                    Text(
                        text = stringResource(R.string.detail_your_score, entry.score),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(PillShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                )
            }
        }
    }
}

@Composable
private fun MetadataPill(text: String) {
    Surface(
        shape = PillShape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WatchSourcesSection(
    sources: List<WatchSource>,
    animeTitle: String,
    context: android.content.Context,
    onWatchSourceClick: (String) -> Unit,
) {
    val toast = LocalToast.current
    val openFailedMessage = stringResource(R.string.watch_open_failed)
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionTitle(stringResource(R.string.detail_watch_on))
        Column(Modifier.fillMaxWidth()) {
            sources.forEachIndexed { index, source ->
                GroupedRow(index, sources.size, separatorInset = 54.dp) {
                WatchSourceChip(source) {
                    val url = source.buildUrl(animeTitle)
                    when {
                        // Sources saved before templates were validated may hold any scheme.
                        !isWebUrl(url) -> toast.error(openFailedMessage)
                        source.openExternally -> try {
                            context.startActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    url.toUri(),
                                ),
                            )
                        } catch (_: android.content.ActivityNotFoundException) {
                            toast.error(openFailedMessage)
                        }
                        else -> onWatchSourceClick(url)
                    }
                }
                }
            }
        }
        Text(
            text = stringResource(R.string.detail_watch_on_disclaimer),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

@Composable
private fun SynopsisSection(text: String) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionTitle(stringResource(R.string.detail_synopsis))
        AppMaterialSurface(
            modifier = Modifier.fillMaxWidth(),
            material = AppMaterial.Grouped,
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            ExpandableSynopsis(text)
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(horizontal = 2.dp),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun HorizontalSection(title: String, content: LazyListScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(text = title, modifier = Modifier.padding(horizontal = 16.dp))
        LazyRow(
            contentPadding = PaddingValues(start = 16.dp, end = 24.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
internal fun DetailLoadingState(modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    val shimmer = rememberSkeletonShimmer()
    Box(modifier = modifier.navigationBarsPadding().testTag("detail-loading")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .then(shimmer),
            )
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(ContinuousRoundedShape(14.dp))
                        .then(shimmer),
                )
                repeat(3) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clip(ContinuousRoundedShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(50.dp)
                                .clip(ContinuousRoundedShape(11.dp))
                                .then(shimmer),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(0.72f)
                                    .height(10.dp)
                                    .clip(ContinuousRoundedShape(5.dp))
                                    .then(shimmer),
                            )
                            Box(
                                Modifier
                                    .fillMaxWidth(0.46f)
                                    .height(8.dp)
                                    .clip(ContinuousRoundedShape(4.dp))
                                    .then(shimmer),
                            )
                        }
                    }
                }
            }
        }
        AppLoadingState(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp),
            label = stringResource(R.string.common_loading_details),
            message = stringResource(R.string.common_loading_details_message),
        )
        if (onBack != null) {
            GlassIconButton(
                Icons.AutoMirrored.Filled.ArrowBack,
                stringResource(R.string.cd_back),
                onBack,
                Modifier.align(Alignment.TopStart).windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 10.dp, top = 6.dp).testTag("detail-loading-back"),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CharacterOverlaySheet(state: CharacterOverlayState, onDismiss: () -> Unit, onRetry: () -> Unit, onShare: (CharacterDetail) -> Unit = {}) {
    AppSheet(
        onDismissRequest = onDismiss,
        title = state.detail?.name ?: stringResource(R.string.detail_characters),
        trailingContent = {
            state.detail?.takeIf { !state.isLoading && state.errorRes == null }?.let { character ->
                GlassIconButton(Icons.Default.Share, stringResource(R.string.detail_character_share), { onShare(character) }, Modifier.testTag("character-share"))
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 500.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when {
                state.isLoading -> AppLoadingState(label = stringResource(R.string.common_loading_details))
                state.errorRes != null -> AppErrorState(
                    title = stringResource(state.errorRes),
                    retryLabel = stringResource(R.string.common_retry),
                    onRetry = onRetry,
                )
                state.detail != null -> {
                    val detail = state.detail
                    InsetListRow(
                        label = detail.name,
                        supportingText = detail.nativeName?.takeIf { it.isNotBlank() },
                        leadingContent = {
                            detail.imageUrl?.let { imageUrl ->
                                MediaThumbnail.Small(
                                    url = imageUrl,
                                    contentDescription = detail.name,
                                    modifier = Modifier.size(52.dp),
                                )
                            }
                        },
                    )
                    rememberDescription(detail.description).takeIf { it.isNotBlank() }?.let {
                            InsetGroup {
                                Text(
                                    text = it,
                                    modifier = Modifier.padding(14.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                }
            }
        }
    }
}

private val hiddenRelationTypes = setOf("CHARACTER", "CONTAINS", "OTHER")

private fun relationSortPriority(type: String?): Int = when (type) {
    "SEQUEL" -> 0
    "PREQUEL" -> 1
    else -> 2
}

private fun sortRelatedAnime(relations: List<RelatedAnime>): List<RelatedAnime> =
    relations.filter { it.relationType !in hiddenRelationTypes }.sortedBy { relationSortPriority(it.relationType) }

private fun formatCommunityScore(score: Int): String {
    val normalized = if (score > 10) score / 10.0 else score.toDouble()
    return String.format(Locale.ROOT, "%.1f", normalized)
}



@Composable
internal fun relationTypeLabel(type: String?): String? = when (type) {
    "PREQUEL" -> stringResource(R.string.relation_prequel)
    "SEQUEL" -> stringResource(R.string.relation_sequel)
    "SIDE_STORY" -> stringResource(R.string.relation_side_story)
    "SPIN_OFF" -> stringResource(R.string.relation_spin_off)
    "ALTERNATIVE" -> stringResource(R.string.relation_alternative)
    "SUMMARY" -> stringResource(R.string.relation_summary)
    "ADAPTATION" -> stringResource(R.string.relation_adaptation)
    "PARENT" -> stringResource(R.string.relation_parent)
    "COMPILATION" -> stringResource(R.string.relation_compilation)
    null -> null
    else -> type.takeIf { it.isNotBlank() }
}

private const val SYNOPSIS_COLLAPSED_LINES = 4

@Composable
private fun ExpandableSynopsis(text: String) {
    var expanded by remember(text) { mutableStateOf(false) }
    var isOverflowing by remember(text) { mutableStateOf(false) }
    val motion = LocalMotionPolicy.current
    Column(
        modifier = Modifier
            .animateContentSize(animationSpec = motion.iosTween(IosMotion.Standard))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = if (expanded) Int.MAX_VALUE else SYNOPSIS_COLLAPSED_LINES,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { result -> if (!expanded) isOverflowing = result.hasVisualOverflow },
        )
        if (isOverflowing || expanded) {
            AppButton(
                label = if (expanded) stringResource(R.string.detail_show_less) else stringResource(R.string.detail_read_more),
                onClick = { expanded = !expanded },
                modifier = Modifier.padding(top = 4.dp),
                variant = AppButtonVariant.Plain,
                icon = null,
            )
        }
    }
}

@Composable
private fun WatchSourceChip(source: WatchSource, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (source.faviconUrl != null) {
            FaviconImage(
                faviconUrl = source.faviconUrl,
                siteUrl = source.urlTemplate,
                modifier = Modifier.size(26.dp).clip(RoundedCornerShape(6.dp)),
            )
        } else {
            Icon(Icons.Default.PlayCircle, null, Modifier.size(26.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            text = source.name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
    }
}

@Composable
private fun CharacterCard(character: Character, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(88.dp)
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = character.name
            },
    ) {
        MediaThumbnail.Small(
            url = character.imageUrl,
            contentDescription = null,
            modifier = Modifier.size(88.dp).clip(CircleShape),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = character.name,
            style = MaterialTheme.typography.labelMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        character.role?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = com.owlcoder.animeschedule.domain.model.CharacterRole.entries.firstOrNull { role -> role.name.equals(it, true) }?.let { role -> characterRoleLabel(role) } ?: it,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RelatedAnimeCard(related: RelatedAnime, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(112.dp)
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = related.title
            },
    ) {
        MediaThumbnail.Small(
            url = related.coverImageUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = related.title,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        relationTypeLabel(related.relationType)?.let { label ->
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
