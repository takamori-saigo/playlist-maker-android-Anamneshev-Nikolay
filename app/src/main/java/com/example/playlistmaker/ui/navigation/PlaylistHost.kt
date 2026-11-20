package com.example.playlistmaker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.playlistmaker.ui.favorites.FavoritesScreen
import com.example.playlistmaker.ui.main.MainScreen
import com.example.playlistmaker.ui.playlist.PlaylistScreen
import com.example.playlistmaker.ui.playlists.NewPlaylistScreen
import com.example.playlistmaker.ui.playlists.PlaylistsScreen
import com.example.playlistmaker.ui.search.SearchScreen
import com.example.playlistmaker.ui.settings.SettingsScreen
import com.example.playlistmaker.ui.track.TrackDetailsScreen
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/** Все экраны приложения. */
enum class Screen(val route: String) {
    MAIN("main"),
    SEARCH("search"),
    PLAYLISTS("playlists"),
    NEW_PLAYLIST("new_playlist"),
    FAVORITES("favorites"),
    SETTINGS("settings"),
    TRACK("track/{$ARG_TRACK_ID}"),
    PLAYLIST("playlist/{$ARG_PLAYLIST_ID}"),
}

private const val ARG_TRACK_ID = "trackId"
private const val ARG_PLAYLIST_ID = "playlistId"

/** Вся навигация приложения собрана здесь. */
@Composable
fun PlaylistHost(navController: NavHostController) {

    fun navigateTo(screen: Screen) = navController.navigate(screen.route)
    fun navigateBack() { navController.popBackStack() }
    fun navigateToTrack(trackId: Long) = navController.navigate("track/$trackId")
    fun navigateToPlaylist(playlistId: Int) = navController.navigate("playlist/$playlistId")

    NavHost(navController = navController, startDestination = Screen.MAIN.route) {

        composable(Screen.MAIN.route) {
            MainScreen(
                onSearchClick = { navigateTo(Screen.SEARCH) },
                onPlaylistsClick = { navigateTo(Screen.PLAYLISTS) },
                onFavoritesClick = { navigateTo(Screen.FAVORITES) },
                onSettingsClick = { navigateTo(Screen.SETTINGS) },
            )
        }

        composable(Screen.SEARCH.route) {
            SearchScreen(
                viewModel = koinViewModel(),
                onBack = ::navigateBack,
                onTrackClick = ::navigateToTrack,
            )
        }

        composable(
            route = Screen.TRACK.route,
            arguments = listOf(navArgument(ARG_TRACK_ID) { type = NavType.LongType }),
        ) { entry ->
            val trackId = entry.arguments?.getLong(ARG_TRACK_ID) ?: return@composable
            TrackDetailsScreen(
                viewModel = koinViewModel(parameters = { parametersOf(trackId) }),
                onBack = ::navigateBack,
                onCreatePlaylist = { navigateTo(Screen.NEW_PLAYLIST) },
            )
        }

        composable(Screen.PLAYLISTS.route) {
            PlaylistsScreen(
                viewModel = koinViewModel(),
                addNewPlaylist = { navigateTo(Screen.NEW_PLAYLIST) },
                navigateBack = ::navigateBack,
                navigateToPlaylist = ::navigateToPlaylist,
            )
        }

        composable(Screen.NEW_PLAYLIST.route) {
            NewPlaylistScreen(
                viewModel = koinViewModel(),
                navigateBack = ::navigateBack,
            )
        }

        composable(
            route = Screen.PLAYLIST.route,
            arguments = listOf(navArgument(ARG_PLAYLIST_ID) { type = NavType.IntType }),
        ) { entry ->
            val playlistId = entry.arguments?.getInt(ARG_PLAYLIST_ID) ?: return@composable
            PlaylistScreen(
                viewModel = koinViewModel(parameters = { parametersOf(playlistId) }),
                navigateBack = ::navigateBack,
                navigateToTrack = ::navigateToTrack,
            )
        }

        composable(Screen.FAVORITES.route) {
            FavoritesScreen(
                viewModel = koinViewModel(),
                navigateBack = ::navigateBack,
                navigateToTrack = ::navigateToTrack,
            )
        }

        composable(Screen.SETTINGS.route) {
            SettingsScreen(navigateBack = ::navigateBack)
        }
    }
}
