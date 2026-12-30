package com.dr3emur.routy.models

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dr3emur.routy.AuthLayer
import com.dr3emur.routy.MotoreProfilazioneRouty
import com.dr3emur.routy.httpclient.ApiModels.CreaItinerarioRequest
import com.dr3emur.routy.httpclient.ApiModels.CreaItinerarioResponse
import com.dr3emur.routy.httpclient.RetrofitClient
import com.dr3emur.routy.httpclient.TokenManager
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import kotlin.math.roundToInt

class RoutyViewModel(application: Application) : AndroidViewModel(application) {

    val tokenManager = TokenManager(application)

    var serverBaseUrl by mutableStateOf(RetrofitClient.DEFAULT_BASE_URL)
        private set

    var routyClient = RetrofitClient.create(tokenManager, serverBaseUrl)
        private set

    var authLayer = AuthLayer(application, routyClient, tokenManager)
        private set

    private val prefs = application.getSharedPreferences("routy_session_prefs", Context.MODE_PRIVATE)

    var utenteCorrente by mutableStateOf<Utente?>(null)
    var badgeUserData by mutableStateOf(authLayer.getCurrentBadgeUserData())
        private set

    fun aggiornaBadgeUserData(nuoviDati: BadgeUserData) {
        authLayer.setCurrentBadgeUserData(nuoviDati)
        badgeUserData = nuoviDati
    }

    var temaSelezionato by mutableStateOf(TemaApp.SISTEMA)
        private set

    var raggioRandomoutyKm by mutableFloatStateOf(50f)
        private set

    var unitaMisura by mutableStateOf(UnitaMisura.CHILOMETRI)
        private set

    var stileMappa by mutableStateOf(StileMappa.STANDARD)
        private set

    var numeroPuntiInteresse by mutableIntStateOf(10)
        private set
    val stepDistanzaRandomouty: List<Float> = buildList {
        add(50f)
        add(100f)
        for (km in 200..500 step 100) add(km.toFloat())
        for (km in 1000..5000 step 500) add(km.toFloat())
        add(RAGGIO_ILLIMITATO)
    }
    var raggioRoutyKm by mutableFloatStateOf(5f)
        private set

    val stepDistanzaRouty: List<Float> = buildList {
        for (km in 1..5) add(km.toFloat())           // 1, 2, 3, 4, 5
        for (km in 10..30 step 5) add(km.toFloat())  // 10, 15, 20, 25, 30
        for (km in 40..50 step 10) add(km.toFloat()) // 40, 50
    }
    val isRaggioIllimitato: Boolean
        get() = raggioRandomoutyKm == RAGGIO_ILLIMITATO

    init {
        ripristinaPreferenzeApp()
        utenteCorrente = authLayer.getUtenteCorrente()
    }

    fun sincronizzaUtenteCorrente() {
        utenteCorrente = authLayer.getUtenteCorrente()
        badgeUserData = authLayer.getCurrentBadgeUserData()
    }

    fun sincronizzaViaggi() {
        viewModelScope.launch {
            try {
                val nuoviViaggi = routyClient.fetchUserViaggi()
                listaViaggi.clear()
                listaViaggi.addAll(nuoviViaggi)
            } catch (ex : Exception)
            {
                Log.w("GetViaggiById","C'è stato un errore nell'ottenere i viaggi dell'utente:")
                Log.w("GetViaggiById",ex.message.toString())
                // TODO: Mostrare un messaggio di errore all'utente
            }

        }
    }

    suspend fun eseguiLogout() {
        authLayer.logout()
        utenteCorrente = null
        badgeUserData = BadgeUserData(
            poiMuseiConvalidati = 0,
            poiMonumentiConvalidati = 0,
            poiSvagoConvalidati = 0,
            poiNaturaConvalidati = 0,
            poiConvalidati = 0,
            viaggiCompletati = 0,
            viaggiIniziati = 0
        )
    }

    val listaViaggi = mutableStateListOf(
        Viaggio(1, "Costiera Amalfitana", "Italia", "In corso • 4 giorni", CategoriaViaggio.IN_CORSO, 6),
        Viaggio(2, "Kyoto e Nara", "Giappone", "Ottobre 2025", CategoriaViaggio.CRONOLOGIA, 12),
        Viaggio(3, "Lisbona e Sintra", "Portogallo", "Giugno 2025", CategoriaViaggio.CRONOLOGIA, 8),
        Viaggio(4, "Fiordi Norvegesi", "Norvegia", "Da pianificare", CategoriaViaggio.LISTA_DESIDERI, 10),
        Viaggio(5, "Patagonia", "Argentina / Cile", "Da pianificare", CategoriaViaggio.LISTA_DESIDERI, 14)
    )

    fun isInListaDesideri(destinazione: String, tappe: Int): Boolean {
        val destNormalizzata = destinazione.trim()
        return listaViaggi.any {
            it.categoria == CategoriaViaggio.LISTA_DESIDERI &&
                    it.destinazione.equals(destNormalizzata, ignoreCase = true) &&
                    it.tappePreviste == tappe
        }
    }

    suspend fun toggleListaDesideri(
        destinazione: String,
        paese: String,
        tappe: Int,
        placeId: String? = null,
        latitudine: Double? = null,
        longitudine: Double? = null,
        raggioMetri: Double? = null
    ): Boolean {
        val destNormalizzata = destinazione.trim()
        val esistenteIndex = listaViaggi.indexOfFirst {
            it.categoria == CategoriaViaggio.LISTA_DESIDERI &&
                    it.destinazione.equals(destNormalizzata, ignoreCase = true) &&
                    it.tappePreviste == tappe
        }

        if (esistenteIndex != -1) {
            val viaggio = listaViaggi.get(esistenteIndex)
            try {
                routyClient.eliminaViaggio(viaggio.id)
                listaViaggi.removeAt(esistenteIndex)
                return false
            } catch (ex : Exception)
            {
                Log.w("ToggleListaDesideri", "C'è stato un problema nel rimuovere un viaggio dalla lista desideri")
                Log.w("ToggleListaDesideri",ex.message.toString())
                return true
            }
        } else {
            try {
                if (latitudine == null || longitudine == null)
                {
                    throw Exception("la posizione era nulla")
                }
                val nuovoViaggioId = routyClient.creaViaggioListaDesideri(
                    CreaItinerarioRequest(
                        destinazione = destinazione,
                        paese = paese,
                        longitudine = longitudine,
                        latitudine = latitudine,
                        raggioRicerca = raggioRoutyKm.toDouble(),
                        numeroLuoghi = numeroPuntiInteresse
                    )
                )
                listaViaggi.add(
                    0,
                    Viaggio(
                        id = nuovoViaggioId,
                        destinazione = destNormalizzata,
                        paese = paese.ifBlank { "Da esplorare" },
                        periodo = "Da pianificare",
                        categoria = CategoriaViaggio.LISTA_DESIDERI,
                        tappePreviste = tappe,
                        placeId = placeId,
                        latitudine = latitudine,
                        longitudine = longitudine,
                        raggioMetri = raggioMetri,
                    )
                )

            } catch (ex : Exception)
            {
                Log.w("ToggleListaDesideri", "C'è stato un problema nell'aggiungere un viaggio dalla lista desideri")
                Log.w("ToggleListaDesideri",ex.message.toString())
                return true
            }

            return true
        }
    }

    suspend fun rimuoviDaListaDesideri(viaggio: Viaggio) {
        try {
            val destNormalizzata = viaggio.destinazione.trim()
            val esistenteIndex = listaViaggi.indexOfFirst {
                it.categoria == CategoriaViaggio.LISTA_DESIDERI &&
                        it.destinazione.equals(destNormalizzata, ignoreCase = true) &&
                        it.tappePreviste == viaggio.tappePreviste
            }

            routyClient.eliminaViaggio(viaggio.id)
            listaViaggi.removeAt(esistenteIndex)

            listaViaggi.removeAll {
                it.id == viaggio.id && it.categoria == CategoriaViaggio.LISTA_DESIDERI
            }
        } catch (ex : Exception)
        {
            Log.w("ToggleListaDesideri", "C'è stato un problema nel rimuovere un viaggio dalla lista desideri")
            Log.w("ToggleListaDesideri",ex.message.toString())
        }
    }

    fun cambiaTema(nuovoTema: TemaApp) {
        temaSelezionato = nuovoTema
        prefs.edit().putString("tema_app", nuovoTema.name).apply()
    }

    fun cambiaRaggioRandomouty(nuovoRaggioKm: Float) {
        raggioRandomoutyKm = nuovoRaggioKm
        prefs.edit().putFloat("raggio_randomouty_km", nuovoRaggioKm).apply()
    }
    fun cambiaRaggioRouty(nuovoRaggioKm: Float) {
        if (stepDistanzaRouty.contains(nuovoRaggioKm)) {
            raggioRoutyKm = nuovoRaggioKm
            prefs.edit().putFloat("raggio_routy_km", nuovoRaggioKm).apply()
        }
    }
    fun cambiaUnitaMisura(nuovaUnita: UnitaMisura) {
        unitaMisura = nuovaUnita
        prefs.edit().putString("unita_misura", nuovaUnita.name).apply()
    }

    fun cambiaStileMappa(nuovoStile: StileMappa) {
        stileMappa = nuovoStile
        prefs.edit().putString("stile_mappa", nuovoStile.name).apply()
    }

    fun cambiaNumeroPuntiInteresse(nuovoNumero: Int) {
        val valoreValido = ((nuovoNumero / 5.0).roundToInt() * 5).coerceIn(5, 20)
        numeroPuntiInteresse = valoreValido
        prefs.edit().putInt("numero_punti_interesse", valoreValido).apply()
    }

    fun formattaRaggioRandomouty(): String {
        return if (isRaggioIllimitato) "Illimitato" else formattaDistanza(raggioRandomoutyKm)
    }

    fun formattaDistanza(distanzaKm: Float): String {
        val valoreConvertito = (distanzaKm * unitaMisura.fattoreDaKm).roundToInt()
        return "$valoreConvertito ${unitaMisura.simbolo}"
    }

    private fun ripristinaPreferenzeApp() {
        val nomeTema = prefs.getString("tema_app", TemaApp.SISTEMA.name)
        temaSelezionato = runCatching { TemaApp.valueOf(nomeTema!!) }.getOrDefault(TemaApp.SISTEMA)

        val raggioSalvato = prefs.getFloat("raggio_randomouty_km", 50f)
        raggioRandomoutyKm = if (stepDistanzaRandomouty.contains(raggioSalvato)) raggioSalvato else 50f

        val raggioRoutySalvato = prefs.getFloat("raggio_routy_km", 5f)
        raggioRoutyKm = if (stepDistanzaRouty.contains(raggioRoutySalvato)) raggioRoutySalvato else 5f

        val nomeUnita = prefs.getString("unita_misura", UnitaMisura.CHILOMETRI.name)
        unitaMisura = runCatching { UnitaMisura.valueOf(nomeUnita!!) }.getOrDefault(UnitaMisura.CHILOMETRI)

        val nomeMappa = prefs.getString("stile_mappa", StileMappa.STANDARD.name)
        stileMappa = runCatching { StileMappa.valueOf(nomeMappa!!) }.getOrDefault(StileMappa.STANDARD)

        val poiSalvati = prefs.getInt("numero_punti_interesse", 10)
        numeroPuntiInteresse = if (poiSalvati in listOf(5, 10, 15, 20)) poiSalvati else 10
    }

    fun salvaRisposteQuestionario(risposte: Map<Int, Int>) {
        utenteCorrente?.let { utente ->
            val attributiCalcolati = MotoreProfilazioneRouty.calcolaAttributiDaRisposte(risposte)
            /* TODO: PER VINCENZO: Qui ho eliminato il tracciamento del fatto che il questionario fosse stato rifatto o meno,
            *   ti consiglio di salvare questi dati a parte, la data class dell'utente deve il più possibile  rappresentare
            *   ciò che ci sarà sull'effettivo database */



            val aggiornato = utente.copy(
                musei = attributiCalcolati.musei,
                monumenti = attributiCalcolati.monumenti,
                natura = attributiCalcolati.natura,
                svago = attributiCalcolati.svago,
            )
            utenteCorrente = aggiornato
            authLayer.salvaSessione(aggiornato)
        }
    }
    var erroreGlobale by mutableStateOf<ErroreApp?>(null)
        private set

    fun mostraErrore(errore: ErroreApp) {
        statoCaricamento = null
        erroreGlobale = errore
    }

    fun mostraErroreDaEccezione(
        throwable: Throwable,
        messaggioUtente: String? = null,
        onRiprova: (() -> Unit)? = null
    ) {
        statoCaricamento = null
        erroreGlobale = ErroreApp.daEccezione(
            throwable = throwable,
            messaggioUtente = messaggioUtente,
            onRiprova = onRiprova
        )
    }

    fun chiudiErrore() {
        erroreGlobale = null
    }

    var esplorazioneAttiva by mutableStateOf<Viaggio?>(null)
        private set

    fun avviaNuovaEsplorazione(
        viaggio : Viaggio
    ) {
        listaViaggi.add(0, viaggio)
        esplorazioneAttiva = viaggio
    }


    fun apriEsplorazione(viaggio: Viaggio) {
        esplorazioneAttiva = viaggio
    }

    fun chiudiSchermataEsplorazione() {
        // Esce dalla vista mappa/tappe ma lascia il viaggio salvato nella sezione "In corso"
        esplorazioneAttiva = null
    }

    var statoCaricamento by mutableStateOf<StatoCaricamento?>(null)
        private set

    fun mostraCaricamento(
        messaggio: String = "Caricamento in corso...",
        sottotitolo: String? = null
    ) {
        statoCaricamento = StatoCaricamento(
            messaggio = messaggio,
            sottotitolo = sottotitolo
        )
    }

    fun nascondiCaricamento() {
        statoCaricamento = null
    }

    /**
     * Esegue un'operazione asincrona mostrando automaticamente l'overlay
     * e garantendo la sua chiusura al termine (anche in caso di errore).
     */
    suspend fun <T> eseguiConCaricamento(
        messaggio: String = "Caricamento in corso...",
        sottotitolo: String? = null,
        blocco: suspend () -> T
    ): T {
        mostraCaricamento(messaggio = messaggio, sottotitolo = sottotitolo)
        return try {
            blocco()
        } finally {
            nascondiCaricamento()
        }
    }
    var poiInAcquisizioneFoto by mutableStateOf<PuntoInteresse?>(null)
        private set

    fun apriFotocameraPerPoi(poi: PuntoInteresse) {
        poiInAcquisizioneFoto = poi
    }

    fun chiudiFotocameraPoi() {
        poiInAcquisizioneFoto = null
    }

    fun segnaPoiComeConvalidato(poiId: String, expRealiServer: Int? = null) {
        val viaggioAttivo = esplorazioneAttiva ?: return
        val poiTarget = viaggioAttivo.puntiDiInteresse.firstOrNull { it.id == poiId } ?: return

        // Evita doppie convalide sulla stessa tappa
        if (poiTarget.convalidato) return

        val expAssegnati = expRealiServer ?: poiTarget.expPremio

        val puntiAggiornati = viaggioAttivo.puntiDiInteresse.map { poi ->
            if (poi.id == poiId) {
                poi.copy(convalidato = true, expPremio = expAssegnati)
            } else {
                poi
            }
        }

        val convalidatiCount = puntiAggiornati.count { it.convalidato }
        val totaleTappe = puntiAggiornati.size
        val tuttiConvalidati = totaleTappe > 0 && convalidatiCount == totaleTappe

        val viaggioAggiornato = if (tuttiConvalidati) {
            viaggioAttivo.copy(
                categoria = CategoriaViaggio.CRONOLOGIA,
                periodo = "Completato • $convalidatiCount/$totaleTappe tappe",
                puntiDiInteresse = puntiAggiornati
            )
        } else {
            viaggioAttivo.copy(
                periodo = "In corso • $convalidatiCount/$totaleTappe tappe",
                puntiDiInteresse = puntiAggiornati
            )
        }

        esplorazioneAttiva = viaggioAggiornato

        val index = listaViaggi.indexOfFirst { it.id == viaggioAttivo.id }
        if (index != -1) {
            listaViaggi[index] = viaggioAggiornato
        }

        // TODO: SERVER - Usare i nuovi `expTotali` restituiti dal server nella risposta della convalida foto invece del calcolo locale
        utenteCorrente?.let { utente ->
            val utenteAggiornato = utente.copy(expTotali = utente.expTotali + expAssegnati)
            utenteCorrente = utenteAggiornato
            authLayer.salvaSessione(utenteAggiornato)
        }
    }

    suspend fun annullaEsplorazioneCorrente() {
        val corrente = esplorazioneAttiva ?: return

        try {
            routyClient.eliminaViaggio(corrente.id)
        } catch (ex : Exception)
        {
            // TODO: Mostrare errore all'utente
            Log.w("EliminaViaggioAttempt","C'è stato un errore nell'eliminare il viaggio")
            Log.w("EliminaViaggioAttempt",ex.message.toString())
            return
        }

        // Se è già in Cronologia, chiude soltanto la schermata di riepilogo
        if (corrente.categoria == CategoriaViaggio.CRONOLOGIA) {
            esplorazioneAttiva = null
            return
        }

        val convalidatiCount = corrente.puntiDiInteresse.count { it.convalidato }
        val totaleTappe = corrente.puntiDiInteresse.size

        if (convalidatiCount > 0) {
            // Almeno una tappa convalidata: il viaggio finisce in Cronologia con i progressi salvati
            val viaggioInCronologia = corrente.copy(
                categoria = CategoriaViaggio.CRONOLOGIA,
                periodo = "Interrotto • $convalidatiCount/$totaleTappe tappe"
            )
            val index = listaViaggi.indexOfFirst { it.id == corrente.id }
            if (index != -1) {
                listaViaggi[index] = viaggioInCronologia
            } else {
                listaViaggi.add(0, viaggioInCronologia)
            }
        } else {
            // Nessuna tappa convalidata: eliminazione definitiva
            listaViaggi.removeAll { it.id == corrente.id }
        }

        esplorazioneAttiva = null
    }
    fun aggiornaServerUrl(input: String): String? {
        val urlNormalizzato = normalizzaBaseUrl(input)
            ?: return "Indirizzo non valido. Usa es. 192.168.1.10:3000 oppure https://tuo-tunnel.app/"

        if (urlNormalizzato != serverBaseUrl) {
            viewModelScope.launch { tokenManager.clearToken() }
        }

        serverBaseUrl = urlNormalizzato
        ricreaClientRete()
        return null
    }

    fun ripristinaServerDefault() {
        val defaultUrl = RetrofitClient.DEFAULT_BASE_URL
        if (defaultUrl != serverBaseUrl) {
            viewModelScope.launch { tokenManager.clearToken() }
        }
        serverBaseUrl = defaultUrl
        ricreaClientRete()
    }

    private fun ricreaClientRete() {
        val app = getApplication<Application>()
        routyClient = RetrofitClient.create(tokenManager, serverBaseUrl)
        authLayer = AuthLayer(app, routyClient, tokenManager)
    }

    private fun normalizzaBaseUrl(input: String): String? {
        val pulito = input.trim()
        if (pulito.isEmpty()) return null

        val conSchema = if (
            pulito.startsWith("http://", ignoreCase = true) ||
            pulito.startsWith("https://", ignoreCase = true)
        ) {
            pulito
        } else {
            "http://$pulito"
        }

        val conSlash = if (conSchema.endsWith("/")) conSchema else "$conSchema/"
        val httpUrl = conSlash.toHttpUrlOrNull() ?: return null
        if (httpUrl.host.isBlank()) return null

        return httpUrl.toString()
    }
}