package com.owlcoder.animeschedule.presentation.screens.detail

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owlcoder.animeschedule.R
import com.owlcoder.animeschedule.core.result.AppResult
import com.owlcoder.animeschedule.domain.model.AnimeDetail
import com.owlcoder.animeschedule.domain.model.CharacterDetail
import com.owlcoder.animeschedule.domain.model.MalListUpdate
import com.owlcoder.animeschedule.domain.model.WatchSource
import com.owlcoder.animeschedule.domain.repository.AnimeDetailRepository
import com.owlcoder.animeschedule.domain.repository.AuthRepository
import com.owlcoder.animeschedule.domain.repository.MalRepository
import com.owlcoder.animeschedule.domain.repository.NotificationRepository
import com.owlcoder.animeschedule.domain.repository.WatchSourceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn

data class DetailUiState(
    val detail: AnimeDetail? = null,
    val isLoading: Boolean = true,
    val isLoggedIn: Boolean = false,
    val watchSources: List<WatchSource> = emptyList(),
    val isIncrementing: Boolean = false,
    @StringRes val errorRes: Int? = null
)

data class CharacterOverlayState(
    val isVisible: Boolean = false,
    val isLoading: Boolean = false,
    val detail: CharacterDetail? = null,
    val errorRes: Int? = null,
    val characterId: Int? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val animeDetailRepository: AnimeDetailRepository,
    watchSourceRepository: WatchSourceRepository,
    authRepository: AuthRepository,
    private val malRepository: MalRepository,
    private val notificationRepository: NotificationRepository,
) : ViewModel() {

    private val animeId: Int = checkNotNull(savedStateHandle["animeId"])

    private val isMalId: Boolean = savedStateHandle["isMalId"] ?: false

    /** Alerts are stored under the catalog id, which a MyAnimeList id learns once details load. */
    private var alertsRead = !isMalId

    init {
        if (!isMalId) viewModelScope.launch { notificationRepository.markAnimeRead(animeId) }
    }

    sealed interface UpdateEvent {
        data object Success : UpdateEvent
        /** A "+1" tap landed — kept distinct from [Success] (a manual status-sheet save) so
         *  the UI can toast "episode marked" instead of "status saved". */
        data object Incremented : UpdateEvent
        data object Removed : UpdateEvent
        data object Error : UpdateEvent
    }
    private val _updateEvent = Channel<UpdateEvent>(Channel.BUFFERED)
    val updateEvent = _updateEvent.receiveAsFlow()

    private val _isIncrementing = MutableStateFlow(false)
    private val reloadSignal = MutableStateFlow(0)

    val uiState: StateFlow<DetailUiState> = reloadSignal
        .flatMapLatest { animeDetailRepository.getAnimeDetail(animeId, isMalId) }
        .onEach { result ->
            val catalogId = (result as? AppResult.Success)?.data?.animeId ?: return@onEach
            if (!alertsRead && catalogId > 0) {
                alertsRead = true
                notificationRepository.markAnimeRead(catalogId)
            }
        }
        .map { result ->
            when (result) {
                is AppResult.Success -> DetailUiState(detail = result.data, isLoading = false)
                is AppResult.Error -> DetailUiState(isLoading = false, errorRes = R.string.error_load_details)
            }
        }
        .combine(authRepository.isLoggedIn) { state, loggedIn -> state.copy(isLoggedIn = loggedIn) }
        .combine(watchSourceRepository.getAll()) { state, sources -> state.copy(watchSources = sources) }
        .combine(_isIncrementing) { state, incrementing -> state.copy(isIncrementing = incrementing) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState())

    fun reload() {
        reloadSignal.value += 1
    }

    /** Mirrors [ScheduleViewModel.incrementEpisode] — "+1" only ever applies to a WATCHING
     *  entry (gated in the UI), so no DROPPED-specific guard is needed here either. */
    fun incrementEpisode() {
        val malId = currentMalId()
        if (malId == null || _isIncrementing.value) return
        _isIncrementing.value = true
        viewModelScope.launch {
            try {
                val result = malRepository.incrementEpisode(malId)
                _updateEvent.send(
                    if (result is AppResult.Success) UpdateEvent.Incremented else UpdateEvent.Error
                )
            } finally {
                _isIncrementing.value = false
            }
        }
    }

    fun updateListEntry(update: MalListUpdate) {
        val malId = currentMalId()
        viewModelScope.launch {
            if (malId == null) {
                _updateEvent.send(UpdateEvent.Error)
                return@launch
            }
            val result = malRepository.updateListEntry(malId, update)
            _updateEvent.send(
                if (result is AppResult.Success) UpdateEvent.Success else UpdateEvent.Error
            )
        }
    }

    fun removeListEntry() {
        val malId = currentMalId()
        viewModelScope.launch {
            if (malId == null) {
                _updateEvent.send(UpdateEvent.Error)
                return@launch
            }
            val result = malRepository.removeListEntry(malId)
            _updateEvent.send(
                if (result is AppResult.Success) UpdateEvent.Removed else UpdateEvent.Error
            )
        }
    }

    /** MAL list entries are keyed by MAL id, taken from the detail or the user's own list entry. */
    private fun currentMalId(): Int? {
        val detail = uiState.value.detail
        return detail?.malId ?: detail?.malListEntry?.animeId
    }

    private var characterLoadJob: Job? = null
    private var characterGeneration = 0
    private val characterCache = java.util.LinkedHashMap<Int, CharacterDetail>(16, 0.75f, true)
    private val _characterOverlay = MutableStateFlow(CharacterOverlayState())
    val characterOverlay: StateFlow<CharacterOverlayState> = _characterOverlay.asStateFlow()

    fun openCharacter(characterId: Int) {
        if (_characterOverlay.value.let { it.isVisible && it.isLoading && it.characterId == characterId }) return
        val generation = ++characterGeneration
        characterLoadJob?.cancel()
        characterCache[characterId]?.let { cached ->
            _characterOverlay.value = CharacterOverlayState(isVisible = true, detail = cached, characterId = characterId)
            return
        }
        _characterOverlay.value = CharacterOverlayState(isVisible = true, isLoading = true, characterId = characterId)
        characterLoadJob = viewModelScope.launch {
            val result = animeDetailRepository.getCharacterDetail(characterId)
            // A provider may finish after cancellation; it must not reopen a dismissed sheet
            // or replace the character the user has subsequently chosen.
            if (generation != characterGeneration) return@launch
            when (result) {
                is AppResult.Success -> {
                    characterCache[characterId] = result.data
                    if (characterCache.size > 20) characterCache.remove(characterCache.keys.first())
                    _characterOverlay.value = CharacterOverlayState(isVisible = true, detail = result.data, characterId = characterId)
                }
                is AppResult.Error -> _characterOverlay.value =
                    CharacterOverlayState(isVisible = true, errorRes = R.string.error_load_details, characterId = characterId)
            }
        }
    }

    fun retryCharacter() {
        _characterOverlay.value.characterId?.let(::openCharacter)
    }

    fun dismissCharacterOverlay() {
        characterGeneration++
        characterLoadJob?.cancel()
        _characterOverlay.value = CharacterOverlayState()
    }
}
