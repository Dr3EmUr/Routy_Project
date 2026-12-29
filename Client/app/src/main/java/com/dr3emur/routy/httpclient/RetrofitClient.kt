package com.dr3emur.routy.httpclient

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/" // TODO: sposta l'url da RetrofitClient

    fun create(
        tokenManager: TokenManager,
        baseUrl: String = DEFAULT_BASE_URL
    ): ApiInterface {
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiInterface::class.java)
    }
}