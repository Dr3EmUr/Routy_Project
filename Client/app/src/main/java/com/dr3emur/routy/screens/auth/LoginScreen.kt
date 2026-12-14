package com.dr3emur.routy.screens.auth

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresExtension
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.dr3emur.routy.R
import com.dr3emur.routy.models.RoutyViewModel
import com.dr3emur.routy.RoutyWavyBackground
import com.dr3emur.routy.httpclient.ApiModels.LoginRequest
import kotlinx.coroutines.launch
import retrofit2.HttpException

@Composable
fun LoginScreen(
    viewModel: RoutyViewModel,
    onLoginSuccess: () -> Unit,
    onLoginFailure: () -> Unit,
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

            // TODO: Rimuovere interfaccia grafica di test per il client http una volta finiti i test di auth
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
                    } else {
                        loginScope.launch {
                            try {
                                viewModel.authLayer.login(identificativo,password)
                                viewModel.sincronizzaUtenteCorrente()
                                onLoginSuccess()
                            } catch (Ex: HttpException)
                            {
                                Log.w("LoginAttempt", "C'è stato un errore durante il login:")
                                Log.w("LoginAttempt", Ex.message())
                                messaggioErrore = when (Ex.code())
                                {
                                    404 -> "Utente non trovato"
                                    401 -> "Credenziali errate"
                                    else -> "C'è stato un errore durante il login"
                                }

                                onLoginFailure()
                            } catch (Ex: Exception) {
                                Log.w("LoginAttempt", "There was an error in login")
                                Log.w("LoginAttempt", Ex.message.toString())
                                messaggioErrore = "Impossibile contattare il server."
                                onLoginFailure()
                            }
                        }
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