package com.example.mymusicapp.presentation.search

import com.example.mymusicapp.data.model.Data
import com.example.mymusicapp.data.model.Playlist
import com.example.mymusicapp.utils.PlaybackState

sealed interface SearchIntent {
    data class SearchQueryChanged(val query: String) : SearchIntent
    data class PlaySong(val song: Data) : SearchIntent
    data object TogglePlayPause : SearchIntent
    data class SeekTo(val positionMs: Long) : SearchIntent
    data class ShowAddToPlaylistDialog(val song: Data?) : SearchIntent
    data class AddSongToPlaylist(val playlistId: String, val song: Data) : SearchIntent
    data class CreatePlaylistAndAddSong(val name: String, val description: String, val song: Data) : SearchIntent
}

data class SearchUiState(
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val songs: List<Data> = emptyList(),
    val errorMessage: String? = null,
    val playbackState: PlaybackState = PlaybackState(),
    val playlists: List<Playlist> = emptyList(),
    val songToAddToPlaylist: Data? = null
)

sealed interface SearchEffect {
    data class ShowToast(val message: String) : SearchEffect
}
