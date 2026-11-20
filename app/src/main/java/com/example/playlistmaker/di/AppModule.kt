package com.example.playlistmaker.di

import com.example.playlistmaker.data.db.DatabaseMock
import com.example.playlistmaker.data.network.ITunesApi
import com.example.playlistmaker.data.repository.PlaylistsRepositoryImpl
import com.example.playlistmaker.data.repository.TracksRepositoryImpl
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import com.example.playlistmaker.domain.repository.TracksRepository
import com.example.playlistmaker.ui.favorites.FavoritesViewModel
import com.example.playlistmaker.ui.playlist.PlaylistViewModel
import com.example.playlistmaker.ui.playlists.NewPlaylistViewModel
import com.example.playlistmaker.ui.playlists.PlaylistsViewModel
import com.example.playlistmaker.ui.search.SearchViewModel
import com.example.playlistmaker.ui.track.TrackDetailsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val ITUNES_BASE_URL = "https://itunes.apple.com"

val dataModule = module {
    single { DatabaseMock() }

    single<ITunesApi> {
        Retrofit.Builder()
            .baseUrl(ITUNES_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ITunesApi::class.java)
    }

    single<TracksRepository> { TracksRepositoryImpl(api = get(), database = get()) }
    single<PlaylistsRepository> { PlaylistsRepositoryImpl(database = get()) }
}

val viewModelModule = module {
    viewModel { SearchViewModel(get()) }
    viewModel { PlaylistsViewModel(get()) }
    viewModel { NewPlaylistViewModel(get()) }
    viewModel { FavoritesViewModel(get()) }
    // параметры (id) передаются из навигации через parametersOf(...)
    viewModel { (trackId: Long) -> TrackDetailsViewModel(trackId, get(), get()) }
    viewModel { (playlistId: Int) -> PlaylistViewModel(playlistId, get()) }
}
