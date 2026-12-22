package com.dr3emur.routy.screens.questionario

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import com.dr3emur.routy.DomandaProfilazione
import com.dr3emur.routy.MotoreProfilazioneRouty
import com.dr3emur.routy.RoutyPetrolio
import com.dr3emur.routy.RoutyVerdeBosco
import com.dr3emur.routy.RoutyVerdeSalvia
import com.dr3emur.routy.models.RoutyViewModel
import com.dr3emur.routy.RoutyWavyBackground
import com.dr3emur.routy.httpclient.ApiModels.ModificaArchetipoRequest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionarioScreen(
    viewModel: RoutyViewModel,
    onQuizCompleted: () -> Unit
) {
    val totaleDomande = MotoreProfilazioneRouty.TOTALE_DOMANDE_QUESTIONARIO

    // Sequenza dinamica delle domande (le prime 10 fisse + 2 calcolate in base alle risposte)
    val sequenzaDomande = remember {
        mutableStateListOf<DomandaProfilazione>().apply {
            addAll(MotoreProfilazioneRouty.domandeBase)
        }
    }
    var indiceCorrente by remember { mutableIntStateOf(0) }
    var risposteDate by remember { mutableStateOf(emptyMap<Int, Int>()) }

    var mostraSchermataArchetipo by remember { mutableStateOf(false) }
    val utenteAggiornato = viewModel.utenteCorrente

    if (mostraSchermataArchetipo && utenteAggiornato != null) {
        RisultatoArchetipoScreen(
            utente = utenteAggiornato,
            temaSelezionato = viewModel.temaSelezionato,
            onIniziaEsplorazione = onQuizCompleted
        )
        return
    }

    val domandaAttuale = sequenzaDomande.getOrNull(indiceCorrente) ?: return
    val rispostaSelezionata = risposteDate[domandaAttuale.id]
    val progresso = ((indiceCorrente + 1).toFloat() / totaleDomande.toFloat()).coerceIn(0f, 1f)

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Profilo Viaggiatore",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        if (indiceCorrente > 0) {
                            IconButton(onClick = { indiceCorrente-- }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Domanda precedente",
                                    tint = Color.White
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = RoutyPetrolio)
                )
                HorizontalDivider(thickness = 2.dp, color = RoutyVerdeSalvia.copy(alpha = 0.65f))
            }
        }
    ) { padding ->
        RoutyWavyBackground(modifier = Modifier.padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Intestazione avanzamento e indicatore approfondimento dinamico
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Domanda ${indiceCorrente + 1} di $totaleDomande",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (domandaAttuale.isApprofondimento) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "Approfondimento su misura",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progresso },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = RoutyVerdeSalvia,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                // Card domanda
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = domandaAttuale.testoDomanda,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                // Le 4 opzioni di risposta
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    domandaAttuale.opzioni.forEachIndexed { indiceOpzione, opzione ->
                        val selezionata = rispostaSelezionata == indiceOpzione

                        Surface(
                            onClick = {
                                val nuoveRisposte = risposteDate.toMutableMap().apply {
                                    put(domandaAttuale.id, indiceOpzione)
                                }
                                risposteDate = nuoveRisposte

                                // Se l'utente cambia una delle prime 10 risposte dopo essere tornato indietro,
                                // ricalcola le 2 domande di approfondimento al passaggio dalla 10ª
                                if (indiceCorrente == MotoreProfilazioneRouty.domandeBase.lastIndex) {
                                    val risposteBase = nuoveRisposte.filterKeys { it <= 10 }
                                    val domandeExtra = MotoreProfilazioneRouty.selezionaDomandeApprofondimento(risposteBase)
                                    while (sequenzaDomande.size > MotoreProfilazioneRouty.domandeBase.size) {
                                        sequenzaDomande.removeAt(sequenzaDomande.lastIndex)
                                    }
                                    sequenzaDomande.addAll(domandeExtra)
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selezionata) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (selezionata) 2.dp else 1.dp,
                                color = if (selezionata) RoutyVerdeBosco else RoutyVerdeBosco.copy(alpha = 0.25f)
                            ),
                            shadowElevation = if (selezionata) 3.dp else 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selezionata,
                                    onClick = null
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = opzione.testo,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selezionata) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selezionata) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Pulsante Avanti / Completa
                val isUltimaDomanda = indiceCorrente == totaleDomande - 1
                var canSubmit = true
                Button(
                    onClick = {
                        if (!canSubmit)
                            return@Button;

                        if (!isUltimaDomanda) {
                            indiceCorrente++
                        } else {
                            val attributiCalcolati = MotoreProfilazioneRouty.calcolaAttributiDaRisposte(risposteDate)
                            viewModel.salvaRisposteQuestionario(risposteDate)
                            viewModel.viewModelScope.launch {
                                try {
                                    canSubmit = false
                                    viewModel.routyClient.modificaArchetipo(ModificaArchetipoRequest(
                                        musei = attributiCalcolati.musei,
                                        monumenti = attributiCalcolati.monumenti,
                                        natura = attributiCalcolati.natura,
                                        svago = attributiCalcolati.svago,
                                    ))
                                    mostraSchermataArchetipo = true
                                } catch(ex : Exception)
                                {
                                    Log.w("ModificaArchetipoRequest", "C'è stato un errore nel salvare l'archetipo:")
                                    Log.w("ModificaArchetipoRequest",ex.message.toString())
                                    // TODO: Mostrare all'utente l'errore qui
                                    indiceCorrente = 0
                                }
                                finally {
                                    canSubmit = true
                                }


                            }

                        }
                    },
                    enabled = rispostaSelezionata != null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = if (isUltimaDomanda) "Scopri il tuo Archetipo" else "Continua",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}