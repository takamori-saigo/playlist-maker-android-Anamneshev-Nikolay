package com.example.playlistmaker.ui.track

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.model.Playlist
import com.example.playlistmaker.domain.model.Track
import com.example.playlistmaker.ui.common.BackTopBar
import com.example.playlistmaker.ui.common.TrackCover
import com.example.playlistmaker.ui.common.formatDuration
import com.example.playlistmaker.ui.common.tracksCountText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackDetailsScreen(
    viewModel: TrackDetailsViewModel,
    onBack: () -> Unit,
    onCreatePlaylist: () -> Unit,
) {
    val track by viewModel.track.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    // rememberSaveable — состояние панели переживёт поворот экрана
    var showPlaylistsSheet by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(topBar = { BackTopBar(title = "", onBack = onBack) }) { padding ->
        val current = track
        if (current == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            TrackDetailsContent(
                track = current,
                onFavoriteClick = viewModel::toggleFavorite,
                onAddToPlaylistClick = { showPlaylistsSheet = true },
                modifier = Modifier.padding(padding),
            )
        }
    }

    if (showPlaylistsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlaylistsSheet = false },
            sheetState = rememberModalBottomSheetState(),
        ) {
            PlaylistsSheetContent(
                playlists = playlists,
                onPlaylistClick = { playlist ->
                    viewModel.addToPlaylist(playlist)
                    showPlaylistsSheet = false
                    Toast.makeText(
                        context,
                        context.getString(R.string.added_to_playlist, playlist.name),
                        Toast.LENGTH_SHORT,
                    ).show()
                },
                onCreatePlaylistClick = {
                    showPlaylistsSheet = false
                    onCreatePlaylist()
                },
            )
        }
    }
}

@Composable
private fun TrackDetailsContent(
    track: Track,
    onFavoriteClick: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TrackCover(
            url = track.artworkUrl512,
            cornerRadius = 8,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        )
        Spacer(Modifier.height(24.dp))
        Text(track.trackName, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(track.artistName, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            FilledTonalIconButton(onClick = onAddToPlaylistClick, modifier = Modifier.size(56.dp)) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_to_playlist))
            }
            FilledTonalIconButton(onClick = onFavoriteClick, modifier = Modifier.size(56.dp)) {
                Icon(
                    imageVector = if (track.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = stringResource(
                        if (track.favorite) R.string.remove_from_favorites else R.string.add_to_favorites
                    ),
                    tint = if (track.favorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        InfoRow(stringResource(R.string.track_duration), formatDuration(track.trackTimeMillis))
        track.collectionName?.let { InfoRow(stringResource(R.string.track_album), it) }
        track.releaseYear?.let { InfoRow(stringResource(R.string.track_year), it) }
        track.primaryGenreName?.let { InfoRow(stringResource(R.string.track_genre), it) }
        track.country?.let { InfoRow(stringResource(R.string.track_country), it) }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(16.dp))
        Text(value, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun PlaylistsSheetContent(
    playlists: List<Playlist>,
    onPlaylistClick: (Playlist) -> Unit,
    onCreatePlaylistClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.add_to_playlist), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onCreatePlaylistClick, shape = RoundedCornerShape(54.dp)) {
            Text(stringResource(R.string.create_playlist))
        }
        Spacer(Modifier.height(8.dp))
        if (playlists.isEmpty()) {
            Text(
                stringResource(R.string.no_playlists),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            LazyColumn {
                items(playlists, key = { it.id }) { playlist ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlaylistClick(playlist) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(playlist.name, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                tracksCountText(playlist.tracks.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
