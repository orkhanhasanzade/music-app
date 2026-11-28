package com.example.mymusicapp.di

import com.example.mymusicapp.data.service.song.SongService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ServicesModule {

    @Provides
    @Singleton
    fun providesSongsService(
        retrofit: Retrofit
    ): SongService {
        return retrofit.create(SongService::class.java)
    }
}