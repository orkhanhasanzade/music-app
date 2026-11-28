package com.example.mymusicapp.data.playlist

import android.content.Context
import android.content.SharedPreferences
import com.example.mymusicapp.data.model.Data
import com.example.mymusicapp.data.model.Playlist
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_playlists", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    init {
        loadPlaylists()
    }

    private fun loadPlaylists() {
        val json = prefs.getString(KEY_PLAYLISTS, null)
        if (!json.isNullOrBlank()) {
            try {
                val type = object : TypeToken<List<Playlist>>() {}.type
                val list: List<Playlist> = gson.fromJson(json, type) ?: emptyList()
                _playlists.value = list
            } catch (e: Exception) {
                _playlists.value = emptyList()
            }
        }
    }

    private fun savePlaylists(list: List<Playlist>) {
        _playlists.value = list
        val json = gson.toJson(list)
        prefs.edit().putString(KEY_PLAYLISTS, json).apply()
    }

    fun createPlaylist(name: String, description: String = ""): Playlist {
        val newPlaylist = Playlist(
            name = name.trim(),
            description = description.trim()
        )
        val currentList = _playlists.value.toMutableList()
        currentList.add(0, newPlaylist)
        savePlaylists(currentList)
        return newPlaylist
    }

    fun deletePlaylist(playlistId: String) {
        val updated = _playlists.value.filter { it.id != playlistId }
        savePlaylists(updated)
    }

    fun addSongToPlaylist(playlistId: String, song: Data) {
        val updated = _playlists.value.map { playlist ->
            if (playlist.id == playlistId) {
                val alreadyExists = playlist.songs.any { it.id == song.id }
                if (!alreadyExists) {
                    playlist.copy(songs = playlist.songs + song)
                } else {
                    playlist
                }
            } else {
                playlist
            }
        }
        savePlaylists(updated)
    }

    fun removeSongFromPlaylist(playlistId: String, songId: Long) {
        val updated = _playlists.value.map { playlist ->
            if (playlist.id == playlistId) {
                playlist.copy(songs = playlist.songs.filter { it.id != songId })
            } else {
                playlist
            }
        }
        savePlaylists(updated)
    }

    companion object {
        private const val KEY_PLAYLISTS = "key_playlists"
    }
}
