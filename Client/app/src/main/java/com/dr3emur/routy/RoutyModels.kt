package com.dr3emur.routy

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.google.maps.android.compose.MapType
import kotlin.math.roundToInt

// Valore sentinella per indicare l'assenza di limiti di distanza
const val RAGGIO_ILLIMITATO = -1f
// Opzioni tema dell'applicazione
enum class TemaApp(val titolo: String, val descrizione: String) {
    SISTEMA("Predefinito di sistema", "Segue automaticamente le impostazioni del telefono"),
    CHIARO("Tema chiaro", "Tonalità luminose verde salvia e petrolio"),
    SCURO("Tema scuro", "Modalità notturna verde abete riposante")
}

// Opzioni unità di misura
enum class UnitaMisura(val titolo: String, val simbolo: String, val fattoreDaKm: Float) {
    CHILOMETRI("Chilometri (km)", "km", 1f),
    MIGLIA("Miglia (mi)", "mi", 0.621371f)
}

// Opzioni stile della mappa
enum class StileMappa(val titolo: String, val mapType: MapType) {
    STANDARD("Standard", MapType.NORMAL),
    SATELLITE("Satellite", MapType.SATELLITE),
    TERRENO("Terreno", MapType.TERRAIN)
}

// Classe Utente con tutti gli attributi richiesti
data class Utente(
    val nome: String,
    val cognome: String,
    val dataDiNascita: String,
    val nomeUtente: String,
    val email: String,
    val password: String,
    val risposteQuestionario: Map<Int, Int> = emptyMap()
)

// Modello per le 10 domande del questionario
data class DomandaQuestionario(
    val id: Int,
    val testoDomanda: String,
    val opzioni: List<String>
)

// Stati possibili di un viaggio
enum class CategoriaViaggio {
    IN_CORSO,
    CRONOLOGIA,
    LISTA_DESIDERI
}

// Modello per un singolo viaggio
data class Viaggio(
    val id: Int,
    val destinazione: String,
    val paese: String,
    val periodo: String,
    val categoria: CategoriaViaggio,
    val tappePreviste: Int
)

class RoutyViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("routy_session_prefs", Context.MODE_PRIVATE)

    // Utente attualmente loggato (null se non autenticato)
    var utenteCorrente by mutableStateOf<Utente?>(null)
        private set

    // Preferenze dell'app salvate sul dispositivo
    var temaSelezionato by mutableStateOf(TemaApp.SISTEMA)
        private set

    var raggioRandomoutyKm by mutableFloatStateOf(25f)
        private set

    var unitaMisura by mutableStateOf(UnitaMisura.CHILOMETRI)
        private set

    var stileMappa by mutableStateOf(StileMappa.STANDARD)
        private set

    private val utentiRegistrati = mutableStateListOf(
        Utente(
            nome = "Mario",
            cognome = "Rossi",
            dataDiNascita = "15/05/1998",
            nomeUtente = "mario_explorer",
            email = "mario@routy.app",
            password = "Password123"
        )
    )

    init {
        ripristinaPreferenzeApp()
        ripristinaSessione()
    }

    val domandeQuestionario: List<DomandaQuestionario> = (1..10).map { numeroDomanda ->
        DomandaQuestionario(
            id = numeroDomanda,
            testoDomanda = "Domanda $numeroDomanda",
            opzioni = listOf(
                "Risposta 1",
                "Risposta 2",
                "Risposta 3",
                "Risposta 4"
            )
        )
    }

    val listaViaggi = mutableStateListOf(
        Viaggio(1, "Costiera Amalfitana", "Italia", "In corso • 4 giorni", CategoriaViaggio.IN_CORSO, 6),
        Viaggio(2, "Kyoto e Nara", "Giappone", "Ottobre 2025", CategoriaViaggio.CRONOLOGIA, 12),
        Viaggio(3, "Lisbona e Sintra", "Portogallo", "Giugno 2025", CategoriaViaggio.CRONOLOGIA, 8),
        Viaggio(4, "Fiordi Norvegesi", "Norvegia", "Da pianificare", CategoriaViaggio.LISTA_DESIDERI, 10),
        Viaggio(5, "Patagonia", "Argentina / Cile", "Da pianificare", CategoriaViaggio.LISTA_DESIDERI, 14)
    )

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

    // Tutti gli scatti progressivi del selettore R(andom)outy
    val stepDistanzaRandomouty: List<Float> = buildList {
        for (km in 5..50 step 5) add(km.toFloat())         // 5, 10, ..., 50
        add(100f)                                          // +50 -> 100
        for (km in 200..500 step 100) add(km.toFloat())    // +100 -> 200, 300, 400, 500
        for (km in 1000..5000 step 500) add(km.toFloat())  // +500 -> 1000, 1500, ..., 5000
        add(RAGGIO_ILLIMITATO)                             // Oltre 5000 -> Illimitato
    }

    // True quando lo slider è all'ultima tacca (nessun limite di distanza)
    val isRaggioIllimitato: Boolean
        get() = raggioRandomoutyKm == RAGGIO_ILLIMITATO

    // Restituisce "Illimitato" oltre i 5000 km, altrimenti la distanza nell'unità scelta
    fun formattaRaggioRandomouty(): String {
        return if (isRaggioIllimitato) "Illimitato" else formattaDistanza(raggioRandomoutyKm)
    }

    // Converte e formatta qualsiasi distanza in km secondo l'unità scelta dall'utente
    fun formattaDistanza(distanzaKm: Float): String {
        val valoreConvertito = (distanzaKm * unitaMisura.fattoreDaKm).roundToInt()
        return "$valoreConvertito ${unitaMisura.simbolo}"
    }

    private fun ripristinaPreferenzeApp() {
        val nomeTema = prefs.getString("tema_app", TemaApp.SISTEMA.name)
        temaSelezionato = runCatching { TemaApp.valueOf(nomeTema!!) }.getOrDefault(TemaApp.SISTEMA)

        raggioRandomoutyKm = prefs.getFloat("raggio_randomouty_km", 25f)

        val nomeUnita = prefs.getString("unita_misura", UnitaMisura.CHILOMETRI.name)
        unitaMisura = runCatching { UnitaMisura.valueOf(nomeUnita!!) }.getOrDefault(UnitaMisura.CHILOMETRI)

        val nomeMappa = prefs.getString("stile_mappa", StileMappa.STANDARD.name)
        stileMappa = runCatching { StileMappa.valueOf(nomeMappa!!) }.getOrDefault(StileMappa.STANDARD)
    }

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

    fun registraUtente(nuovoUtente: Utente): String? {
        if (utentiRegistrati.any { it.email.equals(nuovoUtente.email, ignoreCase = true) }) {
            return "Email già registrata"
        }
        if (utentiRegistrati.any { it.nomeUtente.equals(nuovoUtente.nomeUtente, ignoreCase = true) }) {
            return "Nome utente non disponibile"
        }
        utentiRegistrati.add(nuovoUtente)
        utenteCorrente = nuovoUtente
        return null
    }

    fun salvaRisposteQuestionario(risposte: Map<Int, Int>) {
        utenteCorrente?.let { utente ->
            val aggiornato = utente.copy(risposteQuestionario = risposte)
            utenteCorrente = aggiornato
            val index = utentiRegistrati.indexOfFirst { it.email == utente.email }
            if (index != -1) utentiRegistrati[index] = aggiornato
            salvaSessione(aggiornato)
        }
    }

    fun aggiornaCredenziali(nuovoNomeUtente: String, nuovaPassword: String): Boolean {
        val corrente = utenteCorrente ?: return false
        val nomeOccupato = utentiRegistrati.any {
            it.email != corrente.email && it.nomeUtente.equals(nuovoNomeUtente, ignoreCase = true)
        }
        if (nomeOccupato) return false

        val aggiornato = corrente.copy(
            nomeUtente = nuovoNomeUtente,
            password = nuovaPassword
        )
        utenteCorrente = aggiornato
        val index = utentiRegistrati.indexOfFirst { it.email == corrente.email }
        if (index != -1) utentiRegistrati[index] = aggiornato
        salvaSessione(aggiornato)
        return true
    }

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
            .apply()
    }

    private fun salvaSessione(utente: Utente) {
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putString("nome", utente.nome)
            .putString("cognome", utente.cognome)
            .putString("dataDiNascita", utente.dataDiNascita)
            .putString("nomeUtente", utente.nomeUtente)
            .putString("email", utente.email)
            .putString("password", utente.password)
            .apply()
    }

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
                password = prefs.getString("password", "") ?: ""
            )
            utenteCorrente = utenteSalvato

            if (utentiRegistrati.none { it.email.equals(email, ignoreCase = true) }) {
                utentiRegistrati.add(utenteSalvato)
            }
        }
    }
}