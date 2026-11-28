package com.example.mymusicapp.di

import com.example.mymusicapp.data.repository.SongRepositoryImpl
import com.example.mymusicapp.domain.repository.SongRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun provideSongRepository(
        songRepositoryImpl: SongRepositoryImpl
    ): SongRepository
}