package com.example.playlistmaker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.playlistmaker.ui.main.MainScreen
import com.example.playlistmaker.ui.playlists.NewPlaylistScreen
import com.example.playlistmaker.ui.playlists.PlaylistsScreen
import com.example.playlistmaker.ui.settings.SettingsScreen
import org.koin.androidx.compose.koinViewModel

/** Все экраны приложения. */
enum class Screen(val route: String) {
    MAIN("main"),
    PLAYLISTS("playlists"),
    NEW_PLAYLIST("new_playlist"),
    SETTINGS("settings"),
}

/** Вся навигация приложения собрана здесь. */
@Composable
fun PlaylistHost(navController: NavHostController) {

    fun navigateTo(screen: Screen) = navController.navigate(screen.route)
    fun navigateBack() { navController.popBackStack() }

    NavHost(navController = navController, startDestination = Screen.MAIN.route) {

        composable(Screen.MAIN.route) {
            MainScreen(
                onSearchClick = {},
                onPlaylistsClick = { navigateTo(Screen.PLAYLISTS) },
                onFavoritesClick = {},
                onSettingsClick = { navigateTo(Screen.SETTINGS) },
            )
        }

        composable(Screen.PLAYLISTS.route) {
            PlaylistsScreen(
                viewModel = koinViewModel(),
                addNewPlaylist = { navigateTo(Screen.NEW_PLAYLIST) },
                navigateBack = ::navigateBack,
                navigateToPlaylist = {},
            )
        }

        composable(Screen.NEW_PLAYLIST.route) {
            NewPlaylistScreen(
                viewModel = koinViewModel(),
                navigateBack = ::navigateBack,
            )
        }

        composable(Screen.SETTINGS.route) {
            SettingsScreen(navigateBack = ::navigateBack)
        }
    }
}
