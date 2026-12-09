package com.dr3emur.routy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dr3emur.routy.models.RoutyViewModel
import com.dr3emur.routy.screens.ImpostazioniScreen
import com.dr3emur.routy.screens.IniziaViaggioScreen
import com.dr3emur.routy.screens.MainContainerScreen
import com.dr3emur.routy.screens.questionario.QuestionarioScreen
import com.dr3emur.routy.screens.auth.LoginScreen
import com.dr3emur.routy.screens.auth.RegistrazioneScreen
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Box
import com.dr3emur.routy.screens.EsplorazioneItinerarioScreen
import com.dr3emur.routy.screens.RoutyErrorScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val routyViewModel: RoutyViewModel = viewModel()
            RoutyTheme(temaApp = routyViewModel.temaSelezionato) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val erroreCorrente = routyViewModel.erroreGlobale
                        val esplorazioneCorrente = routyViewModel.esplorazioneAttiva

                        when {
                            erroreCorrente != null -> {
                                RoutyErrorScreen(
                                    errore = erroreCorrente,
                                    onChiudi = { routyViewModel.chiudiErrore() }
                                )
                            }
                            esplorazioneCorrente != null -> {
                                EsplorazioneItinerarioScreen(
                                    viaggio = esplorazioneCorrente,
                                    onChiudiSchermata = {
                                        routyViewModel.chiudiSchermataEsplorazione()
                                    },
                                    onAnnullaEsplorazione = {
                                        routyViewModel.annullaEsplorazioneCorrente()
                                    }
                                )
                            }
                            else -> {
                                RoutyAppNavigation(routyViewModel = routyViewModel)
                            }
                        }

                        // Overlay di caricamento sopra a tutto
                        routyViewModel.statoCaricamento?.let { stato ->
                            RoutyLoadingOverlay(stato = stato)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoutyAppNavigation(routyViewModel: RoutyViewModel = viewModel()) {
    val navController = rememberNavController()

    val schermataIniziale = remember {
        if (routyViewModel.utenteCorrente != null) "main" else "login"
    }

    NavHost(
        navController = navController,
        startDestination = schermataIniziale
    ) {
        composable("login") {
            LoginScreen(
                viewModel = routyViewModel,
                onLoginSuccess = {
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onLoginFailure = {
                  // TODO: PER VINCENZO: In caso di errore di Login mettere qui il metodo per mostrare all'utente un errore di login
                },
                onNavigateToRegister = {
                    navController.navigate("registrazione")
                }
            )
        }

        composable("registrazione") {
            RegistrazioneScreen(
                viewModel = routyViewModel,
                onRegistrationSuccess = {
                    navController.navigate("questionario") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onRegistrationFailure = {
                    // Si potrebbe aggiungere qualcosa qui, non indispensabile dato che già un piccolo messaggio di errore viene mostrato
                },
                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable("questionario") {
            QuestionarioScreen(
                viewModel = routyViewModel,
                onQuizCompleted = {
                    navController.navigate("main") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable("main") {
            MainContainerScreen(
                viewModel = routyViewModel,
                onNavigateToStartTrip = {
                    navController.navigate("inizia_viaggio")
                },
                onNavigateToSettings = {
                    navController.navigate("impostazioni")
                }
            )
        }

        composable("inizia_viaggio") {
            IniziaViaggioScreen(
                viewModel = routyViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("impostazioni") {
            ImpostazioniScreen(
                viewModel = routyViewModel,
                onBack = { navController.popBackStack() },
                onRepeatQuiz = {
                    navController.navigate("questionario")
                },
                onLogout = {
                    routyViewModel.viewModelScope.launch {
                        routyViewModel.authLayer.logout()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}