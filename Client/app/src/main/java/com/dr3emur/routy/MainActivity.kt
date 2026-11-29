package com.dr3emur.routy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RoutyTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RoutyAppNavigation()
                }
            }
        }
    }
}

@Composable
fun RoutyAppNavigation(routyViewModel: RoutyViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        // 1. Schermata Login
        composable("login") {
            LoginScreen(
                viewModel = routyViewModel,
                onLoginSuccess = {
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("registrazione")
                }
            )
        }

        // 2. Schermata Registrazione
        composable("registrazione") {
            RegistrazioneScreen(
                viewModel = routyViewModel,
                onRegistrationSuccess = {
                    // Dopo la registrazione avvia il questionario obbligatorio
                    navController.navigate("questionario") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // 3. Questionario non skippabile (10 domande, 4 opzioni ciascuna)
        composable("questionario") {
            QuestionarioScreen(
                viewModel = routyViewModel,
                onQuizCompleted = {
                    navController.navigate("main") {
                        popUpTo("questionario") { inclusive = true }
                    }
                }
            )
        }

        // 4. Area Principale (parte dalla schermata Mappa)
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

        // 5. Schermata Ricerca Località + R(andom)outy
        composable("inizia_viaggio") {
            IniziaViaggioScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // 6. Schermata Impostazioni
        composable("impostazioni") {
            ImpostazioniScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    routyViewModel.logout()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}