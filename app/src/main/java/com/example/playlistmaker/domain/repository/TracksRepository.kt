package com.example.playlistmaker.domain.repository

import com.example.playlistmaker.domain.model.SearchResult
import com.example.playlistmaker.domain.model.Track
import kotlinx.coroutines.flow.Flow

interface TracksRepository {
    suspend fun searchTracks(expression: String): SearchResult

    fun getTrack(trackId: Long): Flow<Track?>
    suspend fun saveTrack(track: Track)

    fun getFavoriteTracks(): Flow<List<Track>>
    suspend fun updateFavoriteStatus(trackId: Long, isFavorite: Boolean)

    fun getHistory(): Flow<List<Track>>
    suspend fun addToHistory(track: Track)
    suspend fun clearHistory()
}
