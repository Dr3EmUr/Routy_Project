package com.dr3emur.routy.httpclient

import retrofit2.Call
import retrofit2.http.GET

interface ApiInterface {
    @GET("/")
    suspend fun rootCall() : String
}