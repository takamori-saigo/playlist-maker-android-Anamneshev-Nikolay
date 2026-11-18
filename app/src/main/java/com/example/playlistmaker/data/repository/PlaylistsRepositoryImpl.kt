package com.example.playlistmaker.data.repository

import com.example.playlistmaker.data.db.DatabaseMock
import com.example.playlistmaker.domain.model.Playlist
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PlaylistsRepositoryImpl(
    private val database: DatabaseMock,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : PlaylistsRepository {

    override fun getAllPlaylists(): Flow<List<Playlist>> = database.getAllPlaylists()

    override fun getPlaylist(id: Int): Flow<Playlist?> = database.getPlaylist(id)

    override suspend fun addNewPlaylist(name: String, description: String) =
        withContext(dispatcher) {
            database.addNewPlaylist(name, description)
        }

    override suspend fun deletePlaylistById(id: Int) = withContext(dispatcher) {
        database.deletePlaylistById(id)
    }

    override suspend fun insertTrackToPlaylist(trackId: Long, playlistId: Int) =
        withContext(dispatcher) {
            database.insertTrackToPlaylist(trackId, playlistId)
        }

    override suspend fun deleteTrackFromPlaylist(trackId: Long) = withContext(dispatcher) {
        database.deleteTrackFromPlaylist(trackId)
    }
}
