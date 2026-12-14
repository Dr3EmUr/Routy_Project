package com.dr3emur.routy.httpclient

import com.dr3emur.routy.httpclient.ApiModels.LoginRequest
import com.dr3emur.routy.httpclient.ApiModels.LoginResponse
import com.dr3emur.routy.httpclient.ApiModels.RegisterRequest
import com.dr3emur.routy.httpclient.ApiModels.RegisterResponse
import com.dr3emur.routy.models.Utente
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST

interface ApiInterface {
    @GET("/")
    suspend fun rootCall() : String

    @POST("/auth/login")
    suspend fun loginCall(@Body loginRequest : LoginRequest) : LoginResponse

    @POST("/auth/register")
    suspend fun registerCall(@Body registerRequest: RegisterRequest) : RegisterResponse

    @GET("/")
    suspend fun getUtente() : Utente
}
/* TODO MARCO : CODICE PER INVIARE FOTO A SERVER E FAR CONVALIDARE P.O.I.
@Multipart
@POST("/itinerari/convalida-tappa")
suspend fun convalidaTappaConFoto(
    @Part foto: MultipartBody.Part,
    @Part("poiId") poiId: RequestBody
): ConvalidaTappaResponse*/