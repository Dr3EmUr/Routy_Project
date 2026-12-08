package com.dr3emur.routy.httpclient.ApiModels

import android.R

data class LoginRequest(
    val username : String,
    val password : String,
    val email : String
)
