package com.dr3emur.routy

import android.R.attr.mimeType
import com.dr3emur.routy.screens.FotocameraConvalidaScreen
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
import com.dr3emur.routy.httpclient.ApiModels.ValidazioneAiRequest
import com.dr3emur.routy.models.ErrorResponse
import com.dr3emur.routy.screens.EsplorazioneItinerarioScreen
import com.dr3emur.routy.screens.RoutyErrorScreen
import com.google.gson.Gson
import kotlinx.coroutines.delay
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.Response
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import kotlin.jvm.java
import kotlin.reflect.typeOf
import com.dr3emur.routy.models.ErroreApp
import com.dr3emur.routy.models.TipoErroreRouty
import com.dr3emur.routy.screens.ottieniPosizioneAttualeUtente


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
                        val poiFotocamera = routyViewModel.poiInAcquisizioneFoto

                        when {
                            erroreCorrente != null -> {
                                RoutyErrorScreen(
                                    errore = erroreCorrente,
                                    onChiudi = { routyViewModel.chiudiErrore() }
                                )
                            }
                            poiFotocamera != null -> {
                                FotocameraConvalidaScreen(
                                    poi = poiFotocamera,
                                    onAnnulla = { routyViewModel.chiudiFotocameraPoi() },
                                    onConfermaFoto = { fileFoto ->
                                        routyViewModel.chiudiFotocameraPoi()
                                        routyViewModel.viewModelScope.launch {
                                            try {
                                                val resBody = routyViewModel.eseguiConCaricamento(
                                                    messaggio = "Analisi foto in corso...",
                                                    sottotitolo = "Convalida di \"${poiFotocamera.nome}\" per assegnare i punti EXP."
                                                ) {
                                                    val fotoReqBody = fileFoto.asRequestBody(
                                                        "application/octet-stream".toMediaTypeOrNull()
                                                    )
                                                    val multipartFotoReqBdy = MultipartBody.Part.createFormData(
                                                        name = "foto",
                                                        filename = fileFoto.name,
                                                        body = fotoReqBody
                                                    )
                                                    val viaggio = routyViewModel.esplorazioneAttiva
                                                        ?: throw Error("Il viaggio richiesto era null")

                                                    val posizione =
                                                        ottieniPosizioneAttualeUtente(context = application)
                                                            ?: throw Exception("Impossibile ottenere le coordinate dell'utente..")

                                                    val metaData = ValidazioneAiRequest(
                                                        longitudine = posizione.longitude,
                                                        latitudine = posizione.latitude,
                                                        poiId = poiFotocamera.id,
                                                        viaggioId = viaggio.id,
                                                    )
                                                    val metaDataReqBody = Gson().toJson(metaData).toRequestBody()
                                                    routyViewModel.routyClient.convalidaTappaConFoto(multipartFotoReqBdy, metaDataReqBody)
                                                }

                                                if (resBody.valido) {
                                                    routyViewModel.aggiornaBadgeUserData(resBody.badgeUserData)
                                                    routyViewModel.segnaPoiComeConvalidato(poiFotocamera.id)
                                                } else {
                                                    routyViewModel.mostraErrore(
                                                        ErroreApp(
                                                            tipo = TipoErroreRouty.ERRORE_GENERICO,
                                                            titolo = "Foto non valida",
                                                            messaggio = "La foto scattata non corrisponde alla tappa richiesta. Riprova."
                                                        )
                                                    )
                                                }
                                            }catch (e: HttpException) {
                                                val rawError = e.response()?.errorBody()?.string()
                                                val errorMessage = try {
                                                    Gson().fromJson(rawError, ErrorResponse::class.java).error
                                                } catch (ex: Exception) {
                                                    "Impossibile convalidare la foto della tappa (messaggio vuoto)"
                                                }
                                                routyViewModel.mostraErroreDaEccezione(
                                                    throwable = e,
                                                    messaggioUtente = errorMessage
                                                )
                                            }
                                            catch (e: Exception) {
                                                routyViewModel.mostraErroreDaEccezione(
                                                    throwable = e,
                                                    messaggioUtente = "Impossibile convalidare la foto della tappa."
                                                )
                                            } finally {
                                                fileFoto.delete()
                                            }
                                        }
                                    }
                                )
                            }
                            esplorazioneCorrente != null -> {
                                EsplorazioneItinerarioScreen(
                                    viaggio = esplorazioneCorrente,
                                    onChiudiSchermata = {
                                        routyViewModel.chiudiSchermataEsplorazione()
                                    },
                                    onAnnullaEsplorazione = {
                                        routyViewModel.viewModelScope.launch {
                                            routyViewModel.annullaEsplorazioneCorrente()
                                        }
                                    },
                                    onApriFotocameraPoi = { poi ->
                                        routyViewModel.apriFotocameraPerPoi(poi)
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
                        routyViewModel.eseguiLogout()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}