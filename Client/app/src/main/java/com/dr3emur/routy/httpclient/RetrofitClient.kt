package com.dr3emur.routy.httpclient

import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.time.DurationUnit
import kotlin.time.toDuration
import kotlin.time.toJavaDuration

object RetrofitClient {
    const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/"

    fun create(
        tokenManager: TokenManager,
        baseUrl: String = DEFAULT_BASE_URL
    ): ApiInterface {
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .callTimeout(15.toDuration(DurationUnit.SECONDS).toJavaDuration())
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiInterface::class.java)
    }
}