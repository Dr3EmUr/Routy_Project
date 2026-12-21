package com.dr3emur.routy.models

import com.google.android.gms.maps.model.LatLngBounds
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class AreaRicercaNearby(
    val centerLat: Double,
    val centerLng: Double,
    val radiusMetri: Double
)

/**
 * Calcola la distanza in metri tra due coordinate (formula di Haversine).
 */
fun distanzaMetri(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val raggioTerraMetri = 6_371_000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)

    val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2).pow(2)

    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return raggioTerraMetri * c
}

/**
 * Calcola centro e raggio in metri partendo dagli angoli SW (low) e NE (high) del viewport.
 */
fun calcolaAreaDaViewport(
    latSw: Double,
    lngSw: Double,
    latNe: Double,
    lngNe: Double,
    types: List<String> = emptyList(),
    minMetri: Double = 1000.0,
    maxMetri: Double = 15000.0
): AreaRicercaNearby {
    val centerLat = (latSw + latNe) / 2.0
    val centerLng = (lngSw + lngNe) / 2.0

    val larghezza = distanzaMetri(centerLat, lngSw, centerLat, lngNe)
    val altezza = distanzaMetri(latSw, centerLng, latNe, centerLng)

    val raggioBase = (larghezza + altezza) / 4.0
    val isQuartiere = types.any { it == "neighborhood" || it == "sublocality" }
    val tettoMassimo = (if (isQuartiere) 2000.0 else maxMetri).coerceAtMost(50000.0)

    return AreaRicercaNearby(
        centerLat = centerLat,
        centerLng = centerLng,
        radiusMetri = raggioBase.coerceIn(minMetri, tettoMassimo) * 1.3
    )
}

/**
 * Overload comodo se hai già un LatLngBounds (es. place.viewport dell'SDK Google Places).
 */
fun calcolaAreaDaViewport(
    viewport: LatLngBounds,
    types: List<String> = emptyList(),
    minMetri: Double = 1000.0,
    maxMetri: Double = 15000.0
): AreaRicercaNearby = calcolaAreaDaViewport(
    latSw = viewport.southwest.latitude,
    lngSw = viewport.southwest.longitude,
    latNe = viewport.northeast.latitude,
    lngNe = viewport.northeast.longitude,
    types = types,
    minMetri = minMetri,
    maxMetri = maxMetri
)
