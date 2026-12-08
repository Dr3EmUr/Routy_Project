package com.dr3emur.routy

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.dr3emur.routy.models.TemaApp

// Palette principale Routy + gradazioni armoniche di verde
val RoutyPetrolio = Color(0xFF2B4C50)        // Colore principale barra superiore e logo
val RoutyPetrolioScuro = Color(0xFF16282A)   // Petrolio profondo per tema scuro
val RoutyVerdeSalvia = Color(0xFF8DB66B)     // Accento strada e pillole attive
val RoutyVerdeMenta = Color(0xFFB5E48C)      // Accento luminoso per tema scuro
val RoutyVerdeBosco = Color(0xFF3E6B56)      // Verde bosco ricco per icone e bordi
val RoutyBarraChiara = Color(0xFFE0EFE8)     // Verde salvia-menta tenue per barra inferiore (Chiaro)
val RoutyBarraScura = Color(0xFF182A28)      // Verde abete scuro per barra inferiore (Scuro)
val RoutySfondo = Color(0xFFF3F8F5)          // Sfondo chiaro leggermente tonalizzato verde
val RoutySfondoScuro = Color(0xFF0F1918)     // Sfondo scuro profondo
val RoutySuperficie = Color(0xFFFFFFFF)
val RoutySuperficieScura = Color(0xFF182625)

private val RoutyLightColorScheme = lightColorScheme(
    primary = RoutyPetrolio,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E7E1),
    onPrimaryContainer = RoutyPetrolio,
    secondary = RoutyVerdeBosco,
    onSecondary = Color.White,
    secondaryContainer = RoutyBarraChiara,
    onSecondaryContainer = Color(0xFF183629),
    tertiary = RoutyVerdeSalvia,
    background = RoutySfondo,
    surface = RoutySuperficie,
    surfaceVariant = Color(0xFFE3EFE9),
    onBackground = Color(0xFF16201E),
    onSurface = Color(0xFF16201E),
    onSurfaceVariant = Color(0xFF425652)
)

private val RoutyDarkColorScheme = darkColorScheme(
    primary = RoutyVerdeMenta,
    onPrimary = Color(0xFF102A1E),
    primaryContainer = Color(0xFF24453E),
    onPrimaryContainer = Color(0xFFD6EFE6),
    secondary = RoutyVerdeSalvia,
    onSecondary = Color(0xFF132910),
    secondaryContainer = RoutyBarraScura,
    onSecondaryContainer = Color(0xFFD2E8DF),
    tertiary = RoutyVerdeMenta,
    background = RoutySfondoScuro,
    surface = RoutySuperficieScura,
    surfaceVariant = Color(0xFF203331),
    onBackground = Color(0xFFE2ECE9),
    onSurface = Color(0xFFE2ECE9),
    onSurfaceVariant = Color(0xFFA3B8B3)
)

@Composable
fun RoutyTheme(
    temaApp: TemaApp = TemaApp.SISTEMA,
    content: @Composable () -> Unit
) {
    val isDark = when (temaApp) {
        TemaApp.SISTEMA -> isSystemInDarkTheme()
        TemaApp.CHIARO -> false
        TemaApp.SCURO -> true
    }

    val colorScheme = if (isDark) RoutyDarkColorScheme else RoutyLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

/**
 * Sfondo decorativo con curve topografiche sinuose e sentiero tratteggiato
 * adattato automaticamente al tema chiaro o scuro.
 */
@Composable
fun RoutyWavyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == RoutySfondoScuro

    val gradientColors = if (isDark) {
        listOf(Color(0xFF132120), RoutySfondoScuro, Color(0xFF0C1413))
    } else {
        listOf(Color(0xFFF7FBF9), RoutySfondo, Color(0xFFE6F1EC))
    }

    val lineBaseColor = if (isDark) RoutyVerdeMenta else RoutyPetrolio
    val trailColor = if (isDark) RoutyVerdeMenta else RoutyVerdeSalvia

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = gradientColors))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(trailColor.copy(alpha = if (isDark) 0.08f else 0.11f), Color.Transparent),
                    center = Offset(w * 0.9f, h * 0.12f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.9f, h * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lineBaseColor.copy(alpha = 0.07f), Color.Transparent),
                    center = Offset(w * 0.1f, h * 0.88f),
                    radius = w * 0.7f
                ),
                radius = w * 0.7f,
                center = Offset(w * 0.1f, h * 0.88f)
            )

            val stileIsoipse = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            for (i in 0..2) {
                val offsetY = i * (h * 0.038f)
                val topCurve = Path().apply {
                    moveTo(-w * 0.1f, h * 0.06f + offsetY)
                    cubicTo(
                        w * 0.28f, h * 0.01f + offsetY,
                        w * 0.58f, h * 0.21f + offsetY,
                        w * 1.12f, h * 0.13f + offsetY
                    )
                }
                drawPath(
                    path = topCurve,
                    color = lineBaseColor.copy(alpha = 0.075f - (i * 0.012f)),
                    style = stileIsoipse
                )
            }

            val mainRoutePath = Path().apply {
                moveTo(w * 0.12f, -h * 0.03f)
                cubicTo(
                    w * 0.92f, h * 0.24f,
                    -w * 0.18f, h * 0.54f,
                    w * 0.82f, h * 0.78f
                )
                cubicTo(
                    w * 1.08f, h * 0.85f,
                    w * 0.45f, h * 0.96f,
                    w * 0.32f, h * 1.05f
                )
            }
            drawPath(
                path = mainRoutePath,
                color = trailColor.copy(alpha = 0.16f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            val dashedTrailPath = Path().apply {
                moveTo(w * 0.18f, -h * 0.03f)
                cubicTo(
                    w * 0.98f, h * 0.23f,
                    -w * 0.12f, h * 0.53f,
                    w * 0.88f, h * 0.77f
                )
                cubicTo(
                    w * 1.12f, h * 0.84f,
                    w * 0.52f, h * 0.95f,
                    w * 0.39f, h * 1.05f
                )
            }
            drawPath(
                path = dashedTrailPath,
                color = RoutyVerdeBosco.copy(alpha = if (isDark) 0.22f else 0.15f),
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 18f), 0f)
                )
            )

            for (i in 0..2) {
                val offsetY = i * (h * 0.035f)
                val bottomCurve = Path().apply {
                    moveTo(-w * 0.12f, h * 0.83f + offsetY)
                    cubicTo(
                        w * 0.35f, h * 0.74f + offsetY,
                        w * 0.68f, h * 0.94f + offsetY,
                        w * 1.12f, h * 0.86f + offsetY
                    )
                }
                drawPath(
                    path = bottomCurve,
                    color = lineBaseColor.copy(alpha = 0.07f - (i * 0.01f)),
                    style = stileIsoipse
                )
            }
        }

        content()
    }
}