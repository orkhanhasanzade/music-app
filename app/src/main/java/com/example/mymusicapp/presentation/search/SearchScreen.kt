package com.example.mymusicapp.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mymusicapp.R
import com.example.mymusicapp.presentation.components.AddToPlaylistDialog
import com.example.mymusicapp.presentation.components.MiniPlayerBar
import com.example.mymusicapp.presentation.components.SongItem

@Composable
fun SearchScreen(
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var textState by remember(uiState.searchQuery) { mutableStateOf(uiState.searchQuery) }
    val focusManager = LocalFocusManager.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Screen Header Title
            Text(
                text = stringResource(R.string.nav_search),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Search Input
            OutlinedTextField(
                value = textState,
                onValueChange = {
                    textState = it
                    viewModel.processIntent(SearchIntent.SearchQueryChanged(it))
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    if (textState.isNotEmpty()) {
                        IconButton(onClick = {
                            textState = ""
                            viewModel.processIntent(SearchIntent.SearchQueryChanged(""))
                        }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    focusManager.clearFocus()
                    viewModel.processIntent(SearchIntent.SearchQueryChanged(textState))
                }),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Search Content States
            when {
                uiState.searchQuery.isBlank() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.loading_songs),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                uiState.errorMessage != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = uiState.errorMessage ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { viewModel.processIntent(SearchIntent.SearchQueryChanged(textState)) }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                }
                uiState.songs.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_songs_found, uiState.searchQuery),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                else -> {
                    val bottomPadding = if (uiState.playbackState.currentSong != null) 100.dp else 16.dp
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = bottomPadding)
                    ) {
                        items(
                            items = uiState.songs,
                            key = { it.id ?: it.hashCode().toLong() }
                        ) { song ->
                            val isSelected = uiState.playbackState.currentSong?.id == song.id && song.id != null
                            SongItem(
                                song = song,
                                isSelected = isSelected,
                                isPlaying = isSelected && uiState.playbackState.isPlaying,
                                isLoading = isSelected && uiState.playbackState.isLoading,
                                onClick = { viewModel.processIntent(SearchIntent.PlaySong(song)) },
                                onAddToPlaylist = { viewModel.processIntent(SearchIntent.ShowAddToPlaylistDialog(song)) }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Mini Player
        if (uiState.playbackState.currentSong != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                MiniPlayerBar(
                    playbackState = uiState.playbackState,
                    onPlayPauseClick = { viewModel.processIntent(SearchIntent.TogglePlayPause) },
                    onSeek = { positionMs: Long -> viewModel.processIntent(SearchIntent.SeekTo(positionMs)) }
                )
            }
        }
    }

    // Add to Playlist Dialog
    uiState.songToAddToPlaylist?.let { targetSong ->
        AddToPlaylistDialog(
            song = targetSong,
            playlists = uiState.playlists,
            onDismiss = { viewModel.processIntent(SearchIntent.ShowAddToPlaylistDialog(null)) },
            onSelectPlaylist = { playlist ->
                viewModel.processIntent(SearchIntent.AddSongToPlaylist(playlist.id, targetSong))
            },
            onCreateNewPlaylist = { name, desc ->
                viewModel.processIntent(SearchIntent.CreatePlaylistAndAddSong(name, desc, targetSong))
            }
        )
    }
}
