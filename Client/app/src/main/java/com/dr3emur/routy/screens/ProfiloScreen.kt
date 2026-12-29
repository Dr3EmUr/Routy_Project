package com.dr3emur.routy.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Attractions
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dr3emur.routy.models.ArchetipoViaggiatore
import com.dr3emur.routy.BadgeDefinizione
import com.dr3emur.routy.CatalogoBadgeRouty
import com.dr3emur.routy.models.CategoriaViaggio
import com.dr3emur.routy.RoutyPasswordValidator
import com.dr3emur.routy.RoutyPetrolio
import com.dr3emur.routy.RoutyProgressioneExp
import com.dr3emur.routy.RoutySfondoScuro
import com.dr3emur.routy.RoutyVerdeBosco
import com.dr3emur.routy.RoutyVerdeMenta
import com.dr3emur.routy.RoutyVerdeSalvia
import com.dr3emur.routy.models.RoutyViewModel
import com.dr3emur.routy.RoutyWavyBackground
import kotlin.collections.chunked
import kotlin.collections.forEach
import kotlin.math.roundToInt
import com.dr3emur.routy.screens.auth.formattaDataDbPerUtente
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Museum
import androidx.compose.material.icons.filled.Verified

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProfiloScreen(viewModel: RoutyViewModel) {
    val utente = viewModel.utenteCorrente ?: return
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    // Calcolo stato livello ed esperienza corrente
    val statoLivello = remember(utente.expTotali) {
        RoutyProgressioneExp.calcolaStatoLivello(utente.expTotali)
    }
    val badgeUserData = viewModel.badgeUserData

    // Stato per popup descrizione badge (tenendo premuto)
    var badgeIspezionato by remember { mutableStateOf<Pair<BadgeDefinizione, Boolean>?>(null) }

    // Stati per modifica credenziali
    var mostraDialogoModifica by remember { mutableStateOf(false) }
    var messaggioSuccesso by remember { mutableStateOf<String?>(null) }
    var nuovoNomeUtente by remember { mutableStateOf("") }
    var nuovaPassword by remember { mutableStateOf("") }
    var confermaPassword by remember { mutableStateOf("") }
    var passwordVisibile by remember { mutableStateOf(false) }
    var confermaPasswordVisibile by remember { mutableStateOf(false) }
    var erroreDialogo by remember { mutableStateOf<String?>(null) }

    RoutyWavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. INTESTAZIONE PROFILO CON RANGO ATTUALE
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = RoutyPetrolio)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(RoutyVerdeSalvia, RoutyVerdeBosco))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = utente.nome.take(1).uppercase(),
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${utente.nome} ${utente.cognome}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "@${utente.username}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoutyVerdeMenta
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = RoutyVerdeSalvia.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, RoutyVerdeSalvia.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = statoLivello.titoloRango.uppercase(),
                                color = RoutyVerdeMenta,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
// 1B. ARCHETIPO VIAGGIATORE E DESCRIZIONE ABITUDINI (SUBITO SOPRA LA BARRA EXP)
            val archetipoUtente = utente.archetipo
            val iconaArchetipo = when (archetipoUtente) {
                ArchetipoViaggiatore.CACCIATORE_ARTE -> Icons.Default.Palette
                ArchetipoViaggiatore.CULTORE_PATRIMONIO -> Icons.Default.AccountBalance
                ArchetipoViaggiatore.ANIMA_VERDE -> Icons.Default.Park
                ArchetipoViaggiatore.CERCATORE_ESPERIENZE -> Icons.Default.Attractions
                ArchetipoViaggiatore.UMANISTA -> Icons.Default.AutoStories
                ArchetipoViaggiatore.SPIRITO_LIBERO -> Icons.Default.WbSunny
                ArchetipoViaggiatore.GIRAMONDO -> Icons.Default.Public
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, RoutyVerdeSalvia.copy(alpha = 0.55f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconaArchetipo,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ARCHETIPO VIAGGIATORE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = archetipoUtente.titolo,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Text(
                        text = archetipoUtente.descrizioneAbitudini,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Riepilogo sintetico dei 4 attributi (somma = 100%)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val attributi = listOf(
                            "Musei" to (utente.musei * 100).roundToInt(),
                            "Monumenti" to (utente.monumenti * 100).roundToInt(),
                            "Natura" to (utente.natura * 100).roundToInt(),
                            "Svago" to (utente.svago * 100).roundToInt()
                        )
                        attributi.forEach { (etichetta, percentuale) ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "$percentuale%",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = etichetta,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
            // 2. BARRA ESPERIENZA E LIVELLO (0 - 100 MAX)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.28f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = RoutyPetrolio
                            ) {
                                Text(
                                    text = if (statoLivello.isLivelloMax) "LV. 100 (MAX)" else "LV. ${statoLivello.livello}",
                                    color = RoutyVerdeMenta,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = statoLivello.titoloRango,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = "${statoLivello.expTotali} EXP",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Barra di avanzamento del livello corrente
                    LinearProgressIndicator(
                        progress = { statoLivello.progressoLivello },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(50)),
                        color = RoutyVerdeSalvia,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (statoLivello.isLivelloMax) {
                            Text(
                                text = "Livello massimo raggiunto!",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "MAX",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                text = "Prossimo livello: Lv. ${statoLivello.livello + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${statoLivello.expNelLivelloCorrente} / ${statoLivello.expNecessariaProssimoLivello} EXP",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // 3. SEZIONE BADGE (A COLORI SE SBLOCCATI, BIANCO E NERO SE BLOCCATI)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val listaBadge = CatalogoBadgeRouty.tuttiIBadge
                    val sbloccatiCount = listaBadge.count {
                        CatalogoBadgeRouty.isBadgeSbloccato(
                            badge = it,
                            livelloUtente = statoLivello.livello,
                            badgeUserData = badgeUserData
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Badge Viaggiatore",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "$sbloccatiCount / ${listaBadge.size}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Griglia a 2 colonne dei badge
                    listaBadge.chunked(2).forEach { rigaBadge ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rigaBadge.forEach { badge ->
                                val sbloccato = CatalogoBadgeRouty.isBadgeSbloccato(
                                    badge = badge,
                                    livelloUtente = statoLivello.livello,
                                    badgeUserData = badgeUserData
                                )
                                val progresso = CatalogoBadgeRouty.progressoBadge(
                                    badge = badge,
                                    badgeUserData = badgeUserData
                                )

                                BadgeTileItem(
                                    badge = badge,
                                    sbloccato = sbloccato,
                                    progresso = progresso,
                                    modifier = Modifier.weight(1f),
                                    onShortClick = {
                                        Toast.makeText(
                                            context,
                                            "Tieni premuto su \"${badge.nome}\" per i dettagli",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onLongPress = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        badgeIspezionato = badge to sbloccato
                                    }
                                )
                            }
                            if (rigaBadge.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 4. DATI PERSONALI (SPOSTATI IN BASSO)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Dati personali", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Data di nascita: ${formattaDataDbPerUtente(utente.dataDiNascita)}", style = MaterialTheme.typography.bodyMedium)
                    Text("Email: ${utente.email}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // 5. PULSANTE MODIFICA CREDENZIALI (SPOSTATO IN BASSO)
            Button(
                onClick = {
                    nuovoNomeUtente = ""
                    nuovaPassword = ""
                    confermaPassword = ""
                    passwordVisibile = false
                    confermaPasswordVisibile = false
                    erroreDialogo = null
                    messaggioSuccesso = null
                    mostraDialogoModifica = true
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Modifica credenziali", fontWeight = FontWeight.Bold)
            }

            messaggioSuccesso?.let { testo ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = testo,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    // POPUP DESCRIZIONE BADGE (AL RILASCIO / PRESSIONE PROLUNGATA)
    badgeIspezionato?.let { (badge, sbloccato) ->
        val (iconaBadge, coloreAccent) = ottieniStileVisivoBadge(badge.id)
        val progresso = CatalogoBadgeRouty.progressoBadge(badge, badgeUserData)

        AlertDialog(
            onDismissRequest = { badgeIspezionato = null },
            icon = {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            if (sbloccato) coloreAccent.copy(alpha = 0.18f)
                            else Color(0xFF7D8583).copy(alpha = 0.16f)
                        )
                        .border(
                            width = 2.dp,
                            color = if (sbloccato) coloreAccent else Color(0xFF7D8583),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconaBadge,
                        contentDescription = null,
                        tint = if (sbloccato) coloreAccent else Color(0xFF7D8583),
                        modifier = Modifier.size(32.dp)
                    )
                }
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = badge.nome,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (sbloccato) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (sbloccato) "SBLOCCATO • ${badge.requisitoBreve}" else "BLOCCATO • ${badge.requisitoBreve}",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (sbloccato) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = badge.descrizioneSblocco,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    if (progresso != null) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { (progresso.first.toFloat() / progresso.second).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (sbloccato) coloreAccent else RoutyVerdeSalvia,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Text(
                                text = "Progresso: ${progresso.first} / ${progresso.second}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { badgeIspezionato = null }) {
                    Text("Chiudi", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // FINESTRA IN SOVRAIMPRESSIONE MODIFICA CREDENZIALI
    if (mostraDialogoModifica) {
        AlertDialog(
            onDismissRequest = { mostraDialogoModifica = false },
            title = {
                Text(
                    text = "Modifica credenziali",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Compila i campi che desideri aggiornare:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = nuovoNomeUtente,
                        onValueChange = { nuovoNomeUtente = it; erroreDialogo = null },
                        label = { Text("Nuovo nome utente") },
                        placeholder = { Text(utente.username) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nuovaPassword,
                        onValueChange = { nuovaPassword = it; erroreDialogo = null },
                        label = { Text("Nuova password") },
                        placeholder = { Text("Inserisci password") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = if (passwordVisibile) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisibile = !passwordVisibile }) {
                                Icon(
                                    imageVector = if (passwordVisibile) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Mostra/Nascondi password"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    IndicatoreSicurezzaPassword(password = nuovaPassword)

                    OutlinedTextField(
                        value = confermaPassword,
                        onValueChange = { confermaPassword = it; erroreDialogo = null },
                        label = { Text("Conferma password") },
                        placeholder = { Text("Ripeti password") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = if (confermaPasswordVisibile) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { confermaPasswordVisibile = !confermaPasswordVisibile }) {
                                Icon(
                                    imageVector = if (confermaPasswordVisibile) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Mostra/Nascondi conferma password"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    erroreDialogo?.let { errore ->
                        Text(
                            text = errore,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nomeInserito = nuovoNomeUtente.trim()
                        val vuoleCambiarePassword = nuovaPassword.isNotEmpty() || confermaPassword.isNotEmpty()

                        when {
                            nomeInserito.isEmpty() && !vuoleCambiarePassword -> {
                                erroreDialogo = "Inserisci un nuovo nome utente o una nuova password."
                            }
                            vuoleCambiarePassword && RoutyPasswordValidator.valida(nuovaPassword) != null -> {
                                erroreDialogo = RoutyPasswordValidator.valida(nuovaPassword)
                            }
                            vuoleCambiarePassword && nuovaPassword != confermaPassword -> {
                                erroreDialogo = "Le password non coincidono."
                            }
                            else -> {
                                val nomeFinale = nomeInserito.ifEmpty { utente.username }
                                val passwordFinale = if (vuoleCambiarePassword) nuovaPassword else utente.password

                                if (nomeFinale == utente.username && passwordFinale == utente.password) {
                                    erroreDialogo = "Nessuna modifica rilevata rispetto ai dati attuali."
                                } else {
                                    // Per ora non supportiamo la modifica delle credenziali
                                    /*
                                    val erroreSalvataggio = viewModel.aggiornaCredenziali(nomeFinale, passwordFinale)
                                    if (erroreSalvataggio == null) {
                                        mostraDialogoModifica = false
                                        messaggioSuccesso = "Credenziali aggiornate con successo!"
                                    } else {
                                        erroreDialogo = erroreSalvataggio
                                    }*/
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Salva")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostraDialogoModifica = false }) {
                    Text("Annulla")
                }
            }
        )
    }
}

private fun ottieniStileVisivoBadge(badgeId: String): Pair<ImageVector, Color> {
    return when (badgeId) {
        "rank_turista" -> Icons.Default.Place to Color(0xFF6B9E5B)
        "rank_viandante" -> Icons.AutoMirrored.Filled.DirectionsWalk to Color(0xFF2E7D5B)
        "rank_esploratore" -> Icons.Default.Explore to Color(0xFF1F6E75)
        "rank_navigatore" -> Icons.Default.Navigation to Color(0xFF2374AB)
        "rank_pioniere" -> Icons.Default.Terrain to Color(0xFFD97724)
        "rank_maestro_rotta" -> Icons.Default.EmojiEvents to Color(0xFFD4A017)

        "musei_3" -> Icons.Default.Museum to Color(0xFF5C6BC0)
        "musei_10" -> Icons.Default.Palette to Color(0xFF3949AB)
        "monumenti_3" -> Icons.Default.AccountBalance to Color(0xFFC47A3A)
        "monumenti_10" -> Icons.Default.Castle to Color(0xFF8D5524)
        "natura_3" -> Icons.Default.Park to Color(0xFF43A047)
        "natura_10" -> Icons.Default.Forest to Color(0xFF1B5E20)
        "svago_3" -> Icons.Default.Attractions to Color(0xFFE86A58)
        "svago_10" -> Icons.Default.Celebration to Color(0xFFC2185B)
        "poi_50" -> Icons.Default.Verified to Color(0xFF00897B)
        "viaggi_completati_5" -> Icons.Default.EmojiEvents to Color(0xFFB8860B)
        "viaggi_iniziati_10" -> Icons.Default.FlightTakeoff to Color(0xFF0288D1)

        else -> Icons.Default.WorkspacePremium to RoutyVerdeSalvia
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BadgeTileItem(
    badge: BadgeDefinizione,
    sbloccato: Boolean,
    modifier: Modifier = Modifier,
    onShortClick: () -> Unit,
    onLongPress: () -> Unit,
    progresso: Pair<Int, Int>? = null
) {
    val isDark = MaterialTheme.colorScheme.background == RoutySfondoScuro
    val (iconaBadge, coloreVivo) = ottieniStileVisivoBadge(badge.id)

    // Scala di grigi (bianco e nero) per i badge non ancora sbloccati
    val coloreGrigioIcona = if (isDark) Color(0xFF7D8583) else Color(0xFF8A918F)
    val coloreGrigioSfondo = if (isDark) Color(0xFF1F2625) else Color(0xFFECEFEE)
    val coloreGrigioBordo = if (isDark) Color(0xFF394240) else Color(0xFFC8CECC)

    val colorePrincipale = if (sbloccato) coloreVivo else coloreGrigioIcona
    val sfondoCard = if (sbloccato) coloreVivo.copy(alpha = if (isDark) 0.16f else 0.10f) else coloreGrigioSfondo
    val bordoCard = if (sbloccato) coloreVivo.copy(alpha = 0.55f) else coloreGrigioBordo

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onShortClick,
                onLongClick = onLongPress
            ),
        shape = RoundedCornerShape(14.dp),
        color = sfondoCard,
        border = BorderStroke(1.2.dp, bordoCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colorePrincipale.copy(alpha = if (sbloccato) 0.22f else 0.15f))
                        .border(1.5.dp, colorePrincipale, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconaBadge,
                        contentDescription = badge.nome,
                        tint = colorePrincipale,
                        modifier = Modifier.size(25.dp)
                    )
                }

                if (!sbloccato) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color(0xFF2B3331) else Color(0xFFD5DBD9))
                            .border(1.dp, coloreGrigioBordo, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Bloccato",
                            tint = coloreGrigioIcona,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }

            Text(
                text = badge.nome,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (sbloccato) FontWeight.Bold else FontWeight.Medium,
                color = if (sbloccato) MaterialTheme.colorScheme.onSurface else coloreGrigioIcona,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = if (sbloccato) coloreVivo.copy(alpha = 0.20f) else coloreGrigioBordo.copy(alpha = 0.35f)
            ) {
                Text(
                    text = badge.requisitoBreve,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (sbloccato) coloreVivo else coloreGrigioIcona
                )
            }
            if (!sbloccato && progresso != null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { (progresso.first.toFloat() / progresso.second).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50)),
                        color = coloreVivo.copy(alpha = 0.7f),
                        trackColor = coloreGrigioBordo.copy(alpha = 0.45f)
                    )
                    Text(
                        text = "${progresso.first} / ${progresso.second}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = coloreGrigioIcona
                    )
                }
            }
        }
    }
}