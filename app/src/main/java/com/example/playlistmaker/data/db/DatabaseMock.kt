package com.example.playlistmaker.data.db

import com.example.playlistmaker.domain.model.Playlist
import com.example.playlistmaker.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicInteger

/**
 * Заглушка базы данных: всё хранится в памяти.
 * MutableStateFlow.update — атомарная операция, поэтому писать можно из любого потока.
 */
class DatabaseMock {

    private val tracks = MutableStateFlow<List<Track>>(emptyList())
    private val playlists = MutableStateFlow<List<Playlist>>(emptyList())
    private val history = MutableStateFlow<List<Track>>(emptyList())
    private val nextPlaylistId = AtomicInteger(1)

    // ---------- Плейлисты ----------

    /** Плейлисты вместе с треками: трек попадает в плейлист, если track.playlistId == playlist.id. */
    fun getAllPlaylists(): Flow<List<Playlist>> =
        combine(playlists, tracks) { playlistList, trackList ->
            playlistList.map { playlist ->
                playlist.copy(tracks = trackList.filter { it.playlistId == playlist.id })
            }
        }

    fun getPlaylist(id: Int): Flow<Playlist?> =
        getAllPlaylists().map { list -> list.find { it.id == id } }

    fun addNewPlaylist(name: String, description: String) {
        val playlist = Playlist(
            id = nextPlaylistId.getAndIncrement(),
            name = name,
            description = description,
        )
        playlists.update { it + playlist }
    }

    fun deletePlaylistById(id: Int) {
        playlists.update { list -> list.filterNot { it.id == id } }
        // треки удалённого плейлиста больше ни к чему не привязаны
        tracks.update { list ->
            list.map { if (it.playlistId == id) it.copy(playlistId = null) else it }
        }
    }

    fun insertTrackToPlaylist(trackId: Long, playlistId: Int) {
        updateTrack(trackId) { it.copy(playlistId = playlistId) }
    }

    fun deleteTrackFromPlaylist(trackId: Long) {
        updateTrack(trackId) { it.copy(playlistId = null) }
    }

    // ---------- Треки ----------

    fun getTrack(trackId: Long): Flow<Track?> =
        tracks.map { list -> list.find { it.trackId == trackId } }

    /** Сохраняет трек, если его ещё нет (чтобы не затереть favorite и playlistId). */
    fun insertTrack(track: Track) {
        tracks.update { list ->
            if (list.any { it.trackId == track.trackId }) list else list + track
        }
    }

    fun getFavoriteTracks(): Flow<List<Track>> =
        tracks.map { list -> list.filter { it.favorite } }

    fun updateFavoriteStatus(trackId: Long, isFavorite: Boolean) {
        updateTrack(trackId) { it.copy(favorite = isFavorite) }
    }

    fun getTrackByNameAndArtist(trackName: String, artistName: String): Track? =
        tracks.value.find { it.trackName == trackName && it.artistName == artistName }

    private fun updateTrack(trackId: Long, transform: (Track) -> Track) {
        tracks.update { list ->
            list.map { if (it.trackId == trackId) transform(it) else it }
        }
    }

    // ---------- История поиска ----------

    fun getHistory(): Flow<List<Track>> = history

    /** Последний просмотренный трек — первым, без дублей, максимум 10. */
    fun addToHistory(track: Track) {
        history.update { list ->
            (listOf(track) + list.filterNot { it.trackId == track.trackId }).take(HISTORY_SIZE)
        }
    }

    fun clearHistory() {
        history.value = emptyList()
    }

    private companion object {
        const val HISTORY_SIZE = 10
    }
}
