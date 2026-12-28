package com.dr3emur.routy.httpclient.ApiModels

import com.dr3emur.routy.models.BadgeUserData

data class ValidazioneAiResponse(
    val valido: Boolean,
    val xpGuadagnati: Int,
    val badgeUserData: BadgeUserData

)