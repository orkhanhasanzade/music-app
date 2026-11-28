package com.example.mymusicapp.presentation.library

import com.example.mymusicapp.data.model.Data
import com.example.mymusicapp.data.model.Playlist
import com.example.mymusicapp.utils.PlaybackState

sealed interface LibraryIntent {
    data class CreatePlaylist(val name: String, val description: String = "") : LibraryIntent
    data class DeletePlaylist(val playlistId: String) : LibraryIntent
    data class RemoveSongFromPlaylist(val playlistId: String, val songId: Long) : LibraryIntent
    data class PlaySong(val song: Data) : LibraryIntent
    data object TogglePlayPause : LibraryIntent
    data class SeekTo(val positionMs: Long) : LibraryIntent
    data class ShowCreatePlaylistDialog(val show: Boolean) : LibraryIntent
    data class SelectPlaylistDetail(val playlist: Playlist?) : LibraryIntent
}

data class LibraryUiState(
    val playlists: List<Playlist> = emptyList(),
    val playbackState: PlaybackState = PlaybackState(),
    val showCreateDialog: Boolean = false,
    val selectedPlaylist: Playlist? = null
)

sealed interface LibraryEffect {
    data class ShowToast(val message: String) : LibraryEffect
}
