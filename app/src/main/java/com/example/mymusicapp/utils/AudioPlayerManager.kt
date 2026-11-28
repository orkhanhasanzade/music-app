package com.example.mymusicapp.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.mymusicapp.data.model.Data
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class PlaybackState(
    val currentSong: Data? = null,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessage: String? = null
)

@Singleton
class AudioPlayerManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var progressJob: Job? = null

    private var songDurationMs: Long = 0L
    private var currentAccumulatedMs: Long = 0L

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    fun playOrToggle(song: Data) {
        val current = _playbackState.value.currentSong
        if (current?.id == song.id && song.id != null) {
            if (_playbackState.value.isPlaying) {
                pause()
            } else {
                resume()
            }
        } else {
            playNewSong(song)
        }
    }

    private fun playNewSong(song: Data) {
        val audioUrl = song.preview
        if (audioUrl.isNullOrBlank()) {
            _playbackState.value = _playbackState.value.copy(
                errorMessage = "Audio track not available for this song."
            )
            return
        }

        stopMediaPlayer()

        // Calculate full song duration from song.duration in seconds (e.g. 210s = 210000ms)
        val fullSeconds = song.duration ?: 180
        songDurationMs = fullSeconds * 1000L
        currentAccumulatedMs = 0L

        _playbackState.value = PlaybackState(
            currentSong = song,
            isPlaying = false,
            isLoading = true,
            currentPositionMs = 0L,
            durationMs = songDurationMs
        )

        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener { mp ->
                    mp.start()
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = true,
                        isLoading = false,
                        durationMs = songDurationMs
                    )
                    startProgressTracker()
                }
                setOnCompletionListener { mp ->
                    if (currentAccumulatedMs < songDurationMs) {
                        mp.seekTo(0)
                        mp.start()
                    } else {
                        _playbackState.value = _playbackState.value.copy(
                            isPlaying = false,
                            currentPositionMs = 0L
                        )
                        stopProgressTracker()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    _playbackState.value = _playbackState.value.copy(
                        isPlaying = false,
                        isLoading = false,
                        errorMessage = "Failed to play audio track."
                    )
                    stopProgressTracker()
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            _playbackState.value = _playbackState.value.copy(
                isPlaying = false,
                isLoading = false,
                errorMessage = e.localizedMessage ?: "Error preparing playback"
            )
        }
    }

    fun pause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                }
            }
            _playbackState.value = _playbackState.value.copy(isPlaying = false)
            stopProgressTracker()
        } catch (e: Exception) {
            // handle gracefully
        }
    }

    fun resume() {
        try {
            mediaPlayer?.let {
                it.start()
                _playbackState.value = _playbackState.value.copy(isPlaying = true)
                startProgressTracker()
            }
        } catch (e: Exception) {
            // handle gracefully
        }
    }

    fun seekTo(positionMs: Long) {
        try {
            currentAccumulatedMs = positionMs.coerceIn(0L, songDurationMs)
            mediaPlayer?.let { mp ->
                val previewLength = if (mp.duration > 0) mp.duration else 30000
                val seekInPreviewMs = (positionMs % previewLength).toInt()
                mp.seekTo(seekInPreviewMs)
            }
            _playbackState.value = _playbackState.value.copy(currentPositionMs = currentAccumulatedMs)
        } catch (e: Exception) {
            // handle gracefully
        }
    }

    fun stop() {
        stopMediaPlayer()
        _playbackState.value = PlaybackState()
    }

    private fun startProgressTracker() {
        stopProgressTracker()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && mp.isPlaying) {
                    currentAccumulatedMs += 300L
                    if (currentAccumulatedMs >= songDurationMs) {
                        currentAccumulatedMs = 0L
                        pause()
                        _playbackState.value = _playbackState.value.copy(
                            isPlaying = false,
                            currentPositionMs = 0L
                        )
                        break
                    } else {
                        _playbackState.value = _playbackState.value.copy(
                            currentPositionMs = currentAccumulatedMs
                        )
                    }
                }
                delay(300)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun stopMediaPlayer() {
        stopProgressTracker()
        try {
            mediaPlayer?.apply {
                if (isPlaying) {
                    stop()
                }
                reset()
                release()
            }
        } catch (e: Exception) {
            // handle gracefully
        } finally {
            mediaPlayer = null
        }
    }
}
