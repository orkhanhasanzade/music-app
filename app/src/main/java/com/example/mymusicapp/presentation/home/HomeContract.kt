package com.example.mymusicapp.presentation.home

import com.example.mymusicapp.data.model.Data
import com.example.mymusicapp.data.model.Genre
import com.example.mymusicapp.data.model.Playlist
import com.example.mymusicapp.utils.PlaybackState

sealed interface HomeIntent {
    data object LoadHomeData : HomeIntent
    data class SelectGenre(val genre: Genre) : HomeIntent
    data class PlaySong(val song: Data) : HomeIntent
    data object TogglePlayPause : HomeIntent
    data class SeekTo(val positionMs: Long) : HomeIntent
    data class ShowAddToPlaylistDialog(val song: Data?) : HomeIntent
    data class AddSongToPlaylist(val playlistId: String, val song: Data) : HomeIntent
    data class CreatePlaylistAndAddSong(val name: String, val description: String, val song: Data) : HomeIntent
}

data class HomeUiState(
    val trendingSongs: List<Data> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val selectedGenre: Genre? = null,
    val genreSongs: List<Data> = emptyList(),
    val isLoadingTrending: Boolean = true,
    val isLoadingGenreSongs: Boolean = false,
    val errorMessage: String? = null,
    val playbackState: PlaybackState = PlaybackState(),
    val playlists: List<Playlist> = emptyList(),
    val songToAddToPlaylist: Data? = null
)

sealed interface HomeEffect {
    data class ShowToast(val message: String) : HomeEffect
}
