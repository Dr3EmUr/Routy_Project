package com.dr3emur.routy.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewModelScope
import com.dr3emur.routy.RoutyPetrolio
import com.dr3emur.routy.RoutyVerdeBosco
import com.dr3emur.routy.RoutyWavyBackground
import com.dr3emur.routy.httpclient.ApiModels.CreaItinerarioRequest
import com.dr3emur.routy.httpclient.ApiModels.CreaItinerarioResponse
import com.dr3emur.routy.models.AreaRicercaNearby
import com.dr3emur.routy.models.PuntoInteresse
import com.dr3emur.routy.models.RoutyViewModel
import com.dr3emur.routy.models.calcolaAreaDaViewport
import com.dr3emur.routy.ottieniMapsApiKeyDaManifest
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompletePrediction
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.HttpException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds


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
    val coordinate: LatLng,
    val raggioMetri: Double? = null,
    val notaRisoluzione: String? = null
)

private sealed interface EsitoRisoluzioneArea {
    data class Successo(val place: Place, val nota: String) : EsitoRisoluzioneArea
    data class Errore(val messaggio: String) : EsitoRisoluzioneArea
}
private sealed interface EsitoRandomouty {
    data class Successo(val meta: MetaSelezionata) : EsitoRandomouty
    data class Errore(val messaggio: String) : EsitoRandomouty
}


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
        errorePlaces = null
        metaSelezionata = null

        val client = placesClient ?: return
        val campi = listOf(
            Place.Field.ID,
            Place.Field.DISPLAY_NAME,
            Place.Field.FORMATTED_ADDRESS,
            Place.Field.LOCATION,
            Place.Field.ADDRESS_COMPONENTS,
            Place.Field.VIEWPORT,
            Place.Field.TYPES
        )
        val fetchRequest = FetchPlaceRequest.builder(item.placeId, campi)
            .setSessionToken(sessionToken)
            .build()

        client.fetchPlace(fetchRequest)
            .addOnSuccessListener { response ->
                sessionToken = AutocompleteSessionToken.newInstance()
                val place = response.place
                val nomeTrovato = place.displayName ?: item.titoloPrincipale
                val tipi = place.placeTypes ?: emptyList()
                val isNazione = "country" in tipi
                val isRegione = "administrative_area_level_1" in tipi
                val codiceIso = estraiCodicePaeseDaPlace(place)

                if (!isNazione && !isRegione) {
                    val meta = costruisciMetaDaPlace(
                        place = place,
                        nomeRicercato = item.titoloPrincipale,
                        sottotitoloFallback = item.sottotitolo,
                        placeIdFallback = item.placeId
                    )
                    if (meta != null) {
                        errorePlaces = null
                        metaSelezionata = meta
                    } else {
                        metaSelezionata = null
                        errorePlaces = "Coordinate non disponibili per $nomeTrovato."
                    }
                    return@addOnSuccessListener
                }

                scope.launch {
                    val esitoRicerca = viewModel.eseguiConCaricamento<EsitoRisoluzioneArea>(
                        messaggio = if (isNazione) {
                            "Ricerca capitale di $nomeTrovato..."
                        } else {
                            "Ricerca capoluogo di $nomeTrovato..."
                        },
                        sottotitolo = "Individuazione della città principale."
                    ) {
                        val esito = if (isNazione) {
                            risolviCapitaleNazione(codiceIso)
                        } else {
                            risolviCapoluogoRegione(nomeTrovato, codiceIso)
                        }

                        if (esito == null) {
                            val messaggioErrore = if (isNazione) {
                                "Impossibile trovare la capitale di $nomeTrovato. Verifica la connessione o cerca direttamente una città."
                            } else {
                                "Impossibile trovare il capoluogo di $nomeTrovato. Verifica la connessione o cerca direttamente una città."
                            }
                            return@eseguiConCaricamento EsitoRisoluzioneArea.Errore(messaggioErrore)
                        }

                        val placeCitta = trovaPlacePerCitta(
                            placesClient = client,
                            nomeCitta = esito.nomeCitta,
                            codiceIsoPaese = codiceIso,
                            campi = campi
                        )

                        if (placeCitta == null) {
                            return@eseguiConCaricamento EsitoRisoluzioneArea.Errore(
                                "Individuata \"${esito.nomeCitta}\", ma impossibile recuperarne i dati su Google Maps."
                            )
                        }

                        EsitoRisoluzioneArea.Successo(
                            place = placeCitta,
                            nota = esito.descrizioneNota(nomeTrovato)
                        )
                    }

                    when (esitoRicerca) {
                        is EsitoRisoluzioneArea.Successo -> {
                            val meta = costruisciMetaDaPlace(
                                place = esitoRicerca.place,
                                nomeRicercato = item.titoloPrincipale,
                                sottotitoloFallback = item.sottotitolo,
                                placeIdFallback = item.placeId,
                                notaRisoluzione = esitoRicerca.nota
                            )
                            if (meta != null) {
                                errorePlaces = null
                                metaSelezionata = meta
                            } else {
                                metaSelezionata = null
                                errorePlaces = "Coordinate non disponibili per la città individuata."
                            }
                        }

                        is EsitoRisoluzioneArea.Errore -> {
                            metaSelezionata = null
                            errorePlaces = esitoRicerca.messaggio
                        }
                    }
                }
            }
            .addOnFailureListener { exc ->
                metaSelezionata = null
                errorePlaces = "Impossibile recuperare la posizione: ${exc.localizedMessage}"
            }
    }

    var erroreRouty by remember { mutableStateOf<String?>(null) }

    fun eseguiRoutyDaPosizione() {
        erroreRouty = null
        if (!isPosizioneAttiva(context)) {
            erroreRouty = "Attiva la posizione (GPS) sul dispositivo per avviare Routy."
            return
        }

        val raggioMetriScelto = viewModel.raggioRoutyKm * 1000.0
        val tappeScelte = viewModel.numeroPuntiInteresse

        scope.launch {
            val risultatoPosizione = viewModel.eseguiConCaricamento(
                messaggio = "Rilevamento posizione...",
                sottotitolo = "Stiamo recuperando le tue coordinate GPS."
            ) {
                val loc = ottieniPosizioneAttualeUtente(context)
                if (loc != null) {
                    val nome = ottieniNomeLocalitaDaCoordinate(context, loc.latitude, loc.longitude)
                    loc to nome
                } else {
                    null
                }
            }

            if (risultatoPosizione == null) {
                erroreRouty = "Impossibile rilevare la tua posizione attuale. Riprova tra poco."
                return@launch
            }

            val (location, nomeLocalita) = risultatoPosizione
            avviaEsplorazioneVersoServer(
                viewModel = viewModel,
                scope = scope,
                destinazione = ottieniNomeLocalitaDaIndirizzo(nomeLocalita),
                paese = nomeLocalita?.countryName,
                numeroTappe = tappeScelte,
                latitudine = location.latitude,
                longitudine = location.longitude,
                placeId = null,
                raggioMetri = raggioMetriScelto
            )
        }
    }

    val launcherPermessiRouty = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permessi ->
        val concesso = permessi[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permessi[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (concesso) {
            eseguiRoutyDaPosizione()
        } else {
            erroreRouty = "Permesso di posizione necessario per usare la funzione Routy."
        }
    }
    var erroreRandomouty by remember { mutableStateOf<String?>(null) }

    fun eseguiRandomouty() {
        erroreRandomouty = null
        val client = placesClient
        if (client == null) {
            erroreRandomouty = "API Key di Google Maps non trovata nel Manifest."
            return
        }

        val illimitato = viewModel.isRaggioIllimitato
        val raggioKm = viewModel.raggioRandomoutyKm.toDouble()
        val etichettaRaggio = viewModel.formattaDistanza(viewModel.raggioRandomoutyKm)
        val tappeScelte = viewModel.numeroPuntiInteresse

        if (!illimitato && raggioKm <= 0.0) {
            erroreRandomouty = "Raggio non valido. Controlla le impostazioni."
            return
        }

        if (!illimitato && !isPosizioneAttiva(context)) {
            erroreRandomouty = "Attiva la posizione (GPS) sul dispositivo per usare R(andom)outy con limite di distanza."
            return
        }

        scope.launch {
            val esito = viewModel.eseguiConCaricamento<EsitoRandomouty>(
                messaggio = "Scelta meta casuale...",
                sottotitolo = if (illimitato) {
                    "Cerchiamo una capitale casuale nel mondo."
                } else {
                    "Cerchiamo una città grande entro $etichettaRaggio."
                }
            ) {
                val posizione = if (illimitato) {
                    null
                } else {
                    ottieniPosizioneAttualeUtente(context)
                }

                if (!illimitato && posizione == null) {
                    return@eseguiConCaricamento EsitoRandomouty.Errore(
                        "Impossibile rilevare la tua posizione attuale. Riprova tra poco."
                    )
                }

                val raggioMetriMax = if (illimitato) null else raggioKm * 1000.0
                val candidati = trovaCandidatiCasuali(
                    latUtente = posizione?.latitude,
                    lonUtente = posizione?.longitude,
                    raggioKm = if (illimitato) null else raggioKm
                )

                if (candidati.isEmpty()) {
                    val msg = if (illimitato) {
                        "Impossibile recuperare una capitale casuale. Verifica la connessione e riprova."
                    } else {
                        "Nessuna città grande o capitale trovata entro $etichettaRaggio. Prova ad aumentare il raggio nelle Impostazioni."
                    }
                    return@eseguiConCaricamento EsitoRandomouty.Errore(msg)
                }

                val meta = selezionaMetaCasualeSuPlaces(
                    placesClient = client,
                    candidati = candidati,
                    latUtente = posizione?.latitude,
                    lonUtente = posizione?.longitude,
                    raggioMetriMax = raggioMetriMax
                )

                if (meta == null) {
                    return@eseguiConCaricamento EsitoRandomouty.Errore(
                        "Impossibile recuperare i dati della meta casuale su Google Maps. Riprova."
                    )
                }

                EsitoRandomouty.Successo(meta)
            }

            when (esito) {
                is EsitoRandomouty.Successo -> {
                    val meta = esito.meta
                    destinazioneCasuale = meta.comuneRiferimento
                    avviaEsplorazioneVersoServer(
                        viewModel = viewModel,
                        scope = scope,
                        paese = meta.paeseRiferimento,
                        destinazione = meta.comuneRiferimento,
                        numeroTappe = tappeScelte,
                        latitudine = meta.coordinate.latitude,
                        longitudine = meta.coordinate.longitude,
                        placeId = meta.placeId,
                        raggioMetri = meta.raggioMetri
                    )
                }

                is EsitoRandomouty.Errore -> {
                    erroreRandomouty = esito.messaggio
                }
            }
        }
    }

    val launcherPermessiRandomouty = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permessi ->
        val concesso = permessi[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permessi[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (concesso) {
            eseguiRandomouty()
        } else {
            erroreRandomouty = "Permesso di posizione necessario per cercare una meta casuale nel raggio impostato."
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
                // 1. Barra di ricerca + Tendina suggerimenti stile Maps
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

                            val testoSottotitolo = meta.notaRisoluzione
                                ?: if (!meta.nomeRicercato.equals(meta.comuneRiferimento, ignoreCase = true)) {
                                    "Punto selezionato: ${meta.nomeRicercato}"
                                } else {
                                    null
                                }

                            if (testoSottotitolo != null) {
                                Text(
                                    text = testoSottotitolo,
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
                                            paese = meta.paeseRiferimento,
                                            numeroTappe = viewModel.numeroPuntiInteresse,
                                            latitudine = meta.coordinate.latitude,
                                            longitudine = meta.coordinate.longitude,
                                            placeId = meta.placeId,
                                            raggioMetri = meta.raggioMetri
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
                                        viewModel.viewModelScope.launch {
                                            viewModel.toggleListaDesideri(
                                                destinazione = meta.comuneRiferimento,
                                                paese = meta.paeseRiferimento,
                                                tappe = viewModel.numeroPuntiInteresse,
                                                placeId = meta.placeId,
                                                latitudine = meta.coordinate.latitude,
                                                longitudine = meta.coordinate.longitude,
                                                raggioMetri = meta.raggioMetri
                                            )
                                        }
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

                // 4. Riquadro unico Routy (Slider raggio + Pulsante avvio da posizione utente)
                val stepsRouty = viewModel.stepDistanzaRouty
                val raggioRoutyKm = viewModel.raggioRoutyKm
                val indiceRaggioRouty = remember(raggioRoutyKm) {
                    val idx = stepsRouty.indexOf(raggioRoutyKm)
                    if (idx >= 0) idx else stepsRouty.indexOf(5f)
                }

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
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Raggio di ricerca Routy",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Esplora partendo dalla tua posizione attuale",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                modifier = Modifier.width(76.dp),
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
                                        text = viewModel.formattaDistanza(raggioRoutyKm),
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
                            value = indiceRaggioRouty.toFloat(),
                            onValueChange = { posizione ->
                                val nuovoIndice = posizione.roundToInt().coerceIn(0, stepsRouty.lastIndex)
                                viewModel.cambiaRaggioRouty(stepsRouty[nuovoIndice])
                            },
                            valueRange = 0f..stepsRouty.lastIndex.toFloat(),
                            steps = stepsRouty.size - 2
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = viewModel.formattaDistanza(1f),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = viewModel.formattaDistanza(50f),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        erroreRouty?.let { err ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                val hasFine = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED

                                if (hasFine || hasCoarse) {
                                    eseguiRoutyDaPosizione()
                                } else {
                                    erroreRouty = null
                                    launcherPermessiRouty.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Routy",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }


                // 5. Pulsante R(andom)outy
                val testoPulsanteRandom = if (viewModel.isRaggioIllimitato) {
                    "R(andom)outy • Senza limiti"
                } else {
                    "R(andom)outy • Entro ${viewModel.formattaDistanza(viewModel.raggioRandomoutyKm)}"
                }

                Button(
                    onClick = {
                        erroreRandomouty = null
                        metaSelezionata = null
                        destinazioneCasuale = null

                        if (viewModel.isRaggioIllimitato) {
                            eseguiRandomouty()
                        } else {
                            val hasFine = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val hasCoarse = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED

                            if (hasFine || hasCoarse) {
                                eseguiRandomouty()
                            } else {
                                launcherPermessiRandomouty.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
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

                erroreRandomouty?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                destinazioneCasuale?.let { meta ->
                    val intestazioneMeta = if (viewModel.isRaggioIllimitato) {
                        "Avvio viaggio (${viewModel.numeroPuntiInteresse} tappe • nessun limite):"
                    } else {
                        "Avvio viaggio (${viewModel.numeroPuntiInteresse} tappe • entro ${viewModel.formattaDistanza(viewModel.raggioRandomoutyKm)}):"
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

private enum class TipoRisoluzioneCitta {
    CAPITALE,
    CAPOLUOGO,
    PIU_POPOLOSA
}

private data class RisultatoRisoluzioneCitta(
    val nomeCitta: String,
    val tipo: TipoRisoluzioneCitta
) {
    fun descrizioneNota(nomeArea: String): String = when (tipo) {
        TipoRisoluzioneCitta.CAPITALE -> "Capitale di $nomeArea"
        TipoRisoluzioneCitta.CAPOLUOGO -> "Capoluogo di $nomeArea"
        TipoRisoluzioneCitta.PIU_POPOLOSA -> "Città più popolosa di $nomeArea"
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

private fun estraiCodicePaeseDaPlace(place: Place): String? {
    val componenti = place.addressComponents?.asList() ?: return null
    return componenti.firstOrNull { "country" in it.types }
        ?.shortName
        ?.uppercase(Locale.ROOT)
}

private fun costruisciMetaDaPlace(
    place: Place,
    nomeRicercato: String,
    sottotitoloFallback: String,
    placeIdFallback: String,
    notaRisoluzione: String? = null
): MetaSelezionata? {
    val coords = place.location ?: return null
    val nomeTrovato = place.displayName ?: nomeRicercato
    val comune = estraiComuneDaPlace(place) ?: nomeTrovato
    val paese = estraiPaeseDaPlace(place) ?: ""
    val viewport = place.viewport
    val area = if (viewport != null) {
        calcolaAreaDaViewport(
            viewport = viewport,
            types = place.placeTypes ?: emptyList()
        )
    } else {
        AreaRicercaNearby(
            centerLat = coords.latitude,
            centerLng = coords.longitude,
            radiusMetri = 3000.0
        )
    }

    return MetaSelezionata(
        placeId = place.id ?: placeIdFallback,
        nomeRicercato = nomeRicercato,
        comuneRiferimento = comune,
        paeseRiferimento = paese,
        indirizzoCompleto = place.formattedAddress ?: sottotitoloFallback,
        coordinate = coords,
        raggioMetri = area.radiusMetri,
        notaRisoluzione = notaRisoluzione
    )
}

private suspend fun risolviCapitaleNazione(codiceIso: String?): RisultatoRisoluzioneCitta? {
    val iso = codiceIso?.takeIf { it.matches(Regex("^[A-Z]{2}$")) } ?: return null
    return withContext(Dispatchers.IO) {
        try {
            // 1. Tentativo primario: REST Countries
            val testo = eseguiGetTesto("https://restcountries.com/v3.1/alpha/$iso?fields=capital")
                ?.trim()

            if (testo != null) {
                val obj = if (testo.startsWith("[")) {
                    JSONArray(testo).optJSONObject(0)
                } else {
                    JSONObject(testo)
                }

                val capitaleRest = obj?.optJSONArray("capital")
                    ?.optString(0)
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }

                if (capitaleRest != null) {
                    return@withContext RisultatoRisoluzioneCitta(
                        nomeCitta = capitaleRest,
                        tipo = TipoRisoluzioneCitta.CAPITALE
                    )
                }
            }

            // 2. Fallback dinamico: Wikidata (P297 = codice ISO, P36 = capitale)
            val queryWikidata = """
                SELECT ?capLabel WHERE {
                  ?paese wdt:P297 "$iso" ;
                         wdt:P36 ?cap .
                  SERVICE wikibase:label { bd:serviceParam wikibase:language "it,en". }
                } LIMIT 1
            """.trimIndent()

            val capitaleWikidata = eseguiSparqlSingoloValore(queryWikidata, "capLabel")
            capitaleWikidata?.let {
                RisultatoRisoluzioneCitta(it, TipoRisoluzioneCitta.CAPITALE)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }
}

private suspend fun risolviCapoluogoRegione(
    nomeRegione: String,
    codiceIsoPaese: String?
): RisultatoRisoluzioneCitta? {
    return withContext(Dispatchers.IO) {
        try {
            val nomePulito = nomeRegione.substringBefore("/").trim()
            val ids = (cercaIdWikidata(nomePulito, "it") + cercaIdWikidata(nomePulito, "en"))
                .distinct()
                .take(8)
            if (ids.isEmpty()) return@withContext null

            val valuesQid = ids.joinToString(" ") { "wd:$it" }
            val vincoloPaese = if (codiceIsoPaese != null && codiceIsoPaese.matches(Regex("^[A-Z]{2}$"))) {
                """
                ?paese wdt:P297 "$codiceIsoPaese" .
                ?regione wdt:P17 ?paese .
                """.trimIndent()
            } else {
                ""
            }

            // Prima le suddivisioni di primo livello (Q10864048), poi le entità amministrative generiche (Q56061)
            val classiAmministrative = listOf("wd:Q10864048", "wd:Q56061")

            // 1. Capoluogo ufficiale (P36)
            for (classe in classiAmministrative) {
                val queryCapoluogo = """
                    SELECT ?capLabel WHERE {
                      VALUES ?regione { $valuesQid }
                      $vincoloPaese
                      ?regione wdt:P31/wdt:P279* $classe ;
                               wdt:P36 ?cap .
                      SERVICE wikibase:label { bd:serviceParam wikibase:language "it,en". }
                    } LIMIT 1
                """.trimIndent()

                val capoluogo = eseguiSparqlSingoloValore(queryCapoluogo, "capLabel")
                if (capoluogo != null) {
                    return@withContext RisultatoRisoluzioneCitta(
                        nomeCitta = capoluogo,
                        tipo = TipoRisoluzioneCitta.CAPOLUOGO
                    )
                }
            }

            // 2. Fallback dinamico se non esiste un capoluogo ufficiale: città più popolosa (P1082)
            for (classe in classiAmministrative) {
                val queryPiuPopolosa = """
                    SELECT ?cittaLabel WHERE {
                      VALUES ?regione { $valuesQid }
                      $vincoloPaese
                      ?regione wdt:P31/wdt:P279* $classe .
                      { ?citta wdt:P131 ?regione . }
                      UNION
                      { ?citta wdt:P131/wdt:P131 ?regione . }
                      FILTER(?citta != ?regione)
                      VALUES ?tipo { wd:Q515 wd:Q3957 wd:Q15284 wd:Q486972 }
                      ?citta wdt:P31 ?tipo ;
                             wdt:P1082 ?pop .
                      SERVICE wikibase:label { bd:serviceParam wikibase:language "it,en". }
                    } ORDER BY DESC(?pop) LIMIT 1
                """.trimIndent()

                val piuPopolosa = eseguiSparqlSingoloValore(queryPiuPopolosa, "cittaLabel")
                if (piuPopolosa != null) {
                    return@withContext RisultatoRisoluzioneCitta(
                        nomeCitta = piuPopolosa,
                        tipo = TipoRisoluzioneCitta.PIU_POPOLOSA
                    )
                }
            }

            null
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }
}

private fun cercaIdWikidata(nome: String, lingua: String): List<String> {
    return try {
        val q = URLEncoder.encode(nome, "UTF-8")
        val url = "https://www.wikidata.org/w/api.php" +
                "?action=wbsearchentities&search=$q&language=$lingua&uselang=$lingua&type=item&limit=5&format=json"
        val risposta = eseguiGetTesto(url) ?: return emptyList()
        val array = JSONObject(risposta).optJSONArray("search") ?: return emptyList()
        buildList {
            for (i in 0 until array.length()) {
                val id = array.optJSONObject(i)?.optString("id").orEmpty()
                if (id.matches(Regex("^Q\\d+$"))) add(id)
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun eseguiSparqlSingoloValore(query: String, nomeVariabile: String): String? {
    return try {
        val q = URLEncoder.encode(query, "UTF-8")
        val url = "https://query.wikidata.org/sparql?format=json&query=$q"
        val risposta = eseguiGetTesto(
            urlString = url,
            accept = "application/sparql-results+json"
        ) ?: return null

        val primo = JSONObject(risposta)
            .optJSONObject("results")
            ?.optJSONArray("bindings")
            ?.optJSONObject(0)
            ?: return null

        primo.optJSONObject(nomeVariabile)
            ?.optString("value")
            ?.trim()
            ?.takeIf { it.isNotEmpty() && !it.matches(Regex("^Q\\d+$")) }
    } catch (_: Exception) {
        null
    }
}

private fun eseguiGetTesto(
    urlString: String,
    accept: String = "application/json",
    readTimeoutMs: Int = 8_000
): String? {
    val conn = (URL(urlString).openConnection() as? HttpURLConnection) ?: return null
    return try {
        conn.requestMethod = "GET"
        conn.connectTimeout = 5_000
        conn.readTimeout = readTimeoutMs
        conn.setRequestProperty("User-Agent", "RoutyApp/1.0 (Android)")
        conn.setRequestProperty("Accept", accept)
        if (conn.responseCode in 200..299) {
            conn.inputStream.bufferedReader().use { it.readText() }
        } else {
            null
        }
    } finally {
        conn.disconnect()
    }
}

private suspend fun trovaPlacePerCitta(
    placesClient: PlacesClient,
    nomeCitta: String,
    codiceIsoPaese: String?,
    campi: List<Place.Field>
): Place? {
    val token = AutocompleteSessionToken.newInstance()
    val predizioni = cercaPredizioniCitta(placesClient, nomeCitta, codiceIsoPaese, token, soloLocalita = true)
        .ifEmpty {
            cercaPredizioniCitta(placesClient, nomeCitta, codiceIsoPaese, token, soloLocalita = false)
        }

    val scelta = predizioni.firstOrNull {
        it.getPrimaryText(null).toString().equals(nomeCitta, ignoreCase = true)
    } ?: predizioni.firstOrNull() ?: return null

    return fetchPlaceSuspend(placesClient, scelta.placeId, campi, token)
}

private suspend fun cercaPredizioniCitta(
    placesClient: PlacesClient,
    nomeCitta: String,
    codiceIsoPaese: String?,
    sessionToken: AutocompleteSessionToken,
    soloLocalita: Boolean
): List<AutocompletePrediction> {
    val builder = FindAutocompletePredictionsRequest.builder()
        .setSessionToken(sessionToken)
        .setQuery(nomeCitta)

    if (!codiceIsoPaese.isNullOrBlank()) {
        builder.setCountries(listOf(codiceIsoPaese))
    }
    if (soloLocalita) {
        builder.setTypesFilter(listOf("locality"))
    }

    return suspendCancellableCoroutine { cont ->
        placesClient.findAutocompletePredictions(builder.build())
            .addOnSuccessListener { response ->
                if (cont.isActive) cont.resume(response.autocompletePredictions)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(emptyList())
            }
    }
}

private suspend fun fetchPlaceSuspend(
    placesClient: PlacesClient,
    placeId: String,
    campi: List<Place.Field>,
    sessionToken: AutocompleteSessionToken
): Place? {
    val request = FetchPlaceRequest.builder(placeId, campi)
        .setSessionToken(sessionToken)
        .build()

    return suspendCancellableCoroutine { cont ->
        placesClient.fetchPlace(request)
            .addOnSuccessListener { response ->
                if (cont.isActive) cont.resume(response.place)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(null)
            }
    }
}

fun avviaEsplorazioneVersoServer(
    viewModel: RoutyViewModel,
    scope: kotlinx.coroutines.CoroutineScope,
    destinazione: String,
    paese: String? = "Italia",
    numeroTappe: Int,
    latitudine: Double?,
    longitudine: Double?,
    placeId: String?,
    raggioMetri: Double? = null
) {
    val raggioDaUsare = raggioMetri ?: 3000.0


    scope.launch {
        try {

            if (latitudine == null || longitudine == null)
                throw Exception("Le coordinate del viaggio erano nulle")

            val viaggioGenerato = viewModel.eseguiConCaricamento<CreaItinerarioResponse>(
                messaggio = "Creazione itinerario per $destinazione...",
                sottotitolo = "Stiamo selezionando $numeroTappe tappe adatte al tuo profilo."
            ) {
                var paeseDaMandare = "Italia"
                if (paese != null)
                    paeseDaMandare = paese

                viewModel.routyClient.creaItinerario(
                    creaItinerarioRequest = CreaItinerarioRequest(
                        destinazione = destinazione,
                        paese = paeseDaMandare,
                        longitudine = latitudine, // da qualche parte vengono invertite smh
                        latitudine = longitudine,
                        raggioRicerca = raggioDaUsare,
                        numeroLuoghi = numeroTappe
                    )
                )
            }

            Log.d("TEST", viaggioGenerato.viaggio.destinazione)
            Log.d("TEST", viaggioGenerato.viaggio.puntiDiInteresse.size.toString())

            viewModel.avviaNuovaEsplorazione(
                viaggio = viaggioGenerato.viaggio
            )
        } catch (e: HttpException) {
            Log.w("CreaItinerarioRequest", "c'è stato un errore nel creare un nuovo viaggio")
            Log.w("CreaItinerarioRequest", e.message.toString())
            when (e.code()) {
                404 -> Log.w("Non siamo riusciti a trovare luoghi pertinenti", e.message.toString())
            }

        } catch (e: Exception) {
            Log.w("CreaItinerarioRequest", "c'è stato un errore nel creare un nuovo viaggio")
            Log.w("CreaItinerarioRequest", e.message.toString())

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
            expPremio = 50
        )
    }
}

private fun isPosizioneAttiva(context: Context): Boolean {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
    val gps = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
    val network = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
    return gps || network
}

@SuppressLint("MissingPermission")
suspend fun ottieniPosizioneAttualeUtente(context: Context): Location? {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        ?: return null

    val hasFine = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    if (!hasFine && !hasCoarse) return null

    val gpsAbilitato = runCatching {
        locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }.getOrDefault(false)
    val networkAbilitato = runCatching {
        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }.getOrDefault(false)

    val providerDisponibili = buildList {
        if (hasFine && gpsAbilitato) add(LocationManager.GPS_PROVIDER)
        if (networkAbilitato) add(LocationManager.NETWORK_PROVIDER)
    }

    if (providerDisponibili.isEmpty()) return null

    val executor = ContextCompat.getMainExecutor(context)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        for (provider in providerDisponibili) {
            val posizioneFresca = withTimeoutOrNull(6_000L.milliseconds) {
                suspendCancellableCoroutine<Location?> { cont ->
                    val cancellationSignal = CancellationSignal()
                    cont.invokeOnCancellation { cancellationSignal.cancel() }

                    try {
                        locationManager.getCurrentLocation(
                            provider,
                            cancellationSignal,
                            executor
                        ) { location ->
                            if (cont.isActive) cont.resume(location)
                        }
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
            if (posizioneFresca != null) return posizioneFresca
        }
    } else {
        for (provider in providerDisponibili) {
            val posizioneSingola = withTimeoutOrNull(6_000L.milliseconds) {
                suspendCancellableCoroutine<Location?> { cont ->
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            locationManager.removeUpdates(this)
                            if (cont.isActive) cont.resume(location)
                        }
                    }
                    cont.invokeOnCancellation {
                        runCatching { locationManager.removeUpdates(listener) }
                    }
                    try {
                        @Suppress("DEPRECATION")
                        locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
            if (posizioneSingola != null) return posizioneSingola
        }
    }

    return providerDisponibili
        .mapNotNull { provider ->
            runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
        }
        .maxByOrNull { it.time }
}

private suspend fun ottieniNomeLocalitaDaCoordinate(
    context: Context,
    latitudine: Double,
    longitudine: Double
): Address? {
    return withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        val geocoder = Geocoder(context, Locale.ITALY)
        try {
            val indirizzo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(3_000L.milliseconds) {
                    suspendCancellableCoroutine<Address?> { cont ->
                        geocoder.getFromLocation(latitudine, longitudine, 1) { addresses ->
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitudine, longitudine, 1)?.firstOrNull()
            }

            return@withContext indirizzo;

            /*indirizzo?.locality
                ?: indirizzo?.subAdminArea
                ?: indirizzo?.adminArea
                ?: "La tua posizione"*/
        } catch (_: Exception) {
            return@withContext null
        }
    }
}

private fun ottieniNomeLocalitaDaIndirizzo(indirizzo: Address?) : String
{
    return (indirizzo?.locality
        ?: indirizzo?.subAdminArea
        ?: indirizzo?.adminArea
        ?: "La tua posizione")
}
private data class CandidatoMetaCasuale(
    val nomeCitta: String,
    val codiceIsoPaese: String?,
    val latitudine: Double,
    val longitudine: Double,
    val isCapitale: Boolean,
    val distanzaMetri: Double = 0.0
)

private val REGEX_POINT_WKT = Regex("""Point\(\s*(-?\d+(?:\.\d+)?)\s+(-?\d+(?:\.\d+)?)\s*\)""")

private suspend fun trovaCandidatiCasuali(
    latUtente: Double?,
    lonUtente: Double?,
    raggioKm: Double?
): List<CandidatoMetaCasuale> {
    return withContext(Dispatchers.IO) {
        try {
            // 1. Nessun limite: capitale casuale mondiale (REST Countries -> backup Wikidata)
            if (raggioKm == null || latUtente == null || lonUtente == null) {
                val capitaliRest = runCatching { caricaCapitaliRestCountries() }.getOrDefault(emptyList())
                if (capitaliRest.isNotEmpty()) return@withContext capitaliRest
                return@withContext runCatching { caricaCapitaliWikidata() }.getOrDefault(emptyList())
            }

            val raggioMetriMax = raggioKm * 1000.0

            // 2. Raggio <= 250 km: prima città grandi/medie per popolazione su Wikidata
            if (raggioKm <= 250.0) {
                val citta = cercaCittaGrandiWikidata(latUtente, lonUtente, raggioKm)
                if (citta.isNotEmpty()) return@withContext citta

                // Fallback dentro lo stesso raggio: solo capitali
                return@withContext caricaCapitaliNelRaggio(latUtente, lonUtente, raggioMetriMax)
            }

            // 3. Raggio > 250 km: prima capitali dentro il raggio (veloce e senza timeout)
            val capitali = caricaCapitaliNelRaggio(latUtente, lonUtente, raggioMetriMax)
            if (capitali.isNotEmpty()) return@withContext capitali

            // Fallback se nessuna capitale ricade nel raggio: città grandi entro 250 km
            cercaCittaGrandiWikidata(latUtente, lonUtente, 250.0)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }
}

private fun cercaCittaGrandiWikidata(
    latUtente: Double,
    lonUtente: Double,
    raggioKm: Double
): List<CandidatoMetaCasuale> {
    val sogliePopolazione = when {
        raggioKm >= 120.0 -> listOf(100_000L, 50_000L, 20_000L)
        raggioKm >= 50.0 -> listOf(50_000L, 25_000L, 12_000L)
        else -> listOf(25_000L, 10_000L)
    }
    val raggioMetriMax = raggioKm * 1000.0

    for (minPop in sogliePopolazione) {
        val query = costruisciQueryCittaWikidata(
            lat = latUtente,
            lon = lonUtente,
            raggioKm = raggioKm,
            minPopolazione = minPop
        )
        val bindings = eseguiSparqlListaBindings(query, readTimeoutMs = 15_000) ?: continue
        val filtrati = estraiCandidatiDaBindings(bindings, "cittaLabel", isCapitale = false)
            .map { c ->
                c.copy(distanzaMetri = calcolaDistanzaMetri(latUtente, lonUtente, c.latitudine, c.longitudine))
            }
            .filter { it.distanzaMetri <= raggioMetriMax }

        if (filtrati.isNotEmpty()) {
            val distanti = filtrati.filter { it.distanzaMetri >= 2_000.0 }
            return if (distanti.isNotEmpty()) distanti else filtrati
        }
    }
    return emptyList()
}

private fun costruisciQueryCittaWikidata(
    lat: Double,
    lon: Double,
    raggioKm: Double,
    minPopolazione: Long
): String {
    val lonStr = String.format(Locale.US, "%.5f", lon)
    val latStr = String.format(Locale.US, "%.5f", lat)
    val raggioStr = String.format(Locale.US, "%.1f", raggioKm)

    return """
        SELECT DISTINCT ?cittaLabel ?coord ?pop ?iso WHERE {
          SERVICE wikibase:around {
            ?citta wdt:P625 ?coord .
            bd:serviceParam wikibase:center "Point($lonStr $latStr)"^^geo:wktLiteral .
            bd:serviceParam wikibase:radius "$raggioStr" .
          }
          VALUES ?tipo {
            wd:Q515 wd:Q1549591 wd:Q5119 wd:Q3957
            wd:Q747074 wd:Q484170 wd:Q2074737 wd:Q262166 wd:Q1093829
            wd:Q15284 wd:Q486972
          }
          ?citta wdt:P31 ?tipo ;
                 wdt:P1082 ?pop .
          FILTER(?pop >= $minPopolazione)
          OPTIONAL {
            ?citta wdt:P17 ?paese .
            ?paese wdt:P297 ?iso .
          }
          SERVICE wikibase:label { bd:serviceParam wikibase:language "it,en". }
        } ORDER BY DESC(?pop) LIMIT 80
    """.trimIndent()
}

private fun caricaCapitaliNelRaggio(
    latUtente: Double,
    lonUtente: Double,
    raggioMetriMax: Double
): List<CandidatoMetaCasuale> {
    val tutte = runCatching { caricaCapitaliRestCountries() }.getOrDefault(emptyList())
        .ifEmpty { runCatching { caricaCapitaliWikidata() }.getOrDefault(emptyList()) }

    val dentroRaggio = tutte
        .map { cap ->
            cap.copy(distanzaMetri = calcolaDistanzaMetri(latUtente, lonUtente, cap.latitudine, cap.longitudine))
        }
        .filter { it.distanzaMetri <= raggioMetriMax }

    if (dentroRaggio.isEmpty()) return emptyList()
    val distanti = dentroRaggio.filter { it.distanzaMetri >= 2_000.0 }
    return if (distanti.isNotEmpty()) distanti else dentroRaggio
}

private fun caricaCapitaliRestCountries(): List<CandidatoMetaCasuale> {
    val testo = eseguiGetTesto(
        urlString = "https://restcountries.com/v3.1/all?fields=cca2,capital,capitalInfo",
        readTimeoutMs = 10_000
    )?.trim() ?: return emptyList()

    if (!testo.startsWith("[")) return emptyList()

    val array = JSONArray(testo)
    return buildList {
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val iso = obj.optString("cca2").trim().uppercase(Locale.ROOT)
                .takeIf { it.matches(Regex("^[A-Z]{2}$")) }
            val capitale = obj.optJSONArray("capital")
                ?.optString(0)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: continue
            val latLng = obj.optJSONObject("capitalInfo")?.optJSONArray("latlng")
            val lat = if (latLng != null && latLng.length() >= 2) latLng.optDouble(0, Double.NaN) else Double.NaN
            val lon = if (latLng != null && latLng.length() >= 2) latLng.optDouble(1, Double.NaN) else Double.NaN

            if (!lat.isNaN() && !lon.isNaN() && lat in -90.0..90.0 && lon in -180.0..180.0) {
                add(
                    CandidatoMetaCasuale(
                        nomeCitta = capitale,
                        codiceIsoPaese = iso,
                        latitudine = lat,
                        longitudine = lon,
                        isCapitale = true
                    )
                )
            }
        }
    }.distinctBy { it.nomeCitta.lowercase(Locale.ROOT) }
}

private fun caricaCapitaliWikidata(): List<CandidatoMetaCasuale> {
    val query = """
        SELECT DISTINCT ?capLabel ?coord ?iso WHERE {
          ?paese wdt:P31 wd:Q3624078 ;
                 wdt:P36 ?cap .
          ?cap wdt:P625 ?coord .
          OPTIONAL { ?paese wdt:P297 ?iso . }
          SERVICE wikibase:label { bd:serviceParam wikibase:language "it,en". }
        } LIMIT 250
    """.trimIndent()

    val bindings = eseguiSparqlListaBindings(query, readTimeoutMs = 15_000) ?: return emptyList()
    return estraiCandidatiDaBindings(bindings, "capLabel", isCapitale = true)
}

private fun eseguiSparqlListaBindings(
    query: String,
    readTimeoutMs: Int = 12_000
): JSONArray? {
    return try {
        val q = URLEncoder.encode(query, "UTF-8")
        val url = "https://query.wikidata.org/sparql?format=json&query=$q"
        val risposta = eseguiGetTesto(
            urlString = url,
            accept = "application/sparql-results+json",
            readTimeoutMs = readTimeoutMs
        ) ?: return null

        JSONObject(risposta)
            .optJSONObject("results")
            ?.optJSONArray("bindings")
    } catch (_: Exception) {
        null
    }
}

private fun estraiCandidatiDaBindings(
    bindings: JSONArray,
    nomeVariabileLabel: String,
    isCapitale: Boolean
): List<CandidatoMetaCasuale> {
    return buildList {
        for (i in 0 until bindings.length()) {
            val row = bindings.optJSONObject(i) ?: continue
            val nome = row.optJSONObject(nomeVariabileLabel)
                ?.optString("value")
                ?.trim()
                ?.takeIf { it.isNotEmpty() && !it.matches(Regex("^Q\\d+$")) }
                ?: continue
            val wkt = row.optJSONObject("coord")?.optString("value").orEmpty()
            val match = REGEX_POINT_WKT.find(wkt) ?: continue
            val lon = match.groupValues[1].toDoubleOrNull() ?: continue
            val lat = match.groupValues[2].toDoubleOrNull() ?: continue
            val iso = row.optJSONObject("iso")
                ?.optString("value")
                ?.trim()
                ?.uppercase(Locale.ROOT)
                ?.takeIf { it.matches(Regex("^[A-Z]{2}$")) }

            if (lat in -90.0..90.0 && lon in -180.0..180.0) {
                add(
                    CandidatoMetaCasuale(
                        nomeCitta = nome,
                        codiceIsoPaese = iso,
                        latitudine = lat,
                        longitudine = lon,
                        isCapitale = isCapitale
                    )
                )
            }
        }
    }.distinctBy { it.nomeCitta.lowercase(Locale.ROOT) }
}

private suspend fun selezionaMetaCasualeSuPlaces(
    placesClient: PlacesClient,
    candidati: List<CandidatoMetaCasuale>,
    latUtente: Double?,
    lonUtente: Double?,
    raggioMetriMax: Double?
): MetaSelezionata? {
    val campi = listOf(
        Place.Field.ID,
        Place.Field.DISPLAY_NAME,
        Place.Field.FORMATTED_ADDRESS,
        Place.Field.LOCATION,
        Place.Field.ADDRESS_COMPONENTS,
        Place.Field.VIEWPORT,
        Place.Field.TYPES
    )

    for (candidato in candidati.shuffled().take(5)) {
        val place = trovaPlacePerCitta(
            placesClient = placesClient,
            nomeCitta = candidato.nomeCitta,
            codiceIsoPaese = candidato.codiceIsoPaese,
            campi = campi
        ) ?: continue

        val coordsPlace = place.location ?: continue
        if (latUtente != null && lonUtente != null && raggioMetriMax != null) {
            val distanzaReale = calcolaDistanzaMetri(
                lat1 = latUtente,
                lon1 = lonUtente,
                lat2 = coordsPlace.latitude,
                lon2 = coordsPlace.longitude
            )
            if (distanzaReale > raggioMetriMax) continue
        }

        val nota = if (candidato.isCapitale) {
            if (raggioMetriMax == null) "Capitale scelta casualmente" else "Capitale nel tuo raggio"
        } else {
            "Città scelta casualmente nel tuo raggio"
        }

        val meta = costruisciMetaDaPlace(
            place = place,
            nomeRicercato = place.displayName ?: candidato.nomeCitta,
            sottotitoloFallback = "",
            placeIdFallback = place.id ?: "",
            notaRisoluzione = nota
        )
        if (meta != null) return meta
    }

    return null
}

private fun calcolaDistanzaMetri(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {
    val risultato = FloatArray(1)
    Location.distanceBetween(lat1, lon1, lat2, lon2, risultato)
    return risultato[0].toDouble()
}

