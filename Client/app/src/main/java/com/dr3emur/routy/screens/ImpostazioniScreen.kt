package com.dr3emur.routy.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dr3emur.routy.RoutyPetrolio
import com.dr3emur.routy.RoutyVerdeBosco
import com.dr3emur.routy.RoutyVerdeSalvia
import com.dr3emur.routy.models.RoutyViewModel
import com.dr3emur.routy.RoutyWavyBackground
import com.dr3emur.routy.models.StileMappa
import com.dr3emur.routy.models.TemaApp
import com.dr3emur.routy.models.UnitaMisura
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImpostazioniScreen(
    viewModel: RoutyViewModel,
    onBack: () -> Unit,
    onRepeatQuiz: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val temaCorrente = viewModel.temaSelezionato
    val raggioKm = viewModel.raggioRandomoutyKm
    val unitaCorrente = viewModel.unitaMisura
    val stileMappaCorrente = viewModel.stileMappa

    var mostraDialogoPrivacy by remember { mutableStateOf(false) }
    var mostraDialogoTermini by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Impostazioni",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Indietro",
                                tint = Color.White
                            )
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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. SEZIONE: ASPETTO E TEMA
                TitoloSezioneImpostazioni("Aspetto e Tema")
                CardImpostazioni {
                    TemaApp.entries.forEachIndexed { index, opzioneTema ->
                        val selezionato = temaCorrente == opzioneTema
                        val iconaTema: ImageVector = when (opzioneTema) {
                            TemaApp.SISTEMA -> Icons.Default.BrightnessAuto
                            TemaApp.CHIARO -> Icons.Default.LightMode
                            TemaApp.SCURO -> Icons.Default.DarkMode
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selezionato) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    else Color.Transparent
                                )
                                .clickable { viewModel.cambiaTema(opzioneTema) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = iconaTema,
                                contentDescription = null,
                                tint = if (selezionato) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = opzioneTema.titolo,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (selezionato) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = opzioneTema.descrizione,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            RadioButton(
                                selected = selezionato,
                                onClick = { viewModel.cambiaTema(opzioneTema) }
                            )
                        }

                        if (index < TemaApp.entries.lastIndex) {
                            DivisoreCard()
                        }
                    }
                }

                // 2. SEZIONE: PREFERENZE DI ESPLORAZIONE
                TitoloSezioneImpostazioni("Preferenze di Esplorazione")
                CardImpostazioni {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onRepeatQuiz() }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ripeti il questionario preferenze",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Ricalibra le 10 domande per aggiornare i suggerimenti",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    DivisoreCard()

                    val stepsDistanza = viewModel.stepDistanzaRandomouty
                    val indiceSelezionato = remember(raggioKm) {
                        val idx = stepsDistanza.indexOf(raggioKm)
                        if (idx >= 0) idx else stepsDistanza.indexOf(25f)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Distanza ricerca R(andom)outy",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Raggio massimo per le destinazioni casuali",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                modifier = Modifier.width(96.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = viewModel.formattaRaggioRandomouty(),
                                        maxLines = 1,
                                        softWrap = false,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFeatureSettings = "tnum"
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Slider(
                            value = indiceSelezionato.toFloat(),
                            onValueChange = { posizione ->
                                val nuovoIndice = posizione.roundToInt().coerceIn(0, stepsDistanza.lastIndex)
                                viewModel.cambiaRaggioRandomouty(nuovoRaggioKm = stepsDistanza[nuovoIndice])
                            },
                            valueRange = 0f..stepsDistanza.lastIndex.toFloat(),
                            steps = stepsDistanza.size - 2
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = viewModel.formattaDistanza(distanzaKm = stepsDistanza.first()),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Illimitato",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 3. SEZIONE: MAPPA E NAVIGAZIONE
                TitoloSezioneImpostazioni("Mappa e Navigazione")
                CardImpostazioni {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = "Stile mappa predefinito",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StileMappa.entries.forEach { stile ->
                                FilterChip(
                                    selected = stileMappaCorrente == stile,
                                    onClick = { viewModel.cambiaStileMappa(stile) },
                                    label = { Text(stile.titolo) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    DivisoreCard()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Straighten,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = "Unità di misura",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            UnitaMisura.entries.forEach { unita ->
                                FilterChip(
                                    selected = unitaCorrente == unita,
                                    onClick = { viewModel.cambiaUnitaMisura(unita) },
                                    label = { Text(unita.titolo) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 4. SEZIONE: PERMESSI E INFORMAZIONI
                TitoloSezioneImpostazioni("Permessi e Informazioni")
                CardImpostazioni {
                    RigaImpostazioneCliccabile(
                        icona = Icons.Default.AdminPanelSettings,
                        titolo = "Permessi dispositivo",
                        sottotitolo = "Gestisci accesso a GPS e Fotocamera nelle impostazioni Android",
                        onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                            context.startActivity(intent)
                        }
                    )

                    DivisoreCard()

                    RigaImpostazioneCliccabile(
                        icona = Icons.Default.PrivacyTip,
                        titolo = "Informativa sulla privacy",
                        sottotitolo = "Come proteggiamo i tuoi dati e le tue preferenze di viaggio",
                        onClick = { mostraDialogoPrivacy = true }
                    )

                    DivisoreCard()

                    RigaImpostazioneCliccabile(
                        icona = Icons.Default.Description,
                        titolo = "Termini di servizio",
                        sottotitolo = "Condizioni d'uso dell'applicazione Routy",
                        onClick = { mostraDialogoTermini = true }
                    )

                    DivisoreCard()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Versione applicazione",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Routy v1.0.0 • Go Explore",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 5. SEZIONE: ACCOUNT
                TitoloSezioneImpostazioni("Account")
                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Disconnetti dall'account", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (mostraDialogoPrivacy) {
        AlertDialog(
            onDismissRequest = { mostraDialogoPrivacy = false },
            title = { Text("Informativa sulla privacy", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Routy utilizza le risposte del tuo questionario, la posizione GPS e le foto scansionate esclusivamente per generare itinerari personalizzati e riconoscere i luoghi di interesse. I tuoi dati non vengono ceduti a terzi."
                )
            },
            confirmButton = {
                TextButton(onClick = { mostraDialogoPrivacy = false }) {
                    Text("Ho capito")
                }
            }
        )
    }

    if (mostraDialogoTermini) {
        AlertDialog(
            onDismissRequest = { mostraDialogoTermini = false },
            title = { Text("Termini di servizio", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Gli itinerari, le distanze e le informazioni suggerite da Routy hanno scopo informativo e di supporto all'esplorazione. Verifica sempre orari di apertura, accessibilità e condizioni meteo prima di metterti in viaggio."
                )
            },
            confirmButton = {
                TextButton(onClick = { mostraDialogoTermini = false }) {
                    Text("Chiudi")
                }
            }
        )
    }
}

@Composable
private fun TitoloSezioneImpostazioni(titolo: String) {
    Text(
        text = titolo,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun CardImpostazioni(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp), content = content)
    }
}

@Composable
private fun DivisoreCard() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 12.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    )
}

@Composable
private fun RigaImpostazioneCliccabile(
    icona: ImageVector,
    titolo: String,
    sottotitolo: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icona,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titolo,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = sottotitolo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


