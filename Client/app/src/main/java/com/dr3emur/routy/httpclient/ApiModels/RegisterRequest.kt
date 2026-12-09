package com.dr3emur.routy.httpclient.ApiModels

import com.dr3emur.routy.models.Utente

data class RegisterRequest(
    val utente: Utente
)