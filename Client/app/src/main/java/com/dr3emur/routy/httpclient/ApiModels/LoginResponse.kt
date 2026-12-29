package com.dr3emur.routy.httpclient.ApiModels

import com.dr3emur.routy.models.BadgeUserData
import com.dr3emur.routy.models.Utente

data class LoginResponse(
    val token : String,
    val utente : Utente,
    val badgeUserData : BadgeUserData
)