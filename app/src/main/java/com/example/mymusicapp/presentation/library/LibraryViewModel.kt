package com.example.mymusicapp.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymusicapp.data.playlist.PlaylistManager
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
class LibraryViewModel @Inject constructor(
    private val playlistManager: PlaylistManager,
    private val audioPlayerManager: AudioPlayerManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    private val _effect = Channel<LibraryEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            playlistManager.playlists.collect { list ->
                _uiState.update { current ->
                    val updatedSelected = list.find { it.id == current.selectedPlaylist?.id }
                    current.copy(playlists = list, selectedPlaylist = updatedSelected)
                }
            }
        }
        viewModelScope.launch {
            audioPlayerManager.playbackState.collect { pbState ->
                _uiState.update { it.copy(playbackState = pbState) }
            }
        }
    }

    fun processIntent(intent: LibraryIntent) {
        when (intent) {
            is LibraryIntent.CreatePlaylist -> {
                if (intent.name.isNotBlank()) {
                    playlistManager.createPlaylist(intent.name, intent.description)
                }
                _uiState.update { it.copy(showCreateDialog = false) }
            }
            is LibraryIntent.DeletePlaylist -> playlistManager.deletePlaylist(intent.playlistId)
            is LibraryIntent.RemoveSongFromPlaylist -> playlistManager.removeSongFromPlaylist(intent.playlistId, intent.songId)
            is LibraryIntent.PlaySong -> audioPlayerManager.playOrToggle(intent.song)
            is LibraryIntent.TogglePlayPause -> {
                val current = _uiState.value.playbackState.currentSong
                if (current != null) {
                    audioPlayerManager.playOrToggle(current)
                }
            }
            is LibraryIntent.SeekTo -> audioPlayerManager.seekTo(intent.positionMs)
            is LibraryIntent.ShowCreatePlaylistDialog -> _uiState.update { it.copy(showCreateDialog = intent.show) }
            is LibraryIntent.SelectPlaylistDetail -> _uiState.update { it.copy(selectedPlaylist = intent.playlist) }
        }
    }
}
