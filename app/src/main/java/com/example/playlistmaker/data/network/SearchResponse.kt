package com.example.playlistmaker.data.network

/**
 * Ответ iTunes API. У API нет гарантий на структуру ответа,
 * поэтому все поля nullable — Gson может положить туда null.
 */
data class SearchResponse(
    val resultCount: Int?,
    val results: List<TrackDto>?,
)

data class TrackDto(
    val trackId: Long?,
    val trackName: String?,
    val artistName: String?,
    val trackTimeMillis: Long?,
    val artworkUrl100: String?,
    val collectionName: String?,
    val releaseDate: String?,
    val primaryGenreName: String?,
    val country: String?,
)
