package com.example.mymusicapp.data.repository

import com.example.mymusicapp.data.model.GenreResponse
import com.example.mymusicapp.data.model.MyData
import com.example.mymusicapp.data.service.song.SongService
import com.example.mymusicapp.utils.response.NetworkResult
import com.example.mymusicapp.domain.repository.SongRepository
import javax.inject.Inject

class SongRepositoryImpl @Inject constructor(
    private val songService: SongService
) : SongRepository, BaseRepository() {

    override suspend fun getSongs(query: String): NetworkResult<MyData> {
        return handleNetworkResult {
            songService.searchSongs(query)
        }
    }

    override suspend fun getGenres(): NetworkResult<GenreResponse> {
        return handleNetworkResult {
            songService.getGenres()
        }
    }
}
