package com.dr3emur.routy.httpclient

import com.dr3emur.routy.httpclient.ApiModels.CreaItinerarioRequest
import com.dr3emur.routy.httpclient.ApiModels.CreaItinerarioResponse
import com.dr3emur.routy.httpclient.ApiModels.LoginRequest
import com.dr3emur.routy.httpclient.ApiModels.LoginResponse
import com.dr3emur.routy.httpclient.ApiModels.ModificaArchetipoRequest
import com.dr3emur.routy.httpclient.ApiModels.ModificaArchetipoResponse
import com.dr3emur.routy.httpclient.ApiModels.RegisterRequest
import com.dr3emur.routy.httpclient.ApiModels.RegisterResponse
import com.dr3emur.routy.httpclient.ApiModels.ValidazioneAiRequest
import com.dr3emur.routy.httpclient.ApiModels.ValidazioneAiResponse
import com.dr3emur.routy.models.Utente
import com.dr3emur.routy.models.Viaggio
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiInterface {
    @GET("/")
    suspend fun rootCall() : String

    @POST("/auth/login")
    suspend fun loginCall(@Body loginRequest : LoginRequest) : LoginResponse

    @POST("/auth/register")
    suspend fun registerCall(@Body registerRequest: RegisterRequest) : RegisterResponse

    @POST("/user/ModificaArchetipo")
    suspend fun modificaArchetipo(@Body request : ModificaArchetipoRequest) : ModificaArchetipoResponse

    @GET("/viaggi/getViaggiByUtente")
    suspend fun fetchUserViaggi() : List<Viaggio>

    @Multipart
    @POST("/viaggi/convalidaPOI")
    suspend fun convalidaTappaConFoto(
        @Part foto: MultipartBody.Part,
        @Part("meta") meta: RequestBody
    ): ValidazioneAiResponse

    @POST("/viaggi/creaItinerario")
    suspend fun creaItinerario(@Body creaItinerarioRequest: CreaItinerarioRequest) : CreaItinerarioResponse
    @DELETE("/viaggi/eliminaViaggio/{viaggioId}")
    suspend fun eliminaViaggio(@Path("viaggioId") viaggioId : Int) : Unit

    @POST("/viaggi/creaViaggioListaDesideri")
    suspend fun creaViaggioListaDesideri(@Body creaItinerarioRequest: CreaItinerarioRequest) : Int
}