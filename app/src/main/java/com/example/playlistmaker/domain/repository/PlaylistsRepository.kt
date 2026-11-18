package com.example.playlistmaker.domain.repository

import com.example.playlistmaker.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistsRepository {
    fun getAllPlaylists(): Flow<List<Playlist>>
    fun getPlaylist(id: Int): Flow<Playlist?>
    suspend fun addNewPlaylist(name: String, description: String)
    suspend fun deletePlaylistById(id: Int)
    suspend fun insertTrackToPlaylist(trackId: Long, playlistId: Int)
    suspend fun deleteTrackFromPlaylist(trackId: Long)
}
