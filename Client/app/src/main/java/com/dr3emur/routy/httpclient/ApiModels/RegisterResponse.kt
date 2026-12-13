package com.dr3emur.routy.httpclient.ApiModels

import com.dr3emur.routy.models.Utente

data class RegisterResponse(
    val token : String,
    val utente : Utente
)