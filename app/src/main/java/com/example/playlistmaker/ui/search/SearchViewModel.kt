package com.example.playlistmaker.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.model.SearchResult
import com.example.playlistmaker.domain.model.Track
import com.example.playlistmaker.domain.repository.TracksRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SearchState {
    /** Запрос пустой — показываем историю. */
    data object Idle : SearchState
    data object Loading : SearchState
    data class Content(val tracks: List<Track>) : SearchState
    data object Empty : SearchState
    data object Error : SearchState
}

class SearchViewModel(
    private val tracksRepository: TracksRepository,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _state = MutableStateFlow<SearchState>(SearchState.Idle)
    val state: StateFlow<SearchState> = _state.asStateFlow()

    val history: StateFlow<List<Track>> = tracksRepository.getHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var searchJob: Job? = null

    /**
     * Debounce: при каждом вводе отменяем предыдущую корутину и ждём SEARCH_DEBOUNCE_MS.
     * Если за это время пользователь ввёл ещё символ — старый поиск не выполнится.
     */
    fun onQueryChange(text: String) {
        _query.value = text
        searchJob?.cancel()
        if (text.isBlank()) {
            _state.value = SearchState.Idle
            return
        }
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            search(text)
        }
    }

    /** Поиск сразу, без задержки (кнопка «Поиск» на клавиатуре). */
    fun searchNow() = restartSearch()

    /** Кнопка «Обновить»: повторяем последний неудавшийся запрос. */
    fun retry() = restartSearch()

    fun clearQuery() {
        searchJob?.cancel()
        _query.value = ""
        _state.value = SearchState.Idle
    }

    fun onTrackClick(track: Track) {
        viewModelScope.launch {
            tracksRepository.saveTrack(track)
            tracksRepository.addToHistory(track)
        }
    }

    fun clearHistory() {
        viewModelScope.launch { tracksRepository.clearHistory() }
    }

    private fun restartSearch() {
        val text = _query.value
        if (text.isBlank()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch { search(text) }
    }

    private suspend fun search(text: String) {
        _state.value = SearchState.Loading
        _state.value = when (val result = tracksRepository.searchTracks(text.trim())) {
            is SearchResult.Success ->
                if (result.tracks.isEmpty()) SearchState.Empty else SearchState.Content(result.tracks)
            SearchResult.Error -> SearchState.Error
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 2_000L
    }
}
