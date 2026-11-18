package com.example.playlistmaker.ui.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.model.Playlist
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlaylistsViewModel(
    private val playlistsRepository: PlaylistsRepository,
) : ViewModel() {

    val playlists: StateFlow<List<Playlist>> = playlistsRepository.getAllPlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun deletePlaylist(id: Int) {
        viewModelScope.launch { playlistsRepository.deletePlaylistById(id) }
    }
}

class NewPlaylistViewModel(
    private val playlistsRepository: PlaylistsRepository,
) : ViewModel() {

    fun save(name: String, description: String, onSaved: () -> Unit) {
        if (name.isBlank()) return
        viewModelScope.launch {
            playlistsRepository.addNewPlaylist(name.trim(), description.trim())
            onSaved()
        }
    }
}
