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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dr3emur.routy.RoutyPetrolio
import com.dr3emur.routy.RoutyVerdeBosco
import com.dr3emur.routy.RoutyWavyBackground
import com.dr3emur.routy.models.CategoriaViaggio
import com.dr3emur.routy.models.RoutyViewModel
import com.dr3emur.routy.models.Viaggio
import androidx.compose.material.icons.filled.Bolt
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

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
    viewModel.sincronizzaViaggi()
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
                                text = when (categoriaSelezionata) {
                                    CategoriaViaggio.LISTA_DESIDERI -> "Nessuna meta nella lista desideri"
                                    CategoriaViaggio.CRONOLOGIA -> "Nessun viaggio in cronologia"
                                    else -> "Nessun viaggio in corso"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (categoriaSelezionata) {
                                    CategoriaViaggio.LISTA_DESIDERI ->
                                        "Cerca una destinazione e premi la stella per salvarla qui con il numero di tappe scelto."
                                    CategoriaViaggio.CRONOLOGIA ->
                                        "Qui compariranno gli itinerari completati o quelli in cui hai convalidato almeno una tappa."
                                    else ->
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
                                        viewModel.viewModelScope.launch {
                                            viewModel.rimuoviDaListaDesideri(viaggio)
                                        }
                                    },
                                    onEsplora = {
                                        viewModel.viewModelScope.launch {
                                            avviaEsplorazioneVersoServer(
                                                viewModel = viewModel,
                                                scope = scope,
                                                destinazione = viaggio.destinazione,
                                                numeroTappe = viaggio.numTappeListaDesideri,
                                                latitudine = viaggio.latitudine,
                                                longitudine = viaggio.longitudine,
                                                placeId = viaggio.placeId
                                            )

                                            viewModel.rimuoviDaListaDesideri(viaggio)
                                        }

                                    }
                                )
                            } else {
                                val isInCorso = viaggio.categoria == CategoriaViaggio.IN_CORSO
                                val isCronologia = viaggio.categoria == CategoriaViaggio.CRONOLOGIA
                                val convalidati = viaggio.puntiDiInteresse.count { it.convalidato }
                                val totale = viaggio.puntiDiInteresse.size.takeIf { it > 0 } ?: viaggio.tappePreviste
                                val completatoAl100 = isCronologia && totale > 0 && convalidati == totale

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.apriEsplorazione(viaggio) },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(
                                        width = 1.5.dp,
                                        color = when {
                                            completatoAl100 -> Color(0xFF2D6A4F).copy(alpha = 0.65f)
                                            isInCorso -> RoutyPetrolio.copy(alpha = 0.55f)
                                            else -> RoutyVerdeBosco.copy(alpha = 0.35f)
                                        }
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
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (completatoAl100) {
                                                    Color(0xFF2D6A4F).copy(alpha = 0.14f)
                                                } else {
                                                    RoutyPetrolio.copy(alpha = 0.14f)
                                                }
                                            ) {
                                                Text(
                                                    text = if (isInCorso) "Apri mappa e tappe" else "Vedi riepilogo",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (completatoAl100) Color(0xFF2D6A4F) else RoutyPetrolio,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = "${viaggio.paese} • ${viaggio.periodo}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Riquadro tappe convalidate
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (completatoAl100) {
                                                    Color(0xFF2D6A4F).copy(alpha = 0.16f)
                                                } else {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(
                                                        horizontal = 10.dp,
                                                        vertical = 4.dp
                                                    ),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    if (isCronologia) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = null,
                                                            tint = if (completatoAl100) Color(
                                                                0xFF2D6A4F
                                                            ) else MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                    }
                                                    Text(
                                                        text = "$convalidati / $totale tappe convalidate",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (completatoAl100) Color(
                                                            0xFF2D6A4F
                                                        )
                                                        else MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                            }

                                            // Riquadro punti EXP guadagnati dal viaggio (visibile solo se > 0)
                                            if (viaggio.expGuadagnati > 0) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        Color(0xFFD97706).copy(alpha = 0.45f)
                                                    )
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(
                                                            horizontal = 10.dp,
                                                            vertical = 4.dp
                                                        ),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Bolt,
                                                            contentDescription = null,
                                                            tint = Color(0xFFD97706),
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(2.dp))
                                                        Text(
                                                            text = "+${viaggio.expGuadagnati} EXP",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Color(0xFFB45309)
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

                IconButton(onClick = onRimuoviDesiderio) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rimuovi dalla lista desideri",
                        tint = Color(0xFFD4A017),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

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
                    text = "Esplora ${viaggio.destinazione} (${viaggio.numTappeListaDesideri} tappe)",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}