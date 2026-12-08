package com.dr3emur.routy.models

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.dr3emur.routy.MotoreProfilazioneRouty
import com.dr3emur.routy.RoutyPasswordValidator
import com.dr3emur.routy.httpclient.RetrofitClient
import com.dr3emur.routy.httpclient.TokenManager
import kotlin.math.roundToInt

// TODO: Refactor del viewmodel
class RoutyViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("routy_session_prefs", Context.MODE_PRIVATE)

    var utenteCorrente by mutableStateOf<Utente?>(null)
        private set

    var temaSelezionato by mutableStateOf(TemaApp.SISTEMA)
        private set

    var raggioRandomoutyKm by mutableFloatStateOf(25f)
        private set

    var unitaMisura by mutableStateOf(UnitaMisura.CHILOMETRI)
        private set

    var stileMappa by mutableStateOf(StileMappa.STANDARD)
        private set

    var numeroPuntiInteresse by mutableIntStateOf(10)
        private set
    val stepDistanzaRandomouty: List<Float> = buildList {
        for (km in 5..50 step 5) add(km.toFloat())
        add(100f)
        for (km in 200..500 step 100) add(km.toFloat())
        for (km in 1000..5000 step 500) add(km.toFloat())
        add(RAGGIO_ILLIMITATO)
    }

    val isRaggioIllimitato: Boolean
        get() = raggioRandomoutyKm == RAGGIO_ILLIMITATO

    private val utentiRegistrati = mutableStateListOf(
        Utente(
            nome = "Mario",
            cognome = "Rossi",
            dataDiNascita = "15/05/1998",
            nomeUtente = "mario_explorer",
            email = "mario@routy.app",
            password = "Password123!",
            musei = 0.25,
            monumenti = 0.25,
            natura = 0.25,
            svago = 0.25,
            expTotali = 2350
        )
    )

    init {
        ripristinaPreferenzeApp()
        ripristinaSessione()
    }

    val tokenManager = TokenManager(application)
    val routyClient = RetrofitClient.create(tokenManager)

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

    fun toggleListaDesideri(
        destinazione: String,
        paese: String,
        tappe: Int,
        placeId: String? = null,
        latitudine: Double? = null,
        longitudine: Double? = null
    ): Boolean {
        val destNormalizzata = destinazione.trim()
        val esistenteIndex = listaViaggi.indexOfFirst {
            it.categoria == CategoriaViaggio.LISTA_DESIDERI &&
                    it.destinazione.equals(destNormalizzata, ignoreCase = true) &&
                    it.tappePreviste == tappe
        }

        return if (esistenteIndex != -1) {
            listaViaggi.removeAt(esistenteIndex)
            false
        } else {
            val nuovoId = (listaViaggi.maxOfOrNull { it.id } ?: 0) + 1
            listaViaggi.add(
                0,
                Viaggio(
                    id = nuovoId,
                    destinazione = destNormalizzata,
                    paese = paese.ifBlank { "Da esplorare" },
                    periodo = "Da pianificare",
                    categoria = CategoriaViaggio.LISTA_DESIDERI,
                    tappePreviste = tappe,
                    placeId = placeId,
                    latitudine = latitudine,
                    longitudine = longitudine
                )
            )
            true
        }
    }

    fun rimuoviDaListaDesideri(viaggioId: Int) {
        listaViaggi.removeAll {
            it.id == viaggioId && it.categoria == CategoriaViaggio.LISTA_DESIDERI
        }
    }

    fun aggiungiExp(puntiExp: Int) {
        if (puntiExp <= 0) return
        val corrente = utenteCorrente ?: return
        val aggiornato = corrente.copy(expTotali = corrente.expTotali + puntiExp)
        utenteCorrente = aggiornato
        val index = utentiRegistrati.indexOfFirst { it.email == corrente.email }
        if (index != -1) utentiRegistrati[index] = aggiornato
        salvaSessione(aggiornato)
    }

    fun cambiaTema(nuovoTema: TemaApp) {
        temaSelezionato = nuovoTema
        prefs.edit().putString("tema_app", nuovoTema.name).apply()
    }

    fun cambiaRaggioRandomouty(nuovoRaggioKm: Float) {
        raggioRandomoutyKm = nuovoRaggioKm
        prefs.edit().putFloat("raggio_randomouty_km", nuovoRaggioKm).apply()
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

        val raggioSalvato = prefs.getFloat("raggio_randomouty_km", 25f)
        raggioRandomoutyKm = if (stepDistanzaRandomouty.contains(raggioSalvato)) raggioSalvato else 25f

        val nomeUnita = prefs.getString("unita_misura", UnitaMisura.CHILOMETRI.name)
        unitaMisura = runCatching { UnitaMisura.valueOf(nomeUnita!!) }.getOrDefault(UnitaMisura.CHILOMETRI)

        val nomeMappa = prefs.getString("stile_mappa", StileMappa.STANDARD.name)
        stileMappa = runCatching { StileMappa.valueOf(nomeMappa!!) }.getOrDefault(StileMappa.STANDARD)

        val poiSalvati = prefs.getInt("numero_punti_interesse", 10)
        numeroPuntiInteresse = if (poiSalvati in listOf(5, 10, 15, 20)) poiSalvati else 10
    }

    /* TODO: separare le funzioni di autenticazione in viewmodel nella componente di
        rete / stato generale dell'app e nella componente di gestione dello stato di presentazione*/
    // TODO: Rendere login funzionante con il backend
    fun login(identificativo: String, password: String): Boolean {
        val utenteTrovato = utentiRegistrati.find {
            (it.email.equals(identificativo, ignoreCase = true) ||
                    it.nomeUtente.equals(identificativo, ignoreCase = true)) &&
                    it.password == password
        }
        return if (utenteTrovato != null) {
            utenteCorrente = utenteTrovato
            salvaSessione(utenteTrovato)
            true
        } else {
            false
        }
    }

    // TODO: Rendere registraUtente funzionante con il backend
    fun registraUtente(nuovoUtente: Utente): String? {
        if (utentiRegistrati.any { it.email.equals(nuovoUtente.email, ignoreCase = true) }) {
            return "Email già registrata"
        }
        if (utentiRegistrati.any { it.nomeUtente.equals(nuovoUtente.nomeUtente, ignoreCase = true) }) {
            return "Nome utente non disponibile"
        }
        val errorePassword = RoutyPasswordValidator.valida(nuovoUtente.password)
        if (errorePassword != null) {
            return errorePassword
        }
        val utenteInizializzato = nuovoUtente.copy(
            musei = 0.25,
            monumenti = 0.25,
            natura = 0.25,
            svago = 0.25
        )
        utentiRegistrati.add(utenteInizializzato)
        utenteCorrente = utenteInizializzato
        salvaSessione(utenteInizializzato)
        return null
    }
    // TODO: Rendere salvaRisposteQuestionario funzionante con il backend
    fun salvaRisposteQuestionario(risposte: Map<Int, Int>) {
        utenteCorrente?.let { utente ->
            val attributiCalcolati = MotoreProfilazioneRouty.calcolaAttributiDaRisposte(risposte)
            val isRipetizione = utente.haRifattoQuestionario || utente.haCompletatoPrimoQuestionario

            val aggiornato = utente.copy(
                musei = attributiCalcolati.musei,
                monumenti = attributiCalcolati.monumenti,
                natura = attributiCalcolati.natura,
                svago = attributiCalcolati.svago,
                risposteQuestionario = risposte,
                haCompletatoPrimoQuestionario = true,
                haRifattoQuestionario = isRipetizione
            )
            utenteCorrente = aggiornato
            val index = utentiRegistrati.indexOfFirst { it.email == utente.email }
            if (index != -1) utentiRegistrati[index] = aggiornato
            salvaSessione(aggiornato)
        }
    }

    // TODO: Rendere aggiornaCredenziali funzionante con il backend
    fun aggiornaCredenziali(nuovoNomeUtente: String, nuovaPassword: String): String? {
        val corrente = utenteCorrente ?: return "Nessun utente connesso."
        val nomeOccupato = utentiRegistrati.any {
            it.email != corrente.email && it.nomeUtente.equals(nuovoNomeUtente, ignoreCase = true)
        }
        if (nomeOccupato) return "Nome utente già utilizzato da un altro account."

        if (nuovaPassword != corrente.password) {
            val errorePassword = RoutyPasswordValidator.valida(nuovaPassword)
            if (errorePassword != null) return errorePassword
        }

        val aggiornato = corrente.copy(
            nomeUtente = nuovoNomeUtente,
            password = nuovaPassword
        )
        utenteCorrente = aggiornato
        val index = utentiRegistrati.indexOfFirst { it.email == corrente.email }
        if (index != -1) utentiRegistrati[index] = aggiornato
        salvaSessione(aggiornato)
        return null
    }

    // TODO: Rendere logout funzionante con il backend
    fun logout() {
        utenteCorrente = null
        prefs.edit()
            .remove("is_logged_in")
            .remove("nome")
            .remove("cognome")
            .remove("dataDiNascita")
            .remove("nomeUtente")
            .remove("email")
            .remove("password")
            .remove("musei")
            .remove("monumenti")
            .remove("natura")
            .remove("svago")
            .remove("expTotali")
            .remove("haCompletatoPrimoQuestionario")
            .remove("haRifattoQuestionario")
            .apply()
    }
    // TODO: Rendere salvaSessione funzionante con il backend
    private fun salvaSessione(utente: Utente) {
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putString("nome", utente.nome)
            .putString("cognome", utente.cognome)
            .putString("dataDiNascita", utente.dataDiNascita)
            .putString("nomeUtente", utente.nomeUtente)
            .putString("email", utente.email)
            .putString("password", utente.password)
            .putFloat("musei", utente.musei.toFloat())
            .putFloat("monumenti", utente.monumenti.toFloat())
            .putFloat("natura", utente.natura.toFloat())
            .putFloat("svago", utente.svago.toFloat())
            .putInt("expTotali", utente.expTotali)
            .putBoolean("haCompletatoPrimoQuestionario", utente.haCompletatoPrimoQuestionario)
            .putBoolean("haRifattoQuestionario", utente.haRifattoQuestionario)
            .apply()
    }

    // TODO: Rendere ripristinaSessione funzionante con il backend
    private fun ripristinaSessione() {
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)
        if (isLoggedIn) {
            val email = prefs.getString("email", null) ?: return
            val utenteSalvato = Utente(
                nome = prefs.getString("nome", "") ?: "",
                cognome = prefs.getString("cognome", "") ?: "",
                dataDiNascita = prefs.getString("dataDiNascita", "") ?: "",
                nomeUtente = prefs.getString("nomeUtente", "") ?: "",
                email = email,
                password = prefs.getString("password", "") ?: "",
                musei = prefs.getFloat("musei", 0.25f).toDouble(),
                monumenti = prefs.getFloat("monumenti", 0.25f).toDouble(),
                natura = prefs.getFloat("natura", 0.25f).toDouble(),
                svago = prefs.getFloat("svago", 0.25f).toDouble(),
                expTotali = prefs.getInt("expTotali", 2350),
                haCompletatoPrimoQuestionario = prefs.getBoolean("haCompletatoPrimoQuestionario", true),
                haRifattoQuestionario = prefs.getBoolean("haRifattoQuestionario", false)
            )
            utenteCorrente = utenteSalvato

            if (utentiRegistrati.none { it.email.equals(email, ignoreCase = true) }) {
                utentiRegistrati.add(utenteSalvato)
            }
        }
    }
}