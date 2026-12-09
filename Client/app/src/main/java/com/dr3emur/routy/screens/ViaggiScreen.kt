package com.dr3emur.routy.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dr3emur.routy.models.CategoriaViaggio
import com.dr3emur.routy.RoutyPetrolio
import com.dr3emur.routy.RoutyVerdeBosco
import com.dr3emur.routy.models.RoutyViewModel
import com.dr3emur.routy.RoutyWavyBackground
import com.dr3emur.routy.models.Viaggio
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.rememberCoroutineScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViaggiScreen(
    viewModel: RoutyViewModel,
    onNuovoViaggio: () -> Unit = {}
) {
    var categoriaSelezionata by remember { mutableStateOf(CategoriaViaggio.IN_CORSO) }

    val categorie = listOf(
        CategoriaViaggio.IN_CORSO to "In corso",
        CategoriaViaggio.CRONOLOGIA to "Cronologia",
        CategoriaViaggio.LISTA_DESIDERI to "Lista desideri"
    )

    val viaggiFiltrati = viewModel.listaViaggi.filter { it.categoria == categoriaSelezionata }
    val conteggioDesideri = viewModel.listaViaggi.count { it.categoria == CategoriaViaggio.LISTA_DESIDERI }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "I Miei Viaggi",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RoutyPetrolio)
            )
        }
    ) { padding ->
        RoutyWavyBackground(modifier = Modifier.padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Selettore schede: In corso / Cronologia / Lista desideri
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categorie.forEach { (categoria, etichetta) ->
                        val selezionata = categoriaSelezionata == categoria
                        val titoloTab = if (categoria == CategoriaViaggio.LISTA_DESIDERI && conteggioDesideri > 0) {
                            "$etichetta ($conteggioDesideri)"
                        } else {
                            etichetta
                        }

                        FilterChip(
                            selected = selezionata,
                            onClick = { categoriaSelezionata = categoria },
                            label = {
                                Text(
                                    text = titoloTab,
                                    maxLines = 1,
                                    softWrap = false,
                                    fontWeight = if (selezionata) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (viaggiFiltrati.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (categoriaSelezionata == CategoriaViaggio.LISTA_DESIDERI) {
                                    Icons.Default.StarBorder
                                } else {
                                    Icons.Default.Explore
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (categoriaSelezionata == CategoriaViaggio.LISTA_DESIDERI) {
                                    "Nessuna meta nella lista desideri"
                                } else {
                                    "Nessun viaggio in questa sezione"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (categoriaSelezionata == CategoriaViaggio.LISTA_DESIDERI) {
                                    "Cerca una destinazione e premi la stella per salvarla qui con il numero di tappe scelto."
                                } else {
                                    "Inizia una nuova esplorazione per popolare i tuoi itinerari."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(viaggiFiltrati, key = { it.id }) { viaggio ->
                            if (viaggio.categoria == CategoriaViaggio.LISTA_DESIDERI) {
                                WishlistViaggioCard(
                                    viaggio = viaggio,
                                    onRimuoviDesiderio = {
                                        viewModel.rimuoviDaListaDesideri(viaggio.id)
                                    },
                                    onEsplora = {
                                        avviaEsplorazioneVersoServer(
                                            viewModel = viewModel,
                                            scope = scope,
                                            destinazione = viaggio.destinazione,
                                            numeroTappe = viaggio.tappePreviste,
                                            latitudine = viaggio.latitudine,
                                            longitudine = viaggio.longitudine,
                                            placeId = viaggio.placeId
                                        )
                                    }
                                )
                            } else {
                                val isInCorso = viaggio.categoria == CategoriaViaggio.IN_CORSO
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (isInCorso) {
                                                Modifier.clickable { viewModel.apriEsplorazione(viaggio) }
                                            } else {
                                                Modifier
                                            }
                                        ),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(
                                        width = if (isInCorso) 1.5.dp else 1.dp,
                                        color = if (isInCorso) RoutyPetrolio.copy(alpha = 0.55f)
                                        else RoutyVerdeBosco.copy(alpha = 0.25f)
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = viaggio.destinazione,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (isInCorso) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = RoutyPetrolio.copy(alpha = 0.14f)
                                                ) {
                                                    Text(
                                                        text = "Apri mappa e tappe",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = RoutyPetrolio,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${viaggio.paese} • ${viaggio.periodo}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "${viaggio.tappePreviste} punti di interesse",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun WishlistViaggioCard(
    viaggio: Viaggio,
    onRimuoviDesiderio: () -> Unit,
    onEsplora: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = viaggio.destinazione,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = viaggio.paese,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${viaggio.tappePreviste} punti di interesse",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Stella piena: premendola si rimuove la tappa dalla Lista Desideri
                IconButton(onClick = onRimuoviDesiderio) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rimuovi dalla lista desideri",
                        tint = Color(0xFFD4A017),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Stesso pulsante di avvio esplorazione presente nella schermata di ricerca
            Button(
                onClick = onEsplora,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Default.Explore, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Esplora ${viaggio.destinazione} (${viaggio.tappePreviste} tappe)",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}