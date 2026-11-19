package com.example.playlistmaker.data.network

import com.example.playlistmaker.domain.model.Track

/** DTO из сети -> модель приложения. Треки без id или названия пропускаем. */
fun TrackDto.toDomain(): Track? {
    val id = trackId ?: return null
    val name = trackName?.takeIf { it.isNotBlank() } ?: return null
    return Track(
        trackId = id,
        trackName = name,
        artistName = artistName?.takeIf { it.isNotBlank() } ?: "Неизвестный исполнитель",
        trackTimeMillis = trackTimeMillis ?: 0L,
        artworkUrl100 = artworkUrl100,
        collectionName = collectionName,
        releaseDate = releaseDate,
        primaryGenreName = primaryGenreName,
        country = country,
    )
}
