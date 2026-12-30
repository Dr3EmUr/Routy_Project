package com.dr3emur.routy.httpclient.ApiModels

data class CreaItinerarioRequest(
    val destinazione : String,
    val paese : String,
    val longitudine : Double,
    val latitudine : Double,
    val raggioRicerca : Double,
    val numeroLuoghi : Int
) {
}
