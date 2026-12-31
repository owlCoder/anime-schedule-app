package com.owlcoder.animeschedule.presentation.screens.schedule

import com.owlcoder.animeschedule.presentation.components.fadeTopEdge
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import com.owlcoder.animeschedule.presentation.components.GroupedRow
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Today
import com.owlcoder.animeschedule.presentation.components.GlassIconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import com.owlcoder.animeschedule.R
import com.owlcoder.animeschedule.domain.model.AiringEpisode
import com.owlcoder.animeschedule.domain.model.MalListEntry
import com.owlcoder.animeschedule.presentation.components.LocalNavBarHeight
import com.owlcoder.animeschedule.presentation.components.AppButtonVariant
import com.owlcoder.animeschedule.presentation.components.AppButton
import com.owlcoder.animeschedule.presentation.components.AppSearchField
import com.owlcoder.animeschedule.presentation.components.ListStatusEditor
import com.owlcoder.animeschedule.presentation.components.AppMaterial
import com.owlcoder.animeschedule.presentation.components.AppMaterialSurface
import com.owlcoder.animeschedule.presentation.components.AppSheet
import com.owlcoder.animeschedule.presentation.components.CountdownText
import com.owlcoder.animeschedule.presentation.components.EmptyState
import com.owlcoder.animeschedule.presentation.components.ErrorBanner
import com.owlcoder.animeschedule.presentation.components.GlassButton
import com.owlcoder.animeschedule.presentation.components.GlassToolbarButton
import com.owlcoder.animeschedule.presentation.components.GlassToolbarGroup
import com.owlcoder.animeschedule.presentation.components.IosMotion
import com.owlcoder.animeschedule.presentation.components.ListStatusBottomSheet
import com.owlcoder.animeschedule.presentation.components.LocalMotionPolicy
import com.owlcoder.animeschedule.presentation.components.LocalToast
import com.owlcoder.animeschedule.presentation.components.MediaThumbnail
import com.owlcoder.animeschedule.presentation.screens.notifications.NotificationsOverlay
import com.owlcoder.animeschedule.presentation.screens.seasonal.SeasonalOverlay
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.owlcoder.animeschedule.domain.model.scheduleAgenda
import com.owlcoder.animeschedule.domain.model.toAgendaText
import com.owlcoder.animeschedule.domain.model.toWeekAgendaText
import com.owlcoder.animeschedule.domain.model.toCalendarIcs
import com.owlcoder.animeschedule.presentation.components.LocalWatchTools
import com.owlcoder.animeschedule.presentation.screens.discovery.DiscoveryChip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.owlcoder.animeschedule.presentation.components.displayName
import com.owlcoder.animeschedule.presentation.components.ToolShortcutsSheet
import com.owlcoder.animeschedule.presentation.components.ToolShortcutBar
import com.owlcoder.animeschedule.presentation.components.LocalSyncCenter
import com.owlcoder.animeschedule.presentation.components.contentTransform
import com.owlcoder.animeschedule.presentation.components.expandEnter
import com.owlcoder.animeschedule.presentation.components.expandExit
import com.owlcoder.animeschedule.presentation.components.iosTween
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ScheduleScreen(
    onAnimeClick: (Int) -> Unit,
    onInitialLoadChange: (Boolean) -> Unit = {},
    viewModel: ScheduleViewModel = hiltViewModel(),
    onShortcut: (com.owlcoder.animeschedule.domain.model.ToolShortcut) -> Unit = {},
    /** Titles taken from the user's list are known by their MyAnimeList id. */
    onTrackedAnimeClick: (Int) -> Unit = onAnimeClick,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CompositionLocalProvider(LocalScheduleZone provides uiState.zoneId) {
        ScheduleScreenContent(
            uiState = uiState,
            viewModel = viewModel,
            onAnimeClick = onAnimeClick,
            onInitialLoadChange = onInitialLoadChange,
            onShortcut = onShortcut,
            onTrackedAnimeClick = onTrackedAnimeClick,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleScreenContent(
    uiState: ScheduleUiState,
    viewModel: ScheduleViewModel,
    onAnimeClick: (Int) -> Unit,
    onInitialLoadChange: (Boolean) -> Unit,
    onShortcut: (com.owlcoder.animeschedule.domain.model.ToolShortcut) -> Unit,
    onTrackedAnimeClick: (Int) -> Unit,
) {
    val openOverlay by viewModel.openOverlay.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    val toast = LocalToast.current
    val scope = rememberCoroutineScope()
    val tools = LocalWatchTools.current
    var customizeShortcuts by rememberSaveable { mutableStateOf(false) }
    var showSync by rememberSaveable { mutableStateOf(false) }
    var calendarSnapshot by rememberSaveable { mutableStateOf("") }
    var calendarReminder by rememberSaveable { mutableStateOf(com.owlcoder.animeschedule.domain.model.CalendarReminder.NONE) }
    val exportedMessage = stringResource(R.string.schedule_agenda_exported)
    val exportError = stringResource(R.string.schedule_agenda_error)
    val calendarExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/calendar")) { uri ->
        val content = calendarSnapshot
        if (uri != null) scope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    require(content.isNotBlank())
                    val stream = context.contentResolver.openOutputStream(uri) ?: error("No output stream")
                    stream.bufferedWriter(Charsets.UTF_8).use { it.write(content) }
                }.isSuccess
            }
            if (saved) toast.success(exportedMessage) else toast.error(exportError)
        }
    }

    val appLocale = LocalConfiguration.current.locales[0]
    val today = uiState.today
    // null follows "today", so the selection rolls over with midnight instead of sticking to a
    // date that has become yesterday.
    var pickedEpochDay by rememberSaveable { mutableStateOf<Long?>(null) }
    val selectedDate = pickedEpochDay?.let(LocalDate::ofEpochDay)
        ?.takeIf { it in today.minusDays(7)..today.plusDays(6) } ?: today
    val previousWeek = selectedDate < today
    LaunchedEffect(previousWeek, today, uiState.zoneId) {
        if (previousWeek) viewModel.loadPreviousWeek()
    }
    val refreshSelectedWeek: () -> Unit = {
        if (previousWeek) viewModel.loadPreviousWeek(force = true) else viewModel.refresh()
    }
    var editingEpisode by remember { mutableStateOf<AiringEpisode?>(null) }
    var lastIncrementedEpisode by remember { mutableStateOf<AiringEpisode?>(null) }

    val markedMsg = stringResource(R.string.toast_episode_marked)
    val savedMsg = stringResource(R.string.toast_status_saved)
    val removedMsg = stringResource(R.string.toast_removed_from_list)
    val errorMsg = stringResource(R.string.toast_update_error)
    val scheduleErrorMsg = (if (previousWeek) uiState.previousWeekErrorRes else uiState.errorRes)?.let { stringResource(it) }

    LaunchedEffect(uiState.isInitialLoad) { onInitialLoadChange(uiState.isInitialLoad) }
    LaunchedEffect(Unit) {
        viewModel.incrementEvent.collect { event ->
            when (event) {
                ScheduleViewModel.IncrementEvent.Success -> {
                    toast.success(markedMsg)
                    val episode = lastIncrementedEpisode
                    val entry = episode?.malListEntry
                    val total = entry?.totalEpisodes ?: episode?.totalEpisodes
                    if (episode != null && entry != null && total != null && entry.episodesWatched + 1 >= total) {
                        editingEpisode = episode.copy(
                            malListEntry = entry.copy(
                                episodesWatched = maxOf(total, entry.episodesWatched),
                                status = com.owlcoder.animeschedule.domain.model.WatchStatus.COMPLETED,
                            ),
                        )
                    }
                }
                ScheduleViewModel.IncrementEvent.Updated -> toast.success(savedMsg)
                ScheduleViewModel.IncrementEvent.Removed -> toast.success(removedMsg)
                ScheduleViewModel.IncrementEvent.Error -> toast.error(errorMsg)
            }
            lastIncrementedEpisode = null
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading || (previousWeek && uiState.isPreviousWeekLoading),
            onRefresh = refreshSelectedWeek,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            when {
                uiState.isInitialLoad -> com.owlcoder.animeschedule.presentation.components.AnimatedSplashScreen(Modifier.fillMaxSize().padding(bottom = LocalNavBarHeight.current))
                else -> TodayHomeContent(
                    uiState = uiState,
                    selectedDate = selectedDate,
                    onDateSelected = { pickedEpochDay = it.takeIf { date -> date != today }?.toEpochDay() },
                    scheduleError = scheduleErrorMsg,
                    onRetry = refreshSelectedWeek,
                    onCardClick = { onAnimeClick(it.animeId) },
                    onRecentAnimeClick = onTrackedAnimeClick,
                    onIncrementEpisode = { episode ->
                        episode.malId?.let { malId ->
                            lastIncrementedEpisode = episode
                            viewModel.incrementEpisode(malId)
                        }
                    },
                    onEditStatus = { editingEpisode = it },
                    onQueryChange = viewModel::setScheduleQuery,
                    onUpcomingChange = viewModel::setUpcomingOnly,
                    onOnlyMyListChange = viewModel::setOnlyMyList,
                    onClearFilter = viewModel::clearFilter,
                    onSeeAll = {
                        viewModel.setOpenOverlay(
                            ScheduleOverlay.SeeAll(
                                when (selectedDate) {
                                    today -> ScheduleSection.TODAY
                                    today.plusDays(1) -> ScheduleSection.TOMORROW
                                    else -> ScheduleSection.WEEK
                                },
                            ),
                        )
                    },
                    onSeasonal = { viewModel.setOpenOverlay(ScheduleOverlay.Seasonal) },
                    onNotifications = { viewModel.setOpenOverlay(ScheduleOverlay.Notifications) },
                    onFilter = { viewModel.setOpenOverlay(ScheduleOverlay.Filter) },
                    onAgenda = { viewModel.setOpenOverlay(ScheduleOverlay.Agenda) },
                    onShortcut = { shortcut ->
                        when (shortcut) {
                            com.owlcoder.animeschedule.domain.model.ToolShortcut.WEEK_OVERVIEW -> viewModel.setOpenOverlay(ScheduleOverlay.Agenda)
                            com.owlcoder.animeschedule.domain.model.ToolShortcut.SYNC -> showSync = true
                            else -> onShortcut(shortcut)
                        }
                    },
                    onCustomizeShortcuts = { customizeShortcuts = true },
                )
            }
        }
    }

    if (customizeShortcuts) ToolShortcutsSheet(tools.data.shortcuts, tools.setShortcuts) { customizeShortcuts = false }
    if (showSync) {
        val sync = LocalSyncCenter.current
        com.owlcoder.animeschedule.presentation.screens.settings.SyncCenterSheet(sync.state, sync.retry, sync.login, { showSync = false }, sync.zone)
    }

    editingEpisode?.takeIf { openOverlay !is ScheduleOverlay.SeeAll }?.malId?.let { malId ->
        ListStatusBottomSheet(
            animeId = malId,
            currentEntry = editingEpisode?.malListEntry,
            animeTitle = editingEpisode?.title.orEmpty(),
            totalEpisodes = editingEpisode?.totalEpisodes ?: editingEpisode?.malListEntry?.totalEpisodes,
            onDismiss = { editingEpisode = null },
            onConfirm = { id, update -> viewModel.updateEntry(id, update) },
            onRemove = { id -> viewModel.removeEntry(id) },
        )
    }

    when (openOverlay) {
        ScheduleOverlay.Agenda -> {
            val days = remember(uiState.today, previousWeek, uiState.weekDays, uiState.previousWeekDays) {
                scheduleAgenda(if (previousWeek) today.minusDays(7) else today,
                    if (previousWeek) uiState.previousWeekDays else uiState.weekDays)
            }
            ScheduleAgendaSheet(days, selectedDate, onDateSelected = { date ->
                pickedEpochDay = date.toEpochDay()
                viewModel.setOpenOverlay(ScheduleOverlay.None)
            }, onExport = {
                calendarSnapshot = days.toCalendarIcs(tools.data, java.time.Instant.now(), calendarReminder) { resources.getString(R.string.schedule_agenda_episode, it) }
                viewModel.setOpenOverlay(ScheduleOverlay.None)
                calendarExporter.launch("anime-schedule-${uiState.today}.ics")
            }, onShare = {
                val day = days.firstOrNull { it.date == selectedDate }
                if (day != null) {
                    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_TEXT, day.toAgendaText(uiState.zoneId, appLocale) { resources.getString(R.string.schedule_agenda_episode, it) })
                    }
                    viewModel.setOpenOverlay(ScheduleOverlay.None)
                    context.startActivity(android.content.Intent.createChooser(send, resources.getString(R.string.schedule_agenda_share)))
                }
            }, onDismiss = { viewModel.setOpenOverlay(ScheduleOverlay.None) },
                reminder = calendarReminder, onReminderChange = { calendarReminder = it }, onShareWeek = {
                    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_TEXT, days.toWeekAgendaText(uiState.zoneId, appLocale) { resources.getString(R.string.schedule_agenda_episode, it) })
                    }
                    viewModel.setOpenOverlay(ScheduleOverlay.None)
                    context.startActivity(android.content.Intent.createChooser(send, resources.getString(R.string.agenda_share_week)))
                })
        }
        is ScheduleOverlay.Filter -> ScheduleFilterSheet(
            filter = uiState.filter,
            availableGenres = uiState.availableGenres,
            availableFormats = uiState.availableFormats,
            isLoggedIn = uiState.isLoggedIn,
            onOnlyMyListChange = viewModel::setOnlyMyList,
            onUpcomingChange = viewModel::setUpcomingOnly,
            onGenreToggle = viewModel::toggleGenre,
            onFormatToggle = viewModel::toggleFormat,
            onHideWatchedChange = viewModel::setHideWatched,
            onHideMutedChange = viewModel::setHideMuted,
            onFavoritesChange = viewModel::setFavoritesOnly,
            onPremieresChange = viewModel::setPremieresOnly,
            onMinimumScoreChange = viewModel::setMinimumScore,
            onReleaseChange = viewModel::setRelease,
            onTimeOfDayChange = viewModel::setTimeOfDay,
            onClear = viewModel::clearFilter,
            onDismiss = { viewModel.setOpenOverlay(ScheduleOverlay.None) },
        )
        is ScheduleOverlay.Notifications -> NotificationsOverlay(
            onAnimeClick = { id -> viewModel.setOpenOverlay(ScheduleOverlay.None); onAnimeClick(id) },
            onDismiss = { viewModel.setOpenOverlay(ScheduleOverlay.None) },
        )
        is ScheduleOverlay.Seasonal -> SeasonalOverlay(
            onAnimeClick = { id -> viewModel.setOpenOverlay(ScheduleOverlay.None); onAnimeClick(id) },
            onDismiss = { viewModel.setOpenOverlay(ScheduleOverlay.None) },
        )
        is ScheduleOverlay.SeeAll -> ScheduleSeeAllSheet(
            title = selectedDate.fullDateLabel(appLocale),
            episodes = uiState.episodesForDate(selectedDate),
            isLoggedIn = uiState.isLoggedIn,
            pendingIncrementIds = uiState.pendingIncrementIds,
            onAnimeClick = { episode -> viewModel.setOpenOverlay(ScheduleOverlay.None); onAnimeClick(episode.animeId) },
            editingEpisode = editingEpisode,
            onDismissEditor = { editingEpisode = null },
            onSaveEntry = viewModel::updateEntry,
            onRemoveEntry = viewModel::removeEntry,
            onIncrementEpisode = { episode ->
                episode.malId?.let { malId ->
                    lastIncrementedEpisode = episode
                    viewModel.incrementEpisode(malId)
                }
            },
            onEditStatus = { editingEpisode = it },
            onDismiss = { viewModel.setOpenOverlay(ScheduleOverlay.None) },
        )
        ScheduleOverlay.None -> Unit
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TodayHomeContent(
    uiState: ScheduleUiState,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    scheduleError: String?,
    onRetry: () -> Unit,
    onCardClick: (AiringEpisode) -> Unit,
    onRecentAnimeClick: (Int) -> Unit,
    onIncrementEpisode: (AiringEpisode) -> Unit,
    onEditStatus: (AiringEpisode) -> Unit,
    onQueryChange: (String) -> Unit,
    onUpcomingChange: (Boolean) -> Unit,
    onOnlyMyListChange: (Boolean) -> Unit,
    onClearFilter: () -> Unit,
    onSeeAll: () -> Unit,
    onSeasonal: () -> Unit,
    onNotifications: () -> Unit,
    onFilter: () -> Unit,
    onAgenda: () -> Unit,
    onShortcut: (com.owlcoder.animeschedule.domain.model.ToolShortcut) -> Unit,
    onCustomizeShortcuts: () -> Unit,
) {
    val today = uiState.today
    val appLocale = LocalConfiguration.current.locales[0]
    val motion = LocalMotionPolicy.current
    val notificationDescription = if (uiState.unreadNotificationCount > 0) {
        "${uiState.unreadNotificationCount} ${stringResource(R.string.schedule_notifications_action)}"
    } else {
        stringResource(R.string.schedule_notifications_action)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .fadeTopEdge(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 6.dp,
            bottom = 116.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "today-header") {
            Column(Modifier.fillMaxWidth().testTag("dashboard-header")) {
                Text(
                    selectedDate.fullDateLabel(appLocale).uppercase(appLocale),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(selectedDate.scheduleHeaderTitle(today, appLocale), Modifier.weight(1f),
                        style = MaterialTheme.typography.displayLarge,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    GlassToolbarGroup {
                        GlassToolbarButton(
                            icon = Icons.Outlined.LiveTv,
                            contentDescription = stringResource(R.string.nav_seasonal),
                            onClick = onSeasonal,
                        )
                        GlassToolbarButton(
                            icon = Icons.Default.Notifications,
                            contentDescription = notificationDescription,
                            onClick = onNotifications,
                            selected = uiState.unreadNotificationCount > 0,
                        )
                        GlassToolbarButton(
                            icon = Icons.Outlined.Tune,
                            contentDescription = stringResource(R.string.filter_title),
                            onClick = onFilter,
                            selected = uiState.filter.isActive,
                        )
                    }
                }
            }
        }

        item(key = "date-rail") {
            ScheduleDateRail(
                selectedDate = selectedDate,
                dates = remember(today, selectedDate < today) {
                    val start = if (selectedDate < today) today.minusDays(7) else today
                    (0L..6L).map(start::plusDays)
                },
                onDateSelected = onDateSelected,
                onPreviousWeek = { onDateSelected(today.minusDays(7)) },
                onNextWeek = { onDateSelected(today) },
                onToday = { onDateSelected(today) },
                previousWeek = selectedDate < today,
                todaySelected = selectedDate == today,
                counts = remember(uiState.weekDays, uiState.previousWeekDays) {
                    (uiState.previousWeekDays + uiState.weekDays).associate { it.date to it.episodes.size }
                },
            )
        }

        item(key = "schedule-quick-filters") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppSearchField(
                    value = uiState.filter.query,
                    onValueChange = onQueryChange,
                    placeholder = stringResource(R.string.home_search_hint),
                    leadingIcon = Icons.Default.Search,
                    onClear = { onQueryChange("") },
                    modifier = Modifier.testTag("schedule-search"),
                )
                if (uiState.filter.isActive) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (uiState.filter.upcomingOnly) DiscoveryChip(stringResource(R.string.schedule_upcoming_only), Icons.Default.Schedule, true, { onUpcomingChange(false) }, multiple = true)
                    if (uiState.isLoggedIn && uiState.filter.onlyMyList) DiscoveryChip(stringResource(R.string.mylist_title), Icons.Default.Bookmarks, true, { onOnlyMyListChange(false) }, multiple = true)
                    AppButton(stringResource(R.string.filter_reset), onClearFilter, variant = AppButtonVariant.Plain, icon = Icons.Default.RestartAlt)
                }
                if (com.owlcoder.animeschedule.domain.model.ToolShortcut.WEEK_OVERVIEW !in LocalWatchTools.current.data.shortcuts) {
                    AppButton(stringResource(R.string.schedule_agenda), onAgenda, Modifier.fillMaxWidth().testTag("schedule-agenda"), variant = AppButtonVariant.Secondary, icon = Icons.AutoMirrored.Filled.EventNote)
                }
            }
        }

        item(key = "tool-shortcuts") {
            ToolShortcutBar(LocalWatchTools.current.data.shortcuts, onShortcut, onCustomizeShortcuts)
        }

        scheduleError?.let { error ->
            item(key = "schedule-error") {
                ErrorBanner(error, onRetry, horizontalInset = 0.dp)
            }
        }

        item(key = "dashboard-content") {
            AnimatedContent(
                targetState = selectedDate,
                transitionSpec = {
                    val direction = if (targetState >= initialState) 1 else -1
                    val enter = slideInHorizontally(
                        animationSpec = motion.iosTween(IosMotion.Standard),
                        initialOffsetX = { if (motion.animationsEnabled) direction * it / 10 else 0 },
                    ) + fadeIn(animationSpec = motion.iosTween(IosMotion.Standard))
                    val exit = slideOutHorizontally(
                        animationSpec = motion.iosTween(IosMotion.Quick),
                        targetOffsetX = { if (motion.animationsEnabled) -direction * it / 14 else 0 },
                    ) + fadeOut(animationSpec = motion.iosTween(IosMotion.Quick))
                    motion.contentTransform(enter, exit)
                },
                label = "schedule-date-content",
            ) { date ->
                ScheduleDayContent(
                    selectedDate = date,
                    uiState = uiState,
                    onCardClick = onCardClick,
                    onRecentAnimeClick = onRecentAnimeClick,
                    onIncrementEpisode = onIncrementEpisode,
                    onEditStatus = onEditStatus,
                    onClearFilter = onClearFilter,
                    onSeeAll = onSeeAll,
                )
            }
        }
    }
}

/**
 * One day's schedule pane. Everything shown is derived from [selectedDate], so while the date
 * changes the outgoing and incoming panes each render their own day.
 */
@Composable
private fun ScheduleDayContent(
    selectedDate: LocalDate,
    uiState: ScheduleUiState,
    onCardClick: (AiringEpisode) -> Unit,
    onRecentAnimeClick: (Int) -> Unit,
    onIncrementEpisode: (AiringEpisode) -> Unit,
    onEditStatus: (AiringEpisode) -> Unit,
    onSeeAll: () -> Unit,
    onClearFilter: () -> Unit,
) {
    val today = uiState.today
    val appLocale = LocalConfiguration.current.locales[0]
    val motion = LocalMotionPolicy.current
    val dayEpisodes = uiState.episodesForDate(selectedDate)
    val selectedEpisodes = remember(dayEpisodes) { dayEpisodes.sortedBy { it.airingAtEpochSeconds } }
    val isToday = selectedDate == today
    // Countdown children only update their own text. The dashboard selection also needs a
    // lifecycle-aware clock so an aired/next card changes while this screen stays open.
    val now by remember(isToday) {
        if (isToday) com.owlcoder.animeschedule.core.time.currentMinuteFlow()
        else kotlinx.coroutines.flow.flowOf(java.time.Instant.EPOCH)
    }.collectAsStateWithLifecycle(initialValue = java.time.Instant.now())
    val todaySelection = remember(isToday, selectedEpisodes, now) {
        if (isToday) DashboardScheduleSelector.select(selectedEpisodes, now) else null
    }
    val featured = todaySelection?.featured ?: selectedEpisodes.firstOrNull()
    val listEpisodes = todaySelection?.upcoming ?: selectedEpisodes.drop(1).take(5)
    val hasSchedule = selectedEpisodes.isNotEmpty()
    val sectionTitle = if (!isToday) {
        stringResource(R.string.schedule_section_schedule)
    } else {
        when (todaySelection?.mode) {
            DashboardScheduleMode.UPCOMING -> stringResource(R.string.schedule_section_next_90)
            DashboardScheduleMode.LATER_TODAY -> stringResource(R.string.schedule_section_later_today)
            DashboardScheduleMode.EARLIER_TODAY,
            null -> stringResource(R.string.schedule_section_earlier_today)
        }
    }
    val sectionSubtitle = if (!isToday) {
        when (selectedEpisodes.size) {
            0 -> stringResource(R.string.schedule_no_broadcasts)
            1 -> stringResource(R.string.schedule_one_broadcast)
            else -> stringResource(R.string.schedule_broadcasts_count, selectedEpisodes.size)
        }
    } else {
        when (todaySelection?.mode) {
            DashboardScheduleMode.UPCOMING -> {
                if (listEpisodes.isEmpty()) {
                    stringResource(R.string.schedule_no_more_soon)
                } else {
                    stringResource(R.string.schedule_upcoming_count, listEpisodes.size)
                }
            }
            DashboardScheduleMode.LATER_TODAY -> androidx.compose.ui.res.pluralStringResource(
                R.plurals.schedule_remaining_count,
                listEpisodes.size + if (featured != null) 1 else 0,
                listEpisodes.size + if (featured != null) 1 else 0,
            )
            DashboardScheduleMode.EARLIER_TODAY,
            null -> stringResource(R.string.schedule_latest_broadcasts_today)
        }
    }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!hasSchedule && selectedDate < today && uiState.isPreviousWeekLoading) {
                Column(Modifier.fillMaxWidth().heightIn(min = 240.dp).testTag("schedule-history-loading"),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    com.owlcoder.animeschedule.presentation.components.OrbitLoader(Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.schedule_loading_previous_week), style = MaterialTheme.typography.bodyMedium)
                }
            } else if (!hasSchedule && (if (selectedDate < today) uiState.previousWeekErrorRes else uiState.errorRes) != null) {
                Box(Modifier.fillMaxWidth().heightIn(min = 160.dp).padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.schedule_date_unavailable),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            } else if (!hasSchedule) {
                EmptyState(
                    icon = Icons.Default.CalendarMonth,
                    title = stringResource(when {
                        uiState.filter.isActive -> R.string.schedule_no_matches
                        isToday -> R.string.schedule_empty_title
                        else -> R.string.schedule_no_broadcasts
                    }),
                    subtitle = if (uiState.filter.isActive) {
                        stringResource(R.string.schedule_no_matches_hint)
                    } else if (isToday) {
                        stringResource(R.string.schedule_empty_subtitle)
                    } else {
                        stringResource(
                            R.string.schedule_nothing_date,
                            selectedDate.shortDateLabel(appLocale),
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp),
                    actionLabel = stringResource(if (uiState.filter.isActive) R.string.filter_reset else R.string.schedule_see_all),
                    onAction = if (uiState.filter.isActive) onClearFilter else onSeeAll,
                )
            } else {
                featured?.let { episode ->
                    FeaturedAiring(
                        episode = episode,
                        status = if (isToday) {
                            featuredStatusLabel(episode)
                        } else {
                            stringResource(R.string.schedule_status_first_broadcast)
                        },
                        isLoggedIn = uiState.isLoggedIn,
                        isIncrementing = episode.malId in uiState.pendingIncrementIds,
                        onClick = { onCardClick(episode) },
                        onIncrement = { onIncrementEpisode(episode) },
                    )
                }

                DashboardSectionHeader(
                    title = sectionTitle,
                    subtitle = sectionSubtitle,
                    onSeeAll = onSeeAll,
                )

                if (listEpisodes.isNotEmpty()) {
                    UpcomingAiringList(
                        episodes = listEpisodes,
                        isLoggedIn = uiState.isLoggedIn,
                        pendingIncrementIds = uiState.pendingIncrementIds,
                        onCardClick = onCardClick,
                        onIncrementEpisode = onIncrementEpisode,
                        onEditStatus = onEditStatus,
                    )
                } else {
                    AppMaterialSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onSeeAll),
                        material = AppMaterial.Grouped,
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.schedule_nothing_else),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isToday && uiState.recentlyChangedEntries.isNotEmpty(),
                enter = motion.expandEnter(),
                exit = motion.expandExit(),
            ) {
                RecentlyChangedSection(
                    entries = uiState.recentlyChangedEntries,
                    onAnimeClick = onRecentAnimeClick,
                )
            }
        }
}

@Composable
private fun RecentlyChangedSection(
    entries: List<MalListEntry>,
    onAnimeClick: (Int) -> Unit,
) {
    var showAll by rememberSaveable { mutableStateOf(false) }
    val previewEntries = entries.take(10)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.schedule_section_recently_changed),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium,
            )
            if (entries.size > previewEntries.size) {
                AppButton(stringResource(R.string.schedule_see_all), { showAll = true }, variant = AppButtonVariant.Plain, icon = null)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(entries.take(10), key = { it.animeId }) { entry ->
                Column(
                    modifier = Modifier.width(112.dp).clickable { onAnimeClick(entry.animeId) },
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MediaThumbnail.Small(
                        url = entry.coverImageUrl,
                        contentDescription = entry.title,
                        modifier = Modifier.size(width = 112.dp, height = 158.dp),
                    )
                    Text(
                        text = entry.title.ifBlank { entry.animeId.toString() },
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(
                            R.string.schedule_watched_progress,
                            entry.episodesWatched,
                            entry.totalEpisodes?.let { "/$it" } ?: "",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }

    if (showAll) {
        RecentlyChangedSheet(
            entries = entries.take(15),
            onAnimeClick = { animeId ->
                showAll = false
                onAnimeClick(animeId)
            },
            onDismiss = { showAll = false },
        )
    }
}

@Composable
private fun RecentlyChangedEntryRow(
    entry: MalListEntry,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        MediaThumbnail.Small(
            url = entry.coverImageUrl,
            contentDescription = entry.title,
            modifier = Modifier.size(width = 40.dp, height = 54.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = entry.title.ifBlank { entry.animeId.toString() },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = entry.status.displayName(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    text = "·",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.schedule_watched_progress,
                        entry.episodesWatched,
                        entry.totalEpisodes?.let { "/$it" } ?: "",
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecentlyChangedSheet(
    entries: List<MalListEntry>,
    onAnimeClick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.schedule_section_recently_changed),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 570.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            itemsIndexed(
                items = entries,
                key = { _, entry -> entry.animeId },
                contentType = { _, _ -> "recently-changed-entry" },
            ) { index, entry ->
                GroupedRow(index, entries.size, separatorInset = 68.dp) {
                    RecentlyChangedEntryRow(
                        entry = entry,
                        onClick = { onAnimeClick(entry.animeId) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardSectionHeader(
    title: String,
    subtitle: String,
    onSeeAll: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        AppButton(stringResource(R.string.schedule_see_all), onSeeAll, variant = AppButtonVariant.Plain, icon = null)
    }
}

/** The week as the iPhone's calendar draws it: letters over circled day numbers, no card. */
@Composable
private fun ScheduleDateRail(
    selectedDate: LocalDate,
    dates: List<LocalDate>,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onToday: () -> Unit,
    previousWeek: Boolean,
    todaySelected: Boolean,
    counts: Map<LocalDate, Int> = emptyMap(),
) {
    val motion = LocalMotionPolicy.current
    val locale = LocalConfiguration.current.locales[0]
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                selectedDate.format(DateTimeFormatter.ofPattern("LLLL yyyy", locale))
                    .replaceFirstChar { it.titlecase(locale) },
                Modifier.weight(1f).padding(start = 4.dp),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AppButton(stringResource(R.string.schedule_tab_today), onToday, Modifier.testTag("schedule-return-today"),
                variant = AppButtonVariant.Plain, icon = null, enabled = !todaySelected)
            GlassIconButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.schedule_previous_week),
                onPreviousWeek, Modifier.testTag("schedule-previous-week"), enabled = !previousWeek, iconSize = 22.dp)
            GlassIconButton(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.schedule_next_week),
                onNextWeek, Modifier.testTag("schedule-next-week"), enabled = previousWeek, iconSize = 22.dp)
        }
        AnimatedContent(dates, transitionSpec = { motion.contentTransform() }, label = "schedule-week-rail") { displayedDates ->
            Row(Modifier.fillMaxWidth()) {
                displayedDates.forEach { date ->
                    val isSelected = date == selectedDate
                    val count = counts[date] ?: 0
                    val description = androidx.compose.ui.res.pluralStringResource(R.plurals.schedule_day_count, count, date.toString(), count)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 68.dp)
                            .selectable(
                                isSelected,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = androidx.compose.ui.semantics.Role.RadioButton,
                            ) { onDateSelected(date) }
                            .testTag("schedule-date-$date")
                            .semantics { contentDescription = description },
                        contentAlignment = Alignment.Center,
                    ) {
                        DateCellContent(date, isSelected, count)
                    }
                }
            }
        }
    }
}

@Composable
private fun DateCellContent(date: LocalDate, selected: Boolean, count: Int) {
    val motion = LocalMotionPolicy.current
    val accent = MaterialTheme.colorScheme.primary
    val isToday = date == java.time.LocalDate.now(LocalScheduleZone.current)
    val fill by animateColorAsState(
        targetValue = if (selected) accent else accent.copy(alpha = 0f),
        animationSpec = motion.iosTween(IosMotion.Quick),
        label = "date-cell-fill",
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = date.format(DateTimeFormatter.ofPattern("EEE", LocalConfiguration.current.locales[0])).uppercase(LocalConfiguration.current.locales[0]),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Box(Modifier.sizeIn(minWidth = 38.dp, minHeight = 38.dp).background(fill, CircleShape), contentAlignment = Alignment.Center) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = when {
                    selected -> MaterialTheme.colorScheme.onPrimary
                    isToday -> accent
                    else -> MaterialTheme.colorScheme.onBackground
                },
            )
        }
        Text(count.toString(), style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("schedule-count-$date"))
    }
}

/** The next broadcast as a picture card: the cover fills it and the facts sit on a scrim. */
@Composable
private fun FeaturedAiring(
    episode: AiringEpisode,
    status: String,
    isLoggedIn: Boolean,
    isIncrementing: Boolean,
    onClick: () -> Unit,
    onIncrement: () -> Unit,
) {
    val motion = LocalMotionPolicy.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 224.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .testTag("dashboard-featured")
            .animateContentSize(animationSpec = motion.iosTween(IosMotion.Standard))
            .clickable(onClick = onClick),
    ) {
        if (!episode.coverImageUrl.isNullOrBlank()) {
            coil3.compose.AsyncImage(
                model = episode.coverImageUrl,
                contentDescription = episode.title,
                modifier = Modifier.matchParentSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                alignment = androidx.compose.ui.BiasAlignment(0f, -0.45f),
            )
        }
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    0.25f to Color.Transparent,
                    0.65f to Color.Black.copy(alpha = 0.55f),
                    1f to Color.Black.copy(alpha = 0.86f),
                ),
            ),
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = status.uppercase(LocalConfiguration.current.locales[0]),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.75f),
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = episode.title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                val meta = Color.White.copy(alpha = 0.85f)
                Text(airingTimeLabel(episode), style = MaterialTheme.typography.bodySmall, color = meta)
                Text("·", style = MaterialTheme.typography.bodySmall, color = meta)
                Text(
                    stringResource(R.string.schedule_episode_label, episode.episode, episode.totalEpisodes?.let { "/$it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = meta,
                )
                Text("·", style = MaterialTheme.typography.bodySmall, color = meta)
                CountdownText(episode.airingAtEpochSeconds, color = Color.White)
            }
            MalProgressText(episode = episode, compact = false, color = Color.White)
        }
        if (isLoggedIn && episode.malListEntry != null) {
            GlassButton(
                onClick = onIncrement,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                enabled = !isIncrementing,
                onImagery = true,
                contentPadding = PaddingValues(horizontal = 14.dp),
            ) { color ->
                if (isIncrementing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = color)
                } else {
                    Icon(Icons.Default.Add, stringResource(R.string.schedule_hero_action_watched), Modifier.size(20.dp), tint = color)
                }
            }
        }
    }
}

@Composable
private fun UpcomingAiringList(
    episodes: List<AiringEpisode>,
    isLoggedIn: Boolean,
    pendingIncrementIds: Set<Int>,
    onCardClick: (AiringEpisode) -> Unit,
    onIncrementEpisode: (AiringEpisode) -> Unit,
    onEditStatus: (AiringEpisode) -> Unit,
) {
    val motion = LocalMotionPolicy.current
    Column(Modifier.fillMaxWidth().animateContentSize(animationSpec = motion.iosTween(IosMotion.Standard))) {
        episodes.forEachIndexed { index, episode ->
            GroupedRow(index, episodes.size, separatorInset = AiringRowTextStart) {
                UpcomingAiringRow(
                    episode = episode,
                    isLoggedIn = isLoggedIn,
                    isIncrementing = episode.malId in pendingIncrementIds,
                    onClick = { onCardClick(episode) },
                    onIncrement = { onIncrementEpisode(episode) },
                    onEditStatus = { onEditStatus(episode) },
                )
            }
        }
    }
}

private val AiringRowTextStart = 80.dp

@Composable
private fun UpcomingAiringRow(
    episode: AiringEpisode,
    isLoggedIn: Boolean,
    isIncrementing: Boolean,
    onClick: () -> Unit,
    onIncrement: () -> Unit,
    onEditStatus: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MediaThumbnail.Small(
            url = episode.coverImageUrl,
            contentDescription = episode.title,
            modifier = Modifier.size(width = 52.dp, height = 72.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = airingTimeLabel(episode),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                CountdownText(episode.airingAtEpochSeconds)
            }
            Text(
                text = episode.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    R.string.schedule_episode_label,
                    episode.episode,
                    episode.totalEpisodes?.let { "/$it" } ?: "",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            MalProgressText(episode = episode, compact = true)
        }
        val chevron = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        if (isLoggedIn && episode.malListEntry != null) {
            androidx.compose.material3.IconButton(
                onClick = onIncrement,
                enabled = !isIncrementing,
                modifier = Modifier.size(44.dp),
            ) {
                Box(
                    Modifier.size(width = 42.dp, height = 30.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isIncrementing) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = "+1",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            androidx.compose.material3.IconButton(
                onClick = onEditStatus,
                modifier = Modifier.size(44.dp).testTag("schedule-edit-${episode.airingId}"),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    stringResource(R.string.schedule_edit_status_action),
                    Modifier.size(22.dp),
                    tint = chevron,
                )
            }
        } else {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.padding(end = 4.dp).size(22.dp),
                tint = chevron,
            )
        }
    }
}

@Composable
private fun MalProgressText(
    episode: AiringEpisode,
    compact: Boolean,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val entry = episode.malListEntry ?: return
    val total = entry.totalEpisodes ?: episode.totalEpisodes
    val motion = LocalMotionPolicy.current

    AnimatedContent(
        targetState = entry.episodesWatched,
        transitionSpec = {
            motion.contentTransform(durationMillis = IosMotion.Quick)
        },
        label = "schedule-mal-progress-${episode.animeId}",
    ) { watched ->
        Text(
            text = stringResource(
                R.string.schedule_watched_progress,
                watched,
                total?.let { "/$it" } ?: "",
            ),
            style = if (compact) {
                MaterialTheme.typography.labelSmall
            } else {
                MaterialTheme.typography.bodySmall
            },
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleSeeAllSheet(
    title: String,
    episodes: List<AiringEpisode>,
    isLoggedIn: Boolean,
    pendingIncrementIds: Set<Int>,
    onAnimeClick: (AiringEpisode) -> Unit,
    onIncrementEpisode: (AiringEpisode) -> Unit,
    onEditStatus: (AiringEpisode) -> Unit,
    editingEpisode: AiringEpisode?,
    onDismissEditor: () -> Unit,
    onSaveEntry: (Int, com.owlcoder.animeschedule.domain.model.MalListUpdate) -> Unit,
    onRemoveEntry: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val listState = rememberLazyListState()
    val sortedEpisodes = remember(episodes) { episodes.sortedBy { it.airingAtEpochSeconds } }
    AppSheet(
        onDismissRequest = onDismiss,
        onNavigateBack = { if (editingEpisode != null) { onDismissEditor(); true } else false },
        title = title.takeIf { editingEpisode == null },
    ) {
        val editingId = editingEpisode?.malId
        if (editingEpisode != null && editingId != null) {
            key(editingId) {
                ListStatusEditor(
                    animeId = editingId,
                    currentEntry = editingEpisode.malListEntry,
                    animeTitle = editingEpisode.title,
                    totalEpisodes = editingEpisode.totalEpisodes ?: editingEpisode.malListEntry?.totalEpisodes,
                    onDismiss = onDismissEditor,
                    onConfirm = onSaveEntry,
                    onRemove = onRemoveEntry,
                )
            }
        } else if (episodes.isEmpty()) {
            EmptyState(
                icon = Icons.Default.CalendarMonth,
                title = stringResource(R.string.schedule_empty_title),
                subtitle = stringResource(R.string.schedule_empty_subtitle),
                modifier = Modifier.fillMaxWidth().height(190.dp),
            )
        } else {
            Text(
                text = stringResource(R.string.schedule_match_count, episodes.size),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            // One lazy item per episode; a full day no longer composes every row at once.
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().heightIn(max = 570.dp).testTag("schedule-day-list"),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                itemsIndexed(sortedEpisodes, key = { _, it -> it.airingId }, contentType = { _, _ -> "airing-episode" }) { index, episode ->
                    GroupedRow(index, sortedEpisodes.size, separatorInset = AiringRowTextStart) {
                        UpcomingAiringRow(
                            episode, isLoggedIn, episode.malId in pendingIncrementIds,
                            onClick = { onAnimeClick(episode) },
                            onIncrement = { onIncrementEpisode(episode) },
                            onEditStatus = { onEditStatus(episode) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun featuredStatusLabel(episode: AiringEpisode): String {
    val now = System.currentTimeMillis() / 1_000L
    return when {
        episode.airingAtEpochSeconds > now -> stringResource(R.string.schedule_status_up_next)
        now - episode.airingAtEpochSeconds <= 30 * 60 -> {
            stringResource(R.string.schedule_status_just_aired)
        }
        else -> stringResource(R.string.schedule_status_latest_today)
    }
}

private fun LocalDate.fullDateLabel(locale: Locale): String =
    format(DateTimeFormatter.ofPattern("EEEE, d MMMM", locale))
        .replaceFirstChar { it.titlecase(locale) }

@Composable
private fun LocalDate.scheduleHeaderTitle(today: LocalDate, locale: Locale): String = when (this) {
    today -> stringResource(R.string.schedule_tab_today)
    today.plusDays(1) -> stringResource(R.string.schedule_tab_tomorrow)
    today.plusDays(2) -> stringResource(R.string.schedule_tab_day_after_tomorrow)
    else -> format(DateTimeFormatter.ofPattern("EEEE", locale))
        .replaceFirstChar { it.titlecase(locale) }
}

private fun LocalDate.shortDateLabel(locale: Locale): String =
    format(DateTimeFormatter.ofPattern("EEE, d MMM", locale))

/** The zone broadcast times are shown in: the user's override or the device zone. */
val LocalScheduleZone = staticCompositionLocalOf<ZoneId> { ZoneId.systemDefault() }

@Composable
private fun airingTimeLabel(episode: AiringEpisode): String {
    val zoneId = LocalScheduleZone.current
    return remember(episode.airingAtEpochSeconds, zoneId) {
        Instant.ofEpochSecond(episode.airingAtEpochSeconds)
            .atZone(zoneId)
            .toLocalTime()
            .toString()
            .take(5)
    }
}
