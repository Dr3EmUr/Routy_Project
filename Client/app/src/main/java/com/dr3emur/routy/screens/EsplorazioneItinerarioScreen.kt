package com.dr3emur.routy.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Attractions
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Museum
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.IconButton
import com.dr3emur.routy.models.PuntoInteresse
import com.dr3emur.routy.models.Viaggio
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EsplorazioneItinerarioScreen(
    viaggio: Viaggio,
    onChiudiSchermata: () -> Unit,
    onAnnullaEsplorazione: () -> Unit,
    onApriFotocameraPoi: (PuntoInteresse) -> Unit
) {
    val punti = viaggio.puntiInteresse
    var poiSelezionato by remember(viaggio.id) {
        mutableStateOf(punti.firstOrNull())
    }
    var mostraConfermaAnnulla by remember { mutableStateOf(false) }

    // Coordinate iniziali (primo POI oppure centro della destinazione)
    val posizioneIniziale = remember(viaggio.id) {
        val primo = punti.firstOrNull()
        when {
            primo != null -> LatLng(primo.latitudine, primo.longitudine)
            viaggio.latitudine != null && viaggio.longitudine != null ->
                LatLng(viaggio.latitudine, viaggio.longitudine)
            else -> LatLng(41.1171, 16.8719)
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(posizioneIniziale, 14.2f)
    }

    // Anima la mappa ogni volta che l'utente seleziona un badge dalla lista
    LaunchedEffect(poiSelezionato) {
        poiSelezionato?.let { poi ->
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngZoom(
                    LatLng(poi.latitudine, poi.longitudine),
                    15.8f
                ),
                durationMs = 600
            )
        }
    }

    // Il tasto Indietro del telefono chiude solo la schermata: il viaggio resta in "In corso"
    BackHandler {
        onChiudiSchermata()
    }

    if (mostraConfermaAnnulla) {
        AlertDialog(
            onDismissRequest = { mostraConfermaAnnulla = false },
            title = {
                Text(
                    text = "Eliminare l'esplorazione?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "L'itinerario di ${viaggio.destinazione} verrà annullato e rimosso definitivamente anche dalla sezione \"In corso\"."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostraConfermaAnnulla = false
                        onAnnullaEsplorazione()
                    }
                ) {
                    Text(
                        text = "Sì, elimina",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { mostraConfermaAnnulla = false }) {
                    Text("Indietro")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onChiudiSchermata) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Torna indietro",
                                tint = Color.White
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = viaggio.destinazione,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${punti.size} punti di interesse",
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    },
                    actions = {
                        OutlinedButton(
                            onClick = { mostraConfermaAnnulla = true },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.75f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Annulla",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = _root_ide_package_.com.dr3emur.routy.RoutyPetrolio)
                )
                HorizontalDivider(thickness = 2.dp, color = _root_ide_package_.com.dr3emur.routy.RoutyVerdeSalvia.copy(alpha = 0.65f))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
        ) {
            // 1. SEZIONE SUPERIORE: MAPPA GOOGLE INTERATTIVA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.46f)
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    uiSettings = remember {
                        MapUiSettings(
                            zoomControlsEnabled = true,
                            compassEnabled = true,
                            mapToolbarEnabled = true
                        )
                    }
                ) {
                    // Linea che collega i punti nell'ordine dell'itinerario
                    if (punti.size > 1) {
                        Polyline(
                            points = punti.map { LatLng(it.latitudine, it.longitudine) },
                            color = _root_ide_package_.com.dr3emur.routy.RoutyPetrolio,
                            width = 8f
                        )
                    }

                    // Marker per ogni punto di interesse
                    punti.forEach { poi ->
                        val isSelezionato = poiSelezionato?.id == poi.id
                        Marker(
                            state = MarkerState(position = LatLng(poi.latitudine, poi.longitudine)),
                            title = "${poi.ordine}. ${poi.nome}",
                            snippet = poi.categoria,
                            icon = BitmapDescriptorFactory.defaultMarker(
                                if (isSelezionato) BitmapDescriptorFactory.HUE_AZURE
                                else BitmapDescriptorFactory.HUE_GREEN
                            ),
                            onClick = {
                                poiSelezionato = poi
                                false // Mostra comunque la nuvoletta del marker
                            }
                        )
                    }
                }

                // Pillola informativa sovrapposta in basso sulla mappa
                poiSelezionato?.let { attivo ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        border = BorderStroke(1.dp, _root_ide_package_.com.dr3emur.routy.RoutyPetrolio.copy(alpha = 0.45f)),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = _root_ide_package_.com.dr3emur.routy.RoutyPetrolio,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tappa ${attivo.ordine}: ${attivo.nome}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2. SEZIONE INFERIORE: LISTA STILE BADGE DEI PUNTI DI INTERESSE
            _root_ide_package_.com.dr3emur.routy.RoutyWavyBackground(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.54f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Punti di interesse",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tocca un badge per vederlo su mappa",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(punti, key = { it.id }) { poi ->
                            PuntoInteresseBadgeItem(
                                poi = poi,
                                isSelezionato = poiSelezionato?.id == poi.id,
                                onClick = { poiSelezionato = poi },
                                onScattaFotoClick = {
                                    poiSelezionato = poi
                                    onApriFotocameraPoi(poi)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PuntoInteresseBadgeItem(
    poi: PuntoInteresse,
    isSelezionato: Boolean,
    onClick: () -> Unit,
    onScattaFotoClick: () -> Unit
) {
    val (iconaCategoria, coloreCategoria) = remember(poi.categoria) {
        stileCategoriaPoi(poi.categoria)
    }

    val sfondoBadge = if (isSelezionato) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val bordoBadge = if (isSelezionato) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, com.dr3emur.routy.RoutyVerdeBosco.copy(alpha = 0.28f))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = sfondoBadge,
        border = bordoBadge,
        shadowElevation = if (isSelezionato) 4.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Distintivo numerico della tappa
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelezionato) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${poi.ordine}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isSelezionato) Color.White else MaterialTheme.colorScheme.primary
                )
            }

            // Corpo centrale del badge
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = coloreCategoria.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = iconaCategoria,
                                contentDescription = null,
                                tint = coloreCategoria,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = poi.categoria,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = coloreCategoria
                            )
                        }
                    }

                    if (poi.durataStimataMinuti != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${poi.durataStimataMinuti} min",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = poi.nome,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (poi.descrizione.isNotBlank()) {
                    Text(
                        text = poi.descrizione,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Pulsante fotocamera (o spunta verde se già convalidato) a destra del badge
            if (poi.convalidato) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF2D6A4F)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Tappa convalidata",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
            } else {
                Surface(
                    onClick = onScattaFotoClick,
                    shape = CircleShape,
                    color = if (isSelezionato) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    },
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Fotografa per convalidare tappa",
                        tint = if (isSelezionato) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
            }
        }
    }
}

private fun stileCategoriaPoi(categoria: String): Pair<ImageVector, Color> {
    return when (categoria.lowercase()) {
        "musei" -> Icons.Default.Museum to Color(0xFF6B4E71)
        "monumenti" -> Icons.Default.AccountBalance to Color(0xFF9A6B2F)
        "natura" -> Icons.Default.Park to Color(0xFF2D6A4F)
        "svago" -> Icons.Default.Attractions to Color(0xFFD97706)
        else -> Icons.Default.Explore to _root_ide_package_.com.dr3emur.routy.RoutyPetrolio
    }
}
