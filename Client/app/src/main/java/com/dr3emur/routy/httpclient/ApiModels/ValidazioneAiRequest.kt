package com.dr3emur.routy.httpclient.ApiModels

import retrofit2.http.Multipart

// verrà convertita in una stringa JSON e poi convertita con
// .toRequestBody("application/json".toMediaTypeOrNull())
data class ValidazioneAiRequest(
    val longitudine : Double, // longitudine utente
    val latitudine : Double, // latitudine utente
    val poiId : String, // id del punto di interesse selezionato
    val viaggioId: Int
)