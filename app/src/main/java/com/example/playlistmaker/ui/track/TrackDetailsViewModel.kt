package com.example.playlistmaker.ui.track

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.model.Playlist
import com.example.playlistmaker.domain.model.Track
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import com.example.playlistmaker.domain.repository.TracksRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrackDetailsViewModel(
    private val trackId: Long,
    private val tracksRepository: TracksRepository,
    private val playlistsRepository: PlaylistsRepository,
) : ViewModel() {

    val track: StateFlow<Track?> = tracksRepository.getTrack(trackId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val playlists: StateFlow<List<Playlist>> = playlistsRepository.getAllPlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleFavorite() {
        val current = track.value ?: return
        viewModelScope.launch {
            tracksRepository.updateFavoriteStatus(current.trackId, !current.favorite)
        }
    }

    fun addToPlaylist(playlist: Playlist) {
        viewModelScope.launch {
            playlistsRepository.insertTrackToPlaylist(trackId, playlist.id)
        }
    }
}
