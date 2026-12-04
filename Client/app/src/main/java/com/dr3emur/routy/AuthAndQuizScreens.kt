package com.dr3emur.routy

import android.content.Context
import android.os.Debug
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.application
import com.dr3emur.routy.httpclient.ApiModels.LoginRequest
import com.dr3emur.routy.httpclient.RetrofitClient
import kotlinx.coroutines.runBlocking
import retrofit2.awaitResponse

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
                            val client = viewModel.RoutyClient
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
                    } else if (viewModel.login(identificativo.trim(), password)) {
                        loginScope.launch {
                            try {
                                viewModel.RoutyClient.loginCall(LoginRequest(identificativo,password,"emailDiTest@gmail.com"))
                                onLoginSuccess()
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

@Composable
fun QuestionarioScreen(
    viewModel: RoutyViewModel,
    onQuizCompleted: () -> Unit
) {
    BackHandler(enabled = true) { }

    val domande = viewModel.domandeQuestionario
    var indiceCorrente by remember { mutableIntStateOf(0) }
    val risposteSelezionate = remember { mutableStateMapOf<Int, Int>() }

    val domandaAttuale = domande[indiceCorrente]
    val rispostaCorrente = risposteSelezionate[domandaAttuale.id]
    val progresso = (indiceCorrente + 1) / domande.size.toFloat()

    RoutyWavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Personalizziamo Routy",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Domanda ${indiceCorrente + 1} di ${domande.size} (obbligatoria)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { progresso },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = domandaAttuale.testoDomanda,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(20.dp))

                domandaAttuale.opzioni.forEachIndexed { index, testoOpzione ->
                    val selezionata = rispostaCorrente == index
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (selezionata) 2.dp else 1.dp,
                                color = if (selezionata) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { risposteSelezionate[domandaAttuale.id] = index },
                        color = if (selezionata) MaterialTheme.colorScheme.primaryContainer else Color.White.copy(alpha = 0.9f)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selezionata,
                                onClick = { risposteSelezionate[domandaAttuale.id] = index }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = testoOpzione,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (selezionata) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (indiceCorrente > 0) {
                    OutlinedButton(
                        onClick = { indiceCorrente-- },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Precedente")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Button(
                    onClick = {
                        if (indiceCorrente < domande.size - 1) {
                            indiceCorrente++
                        } else {
                            viewModel.salvaRisposteQuestionario(risposteSelezionate.toMap())
                            onQuizCompleted()
                        }
                    },
                    enabled = rispostaCorrente != null,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (indiceCorrente == domande.size - 1) "Completa e Inizia" else "Avanti")
                }
            }
        }
    }
}