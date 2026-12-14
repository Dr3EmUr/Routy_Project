package com.dr3emur.routy.screens.auth

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import com.dr3emur.routy.RoutyPasswordValidator
import com.dr3emur.routy.RoutyWavyBackground
import com.dr3emur.routy.models.RoutyViewModel
import com.dr3emur.routy.models.Utente
import com.dr3emur.routy.screens.IndicatoreSicurezzaPassword
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import retrofit2.HttpException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrazioneScreen(
    viewModel: RoutyViewModel,
    onRegistrationSuccess: () -> Unit,
    onRegistrationFailure: () -> Unit,
    onNavigateBackToLogin: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var cognome by remember { mutableStateOf("") }
    var dataDiNascitaMillis by remember { mutableStateOf<Long?>(null) }
    var mostraCalendario by remember { mutableStateOf(false) }
    var nomeUtente by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confermaPassword by remember { mutableStateOf("") }
    var errore by remember { mutableStateOf<String?>(null) }

    // Stringa mostrata all'utente nel campo di testo (ordine italiano: dd/MM/yyyy)
    val dataDiNascitaVisibile = remember(dataDiNascitaMillis) {
        dataDiNascitaMillis?.let { formattaDataItaliana(it) } ?: ""
    }

    // Impedisce di selezionare date future rispetto a oggi
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= System.currentTimeMillis()
            }
        }
    )

    val campoColori = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = Color.White.copy(alpha = 0.88f),
        focusedContainerColor = Color.White
    )

    if (mostraCalendario) {
        DatePickerDialog(
            onDismissRequest = { mostraCalendario = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dataDiNascitaMillis = millis
                            errore = null
                        }
                        mostraCalendario = false
                    }
                ) {
                    Text("Conferma", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostraCalendario = false }) {
                    Text("Annulla")
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = "Data di nascita",
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                    )
                }
            )
        }
    }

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

            // Campo Data di nascita: mostra dd/MM/yyyy all'utente
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = dataDiNascitaVisibile,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Data di nascita") },
                    placeholder = { Text("GG/MM/AAAA") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = campoColori,
                    trailingIcon = {
                        IconButton(onClick = { mostraCalendario = true }) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Seleziona data di nascita"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { mostraCalendario = true }
                )
            }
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
                        nome.isBlank() || cognome.isBlank() || dataDiNascitaMillis == null ||
                                nomeUtente.isBlank() || email.isBlank() || password.isBlank() -> {
                            errore = "Compila tutti i campi obbligatori."
                        }
                        errorePassword != null -> {
                            errore = errorePassword
                        }
                        password != confermaPassword -> {
                            errore = "Le password non coincidono."
                        }
                        else -> {
                            val nuovoUtente = Utente(
                                userId = -1,
                                nome = nome.trim(),
                                cognome = cognome.trim(),
                                // Inviata al server/PostgreSQL in formato yyyy/MM/dd
                                dataDiNascita = formattaDataDatabase(dataDiNascitaMillis!!),
                                username = nomeUtente.trim(),
                                email = email.trim(),
                                password = password
                            )
                            viewModel.viewModelScope.launch {
                                var messaggioErrore : String? = null
                                try
                                {
                                    viewModel.authLayer.registraUtente(nuovoUtente)
                                    viewModel.sincronizzaUtenteCorrente()
                                    onRegistrationSuccess()
                                }
                                catch (Ex: HttpException)
                                {
                                    Log.w("RegisterAttempt", "C'è stato un errore durante la registrazione:")
                                    Log.w("RegisterAttempt", Ex.message())
                                    val code = Ex.code()
                                    messaggioErrore = when (code) {
                                        409 -> "L'utente specificato esiste già (email/username duplicato)"
                                        400 -> "I dati inseriti non erano validi (controlla nome,pw,email o data di nascita)"
                                        else -> "c'è stato un errore"
                                    }
                                    onRegistrationFailure()
                                }
                                catch (Ex: Exception)
                                {
                                    Log.w("RegisterAttempt", "C'è stato un errore durante la registrazione:")
                                    Log.w("RegisterAttempt", Ex.message.toString())
                                    messaggioErrore = "Spiacenti, c'è stato un errore"
                                    onRegistrationFailure()
                                }

                                errore = messaggioErrore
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

// Formato visibile all'utente nella UI: GG/MM/AAAA
private fun formattaDataItaliana(millis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.ITALY).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}

// Formato inviato al backend/PostgreSQL: AAAA/MM/GG
private fun formattaDataDatabase(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy/MM/dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}

// Helper riutilizzabile (es. in ProfiloScreen) per convertire yyyy/MM/dd o yyyy-MM-dd in dd/MM/yyyy
fun formattaDataDbPerUtente(dataDb: String): String {
    val soloData = dataDb.substringBefore("T").trim()
    val parti = soloData.split("/", "-")
    return if (parti.size == 3 && parti[0].length == 4) {
        "${parti[2]}/${parti[1]}/${parti[0]}"
    } else {
        soloData
    }
}