package com.dr3emur.routy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Polygon
import com.google.maps.android.compose.rememberCameraPositionState

sealed class BottomTab(val route: String, val titolo: String, val icona: ImageVector) {
    data object Viaggi : BottomTab("tab_viaggi", "Viaggi", Icons.Default.Explore)
    data object Mappa : BottomTab("tab_mappa", "Mappa", Icons.Default.Map)
    data object Utente : BottomTab("tab_utente", "Utente", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainerScreen(
    viewModel: RoutyViewModel,
    onNavigateToStartTrip: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val bottomNavController = rememberNavController()
    val tabs = listOf(BottomTab.Viaggi, BottomTab.Mappa, BottomTab.Utente)
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var menuTrePuntiniAperto by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Routy",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    // Icona con i tre puntini nell'angolo in alto a destra
                    Box {
                        IconButton(onClick = { menuTrePuntiniAperto = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Menu opzioni"
                            )
                        }
                        DropdownMenu(
                            expanded = menuTrePuntiniAperto,
                            onDismissRequest = { menuTrePuntiniAperto = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Impostazioni") },
                                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                onClick = {
                                    menuTrePuntiniAperto = false
                                    onNavigateToSettings()
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            if (currentRoute != tab.route) {
                                bottomNavController.navigate(tab.route) {
                                    popUpTo(BottomTab.Mappa.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(tab.icona, contentDescription = tab.titolo) },
                        label = { Text(tab.titolo) }
                    )
                }
            }
        }
    ) { innerPadding ->
        // Schermata iniziale impostata su Mappa come richiesto
        NavHost(
            navController = bottomNavController,
            startDestination = BottomTab.Mappa.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomTab.Viaggi.route) {
                ViaggiScreen(viewModel = viewModel)
            }
            composable(BottomTab.Mappa.route) {
                MappaScreen(onIniziaViaggioClick = onNavigateToStartTrip)
            }
            composable(BottomTab.Utente.route) {
                UtenteScreen(viewModel = viewModel)
            }
        }
    }
}

// ============================================================================
// 1. SCHERMATA MAPPA (Default iniziale)
// ============================================================================
// ============================================================================
// 1. SCHERMATA MAPPA (Default iniziale)
// ============================================================================
@Composable
fun MappaScreen(onIniziaViaggioClick: () -> Unit) {
    val context = LocalContext.current
    val bari = LatLng(41.1253, 16.8667)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(bari, 12f)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            uiSettings = MapUiSettings(
                // Da riempire in futuro a seconda delle esigenze
            ),
            properties = MapProperties(
                mapStyleOptions = MapStyleOptions.loadRawResourceStyle(context, R.raw.map_style)
            )
        ) {
            // Qui dentro puoi disegnare percorsi, marker o poligoni sulla mappa
            MyPoliline()
        }

        // Pulsante al centro basso dello schermo sovrapposto alla mappa
        Button(
            onClick = onIniziaViaggioClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
                .height(54.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
        ) {
            Icon(Icons.Default.Navigation, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Inizia un viaggio",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
@GoogleMapComposable
fun MyPoliline() {
    val pointsExample = arrayListOf(
        LatLng(41.1253, 16.8667),
        LatLng(41.1263, 16.8667),
        LatLng(41.1263, 16.8677),
        LatLng(41.1253, 16.8677)
    )
    Polygon(
        points = pointsExample,
        fillColor = Color.Red.copy(alpha = 0.4f),
        strokeColor = Color.Red,
        geodesic = true
    )
}
        // ====================================================================
        // AREA MAPPA LATO SERVER
        // TODO: Inserire qui il componente mappa ricevuto dal server
        // (es. GoogleMap / Mapbox / OpenStreetMap con rendering dei percorsi Routy).
        // Al momento l'area è lasciata intenzionalmente vuota come segnaposto.
        // ====================================================================


// ============================================================================
// SCHERMATA SECONDARIA: RICERCA LOCALITÀ + TASTO "R(andom)outy"
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IniziaViaggioScreen(onBack: () -> Unit) {
    var queryLocalita by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pianifica destinazione") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Indietro")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Dove vuoi andare?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Barra di ricerca località
                OutlinedTextField(
                    value = queryLocalita,
                    onValueChange = { queryLocalita = it },
                    placeholder = { Text("Cerca una località, città o regione...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (queryLocalita.isNotEmpty()) {
                            IconButton(onClick = { queryLocalita = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Cancella")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Suggerimenti rapidi (segnaposto per risultati autocomplete server)
                if (queryLocalita.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        ListItem(
                            headlineContent = { Text(queryLocalita) },
                            supportingContent = { Text("Tocca per generare percorso personalizzato") },
                            leadingContent = {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            }
                        )
                    }
                }
            }

            // Tasto in basso con dicitura "R(andom)outy"
            Button(
                onClick = {
                    // TODO: Implementare in futuro la logica "R(andom)outy" che genera
                    // un itinerario a sorpresa in base alle risposte del questionario utente.
                    // Per ora questo pulsante non esegue alcuna azione.
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Icon(Icons.Default.Shuffle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "R(andom)outy",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

// ============================================================================
// 2. SCHERMATA VIAGGI (Viaggi in corso, Cronologia, Lista dei desideri)
// ============================================================================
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

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = tabSelezionata) {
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
                CardViaggioItem(viaggio = viaggio)
            }
        }
    }
}

@Composable
fun CardViaggioItem(viaggio: Viaggio) {
    val badgeColore = when (viaggio.categoria) {
        CategoriaViaggio.IN_CORSO -> MaterialTheme.colorScheme.secondaryContainer
        CategoriaViaggio.CRONOLOGIA -> MaterialTheme.colorScheme.primaryContainer
        CategoriaViaggio.LISTA_DESIDERI -> Color(0xFFFFE8D6)
    }

    val iconaCategoria = when (viaggio.categoria) {
        CategoriaViaggio.IN_CORSO -> Icons.Default.FlightTakeoff
        CategoriaViaggio.CRONOLOGIA -> Icons.Default.History
        CategoriaViaggio.LISTA_DESIDERI -> Icons.Default.Favorite
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(badgeColore),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconaCategoria,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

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
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${viaggio.tappePreviste} tappe personalizzate",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

// ============================================================================
// 3. SCHERMATA UTENTE (Modificabili SOLO nomeUtente e password)
// ============================================================================
@Composable
fun UtenteScreen(viewModel: RoutyViewModel) {
    val utente = viewModel.utenteCorrente ?: return

    var nuovoNomeUtente by remember(utente) { mutableStateOf(utente.nomeUtente) }
    var nuovaPassword by remember(utente) { mutableStateOf(utente.password) }
    var messaggioFeedback by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar iniziale
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${utente.nome.firstOrNull() ?: ""}${utente.cognome.firstOrNull() ?: ""}".uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "${utente.nome} ${utente.cognome}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Profilo Viaggiatore Routy",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Sezione Dati Anagrafici (NON modificabili)
        Text(
            text = "Dati personali (non modificabili)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        CampoSolaLettura(etichetta = "Nome", valore = utente.nome)
        CampoSolaLettura(etichetta = "Cognome", valore = utente.cognome)
        CampoSolaLettura(etichetta = "Data di nascita", valore = utente.dataDiNascita)
        CampoSolaLettura(etichetta = "Email", valore = utente.email)

        Spacer(modifier = Modifier.height(20.dp))

        // Sezione Credenziali (UNICA parte modificabile)
        Text(
            text = "Credenziali modificabili",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = nuovoNomeUtente,
            onValueChange = { nuovoNomeUtente = it; messaggioFeedback = null },
            label = { Text("Nome utente") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = nuovaPassword,
            onValueChange = { nuovaPassword = it; messaggioFeedback = null },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        messaggioFeedback?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = it,
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (nuovoNomeUtente.isNotBlank() && nuovaPassword.isNotBlank()) {
                    val successo = viewModel.aggiornaCredenziali(nuovoNomeUtente.trim(), nuovaPassword)
                    messaggioFeedback = if (successo) {
                        "Nome utente e password aggiornati!"
                    } else {
                        "Nome utente già in uso."
                    }
                } else {
                    messaggioFeedback = "I campi non possono essere vuoti."
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Salva modifiche")
        }
    }
}

@Composable
private fun CampoSolaLettura(etichetta: String, valore: String) {
    OutlinedTextField(
        value = valore,
        onValueChange = {},
        label = { Text(etichetta) },
        enabled = false,
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

// ============================================================================
// SCHERMATA IMPOSTAZIONI (Dal menu a 3 puntini in alto a destra)
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImpostazioniScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    var notificheAttive by remember { mutableStateOf(true) }
    var posizionePrecisa by remember { mutableStateOf(true) }
    var unitaMiglia by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Impostazioni") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Indietro")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            ListItem(
                headlineContent = { Text("Notifiche itinerari") },
                supportingContent = { Text("Avvisi su tappe e suggerimenti di viaggio") },
                leadingContent = { Icon(Icons.Default.Notifications, contentDescription = null) },
                trailingContent = {
                    Switch(checked = notificheAttive, onCheckedChange = { notificheAttive = it })
                }
            )
            HorizontalDivider()

            ListItem(
                headlineContent = { Text("GPS ad alta precisione") },
                supportingContent = { Text("Migliora il tracciamento sulla mappa") },
                leadingContent = { Icon(Icons.Default.MyLocation, contentDescription = null) },
                trailingContent = {
                    Switch(checked = posizionePrecisa, onCheckedChange = { posizionePrecisa = it })
                }
            )
            HorizontalDivider()

            ListItem(
                headlineContent = { Text("Unità di distanza") },
                supportingContent = { Text(if (unitaMiglia) "Miglia (mi)" else "Chilometri (km)") },
                leadingContent = { Icon(Icons.Default.Straighten, contentDescription = null) },
                trailingContent = {
                    Switch(checked = unitaMiglia, onCheckedChange = { unitaMiglia = it })
                }
            )
            HorizontalDivider()

            ListItem(
                headlineContent = { Text("Privacy e Termini di Servizio") },
                supportingContent = { Text("Gestione dati e preferenze questionario") },
                leadingContent = { Icon(Icons.Default.PrivacyTip, contentDescription = null) }
            )
            HorizontalDivider()

            ListItem(
                headlineContent = { Text("Versione App") },
                supportingContent = { Text("Routy Client v1.0.0") },
                leadingContent = { Icon(Icons.Default.Info, contentDescription = null) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(
                onClick = onLogout,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Disconnetti (Logout)")
            }
        }
    }
}