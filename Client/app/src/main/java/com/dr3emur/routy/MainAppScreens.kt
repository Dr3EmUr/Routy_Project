package com.dr3emur.routy

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlin.math.roundToInt
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainerScreen(
    viewModel: RoutyViewModel,
    onNavigateToStartTrip: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    // 0 = Viaggi, 1 = Mappa (schermata iniziale), 2 = Utente
    var schedaSelezionata by remember { mutableIntStateOf(1) }
    var menuAperto by remember { mutableStateOf(false) }

    val isDark = MaterialTheme.colorScheme.background == RoutySfondoScuro
    val topBarColor = if (isDark) RoutyPetrolioScuro else RoutyPetrolio
    val bottomBarColor = if (isDark) RoutyBarraScura else RoutyBarraChiara

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(RoutyVerdeSalvia.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Explore,
                                    contentDescription = null,
                                    tint = RoutyVerdeMenta,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Routy",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = RoutyVerdeSalvia.copy(alpha = 0.20f)
                            ) {
                                Text(
                                    text = "GO EXPLORE",
                                    color = RoutyVerdeMenta,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { menuAperto = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Menu opzioni",
                                    tint = Color.White
                                )
                            }
                            DropdownMenu(
                                expanded = menuAperto,
                                onDismissRequest = { menuAperto = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Impostazioni") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Settings, contentDescription = null)
                                    },
                                    onClick = {
                                        menuAperto = false
                                        onNavigateToSettings()
                                    }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = topBarColor
                    )
                )
                HorizontalDivider(
                    thickness = 2.dp,
                    color = RoutyVerdeSalvia.copy(alpha = 0.65f)
                )
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = RoutyVerdeBosco.copy(alpha = 0.25f)
                )
                NavigationBar(
                    containerColor = bottomBarColor,
                    tonalElevation = 4.dp
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        indicatorColor = if (isDark) RoutyVerdeBosco.copy(alpha = 0.45f) else RoutyVerdeSalvia.copy(alpha = 0.38f),
                        selectedIconColor = if (isDark) RoutyVerdeMenta else RoutyPetrolio,
                        selectedTextColor = if (isDark) RoutyVerdeMenta else RoutyPetrolio,
                        unselectedIconColor = if (isDark) Color(0xFF93ACA6) else RoutyVerdeBosco,
                        unselectedTextColor = if (isDark) Color(0xFF93ACA6) else RoutyVerdeBosco
                    )

                    NavigationBarItem(
                        selected = schedaSelezionata == 0,
                        onClick = { schedaSelezionata = 0 },
                        icon = { Icon(Icons.Default.Explore, contentDescription = "Viaggi") },
                        label = { Text("Viaggi", fontWeight = if (schedaSelezionata == 0) FontWeight.Bold else FontWeight.Medium) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = schedaSelezionata == 1,
                        onClick = { schedaSelezionata = 1 },
                        icon = { Icon(Icons.Default.Map, contentDescription = "Mappa") },
                        label = { Text("Mappa", fontWeight = if (schedaSelezionata == 1) FontWeight.Bold else FontWeight.Medium) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = schedaSelezionata == 2,
                        onClick = { schedaSelezionata = 2 },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Utente") },
                        label = { Text("Utente", fontWeight = if (schedaSelezionata == 2) FontWeight.Bold else FontWeight.Medium) },
                        colors = itemColors
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (schedaSelezionata) {
                0 -> ViaggiScreen(viewModel = viewModel)
                1 -> MappaScreen(viewModel = viewModel, onNavigateToStartTrip = onNavigateToStartTrip)
                2 -> ProfiloScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MappaScreen(
    viewModel: RoutyViewModel,
    onNavigateToStartTrip: () -> Unit
) {
    val bari = LatLng(41.1171, 16.8719)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(bari, 12f)
    }
    val markerState = remember { MarkerState(position = bari) }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(mapType = viewModel.stileMappa.mapType),
            uiSettings = MapUiSettings(zoomControlsEnabled = true)
        ) {
            Marker(
                state = markerState,
                title = "Bari",
                snippet = "Punto di partenza"
            )
        }

        Surface(
            onClick = onNavigateToStartTrip,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 22.dp)
                .height(54.dp),
            shape = RoundedCornerShape(50),
            color = RoutyPetrolio,
            border = BorderStroke(1.5.dp, RoutyVerdeSalvia),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = null,
                    tint = RoutyVerdeMenta,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Inizia un viaggio",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViaggiScreen(viewModel: RoutyViewModel) {
    var tabSelezionata by remember { mutableIntStateOf(0) }
    val categorie = listOf(
        "In corso" to CategoriaViaggio.IN_CORSO,
        "Cronologia" to CategoriaViaggio.CRONOLOGIA,
        "Desideri" to CategoriaViaggio.LISTA_DESIDERI
    )

    val viaggiFiltrati = viewModel.listaViaggi.filter {
        it.categoria == categorie[tabSelezionata].second
    }

    RoutyWavyBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            PrimaryTabRow(
                selectedTabIndex = tabSelezionata,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
            ) {
                categorie.forEachIndexed { index, (titolo, _) ->
                    Tab(
                        selected = tabSelezionata == index,
                        onClick = { tabSelezionata = index },
                        text = { Text(titolo, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viaggiFiltrati) { viaggio ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.25f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = viaggio.destinazione,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${viaggio.paese} • ${viaggio.periodo}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${viaggio.tappePreviste} tappe",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfiloScreen(viewModel: RoutyViewModel) {
    val utente = viewModel.utenteCorrente ?: return

    var mostraDialogoModifica by remember { mutableStateOf(false) }
    var messaggioSuccesso by remember { mutableStateOf<String?>(null) }

    // Stati della finestra in sovraimpressione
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
            // Intestazione profilo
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
                            .size(56.dp)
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
                    Column {
                        Text(
                            text = "${utente.nome} ${utente.cognome}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "@${utente.nomeUtente}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoutyVerdeMenta
                        )
                    }
                }
            }

            // Dati anagrafici non modificabili
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Dati personali", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Data di nascita: ${utente.dataDiNascita}", style = MaterialTheme.typography.bodyMedium)
                    Text("Email: ${utente.email}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Pulsante per aprire la modifica credenziali in sovraimpressione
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

            // Conferma visiva dopo il salvataggio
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
        }
    }

    // Finestra in sovraimpressione per modificare nome utente e/o password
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
                        placeholder = { Text(utente.nomeUtente) },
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
                            vuoleCambiarePassword && nuovaPassword.isBlank() -> {
                                erroreDialogo = "La nuova password non può contenere solo spazi."
                            }
                            vuoleCambiarePassword && nuovaPassword != confermaPassword -> {
                                erroreDialogo = "Le password non coincidono."
                            }
                            else -> {
                                val nomeFinale = nomeInserito.ifEmpty { utente.nomeUtente }
                                val passwordFinale = if (vuoleCambiarePassword) nuovaPassword else utente.password

                                if (nomeFinale == utente.nomeUtente && passwordFinale == utente.password) {
                                    erroreDialogo = "Nessuna modifica rilevata rispetto ai dati attuali."
                                } else if (viewModel.aggiornaCredenziali(nomeFinale, passwordFinale)) {
                                    mostraDialogoModifica = false
                                    messaggioSuccesso = "Credenziali aggiornate con successo!"
                                } else {
                                    erroreDialogo = "Nome utente già utilizzato da un altro account."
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IniziaViaggioScreen(
    viewModel: RoutyViewModel,
    onBack: () -> Unit
) {
    var ricerca by remember { mutableStateOf("") }
    var destinazioneCasuale by remember { mutableStateOf<String?>(null) }

    val meteCasuali = listOf(
        "Polignano a Mare, Puglia",
        "Matera, Basilicata",
        "Val d'Orcia, Toscana",
        "Cinque Terre, Liguria",
        "Lago di Braies, Trentino-Alto Adige"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuovo Itinerario", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Indietro", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RoutyPetrolio)
            )
        }
    ) { padding ->
        RoutyWavyBackground(modifier = Modifier.padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = ricerca,
                    onValueChange = { ricerca = it },
                    label = { Text("Dove vuoi andare?") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // --- INIZIO CODICE DEL PUNTO A ---
                val testoPulsanteRandom = if (viewModel.isRaggioIllimitato) {
                    "R(andom)outy • Senza limiti"
                } else {
                    "R(andom)outy • Entro ${viewModel.formattaDistanza(viewModel.raggioRandomoutyKm)}"
                }

                Button(
                    onClick = { destinazioneCasuale = meteCasuali.random() },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = testoPulsanteRandom,
                        fontWeight = FontWeight.Bold
                    )
                }

                destinazioneCasuale?.let { meta ->
                    val intestazioneMeta = if (viewModel.isRaggioIllimitato) {
                        "Meta suggerita (nessun limite di distanza):"
                    } else {
                        "Meta suggerita entro ${viewModel.formattaDistanza(viewModel.raggioRandomoutyKm)}:"
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = intestazioneMeta,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(meta, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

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
                    // Voce: Ripeti il questionario preferenze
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

                    // Voce: Raggio di ricerca specifico per R(andom)outy (scatti progressivi + Illimitato)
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
                                viewModel.cambiaRaggioRandomouty(stepsDistanza[nuovoIndice])
                            },
                            valueRange = 0f..stepsDistanza.lastIndex.toFloat(),
                            steps = stepsDistanza.size - 2
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = viewModel.formattaDistanza(5f),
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
                    // Voce: Stile mappa predefinito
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

                    // Voce: Unità di misura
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