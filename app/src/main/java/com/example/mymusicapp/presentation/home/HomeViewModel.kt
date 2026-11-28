package com.example.mymusicapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymusicapp.data.model.Genre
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
class HomeViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val audioPlayerManager: AudioPlayerManager,
    private val playlistManager: PlaylistManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effect = Channel<HomeEffect>()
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
        processIntent(HomeIntent.LoadHomeData)
    }

    fun processIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LoadHomeData -> loadHomeData()
            is HomeIntent.SelectGenre -> selectGenre(intent.genre)
            is HomeIntent.PlaySong -> audioPlayerManager.playOrToggle(intent.song)
            is HomeIntent.TogglePlayPause -> {
                val current = _uiState.value.playbackState.currentSong
                if (current != null) {
                    audioPlayerManager.playOrToggle(current)
                }
            }
            is HomeIntent.SeekTo -> audioPlayerManager.seekTo(intent.positionMs)
            is HomeIntent.ShowAddToPlaylistDialog -> _uiState.update { it.copy(songToAddToPlaylist = intent.song) }
            is HomeIntent.AddSongToPlaylist -> {
                playlistManager.addSongToPlaylist(intent.playlistId, intent.song)
                _uiState.update { it.copy(songToAddToPlaylist = null) }
            }
            is HomeIntent.CreatePlaylistAndAddSong -> {
                val created = playlistManager.createPlaylist(intent.name, intent.description)
                playlistManager.addSongToPlaylist(created.id, intent.song)
                _uiState.update { it.copy(songToAddToPlaylist = null) }
            }
        }
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTrending = true, errorMessage = null) }

            val trendingResult = songRepository.getSongs("top")
            val trendingList = if (trendingResult is NetworkResult.Success) {
                trendingResult.data.data ?: emptyList()
            } else {
                emptyList()
            }

            val genreResult = songRepository.getGenres()
            val apiGenres = if (genreResult is NetworkResult.Success) {
                genreResult.data.data?.filter { it.name != null && it.name != "All" } ?: emptyList()
            } else {
                emptyList()
            }

            val fallbackGenres = listOf(
                Genre(id = 1, name = "Pop"),
                Genre(id = 2, name = "Rock"),
                Genre(id = 3, name = "Hip Hop"),
                Genre(id = 4, name = "Jazz"),
                Genre(id = 5, name = "Dance"),
                Genre(id = 6, name = "R&B"),
                Genre(id = 7, name = "Electronic")
            )

            val finalGenres = if (apiGenres.isNotEmpty()) apiGenres else fallbackGenres
            val initialGenre = finalGenres.firstOrNull()

            _uiState.update {
                it.copy(
                    trendingSongs = trendingList,
                    genres = finalGenres,
                    selectedGenre = initialGenre,
                    isLoadingTrending = false
                )
            }

            initialGenre?.let {
                selectGenre(it)
            }
        }
    }

    private fun selectGenre(genre: Genre) {
        val genreName = genre.name ?: return
        _uiState.update { it.copy(selectedGenre = genre, isLoadingGenreSongs = true) }
        viewModelScope.launch {
            when (val result = songRepository.getSongs(genreName)) {
                is NetworkResult.Success -> {
                    val songs = result.data.data ?: emptyList()
                    _uiState.update { it.copy(genreSongs = songs, isLoadingGenreSongs = false) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(genreSongs = emptyList(), isLoadingGenreSongs = false) }
                }
            }
        }
    }
}
