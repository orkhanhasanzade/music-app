package com.example.mymusicapp.data.datasource.remote

import android.content.Context
import com.chuckerteam.chucker.api.ChuckerCollector
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.example.mymusicapp.BuildConfig
import com.example.mymusicapp.utils.AuthInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkingManager {
    fun getDeezerApiBaseUrl(): String {
        return "https://deezerdevs-deezer.p.rapidapi.com/"
    }

    fun buildOkHttpClient(
        context: Context
    ): OkHttpClient {
        val okHttpBuilder = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor())
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            okHttpBuilder
                .addInterceptor(
                    ChuckerInterceptor.Builder(context)
                        .collector(ChuckerCollector(context, showNotification = true))
                        .maxContentLength(250_000L)
                        .redactHeaders("Authorization", "Cookie", "x-rapidapi-key")
                        .alwaysReadResponseBody(true)
                        .build()
                )
        }
        return okHttpBuilder.build()
    }

    fun buildRetrofitClient(
        baseUrl: String,
        okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }
}
