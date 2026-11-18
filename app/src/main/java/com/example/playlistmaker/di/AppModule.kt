package com.example.playlistmaker.di

import com.example.playlistmaker.data.db.DatabaseMock
import com.example.playlistmaker.data.repository.PlaylistsRepositoryImpl
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import com.example.playlistmaker.ui.playlists.NewPlaylistViewModel
import com.example.playlistmaker.ui.playlists.PlaylistsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dataModule = module {
    single { DatabaseMock() }
    single<PlaylistsRepository> { PlaylistsRepositoryImpl(database = get()) }
}

val viewModelModule = module {
    viewModel { PlaylistsViewModel(get()) }
    viewModel { NewPlaylistViewModel(get()) }
}
