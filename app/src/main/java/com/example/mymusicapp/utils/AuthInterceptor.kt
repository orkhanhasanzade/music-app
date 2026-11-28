package com.example.mymusicapp.utils

import com.example.mymusicapp.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val apiKey = BuildConfig.API_KEY

        val request = chain.request()
            .newBuilder()
            .apply {
                addHeader("x-rapidapi-key", apiKey)
                addHeader("x-rapidapi-host", "deezerdevs-deezer.p.rapidapi.com")
            }
            .build()

        return chain.proceed(request)
    }
}
