package com.dr3emur.routy

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Palette estratta dal logo Routy
val RoutyPetrolio = Color(0xFF2B4C50)      // Colore principale lente e scritta "routy"
val RoutyVerdeSalvia = Color(0xFF8DB66B)   // Strada nella lettera R
val RoutyVerdeBosco = Color(0xFF4E7B64)    // Accento percorso
val RoutySfondo = Color(0xFFF4F7F6)        // Sfondo neutro chiaro
val RoutySuperficie = Color(0xFFFFFFFF)

private val RoutyColorScheme = lightColorScheme(
    primary = RoutyPetrolio,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E6E8),
    onPrimaryContainer = RoutyPetrolio,
    secondary = RoutyVerdeSalvia,
    onSecondary = Color(0xFF1A2E12),
    secondaryContainer = Color(0xFFE3F1D6),
    onSecondaryContainer = Color(0xFF1E3514),
    tertiary = RoutyVerdeBosco,
    background = RoutySfondo,
    surface = RoutySuperficie,
    onBackground = Color(0xFF191C1C),
    onSurface = Color(0xFF191C1C)
)

@Composable
fun RoutyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RoutyColorScheme,
        content = content
    )
}