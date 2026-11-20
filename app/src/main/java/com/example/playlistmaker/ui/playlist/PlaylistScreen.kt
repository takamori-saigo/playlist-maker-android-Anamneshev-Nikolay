package com.example.playlistmaker.ui.playlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.model.Playlist
import com.example.playlistmaker.ui.common.BackTopBar
import com.example.playlistmaker.ui.common.TrackItem
import com.example.playlistmaker.ui.common.formatDuration
import com.example.playlistmaker.ui.common.tracksCountText

@Composable
fun PlaylistScreen(
    viewModel: PlaylistViewModel,
    navigateBack: () -> Unit,
    navigateToTrack: (Long) -> Unit,
) {
    val playlist by viewModel.playlist.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            BackTopBar(
                title = "",
                onBack = navigateBack,
                actions = {
                    IconButton(onClick = { viewModel.deletePlaylist(onDeleted = navigateBack) }) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_playlist))
                    }
                },
            )
        },
    ) { padding ->
        val current = playlist
        if (current == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            PlaylistContent(
                playlist = current,
                onTrackClick = navigateToTrack,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun PlaylistContent(
    playlist: Playlist,
    onTrackClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalMillis = playlist.tracks.sumOf { it.trackTimeMillis }

    LazyColumn(modifier.fillMaxSize()) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.6f)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.List,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(96.dp),
                )
            }
        }
        item {
            Column(Modifier.padding(16.dp)) {
                Text(playlist.name, style = MaterialTheme.typography.headlineSmall)
                if (playlist.description.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(playlist.description, style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${formatDuration(totalMillis)} • ${tracksCountText(playlist.tracks.size)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (playlist.tracks.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.playlist_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            items(playlist.tracks, key = { it.trackId }) { track ->
                TrackItem(track = track, onClick = { onTrackClick(track.trackId) })
            }
        }
    }
}
