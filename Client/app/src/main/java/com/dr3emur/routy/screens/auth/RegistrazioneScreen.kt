package com.dr3emur.routy.screens.auth

import android.hardware.camera2.CaptureFailure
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.dr3emur.routy.screens.IndicatoreSicurezzaPassword
import com.dr3emur.routy.RoutyPasswordValidator
import com.dr3emur.routy.RoutyWavyBackground
import com.dr3emur.routy.models.RoutyViewModel
import com.dr3emur.routy.models.Utente
import kotlinx.coroutines.launch

@Composable
fun RegistrazioneScreen(
    viewModel: RoutyViewModel,
    onRegistrationSuccess: () -> Unit,
    onRegistrationFailure: () -> Unit,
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
                // TODO: Implementare effettiva registrazione in RegistrazioneScreen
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
                                userId = -1, // l'userId effettivo verrà restituito dal server
                                nome = nome.trim(),
                                cognome = cognome.trim(),
                                dataDiNascita = dataDiNascita.trim(),
                                nomeUtente = nomeUtente.trim(),
                                email = email.trim(),
                                password = password
                            )
                            viewModel.viewModelScope.launch {
                                val erroreReg = viewModel.authLayer.registraUtente(nuovoUtente)
                                if (erroreReg != null) {
                                    errore = erroreReg
                                    onRegistrationFailure()
                                } else {
                                    onRegistrationSuccess()
                                }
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