package com.example.playlistmaker.ui.favorites

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.playlistmaker.R
import com.example.playlistmaker.ui.common.BackTopBar
import com.example.playlistmaker.ui.common.Placeholder
import com.example.playlistmaker.ui.common.TrackItem

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    navigateBack: () -> Unit,
    navigateToTrack: (Long) -> Unit,
) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    Scaffold(topBar = { BackTopBar(stringResource(R.string.menu_favorites), navigateBack) }) { padding ->
        if (favorites.isEmpty()) {
            Placeholder(
                icon = Icons.Default.FavoriteBorder,
                title = stringResource(R.string.favorites_empty),
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
            ) {
                items(favorites, key = { it.trackId }) { track ->
                    TrackItem(track = track, onClick = { navigateToTrack(track.trackId) })
                }
            }
        }
    }
}
