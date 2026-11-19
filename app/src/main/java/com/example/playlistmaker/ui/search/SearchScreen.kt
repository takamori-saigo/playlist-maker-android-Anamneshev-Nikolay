package com.example.playlistmaker.ui.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.model.Track
import com.example.playlistmaker.ui.common.BackTopBar
import com.example.playlistmaker.ui.common.Placeholder
import com.example.playlistmaker.ui.common.TrackItem

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onBack: () -> Unit,
    onTrackClick: (Long) -> Unit,
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val openTrack: (Track) -> Unit = { track ->
        viewModel.onTrackClick(track)
        onTrackClick(track.trackId)
    }

    Scaffold(topBar = { BackTopBar(stringResource(R.string.search), onBack) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = {
                    // логика нажатия на лупу пока не нужна
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.clearQuery()
                            keyboard?.hide()
                            focusManager.clearFocus()
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear_query))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    viewModel.searchNow()
                    keyboard?.hide()
                }),
            )

            when (val s = state) {
                SearchState.Idle -> SearchHistory(
                    history = history,
                    onTrackClick = openTrack,
                    onClearClick = viewModel::clearHistory,
                )

                SearchState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                SearchState.Empty -> Placeholder(
                    icon = Icons.Default.Search,
                    title = stringResource(R.string.nothing_found),
                )

                SearchState.Error -> Placeholder(
                    icon = Icons.Default.Warning,
                    title = stringResource(R.string.server_error),
                    subtitle = stringResource(R.string.server_error_details),
                    buttonText = stringResource(R.string.refresh),
                    onButtonClick = viewModel::retry,
                )

                is SearchState.Content -> LazyColumn(Modifier.fillMaxSize()) {
                    items(s.tracks, key = { it.trackId }) { track ->
                        TrackItem(track = track, onClick = { openTrack(track) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHistory(
    history: List<Track>,
    onTrackClick: (Track) -> Unit,
    onClearClick: () -> Unit,
) {
    if (history.isEmpty()) return
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Text(
                text = stringResource(R.string.search_history),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            )
        }
        items(history, key = { it.trackId }) { track ->
            TrackItem(track = track, onClick = { onTrackClick(track) })
        }
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Button(onClick = onClearClick, shape = RoundedCornerShape(54.dp)) {
                    Text(stringResource(R.string.clear_history))
                }
            }
        }
    }
}
