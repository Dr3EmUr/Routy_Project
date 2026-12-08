package com.dr3emur.routy

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.dr3emur.routy.httpclient.ApiModels.LoginRequest
<<<<<<< HEAD
import com.dr3emur.routy.httpclient.RetrofitClient
import kotlinx.coroutines.runBlocking
import retrofit2.awaitResponse
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Attractions
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
=======
>>>>>>> http-client-and-auth

@Composable
fun LoginScreen(
    viewModel: RoutyViewModel,
    onLoginSuccess: () -> Unit,
    // TODO: create onLoginSuccess()
    onNavigateToRegister: () -> Unit
) {
    var identificativo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisibile by remember { mutableStateOf(false) }
    var messaggioErrore by remember { mutableStateOf<String?>(null) }

    val campoColori = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = Color.White.copy(alpha = 0.88f),
        focusedContainerColor = Color.White
    )

    RoutyWavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_routy),
                contentDescription = "Logo Routy - Go Explore",
                modifier = Modifier
                    .size(165.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Bentornato su Routy",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Esplora l'ignoto su misura per te",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // ---------------- interfaccia grafica di test per il client http -------------

            val scope = rememberCoroutineScope()
            var requestDebugText by remember { mutableStateOf("Send Request") }
            Button(
                onClick = ({
                    scope.launch {
                        try {
                            val client = viewModel.routyClient
                            requestDebugText = client.rootCall()

                        }
                        catch (Ex : Exception) {
                            Ex.message?.let { Log.w("HttpClientCall",it) }
                            requestDebugText = "C'è stato un errore"
                        }
                    }

            })) {
                Text(text = requestDebugText)
            }

            // ---------------- fine interfaccia di test per il client http -----------------

            Spacer(modifier = Modifier.height(28.dp))

            OutlinedTextField(
                value = identificativo,
                onValueChange = { identificativo = it; messaggioErrore = null },
                label = { Text("Email o Nome utente") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = campoColori,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; messaggioErrore = null },
                label = { Text("Password") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = campoColori,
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

            messaggioErrore?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(24.dp))

            val loginScope = rememberCoroutineScope()
            Button(
                onClick = {
                    if (identificativo.isBlank() || password.isBlank()) {
                        messaggioErrore = "Inserisci credenziali valide"
                    } else if (/*viewModel.login(identificativo.trim(), password)*/true) { // commented for testing
                        loginScope.launch {
                            try {
                                val token = viewModel.routyClient.loginCall(LoginRequest(identificativo,password,"emailDiTest@gmail.com"))
                                viewModel.tokenManager.saveToken(token)
                                //onLoginSuccess() commented for testing
                            } catch (Ex : Exception)
                            {
                                Log.w("LoginAttempt","There was an error in login")
                                Log.w("LoginAttempt",Ex.message.toString())
                                //TODO: Implement OnLoginFail()
                            }

                        }


                    } else {
                        messaggioErrore = "Credenziali errate (prova: mario@routy.app / Password123)"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Accedi", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = onNavigateToRegister) {
                Text("Non hai un account? Registrati")
            }
        }
    }
}

@Composable
fun RegistrazioneScreen(
    viewModel: RoutyViewModel,
    onRegistrationSuccess: () -> Unit,
    onNavigateBackToLogin: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var cognome by remember { mutableStateOf("") }
    var dataDiNascita by remember { mutableStateOf("") }
    var nomeUtente by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confermaPassword by remember { mutableStateOf("") }
    var errore by remember { mutableStateOf<String?>(null) }

    val campoColori = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = Color.White.copy(alpha = 0.88f),
        focusedContainerColor = Color.White
    )

    RoutyWavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Crea il tuo account Routy",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Inserisci le tue generalità per iniziare",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it; errore = null },
                label = { Text("Nome") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = campoColori,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = cognome,
                onValueChange = { cognome = it; errore = null },
                label = { Text("Cognome") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = campoColori,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = dataDiNascita,
                onValueChange = { dataDiNascita = it; errore = null },
                label = { Text("Data di nascita (GG/MM/AAAA)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = campoColori,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = nomeUtente,
                onValueChange = { nomeUtente = it; errore = null },
                label = { Text("Nome utente") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = campoColori,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errore = null },
                label = { Text("Email") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = campoColori,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errore = null },
                label = { Text("Password") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = campoColori,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            IndicatoreSicurezzaPassword(password = password)
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = confermaPassword,
                onValueChange = { confermaPassword = it; errore = null },
                label = { Text("Conferma password") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = campoColori,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            errore?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val errorePassword = RoutyPasswordValidator.valida(password)
                    when {
                        nome.isBlank() || cognome.isBlank() || dataDiNascita.isBlank() ||
                                nomeUtente.isBlank() || email.isBlank() || password.isBlank() -> {
                            errore = "Compila tutti i campi obbligatori."
                        }
                        password != confermaPassword -> {
                            errore = "Le password non coincidono."
                        }
                        else -> {
                            val nuovoUtente = Utente(
                                nome = nome.trim(),
                                cognome = cognome.trim(),
                                dataDiNascita = dataDiNascita.trim(),
                                nomeUtente = nomeUtente.trim(),
                                email = email.trim(),
                                password = password
                            )
                            val erroreReg = viewModel.registraUtente(nuovoUtente)
                            if (erroreReg != null) {
                                errore = erroreReg
                            } else {
                                onRegistrationSuccess()
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Continua al Questionario", fontWeight = FontWeight.SemiBold)
            }

            TextButton(onClick = onNavigateBackToLogin) {
                Text("Hai già un account? Torna al Login")
            }
        }
    }
}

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
                Button(
                    onClick = {
                        if (!isUltimaDomanda) {
                            indiceCorrente++
                        } else {
                            viewModel.salvaRisposteQuestionario(risposteDate)
                            mostraSchermataArchetipo = true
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
private data class TemaVisivoArchetipo(
    val coloreCieloAlto: Color,
    val coloreCieloBasso: Color,
    val coloreAccento: Color,
    val coloreSagoma: Color,
    val iconaCentrale: ImageVector,
    val iconaLaterale: ImageVector
)

@Composable
fun RisultatoArchetipoScreen(
    utente: Utente,
    temaSelezionato: TemaApp = TemaApp.SISTEMA,
    onIniziaEsplorazione: () -> Unit
) {
    val isDarkTheme = when (temaSelezionato) {
        TemaApp.CHIARO -> false
        TemaApp.SCURO -> true
        TemaApp.SISTEMA -> isSystemInDarkTheme()
    }

    val archetipo = utente.archetipo
    val tema = remember(archetipo) { ottieniTemaVisivoArchetipo(archetipo) }

    // Animazione morbida di comparsa
    val animazioneIngresso = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animazioneIngresso.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }

    val trattiOrdinati = remember(utente) {
        listOf(
            "Musei" to (utente.musei * 100).roundToInt(),
            "Monumenti" to (utente.monumenti * 100).roundToInt(),
            "Natura" to (utente.natura * 100).roundToInt(),
            "Svago" to (utente.svago * 100).roundToInt()
        ).sortedByDescending { it.second }
    }

    // Palette adattiva (Chiaro vs Scuro)
    val coloriSfondo = if (isDarkTheme) {
        listOf(Color(0xFF0B1D1D), Color(0xFF0E2424), Color(0xFF122C2C))
    } else {
        listOf(Color(0xFFF5F9F7), Color(0xFFEBF3EF), Color(0xFFE0ECE7))
    }
    val coloreCurvaTopografica = if (isDarkTheme) {
        Color(0xFF285250).copy(alpha = 0.35f)
    } else {
        Color(0xFF285250).copy(alpha = 0.14f)
    }
    val superficieCard = if (isDarkTheme) {
        Color(0xFF153232).copy(alpha = 0.9f)
    } else {
        Color.White.copy(alpha = 0.92f)
    }
    val oroAntico = if (isDarkTheme) Color(0xFFD8B878) else Color(0xFFC29640)
    val coloreAccento = if (isDarkTheme) Color(0xFF72C2A1) else Color(0xFF1B4D4B)
    val coloreTestoTitolo = if (isDarkTheme) Color(0xFFF3F6F4) else Color(0xFF0E2424)
    val coloreTestoDescrizione = if (isDarkTheme) Color(0xFFD8E4E0) else Color(0xFF2B4442)
    val coloreTestoIntestazione = if (isDarkTheme) Color(0xFFE6ECEA) else Color(0xFF14302E)
    val sfondoPulsanteChiudi = if (isDarkTheme) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF0E2424).copy(alpha = 0.06f)
    }
    val bordoPulsanteChiudi = if (isDarkTheme) {
        Color.White.copy(alpha = 0.18f)
    } else {
        Color(0xFF0E2424).copy(alpha = 0.15f)
    }
    val coloreContenutoPulsantePrincipale = if (isDarkTheme) Color(0xFF0B221D) else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = coloriSfondo))
    ) {
        // Linee topografiche di sfondo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            for (i in 0..5) {
                val offsetY = h * (0.18f + i * 0.14f)
                val path = Path().apply {
                    moveTo(0f, offsetY)
                    cubicTo(
                        w * 0.3f, offsetY - 45f,
                        w * 0.65f, offsetY + 55f,
                        w, offsetY - 20f
                    )
                }
                drawPath(path = path, color = coloreCurvaTopografica, style = Stroke(width = 2f))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barra superiore con pulsante chiusura e titolo
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onIniziaEsplorazione,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(sfondoPulsanteChiudi)
                        .border(1.dp, bordoPulsanteChiudi, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Chiudi",
                        tint = coloreTestoIntestazione,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "Il Tuo Archetipo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = coloreTestoIntestazione
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Medaglione illustrato a tema con bussole satelliti
            Box(
                modifier = Modifier
                    .scale(0.86f + 0.14f * animazioneIngresso.value)
                    .graphicsLayer { alpha = animazioneIngresso.value }
            ) {
                MedaglioneArchetipo(
                    archetipo = archetipo,
                    tema = tema,
                    coloreGhiera = oroAntico
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Nome Archetipo affiancato dalle icone a tema
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.graphicsLayer { alpha = animazioneIngresso.value }
            ) {
                Icon(
                    imageVector = tema.iconaLaterale,
                    contentDescription = null,
                    tint = coloreAccento,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = archetipo.titolo.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = coloreTestoTitolo,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = tema.iconaLaterale,
                    contentDescription = null,
                    tint = coloreAccento,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card descrizione abitudini di viaggio
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = animazioneIngresso.value },
                shape = RoundedCornerShape(16.dp),
                color = superficieCard,
                border = BorderStroke(1.dp, oroAntico.copy(alpha = 0.45f)),
                shadowElevation = if (isDarkTheme) 0.dp else 2.dp
            ) {
                Text(
                    text = archetipo.descrizioneAbitudini,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = coloreTestoDescrizione,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Sezione "I tuoi tratti:"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = animazioneIngresso.value },
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "I tuoi tratti:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = coloreTestoIntestazione
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    trattiOrdinati.forEachIndexed { index, (etichetta, percentuale) ->
                        val isDominante = index == 0
                        val sfondoPillola = when {
                            isDominante && isDarkTheme -> coloreAccento.copy(alpha = 0.22f)
                            isDominante && !isDarkTheme -> coloreAccento.copy(alpha = 0.14f)
                            isDarkTheme -> Color.White.copy(alpha = 0.08f)
                            else -> Color(0xFF0E2424).copy(alpha = 0.06f)
                        }
                        val bordoPillola = when {
                            isDominante && isDarkTheme -> coloreAccento.copy(alpha = 0.7f)
                            isDominante && !isDarkTheme -> coloreAccento.copy(alpha = 0.55f)
                            isDarkTheme -> Color.White.copy(alpha = 0.16f)
                            else -> Color(0xFF0E2424).copy(alpha = 0.14f)
                        }
                        val testoPillola = when {
                            isDominante && isDarkTheme -> Color(0xFFB7F0D6)
                            isDominante && !isDarkTheme -> Color(0xFF133B39)
                            isDarkTheme -> Color(0xFFCFDAD6)
                            else -> Color(0xFF385250)
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            color = sfondoPillola,
                            border = BorderStroke(width = 1.dp, color = bordoPillola)
                        ) {
                            Text(
                                text = "$etichetta $percentuale%",
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = if (isDominante) FontWeight.Bold else FontWeight.Medium,
                                color = testoPillola,
                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))

            // Pulsante principale di avvio
            Button(
                onClick = onIniziaEsplorazione,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = coloreAccento,
                    contentColor = coloreContenutoPulsantePrincipale
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "INIZIA L'ESPLORAZIONE",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, coloreContenutoPulsantePrincipale, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MedaglioneArchetipo(
    archetipo: ArchetipoViaggiatore,
    tema: TemaVisivoArchetipo,
    coloreGhiera: Color
) {
    Box(
        modifier = Modifier.size(244.dp),
        contentAlignment = Alignment.Center
    ) {
        // Cerchio illustrato principale
        Box(
            modifier = Modifier
                .size(224.dp)
                .clip(CircleShape)
                .border(3.dp, coloreGhiera, CircleShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Cielo sfumato a tema
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(tema.coloreCieloAlto, tema.coloreCieloBasso)
                    )
                )

                // Astro / bagliore di sfondo
                drawCircle(
                    color = tema.coloreAccento.copy(alpha = 0.25f),
                    radius = w * 0.26f,
                    center = Offset(w * 0.65f, h * 0.28f)
                )
                drawCircle(
                    color = Color(0xFFFFF5DC).copy(alpha = 0.85f),
                    radius = w * 0.065f,
                    center = Offset(w * 0.65f, h * 0.28f)
                )

                // Stelle / particelle discrete nel cielo
                val puntiLuce = listOf(
                    Offset(0.28f, 0.22f),
                    Offset(0.42f, 0.16f),
                    Offset(0.52f, 0.24f),
                    Offset(0.78f, 0.20f),
                    Offset(0.35f, 0.32f)
                )
                puntiLuce.forEach { pt ->
                    drawCircle(
                        color = Color.White.copy(alpha = 0.65f),
                        radius = 2.2f,
                        center = Offset(w * pt.x, h * pt.y)
                    )
                }

                // Scenografia specifica dell'archetipo
                disegnaScenografiaArchetipo(archetipo, tema)

                // Ghiera interna graduata stile astrolabio
                drawCircle(
                    color = coloreGhiera.copy(alpha = 0.55f),
                    radius = (w / 2f) - 10.dp.toPx(),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }

            // Emblema centrale sobrio
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-6).dp)
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0E2424).copy(alpha = 0.72f))
                    .border(1.5.dp, coloreGhiera.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tema.iconaCentrale,
                    contentDescription = null,
                    tint = coloreGhiera,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Bussola decorativa in alto a destra
        MiniBussolaDecorativa(
            coloreGhiera = coloreGhiera,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-6).dp, y = 10.dp)
                .size(48.dp)
        )

        // Bussola decorativa in basso a destra
        MiniBussolaDecorativa(
            coloreGhiera = coloreGhiera,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-6).dp, y = (-10).dp)
                .size(44.dp)
        )
    }
}

@Composable
private fun MiniBussolaDecorativa(
    coloreGhiera: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val raggio = size.minDimension / 2f
        val centro = Offset(size.width / 2f, size.height / 2f)

        drawCircle(color = Color(0xFF132929), radius = raggio, center = centro)
        drawCircle(
            color = coloreGhiera,
            radius = raggio - 1.5.dp.toPx(),
            center = centro,
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFF3EAD8),
            radius = raggio * 0.72f,
            center = centro
        )

        // Rosa dei venti a 8 punte
        for (i in 0 until 8) {
            val angolo = i * 45f
            val lunghezza = if (i % 2 == 0) raggio * 0.64f else raggio * 0.40f
            rotate(degrees = angolo, pivot = centro) {
                val punta = Path().apply {
                    moveTo(centro.x, centro.y - lunghezza)
                    lineTo(centro.x + raggio * 0.13f, centro.y)
                    lineTo(centro.x - raggio * 0.13f, centro.y)
                    close()
                }
                drawPath(
                    path = punta,
                    color = if (i % 2 == 0) Color(0xFF1A3636) else coloreGhiera
                )
            }
        }
        drawCircle(color = coloreGhiera, radius = raggio * 0.12f, center = centro)
    }
}

private fun DrawScope.disegnaScenografiaArchetipo(
    archetipo: ArchetipoViaggiatore,
    tema: TemaVisivoArchetipo
) {
    val w = size.width
    val h = size.height

    when (archetipo) {
        ArchetipoViaggiatore.ANIMA_VERDE -> {
            // Catena montuosa + bosco di conifere
            val montagne = Path().apply {
                moveTo(0f, h * 0.72f)
                lineTo(w * 0.24f, h * 0.48f)
                lineTo(w * 0.45f, h * 0.64f)
                lineTo(w * 0.70f, h * 0.44f)
                lineTo(w, h * 0.70f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(montagne, color = tema.coloreSagoma.copy(alpha = 0.75f))

            val collina = Path().apply {
                moveTo(0f, h * 0.76f)
                quadraticTo(w * 0.5f, h * 0.64f, w, h * 0.78f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(collina, color = tema.coloreSagoma)
        }

        ArchetipoViaggiatore.CACCIATORE_ARTE -> {
            // Archi di galleria e fascio di luce museale
            drawRect(
                color = tema.coloreSagoma,
                topLeft = Offset(0f, h * 0.74f),
                size = Size(w, h * 0.26f)
            )
            val colonne = listOf(0.22f, 0.40f, 0.60f, 0.78f)
            colonne.forEach { xRatio ->
                drawRect(
                    color = tema.coloreSagoma.copy(alpha = 0.85f),
                    topLeft = Offset(w * xRatio - 8f, h * 0.44f),
                    size = Size(16f, h * 0.32f)
                )
            }
            // Frontone classico
            val timpano = Path().apply {
                moveTo(w * 0.14f, h * 0.44f)
                lineTo(w * 0.50f, h * 0.30f)
                lineTo(w * 0.86f, h * 0.44f)
                close()
            }
            drawPath(timpano, color = tema.coloreSagoma)
        }

        ArchetipoViaggiatore.CULTORE_PATRIMONIO -> {
            // Profilo di castello con merlature e torre
            val mura = Path().apply {
                moveTo(0f, h * 0.72f)
                lineTo(w * 0.22f, h * 0.72f)
                lineTo(w * 0.22f, h * 0.52f)
                lineTo(w * 0.36f, h * 0.52f)
                lineTo(w * 0.36f, h * 0.62f)
                lineTo(w * 0.62f, h * 0.62f)
                lineTo(w * 0.62f, h * 0.46f)
                lineTo(w * 0.78f, h * 0.46f)
                lineTo(w * 0.78f, h * 0.72f)
                lineTo(w, h * 0.72f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(mura, color = tema.coloreSagoma)
        }

        ArchetipoViaggiatore.CERCATORE_ESPERIENZE -> {
            // Ruota panoramica stilizzata + profilo urbano
            val centroRuota = Offset(w * 0.5f, h * 0.56f)
            val raggioRuota = w * 0.22f
            drawCircle(
                color = tema.coloreAccento.copy(alpha = 0.7f),
                radius = raggioRuota,
                center = centroRuota,
                style = Stroke(width = 3f)
            )
            for (i in 0 until 8) {
                val rad = (i * 45.0) * PI / 180.0
                drawLine(
                    color = tema.coloreAccento.copy(alpha = 0.5f),
                    start = centroRuota,
                    end = Offset(
                        centroRuota.x + (cos(rad) * raggioRuota).toFloat(),
                        centroRuota.y + (sin(rad) * raggioRuota).toFloat()
                    ),
                    strokeWidth = 2f
                )
            }
            drawRect(
                color = tema.coloreSagoma,
                topLeft = Offset(0f, h * 0.74f),
                size = Size(w, h * 0.26f)
            )
        }

        ArchetipoViaggiatore.UMANISTA -> {
            // Cupola rinascimentale + profilo storico
            drawArc(
                color = tema.coloreSagoma.copy(alpha = 0.85f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.25f, h * 0.38f),
                size = Size(w * 0.50f, h * 0.42f)
            )
            drawRect(
                color = tema.coloreSagoma,
                topLeft = Offset(0f, h * 0.72f),
                size = Size(w, h * 0.28f)
            )
        }

        ArchetipoViaggiatore.SPIRITO_LIBERO -> {
            // Onde costiere e promontorio
            val promontorio = Path().apply {
                moveTo(0f, h * 0.62f)
                quadraticTo(w * 0.35f, h * 0.54f, w * 0.58f, h * 0.72f)
                lineTo(0f, h * 0.72f)
                close()
            }
            drawPath(promontorio, color = tema.coloreSagoma.copy(alpha = 0.8f))

            drawRect(
                color = tema.coloreSagoma,
                topLeft = Offset(0f, h * 0.72f),
                size = Size(w, h * 0.28f)
            )
            drawLine(
                color = tema.coloreAccento.copy(alpha = 0.6f),
                start = Offset(w * 0.18f, h * 0.80f),
                end = Offset(w * 0.82f, h * 0.80f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }

        ArchetipoViaggiatore.GIRAMONDO -> {
            // Meridiani e paralleli cartografici + orizzonte
            drawCircle(
                color = tema.coloreAccento.copy(alpha = 0.35f),
                radius = w * 0.30f,
                center = Offset(w * 0.5f, h * 0.55f),
                style = Stroke(width = 2f)
            )
            drawOval(
                color = tema.coloreAccento.copy(alpha = 0.35f),
                topLeft = Offset(w * 0.35f, h * 0.25f),
                size = Size(w * 0.30f, h * 0.60f),
                style = Stroke(width = 2f)
            )
            drawRect(
                color = tema.coloreSagoma,
                topLeft = Offset(0f, h * 0.74f),
                size = Size(w, h * 0.26f)
            )
        }
    }
}

private fun ottieniTemaVisivoArchetipo(archetipo: ArchetipoViaggiatore): TemaVisivoArchetipo {
    return when (archetipo) {
        ArchetipoViaggiatore.CACCIATORE_ARTE -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF1D243B),
            coloreCieloBasso = Color(0xFF6B4E71),
            coloreAccento = Color(0xFFE8B86D),
            coloreSagoma = Color(0xFF141829),
            iconaCentrale = Icons.Default.Palette,
            iconaLaterale = Icons.Default.Palette
        )
        ArchetipoViaggiatore.CULTORE_PATRIMONIO -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF2B2118),
            coloreCieloBasso = Color(0xFF8C6239),
            coloreAccento = Color(0xFFE6C280),
            coloreSagoma = Color(0xFF1C140D),
            iconaCentrale = Icons.Default.AccountBalance,
            iconaLaterale = Icons.Default.AccountBalance
        )
        ArchetipoViaggiatore.ANIMA_VERDE -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF16322E),
            coloreCieloBasso = Color(0xFFC89B54),
            coloreAccento = Color(0xFF88D498),
            coloreSagoma = Color(0xFF112922),
            iconaCentrale = Icons.Default.Park,
            iconaLaterale = Icons.Default.Park
        )
        ArchetipoViaggiatore.CERCATORE_ESPERIENZE -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF142E3D),
            coloreCieloBasso = Color(0xFF2E7D8C),
            coloreAccento = Color(0xFFF4A261),
            coloreSagoma = Color(0xFF0E202B),
            iconaCentrale = Icons.Default.Attractions,
            iconaLaterale = Icons.Default.Attractions
        )
        ArchetipoViaggiatore.UMANISTA -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF23253A),
            coloreCieloBasso = Color(0xFF7D5A50),
            coloreAccento = Color(0xFFE5C185),
            coloreSagoma = Color(0xFF171826),
            iconaCentrale = Icons.Default.AutoStories,
            iconaLaterale = Icons.Default.AutoStories
        )
        ArchetipoViaggiatore.SPIRITO_LIBERO -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF133A3E),
            coloreCieloBasso = Color(0xFFD48C46),
            coloreAccento = Color(0xFF7BDFF2),
            coloreSagoma = Color(0xFF0E292C),
            iconaCentrale = Icons.Default.WbSunny,
            iconaLaterale = Icons.Default.WbSunny
        )
        ArchetipoViaggiatore.GIRAMONDO -> TemaVisivoArchetipo(
            coloreCieloAlto = Color(0xFF132A2E),
            coloreCieloBasso = Color(0xFF3E6B6B),
            coloreAccento = Color(0xFFD8B878),
            coloreSagoma = Color(0xFF0D1D20),
            iconaCentrale = Icons.Default.Public,
            iconaLaterale = Icons.Default.Public
        )
    }
}