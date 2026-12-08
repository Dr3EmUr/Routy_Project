package com.dr3emur.routy.screens.questionario

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Attractions
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dr3emur.routy.models.ArchetipoViaggiatore
import com.dr3emur.routy.models.TemaApp
import com.dr3emur.routy.models.Utente
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun RisultatoArchetipoScreen(
    utente: Utente,
    temaSelezionato: TemaApp = TemaApp.SISTEMA,
    onIniziaEsplorazione: () -> Unit
) {
    val isDarkTheme = when (temaSelezionato) {
        TemaApp.CHIARO -> false
        TemaApp.SCURO -> true
        TemaApp.SISTEMA -> isSystemInDarkTheme()
    }

    val archetipo = utente.archetipo
    val tema = remember(archetipo) { ottieniTemaVisivoArchetipo(archetipo) }

    // Animazione morbida di comparsa
    val animazioneIngresso = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animazioneIngresso.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }

    val trattiOrdinati = remember(utente) {
        listOf(
            "Musei" to (utente.musei * 100).roundToInt(),
            "Monumenti" to (utente.monumenti * 100).roundToInt(),
            "Natura" to (utente.natura * 100).roundToInt(),
            "Svago" to (utente.svago * 100).roundToInt()
        ).sortedByDescending { it.second }
    }

    // Palette adattiva (Chiaro vs Scuro)
    val coloriSfondo = if (isDarkTheme) {
        listOf(Color(0xFF0B1D1D), Color(0xFF0E2424), Color(0xFF122C2C))
    } else {
        listOf(Color(0xFFF5F9F7), Color(0xFFEBF3EF), Color(0xFFE0ECE7))
    }
    val coloreCurvaTopografica = if (isDarkTheme) {
        Color(0xFF285250).copy(alpha = 0.35f)
    } else {
        Color(0xFF285250).copy(alpha = 0.14f)
    }
    val superficieCard = if (isDarkTheme) {
        Color(0xFF153232).copy(alpha = 0.9f)
    } else {
        Color.White.copy(alpha = 0.92f)
    }
    val oroAntico = if (isDarkTheme) Color(0xFFD8B878) else Color(0xFFC29640)
    val coloreAccento = if (isDarkTheme) Color(0xFF72C2A1) else Color(0xFF1B4D4B)
    val coloreTestoTitolo = if (isDarkTheme) Color(0xFFF3F6F4) else Color(0xFF0E2424)
    val coloreTestoDescrizione = if (isDarkTheme) Color(0xFFD8E4E0) else Color(0xFF2B4442)
    val coloreTestoIntestazione = if (isDarkTheme) Color(0xFFE6ECEA) else Color(0xFF14302E)
    val sfondoPulsanteChiudi = if (isDarkTheme) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF0E2424).copy(alpha = 0.06f)
    }
    val bordoPulsanteChiudi = if (isDarkTheme) {
        Color.White.copy(alpha = 0.18f)
    } else {
        Color(0xFF0E2424).copy(alpha = 0.15f)
    }
    val coloreContenutoPulsantePrincipale = if (isDarkTheme) Color(0xFF0B221D) else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = coloriSfondo))
    ) {
        // Linee topografiche di sfondo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            for (i in 0..5) {
                val offsetY = h * (0.18f + i * 0.14f)
                val path = Path().apply {
                    moveTo(0f, offsetY)
                    cubicTo(
                        w * 0.3f, offsetY - 45f,
                        w * 0.65f, offsetY + 55f,
                        w, offsetY - 20f
                    )
                }
                drawPath(path = path, color = coloreCurvaTopografica, style = Stroke(width = 2f))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barra superiore con pulsante chiusura e titolo
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onIniziaEsplorazione,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(sfondoPulsanteChiudi)
                        .border(1.dp, bordoPulsanteChiudi, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Chiudi",
                        tint = coloreTestoIntestazione,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "Il Tuo Archetipo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = coloreTestoIntestazione
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Medaglione illustrato a tema con bussole satelliti
            Box(
                modifier = Modifier
                    .scale(0.86f + 0.14f * animazioneIngresso.value)
                    .graphicsLayer { alpha = animazioneIngresso.value }
            ) {
                MedaglioneArchetipo(
                    archetipo = archetipo,
                    tema = tema,
                    coloreGhiera = oroAntico
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Nome Archetipo affiancato dalle icone a tema
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.graphicsLayer { alpha = animazioneIngresso.value }
            ) {
                Icon(
                    imageVector = tema.iconaLaterale,
                    contentDescription = null,
                    tint = coloreAccento,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = archetipo.titolo.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = coloreTestoTitolo,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = tema.iconaLaterale,
                    contentDescription = null,
                    tint = coloreAccento,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card descrizione abitudini di viaggio
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = animazioneIngresso.value },
                shape = RoundedCornerShape(16.dp),
                color = superficieCard,
                border = BorderStroke(1.dp, oroAntico.copy(alpha = 0.45f)),
                shadowElevation = if (isDarkTheme) 0.dp else 2.dp
            ) {
                Text(
                    text = archetipo.descrizioneAbitudini,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = coloreTestoDescrizione,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Sezione "I tuoi tratti:"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = animazioneIngresso.value },
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "I tuoi tratti:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = coloreTestoIntestazione
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    trattiOrdinati.forEachIndexed { index, (etichetta, percentuale) ->
                        val isDominante = index == 0
                        val sfondoPillola = when {
                            isDominante && isDarkTheme -> coloreAccento.copy(alpha = 0.22f)
                            isDominante && !isDarkTheme -> coloreAccento.copy(alpha = 0.14f)
                            isDarkTheme -> Color.White.copy(alpha = 0.08f)
                            else -> Color(0xFF0E2424).copy(alpha = 0.06f)
                        }
                        val bordoPillola = when {
                            isDominante && isDarkTheme -> coloreAccento.copy(alpha = 0.7f)
                            isDominante && !isDarkTheme -> coloreAccento.copy(alpha = 0.55f)
                            isDarkTheme -> Color.White.copy(alpha = 0.16f)
                            else -> Color(0xFF0E2424).copy(alpha = 0.14f)
                        }
                        val testoPillola = when {
                            isDominante && isDarkTheme -> Color(0xFFB7F0D6)
                            isDominante && !isDarkTheme -> Color(0xFF133B39)
                            isDarkTheme -> Color(0xFFCFDAD6)
                            else -> Color(0xFF385250)
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            color = sfondoPillola,
                            border = BorderStroke(width = 1.dp, color = bordoPillola)
                        ) {
                            Text(
                                text = "$etichetta $percentuale%",
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = if (isDominante) FontWeight.Bold else FontWeight.Medium,
                                color = testoPillola,
                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))

            // Pulsante principale di avvio
            Button(
                onClick = onIniziaEsplorazione,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = coloreAccento,
                    contentColor = coloreContenutoPulsantePrincipale
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "INIZIA L'ESPLORAZIONE",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, coloreContenutoPulsantePrincipale, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MedaglioneArchetipo(
    archetipo: ArchetipoViaggiatore,
    tema: TemaVisivoArchetipo,
    coloreGhiera: Color
) {
    Box(
        modifier = Modifier.size(244.dp),
        contentAlignment = Alignment.Center
    ) {
        // Cerchio illustrato principale
        Box(
            modifier = Modifier
                .size(224.dp)
                .clip(CircleShape)
                .border(3.dp, coloreGhiera, CircleShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Cielo sfumato a tema
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(tema.coloreCieloAlto, tema.coloreCieloBasso)
                    )
                )

                // Astro / bagliore di sfondo
                drawCircle(
                    color = tema.coloreAccento.copy(alpha = 0.25f),
                    radius = w * 0.26f,
                    center = Offset(w * 0.65f, h * 0.28f)
                )
                drawCircle(
                    color = Color(0xFFFFF5DC).copy(alpha = 0.85f),
                    radius = w * 0.065f,
                    center = Offset(w * 0.65f, h * 0.28f)
                )

                // Stelle / particelle discrete nel cielo
                val puntiLuce = listOf(
                    Offset(0.28f, 0.22f),
                    Offset(0.42f, 0.16f),
                    Offset(0.52f, 0.24f),
                    Offset(0.78f, 0.20f),
                    Offset(0.35f, 0.32f)
                )
                puntiLuce.forEach { pt ->
                    drawCircle(
                        color = Color.White.copy(alpha = 0.65f),
                        radius = 2.2f,
                        center = Offset(w * pt.x, h * pt.y)
                    )
                }

                // Scenografia specifica dell'archetipo
                disegnaScenografiaArchetipo(archetipo, tema)

                // Ghiera interna graduata stile astrolabio
                drawCircle(
                    color = coloreGhiera.copy(alpha = 0.55f),
                    radius = (w / 2f) - 10.dp.toPx(),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }

            // Emblema centrale sobrio
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-6).dp)
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0E2424).copy(alpha = 0.72f))
                    .border(1.5.dp, coloreGhiera.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tema.iconaCentrale,
                    contentDescription = null,
                    tint = coloreGhiera,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Bussola decorativa in alto a destra
        MiniBussolaDecorativa(
            coloreGhiera = coloreGhiera,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-6).dp, y = 10.dp)
                .size(48.dp)
        )

        // Bussola decorativa in basso a destra
        MiniBussolaDecorativa(
            coloreGhiera = coloreGhiera,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-6).dp, y = (-10).dp)
                .size(44.dp)
        )
    }
}

@Composable
private fun MiniBussolaDecorativa(
    coloreGhiera: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val raggio = size.minDimension / 2f
        val centro = Offset(size.width / 2f, size.height / 2f)

        drawCircle(color = Color(0xFF132929), radius = raggio, center = centro)
        drawCircle(
            color = coloreGhiera,
            radius = raggio - 1.5.dp.toPx(),
            center = centro,
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFF3EAD8),
            radius = raggio * 0.72f,
            center = centro
        )

        // Rosa dei venti a 8 punte
        for (i in 0 until 8) {
            val angolo = i * 45f
            val lunghezza = if (i % 2 == 0) raggio * 0.64f else raggio * 0.40f
            rotate(degrees = angolo, pivot = centro) {
                val punta = Path().apply {
                    moveTo(centro.x, centro.y - lunghezza)
                    lineTo(centro.x + raggio * 0.13f, centro.y)
                    lineTo(centro.x - raggio * 0.13f, centro.y)
                    close()
                }
                drawPath(
                    path = punta,
                    color = if (i % 2 == 0) Color(0xFF1A3636) else coloreGhiera
                )
            }
        }
        drawCircle(color = coloreGhiera, radius = raggio * 0.12f, center = centro)
    }
}

private fun DrawScope.disegnaScenografiaArchetipo(
    archetipo: ArchetipoViaggiatore,
    tema: TemaVisivoArchetipo
) {
    val w = size.width
    val h = size.height

    when (archetipo) {
        ArchetipoViaggiatore.ANIMA_VERDE -> {
            // Catena montuosa + bosco di conifere
            val montagne = Path().apply {
                moveTo(0f, h * 0.72f)
                lineTo(w * 0.24f, h * 0.48f)
                lineTo(w * 0.45f, h * 0.64f)
                lineTo(w * 0.70f, h * 0.44f)
                lineTo(w, h * 0.70f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(montagne, color = tema.coloreSagoma.copy(alpha = 0.75f))

            val collina = Path().apply {
                moveTo(0f, h * 0.76f)
                quadraticTo(w * 0.5f, h * 0.64f, w, h * 0.78f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(collina, color = tema.coloreSagoma)
        }

        ArchetipoViaggiatore.CACCIATORE_ARTE -> {
            // Archi di galleria e fascio di luce museale
            drawRect(
                color = tema.coloreSagoma,
                topLeft = Offset(0f, h * 0.74f),
                size = Size(w, h * 0.26f)
            )
            val colonne = listOf(0.22f, 0.40f, 0.60f, 0.78f)
            colonne.forEach { xRatio ->
                drawRect(
                    color = tema.coloreSagoma.copy(alpha = 0.85f),
                    topLeft = Offset(w * xRatio - 8f, h * 0.44f),
                    size = Size(16f, h * 0.32f)
                )
            }
            // Frontone classico
            val timpano = Path().apply {
                moveTo(w * 0.14f, h * 0.44f)
                lineTo(w * 0.50f, h * 0.30f)
                lineTo(w * 0.86f, h * 0.44f)
                close()
            }
            drawPath(timpano, color = tema.coloreSagoma)
        }

        ArchetipoViaggiatore.CULTORE_PATRIMONIO -> {
            // Profilo di castello con merlature e torre
            val mura = Path().apply {
                moveTo(0f, h * 0.72f)
                lineTo(w * 0.22f, h * 0.72f)
                lineTo(w * 0.22f, h * 0.52f)
                lineTo(w * 0.36f, h * 0.52f)
                lineTo(w * 0.36f, h * 0.62f)
                lineTo(w * 0.62f, h * 0.62f)
                lineTo(w * 0.62f, h * 0.46f)
                lineTo(w * 0.78f, h * 0.46f)
                lineTo(w * 0.78f, h * 0.72f)
                lineTo(w, h * 0.72f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(mura, color = tema.coloreSagoma)
        }

        ArchetipoViaggiatore.CERCATORE_ESPERIENZE -> {
            // Ruota panoramica stilizzata + profilo urbano
            val centroRuota = Offset(w * 0.5f, h * 0.56f)
            val raggioRuota = w * 0.22f
            drawCircle(
                color = tema.coloreAccento.copy(alpha = 0.7f),
                radius = raggioRuota,
                center = centroRuota,
                style = Stroke(width = 3f)
            )
            for (i in 0 until 8) {
                val rad = (i * 45.0) * PI / 180.0
                drawLine(
                    color = tema.coloreAccento.copy(alpha = 0.5f),
                    start = centroRuota,
                    end = Offset(
                        centroRuota.x + (cos(rad) * raggioRuota).toFloat(),
                        centroRuota.y + (sin(rad) * raggioRuota).toFloat()
                    ),
                    strokeWidth = 2f
                )
            }
            drawRect(
                color = tema.coloreSagoma,
                topLeft = Offset(0f, h * 0.74f),
                size = Size(w, h * 0.26f)
            )
        }

        ArchetipoViaggiatore.UMANISTA -> {
            // Cupola rinascimentale + profilo storico
            drawArc(
                color = tema.coloreSagoma.copy(alpha = 0.85f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.25f, h * 0.38f),
                size = Size(w * 0.50f, h * 0.42f)
            )
            drawRect(
                color = tema.coloreSagoma,
                topLeft = Offset(0f, h * 0.72f),
                size = Size(w, h * 0.28f)
            )
        }

        ArchetipoViaggiatore.SPIRITO_LIBERO -> {
            // Onde costiere e promontorio
            val promontorio = Path().apply {
                moveTo(0f, h * 0.62f)
                quadraticTo(w * 0.35f, h * 0.54f, w * 0.58f, h * 0.72f)
                lineTo(0f, h * 0.72f)
                close()
            }
            drawPath(promontorio, color = tema.coloreSagoma.copy(alpha = 0.8f))

            drawRect(
                color = tema.coloreSagoma,
                topLeft = Offset(0f, h * 0.72f),
                size = Size(w, h * 0.28f)
            )
            drawLine(
                color = tema.coloreAccento.copy(alpha = 0.6f),
                start = Offset(w * 0.18f, h * 0.80f),
                end = Offset(w * 0.82f, h * 0.80f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }

        ArchetipoViaggiatore.GIRAMONDO -> {
            // Meridiani e paralleli cartografici + orizzonte
            drawCircle(
                color = tema.coloreAccento.copy(alpha = 0.35f),
                radius = w * 0.30f,
                center = Offset(w * 0.5f, h * 0.55f),
                style = Stroke(width = 2f)
            )
            drawOval(
                color = tema.coloreAccento.copy(alpha = 0.35f),
                topLeft = Offset(w * 0.35f, h * 0.25f),
                size = Size(w * 0.30f, h * 0.60f),
                style = Stroke(width = 2f)
            )
            drawRect(
                color = tema.coloreSagoma,
                topLeft = Offset(0f, h * 0.74f),
                size = Size(w, h * 0.26f)
            )
        }
    }
}

private fun ottieniTemaVisivoArchetipo(archetipo: ArchetipoViaggiatore): TemaVisivoArchetipo {
    return when (archetipo) {
        ArchetipoViaggiatore.CACCIATORE_ARTE -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF1D243B),
            coloreCieloBasso = Color(0xFF6B4E71),
            coloreAccento = Color(0xFFE8B86D),
            coloreSagoma = Color(0xFF141829),
            iconaCentrale = Icons.Default.Palette,
            iconaLaterale = Icons.Default.Palette
        )
        ArchetipoViaggiatore.CULTORE_PATRIMONIO -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF2B2118),
            coloreCieloBasso = Color(0xFF8C6239),
            coloreAccento = Color(0xFFE6C280),
            coloreSagoma = Color(0xFF1C140D),
            iconaCentrale = Icons.Default.AccountBalance,
            iconaLaterale = Icons.Default.AccountBalance
        )
        ArchetipoViaggiatore.ANIMA_VERDE -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF16322E),
            coloreCieloBasso = Color(0xFFC89B54),
            coloreAccento = Color(0xFF88D498),
            coloreSagoma = Color(0xFF112922),
            iconaCentrale = Icons.Default.Park,
            iconaLaterale = Icons.Default.Park
        )
        ArchetipoViaggiatore.CERCATORE_ESPERIENZE -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF142E3D),
            coloreCieloBasso = Color(0xFF2E7D8C),
            coloreAccento = Color(0xFFF4A261),
            coloreSagoma = Color(0xFF0E202B),
            iconaCentrale = Icons.Default.Attractions,
            iconaLaterale = Icons.Default.Attractions
        )
        ArchetipoViaggiatore.UMANISTA -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF23253A),
            coloreCieloBasso = Color(0xFF7D5A50),
            coloreAccento = Color(0xFFE5C185),
            coloreSagoma = Color(0xFF171826),
            iconaCentrale = Icons.Default.AutoStories,
            iconaLaterale = Icons.Default.AutoStories
        )
        ArchetipoViaggiatore.SPIRITO_LIBERO -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF133A3E),
            coloreCieloBasso = Color(0xFFD48C46),
            coloreAccento = Color(0xFF7BDFF2),
            coloreSagoma = Color(0xFF0E292C),
            iconaCentrale = Icons.Default.WbSunny,
            iconaLaterale = Icons.Default.WbSunny
        )
        ArchetipoViaggiatore.GIRAMONDO -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF132A2E),
            coloreCieloBasso = Color(0xFF3E6B6B),
            coloreAccento = Color(0xFFD8B878),
            coloreSagoma = Color(0xFF0D1D20),
            iconaCentrale = Icons.Default.Public,
            iconaLaterale = Icons.Default.Public
        )
    }
}

private data class TemaVisivoArchetipo(
    val coloreCieloAlto: Color,
    val coloreCieloBasso: Color,
    val coloreAccento: Color,
    val coloreSagoma: Color,
    val iconaCentrale: ImageVector,
    val iconaLaterale: ImageVector
)