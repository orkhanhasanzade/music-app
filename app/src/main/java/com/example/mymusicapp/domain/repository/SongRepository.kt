package com.example.mymusicapp.domain.repository

import com.example.mymusicapp.data.model.GenreResponse
import com.example.mymusicapp.data.model.MyData
import com.example.mymusicapp.utils.response.NetworkResult

interface SongRepository {
    suspend fun getSongs(
        query: String = "top"
    ): NetworkResult<MyData>

    suspend fun getGenres(): NetworkResult<GenreResponse>
}
