package com.dr3emur.routy

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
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
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlin.math.roundToInt
import android.content.Context
import android.os.Build
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import kotlinx.coroutines.delay
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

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
    val context = LocalContext.current
    val bari = LatLng(41.1171, 16.8719)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(bari, 12f)
    }
    val markerState = remember { MarkerState(position = bari) }

    var haPermessoPosizione by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcherPermessiGps = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permessi ->
        haPermessoPosizione = permessi[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permessi[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    LaunchedEffect(Unit) {
        if (!haPermessoPosizione) {
            launcherPermessiGps.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                mapType = viewModel.stileMappa.mapType,
                isMyLocationEnabled = haPermessoPosizione
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = true,
                myLocationButtonEnabled = haPermessoPosizione
            )
        ) {
            Marker(
                state = markerState,
                title = "Bari",
                snippet = "Punto di partenza"
            )
        }

        if (!haPermessoPosizione) {
            SmallFloatingActionButton(
                onClick = {
                    launcherPermessiGps.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                containerColor = RoutyPetrolio,
                contentColor = RoutyVerdeMenta
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Attiva posizione"
                )
            }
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
    val viaggiCompletatiCount = viewModel.listaViaggi.count { it.categoria == CategoriaViaggio.CRONOLOGIA }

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
                            text = "@${utente.nomeUtente}",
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
                        CatalogoBadgeRouty.isBadgeSbloccato(it, statoLivello.livello, viaggiCompletatiCount)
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
                                    viaggiCompletati = viaggiCompletatiCount
                                )

                                BadgeTileItem(
                                    badge = badge,
                                    sbloccato = sbloccato,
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
                    Text("Data di nascita: ${utente.dataDiNascita}", style = MaterialTheme.typography.bodyMedium)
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
                Text(
                    text = badge.descrizioneSblocco,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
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
                                val nomeFinale = nomeInserito.ifEmpty { utente.nomeUtente }
                                val passwordFinale = if (vuoleCambiarePassword) nuovaPassword else utente.password

                                if (nomeFinale == utente.nomeUtente && passwordFinale == utente.password) {
                                    erroreDialogo = "Nessuna modifica rilevata rispetto ai dati attuali."
                                } else {
                                    val erroreSalvataggio = viewModel.aggiornaCredenziali(nomeFinale, passwordFinale)
                                    if (erroreSalvataggio == null) {
                                        mostraDialogoModifica = false
                                        messaggioSuccesso = "Credenziali aggiornate con successo!"
                                    } else {
                                        erroreDialogo = erroreSalvataggio
                                    }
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
@Composable
fun IndicatoreSicurezzaPassword(
    password: String,
    modifier: Modifier = Modifier
) {
    if (password.isEmpty()) return

    val analisi = remember(password) { RoutyPasswordValidator.analizza(password) }
    val coloreBarra = when {
        !analisi.nessunSpazio || analisi.requisitiSoddisfatti <= 2 -> MaterialTheme.colorScheme.error
        analisi.requisitiSoddisfatti <= 4 -> Color(0xFFD9822B) // Ambra
        else -> RoutyVerdeBosco
    }

    val requisiti = listOf(
        "8+ caratteri" to analisi.haLunghezzaMinima,
        "Maiuscola (A-Z)" to analisi.haMaiuscola,
        "Minuscola (a-z)" to analisi.haMinuscola,
        "Numero (0-9)" to analisi.haNumero,
        "Simbolo (!@#$)" to analisi.haCarattereSpeciale
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sicurezza password",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = analisi.etichettaSicurezza,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = coloreBarra
            )
        }

        LinearProgressIndicator(
            progress = { analisi.progressoSicurezza },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = coloreBarra,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        // Griglia compatta a 2 colonne dei 5 requisiti
        requisiti.chunked(2).forEach { coppia ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                coppia.forEach { (etichetta, soddisfatto) ->
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (soddisfatto) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (soddisfatto) RoutyVerdeBosco else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = etichetta,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (soddisfatto) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (coppia.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BadgeTileItem(
    badge: BadgeDefinizione,
    sbloccato: Boolean,
    modifier: Modifier = Modifier,
    onShortClick: () -> Unit,
    onLongPress: () -> Unit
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
        }
    }
}

private fun ottieniStileVisivoBadge(badgeId: String): Pair<ImageVector, Color> {
    return when (badgeId) {
        "rank_turista" -> Icons.Default.Place to Color(0xFF6B9E5B)         // Verde Salvia
        "rank_viandante" -> Icons.AutoMirrored.Filled.DirectionsWalk to Color(0xFF2E7D5B) // Verde Bosco
        "rank_esploratore" -> Icons.Default.Explore to Color(0xFF1F6E75)    // Verde Petrolio brillante
        "rank_navigatore" -> Icons.Default.Navigation to Color(0xFF2374AB)  // Blu Oceano
        "rank_pioniere" -> Icons.Default.Terrain to Color(0xFFD97724)       // Ambra / Rame
        "rank_maestro_rotta" -> Icons.Default.EmojiEvents to Color(0xFFD4A017) // Oro
        else -> Icons.Default.WorkspacePremium to RoutyVerdeSalvia
    }
}

private data class SuggerimentoLuogo(
    val placeId: String,
    val titoloPrincipale: String,
    val sottotitolo: String
)

private data class MetaSelezionata(
    val placeId: String,
    val nomeRicercato: String,
    val comuneRiferimento: String,
    val paeseRiferimento: String,
    val indirizzoCompleto: String,
    val coordinate: LatLng
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IniziaViaggioScreen(
    viewModel: RoutyViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Inizializza Places SDK leggendo automaticamente la chiave già presente nell'AndroidManifest
    val placesClient = remember {
        val apiKey = ottieniMapsApiKeyDaManifest(context)
        if (apiKey.isNotBlank()) {
            if (!Places.isInitialized()) {
                Places.initializeWithNewPlacesApiEnabled(context.applicationContext, apiKey)
            }
            Places.createClient(context)
        } else {
            null
        }
    }

    var sessionToken by remember { mutableStateOf(AutocompleteSessionToken.newInstance()) }
    var ricerca by remember { mutableStateOf("") }
    var ignoraProssimaRicerca by remember { mutableStateOf(false) }

    var suggerimenti by remember { mutableStateOf<List<SuggerimentoLuogo>>(emptyList()) }
    var caricamentoSuggerimenti by remember { mutableStateOf(false) }
    var errorePlaces by remember { mutableStateOf<String?>(null) }

    var metaSelezionata by remember { mutableStateOf<MetaSelezionata?>(null) }
    var destinazioneCasuale by remember { mutableStateOf<String?>(null) }

    val meteCasuali = listOf(
        "Polignano a Mare, Puglia",
        "Matera, Basilicata",
        "Val d'Orcia, Toscana",
        "Cinque Terre, Liguria",
        "Lago di Braies, Trentino-Alto Adige"
    )

    // Ricerca autocompletamento con ritardo di 300ms dall'ultima lettera digitata
    LaunchedEffect(ricerca) {
        if (ignoraProssimaRicerca) {
            ignoraProssimaRicerca = false
            return@LaunchedEffect
        }

        val queryPulita = ricerca.trim()
        if (queryPulita.length < 2) {
            suggerimenti = emptyList()
            errorePlaces = null
            caricamentoSuggerimenti = false
            return@LaunchedEffect
        }

        caricamentoSuggerimenti = true
        errorePlaces = null
        delay(300)

        val client = placesClient
        if (client == null) {
            caricamentoSuggerimenti = false
            errorePlaces = "API Key di Google Maps non trovata nel Manifest."
            return@LaunchedEffect
        }

        val request = FindAutocompletePredictionsRequest.builder()
            .setSessionToken(sessionToken)
            .setQuery(queryPulita)
            .build()

        client.findAutocompletePredictions(request)
            .addOnSuccessListener { response ->
                caricamentoSuggerimenti = false
                suggerimenti = response.autocompletePredictions.map { pred ->
                    SuggerimentoLuogo(
                        placeId = pred.placeId,
                        titoloPrincipale = pred.getPrimaryText(null).toString(),
                        sottotitolo = pred.getSecondaryText(null).toString()
                    )
                }
            }
            .addOnFailureListener { exc ->
                caricamentoSuggerimenti = false
                suggerimenti = emptyList()
                errorePlaces = "Errore ricerca: ${exc.localizedMessage ?: "verifica Places API (New)"}"
            }
    }

    fun selezionaSuggerimento(item: SuggerimentoLuogo) {
        ignoraProssimaRicerca = true
        ricerca = item.titoloPrincipale
        suggerimenti = emptyList()
        caricamentoSuggerimenti = false
        destinazioneCasuale = null

        val client = placesClient ?: return
        val campi = listOf(
            Place.Field.ID,
            Place.Field.DISPLAY_NAME,
            Place.Field.FORMATTED_ADDRESS,
            Place.Field.LOCATION,
            Place.Field.ADDRESS_COMPONENTS
        )
        val fetchRequest = FetchPlaceRequest.builder(item.placeId, campi)
            .setSessionToken(sessionToken)
            .build()

        client.fetchPlace(fetchRequest)
            .addOnSuccessListener { response ->
                sessionToken = AutocompleteSessionToken.newInstance()
                val place = response.place
                val coords = place.location
                if (coords != null) {
                    val nomeTrovato = place.displayName ?: item.titoloPrincipale
                    val comune = estraiComuneDaPlace(place) ?: nomeTrovato
                    val paese = estraiPaeseDaPlace(place) ?: ""

                    metaSelezionata = MetaSelezionata(
                        placeId = place.id ?: item.placeId,
                        nomeRicercato = nomeTrovato,
                        comuneRiferimento = comune,
                        paeseRiferimento = paese,
                        indirizzoCompleto = place.formattedAddress ?: item.sottotitolo,
                        coordinate = coords
                    )
                }
            }
            .addOnFailureListener { exc ->
                errorePlaces = "Impossibile recuperare la posizione: ${exc.localizedMessage}"
            }
    }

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
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Barra di ricerca + Tendina suggerimenti estilo Maps
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = ricerca,
                        onValueChange = { nuovoTesto ->
                            ricerca = nuovoTesto
                            if (metaSelezionata?.nomeRicercato != nuovoTesto) {
                                metaSelezionata = null
                            }
                        },
                        label = { Text("Dove vuoi andare?") },
                        placeholder = { Text("Es. Francia, Bari, Kyoto...") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (caricamentoSuggerimenti) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else if (ricerca.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        ricerca = ""
                                        suggerimenti = emptyList()
                                        metaSelezionata = null
                                        errorePlaces = null
                                    }
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Cancella testo")
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Tendina dei risultati in tempo reale
                    if (suggerimenti.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.3f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                suggerimenti.forEachIndexed { index, item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selezionaSuggerimento(item) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.titoloPrincipale,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (item.sottotitolo.isNotBlank()) {
                                                Text(
                                                    text = item.sottotitolo,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    if (index < suggerimenti.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    errorePlaces?.let { err ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // 2. Selettore Numero punti di interesse (5 .. 20 a scatti di 5)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Numero punti di interesse",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Tappe da includere nell'itinerario",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                modifier = Modifier.width(56.dp),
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
                                        text = "${viewModel.numeroPuntiInteresse}",
                                        maxLines = 1,
                                        softWrap = false,
                                        style = MaterialTheme.typography.labelLarge.copy(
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
                            value = viewModel.numeroPuntiInteresse.toFloat(),
                            onValueChange = { valore ->
                                val arrotondato = ((valore / 5f).roundToInt() * 5).coerceIn(5, 20)
                                viewModel.cambiaNumeroPuntiInteresse(arrotondato)
                            },
                            valueRange = 5f..20f,
                            steps = 2
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf(5, 10, 15, 20).forEach { tacca ->
                                val attivo = viewModel.numeroPuntiInteresse == tacca
                                Text(
                                    text = "$tacca",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (attivo) FontWeight.Bold else FontWeight.Normal,
                                    color = if (attivo) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 3. Scheda di conferma con pulsante Esplora + Stella Lista Desideri
                metaSelezionata?.let { meta ->
                    val isNeiDesideri = viewModel.isInListaDesideri(
                        destinazione = meta.comuneRiferimento,
                        tappe = viewModel.numeroPuntiInteresse
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.dp, RoutyVerdeBosco.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Comune di esplorazione",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                if (isNeiDesideri) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFD4A017).copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = "Nei desideri",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF9A7008),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = meta.comuneRiferimento,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            if (!meta.nomeRicercato.equals(meta.comuneRiferimento, ignoreCase = true)) {
                                Text(
                                    text = "Punto selezionato: ${meta.nomeRicercato}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            if (meta.indirizzoCompleto.isNotBlank()) {
                                Text(
                                    text = meta.indirizzoCompleto,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        avviaEsplorazioneVersoServer(
                                            viewModel = viewModel,
                                            scope = scope,
                                            destinazione = meta.comuneRiferimento,
                                            numeroTappe = viewModel.numeroPuntiInteresse,
                                            latitudine = meta.coordinate.latitude,
                                            longitudine = meta.coordinate.longitude,
                                            placeId = meta.placeId
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Default.Explore, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Esplora ${meta.comuneRiferimento} (${viewModel.numeroPuntiInteresse} tappe)",
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Stella vuota / piena per salvare o rimuovere dalla Lista Desideri
                                Surface(
                                    onClick = {
                                        viewModel.toggleListaDesideri(
                                            destinazione = meta.comuneRiferimento,
                                            paese = meta.paeseRiferimento,
                                            tappe = viewModel.numeroPuntiInteresse,
                                            placeId = meta.placeId,
                                            latitudine = meta.coordinate.latitude,
                                            longitudine = meta.coordinate.longitude
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isNeiDesideri) {
                                        Color(0xFFD4A017).copy(alpha = 0.2f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        width = 1.5.dp,
                                        color = if (isNeiDesideri) Color(0xFFD4A017)
                                        else RoutyVerdeBosco.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isNeiDesideri) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = if (isNeiDesideri) {
                                                "Rimuovi dalla lista desideri"
                                            } else {
                                                "Aggiungi alla lista desideri"
                                            },
                                            tint = if (isNeiDesideri) Color(0xFFD4A017)
                                            else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Pulsante R(andom)outy
                val testoPulsanteRandom = if (viewModel.isRaggioIllimitato) {
                    "R(andom)outy • Senza limiti"
                } else {
                    "R(andom)outy • Entro ${viewModel.formattaDistanza(viewModel.raggioRandomoutyKm)}"
                }

                Button(
                    onClick = {
                        metaSelezionata = null
                        destinazioneCasuale = meteCasuali.random()
                    },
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
                        "Meta suggerita (${viewModel.numeroPuntiInteresse} tappe • nessun limite):"
                    } else {
                        "Meta suggerita (${viewModel.numeroPuntiInteresse} tappe • entro ${viewModel.formattaDistanza(viewModel.raggioRandomoutyKm)}):"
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

private fun ottieniMapsApiKeyDaManifest(context: Context): String {
    return runCatching {
        val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getApplicationInfo(
                context.packageName,
                PackageManager.ApplicationInfoFlags.of(PackageManager.GET_META_DATA.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
        }
        appInfo.metaData?.getString("com.google.android.geo.API_KEY") ?: ""
    }.getOrDefault("")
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
private fun estraiComuneDaPlace(place: Place): String? {
    val componenti = place.addressComponents?.asList() ?: return null

    // In Italia e nella maggior parte dei Paesi il Comune corrisponde al tipo "locality"
    val comune = componenti.firstOrNull { "locality" in it.types }?.name
    if (!comune.isNullOrBlank()) return comune

    // Fallback per alcuni comuni frazionati dove Google usa "administrative_area_level_3"
    return componenti.firstOrNull { "administrative_area_level_3" in it.types }?.name
}
private fun estraiPaeseDaPlace(place: Place): String? {
    val componenti = place.addressComponents?.asList() ?: return null
    return componenti.firstOrNull { "country" in it.types }?.name
}

private fun avviaEsplorazioneVersoServer(
    viewModel: RoutyViewModel,
    scope: kotlinx.coroutines.CoroutineScope,
    destinazione: String,
    numeroTappe: Int,
    latitudine: Double?,
    longitudine: Double?,
    placeId: String?
) {
    scope.launch {
        try {
            val puntiGenerati = viewModel.eseguiConCaricamento(
                messaggio = "Creazione itinerario per $destinazione...",
                sottotitolo = "Stiamo selezionando $numeroTappe tappe adatte al tuo profilo."
            ) {
                // Attesa simulata (in futuro qui andrà la risposta reale del server)
                kotlinx.coroutines.delay(2000L)
                generaPuntiInteresseSimulati(
                    destinazione = destinazione,
                    numeroTappe = numeroTappe,
                    latBase = latitudine ?: 41.1171,
                    lngBase = longitudine ?: 16.8719
                )
            }

            viewModel.avviaNuovaEsplorazione(
                destinazione = destinazione,
                paese = "Italia",
                tappe = numeroTappe,
                latitudine = latitudine,
                longitudine = longitudine,
                placeId = placeId,
                puntiInteresse = puntiGenerati
            )
        } catch (e: Exception) {
            viewModel.mostraErroreDaEccezione(
                throwable = e,
                messaggioUtente = "Impossibile generare l'itinerario per $destinazione."
            )
        }
    }
}

private fun generaPuntiInteresseSimulati(
    destinazione: String,
    numeroTappe: Int,
    latBase: Double,
    lngBase: Double
): List<PuntoInteresse> {
    val modelli = listOf(
        Triple("Centro Storico di $destinazione", "Monumenti", "Passeggiata tra vicoli storici, piazze e architetture tipiche."),
        Triple("Museo Civico e Pinacoteca", "Musei", "Collezione permanente dedicata alla storia e all'arte locale."),
        Triple("Belvedere e Parco Urbano", "Natura", "Area verde panoramica ideale per una sosta rilassante."),
        Triple("Corso Principale e Botteghe", "Svago", "Cuore pulsante della città tra locali storici e artigianato."),
        Triple("Basilica e Cattedrale Antica", "Monumenti", "Uno dei luoghi simbolici più rappresentativi di $destinazione."),
        Triple("Lungomare / Passeggiata Panoramica", "Natura", "Percorso pedonale aperto con scorci suggestivi.")
    )

    return (1..numeroTappe).map { indice ->
        val (nome, categoria, descrizione) = modelli[(indice - 1) % modelli.size]
        val offsetLat = ((indice % 3) - 1) * 0.0045 + (indice * 0.0012)
        val offsetLng = (((indice + 1) % 3) - 1) * 0.0045 - (indice * 0.0010)

        PuntoInteresse(
            id = "${destinazione}_poi_$indice",
            ordine = indice,
            nome = if (indice > modelli.size) "$nome ($indice)" else nome,
            categoria = categoria,
            descrizione = descrizione,
            indirizzo = "$destinazione, Tappa $indice",
            latitudine = latBase + offsetLat,
            longitudine = lngBase + offsetLng,
            durataStimataMinuti = 30 + (indice % 3) * 15
        )
    }
}