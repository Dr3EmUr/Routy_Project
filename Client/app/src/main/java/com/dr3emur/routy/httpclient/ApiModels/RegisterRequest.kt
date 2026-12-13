package com.dr3emur.routy.httpclient.ApiModels

data class RegisterRequest(

    val username: String,
    val email: String,
    val password: String?,
    val nome: String,
    val cognome: String,
    val dataDiNascita: String
)
