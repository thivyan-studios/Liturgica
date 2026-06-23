package com.thivyanstudios.liturgica.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.thivyanstudios.liturgica.LiturgicaApplication
import com.thivyanstudios.liturgica.data.model.LiturgicalEvent
import com.thivyanstudios.liturgica.data.model.MissaletteData
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the [DashboardScreen].
 */
@OptIn(kotlinx.coroutines.FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as LiturgicaApplication).container
    private val calendarRepository = container.calendarRepository
    private val userPreferencesRepository = container.userPreferencesRepository

    /**
     * The saved ICS calendar URL.
     */
    val icsUrl: StateFlow<String?> = userPreferencesRepository.icsUrl
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /**
     * All liturgical events starting from today, paged.
     */
    val events: Flow<PagingData<LiturgicalEvent>> = calendarRepository.getAllEventsPaged()
        .cachedIn(viewModelScope)

    /**
     * Daily liturgical events, paged.
     */
    val dailyEvents: Flow<PagingData<LiturgicalEvent>> = calendarRepository.getDailyEventsPaged()
        .cachedIn(viewModelScope)

    /**
     * Paged flow of starred events.
     */
    val starredEvents: Flow<PagingData<LiturgicalEvent>> = calendarRepository.getStarredEventsPaged()
        .cachedIn(viewModelScope)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    /**
     * Results of the current search query, debounced.
     */
    val searchResults: Flow<PagingData<LiturgicalEvent>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isEmpty()) {
                flowOf(PagingData.empty())
            } else {
                calendarRepository.searchEventsPaged(query)
            }
        }
        .cachedIn(viewModelScope)

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Idle)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val savedUrl = userPreferencesRepository.icsUrl.first()
            if (!savedUrl.isNullOrEmpty()) {
                refreshCalendar(savedUrl)
            }
        }
    }

    fun saveAndRefreshUrl(url: String) {
        viewModelScope.launch {
            userPreferencesRepository.saveIcsUrl(url)
            refreshCalendar(url)
        }
    }

    fun refreshCalendar(url: String) {
        if (url.isEmpty()) return
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            val result = calendarRepository.refreshEvents(url)
            if (result.isSuccess) {
                _uiState.value = DashboardUiState.Success
            } else {
                _uiState.value = DashboardUiState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun toggleStar(event: LiturgicalEvent) {
        viewModelScope.launch {
            calendarRepository.toggleStar(event.uid, !event.isStarred)
        }
    }

    suspend fun getEventById(uid: String): LiturgicalEvent? {
        return calendarRepository.getEventById(uid)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    suspend fun getMissalette(url: String): MissaletteData? {
        return calendarRepository.getMissalette(url)
    }
}

/**
 * Represents the different states of the Dashboard UI.
 */
sealed interface DashboardUiState {
    object Idle : DashboardUiState
    object Loading : DashboardUiState
    object Success : DashboardUiState
    data class Error(val message: String) : DashboardUiState
}
