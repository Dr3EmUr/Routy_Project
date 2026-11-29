package com.dr3emur.routy

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// Classe Utente con tutti gli attributi richiesti
data class Utente(
    val nome: String,
    val cognome: String,
    val dataDiNascita: String,
    val nomeUtente: String,
    val email: String,
    val password: String,
    val risposteQuestionario: Map<Int, Int> = emptyMap() // ID Domanda -> Indice Risposta (0..3)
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

class RoutyViewModel : ViewModel() {

    // Utente attualmente loggato (null se non autenticato)
    var utenteCorrente by mutableStateOf<Utente?>(null)
        private set

    // Lista utenti registrati in memoria (simulazione database lato client)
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

    // Generazione delle 10 domande preimpostate con 4 risposte ciascuna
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

    // Dati di esempio per la schermata Viaggi
    val listaViaggi = mutableStateListOf(
        Viaggio(1, "Costiera Amalfitana", "Italia", "In corso • 4 giorni", CategoriaViaggio.IN_CORSO, 6),
        Viaggio(2, "Kyoto e Nara", "Giappone", "Ottobre 2025", CategoriaViaggio.CRONOLOGIA, 12),
        Viaggio(3, "Lisbona e Sintra", "Portogallo", "Giugno 2025", CategoriaViaggio.CRONOLOGIA, 8),
        Viaggio(4, "Fiordi Norvegesi", "Norvegia", "Da pianificare", CategoriaViaggio.LISTA_DESIDERI, 10),
        Viaggio(5, "Patagonia", "Argentina / Cile", "Da pianificare", CategoriaViaggio.LISTA_DESIDERI, 14)
    )

    // Autenticazione Login
    fun login(identificativo: String, password: String): Boolean {
        // TODO: Sostituire con chiamata API al server di autenticazione
        val utenteTrovato = utentiRegistrati.find {
            (it.email.equals(identificativo, ignoreCase = true) ||
                    it.nomeUtente.equals(identificativo, ignoreCase = true)) &&
                    it.password == password
        }
        return if (utenteTrovato != null) {
            utenteCorrente = utenteTrovato
            true
        } else {
            false
        }
    }

    // Registrazione nuovo utente (prima del questionario)
    fun registraUtente(nuovoUtente: Utente): String? {
        if (utentiRegistrati.any { it.email.equals(nuovoUtente.email, ignoreCase = true) }) {
            return "Email già registrata"
        }
        if (utentiRegistrati.any { it.nomeUtente.equals(nuovoUtente.nomeUtente, ignoreCase = true) }) {
            return "Nome utente non disponibile"
        }
        utentiRegistrati.add(nuovoUtente)
        utenteCorrente = nuovoUtente
        return null // Nessun errore
    }

    // Salvataggio risposte al termine del questionario obbligatorio
    fun salvaRisposteQuestionario(risposte: Map<Int, Int>) {
        utenteCorrente?.let { utente ->
            val aggiornato = utente.copy(risposteQuestionario = risposte)
            utenteCorrente = aggiornato
            val index = utentiRegistrati.indexOfFirst { it.email == utente.email }
            if (index != -1) utentiRegistrati[index] = aggiornato
            // TODO: Inviare profilo e preferenze del questionario al server Routy
        }
    }

    // Modifica consentita solo per nomeUtente e password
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
        // TODO: Sincronizzare aggiornamento credenziali con il server
        return true
    }

    fun logout() {
        utenteCorrente = null
    }
}