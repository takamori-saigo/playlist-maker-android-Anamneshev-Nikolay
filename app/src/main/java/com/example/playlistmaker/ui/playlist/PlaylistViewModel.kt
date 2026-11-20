package com.example.playlistmaker.ui.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.model.Playlist
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlaylistViewModel(
    private val playlistId: Int,
    private val playlistsRepository: PlaylistsRepository,
) : ViewModel() {

    val playlist: StateFlow<Playlist?> = playlistsRepository.getPlaylist(playlistId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun removeTrack(trackId: Long) {
        viewModelScope.launch { playlistsRepository.deleteTrackFromPlaylist(trackId) }
    }

    fun deletePlaylist(onDeleted: () -> Unit) {
        viewModelScope.launch {
            playlistsRepository.deletePlaylistById(playlistId)
            onDeleted()
        }
    }
}
