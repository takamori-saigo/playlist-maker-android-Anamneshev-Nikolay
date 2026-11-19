package com.example.playlistmaker.domain.model

/** Результат поискового запроса к API. */
sealed interface SearchResult {
    data class Success(val tracks: List<Track>) : SearchResult
    data object Error : SearchResult
}
