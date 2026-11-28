package com.example.mymusicapp.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymusicapp.data.playlist.PlaylistManager
import com.example.mymusicapp.utils.response.NetworkResult
import com.example.mymusicapp.domain.repository.SongRepository
import com.example.mymusicapp.utils.AudioPlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val audioPlayerManager: AudioPlayerManager,
    private val playlistManager: PlaylistManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _effect = Channel<SearchEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            audioPlayerManager.playbackState.collect { pbState ->
                _uiState.update { it.copy(playbackState = pbState) }
            }
        }
        viewModelScope.launch {
            playlistManager.playlists.collect { list ->
                _uiState.update { it.copy(playlists = list) }
            }
        }
    }

    fun processIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.SearchQueryChanged -> performSearch(intent.query)
            is SearchIntent.PlaySong -> audioPlayerManager.playOrToggle(intent.song)
            is SearchIntent.TogglePlayPause -> {
                val current = _uiState.value.playbackState.currentSong
                if (current != null) {
                    audioPlayerManager.playOrToggle(current)
                }
            }
            is SearchIntent.SeekTo -> audioPlayerManager.seekTo(intent.positionMs)
            is SearchIntent.ShowAddToPlaylistDialog -> _uiState.update { it.copy(songToAddToPlaylist = intent.song) }
            is SearchIntent.AddSongToPlaylist -> {
                playlistManager.addSongToPlaylist(intent.playlistId, intent.song)
                _uiState.update { it.copy(songToAddToPlaylist = null) }
            }
            is SearchIntent.CreatePlaylistAndAddSong -> {
                val created = playlistManager.createPlaylist(intent.name, intent.description)
                playlistManager.addSongToPlaylist(created.id, intent.song)
                _uiState.update { it.copy(songToAddToPlaylist = null) }
            }
        }
    }

    private fun performSearch(query: String) {
        val q = query.trim()
        _uiState.update { it.copy(searchQuery = q) }
        if (q.isBlank()) {
            _uiState.update { it.copy(songs = emptyList(), isLoading = false, errorMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = songRepository.getSongs(q)) {
                is NetworkResult.Success -> {
                    val list = result.data.data ?: emptyList()
                    _uiState.update { it.copy(songs = list, isLoading = false) }
                }
                is NetworkResult.Error -> {
                    val msg = result.errorData.message.ifBlank { "An error occurred while searching." }
                    _uiState.update { it.copy(songs = emptyList(), isLoading = false, errorMessage = msg) }
                }
            }
        }
    }
}
