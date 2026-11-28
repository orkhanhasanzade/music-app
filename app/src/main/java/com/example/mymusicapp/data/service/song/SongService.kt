package com.example.mymusicapp.data.service.song

import com.example.mymusicapp.data.model.GenreResponse
import com.example.mymusicapp.data.model.MyData
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface SongService {
    @GET("search")
    suspend fun searchSongs(
        @Query("q") query: String
    ): Response<MyData>

    @GET("genre")
    suspend fun getGenres(): Response<GenreResponse>
}
