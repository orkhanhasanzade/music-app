package com.example.mymusicapp.di

import android.content.Context
import com.example.mymusicapp.data.datasource.remote.NetworkingManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpClient(
        @ApplicationContext context: Context
    ): OkHttpClient {
        return NetworkingManager.buildOkHttpClient(context)
    }

    @Provides
    @Singleton
    fun provideDeezerApiClient(
        okHttpClient: OkHttpClient
    ): Retrofit {
        return NetworkingManager.buildRetrofitClient(
            baseUrl = NetworkingManager.getDeezerApiBaseUrl(),
            okHttpClient = okHttpClient
        )
    }
}
