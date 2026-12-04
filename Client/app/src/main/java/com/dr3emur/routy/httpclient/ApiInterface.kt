package com.dr3emur.routy.httpclient

import com.dr3emur.routy.httpclient.ApiModels.LoginRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiInterface {
    @GET("/")
    suspend fun rootCall() : String

    @POST("/login")
    suspend fun loginCall(@Body loginRequest : LoginRequest) : String
}