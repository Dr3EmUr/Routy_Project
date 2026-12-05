package com.dr3emur.routy

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.dr3emur.routy.httpclient.RetrofitClient
import com.google.maps.android.compose.MapType
import kotlin.math.pow
import kotlin.math.roundToInt
import androidx.compose.runtime.mutableIntStateOf

// Valore sentinella per indicare l'assenza di limiti di distanza
const val RAGGIO_ILLIMITATO = -1f
// ============================================================================
// VALIDATORE PASSWORD MEDIO-FORTE (REGISTRAZIONE E CAMBIO CREDENZIALI)
// ============================================================================

data class RisultatoValidazionePassword(
    val haLunghezzaMinima: Boolean,
    val haMaiuscola: Boolean,
    val haMinuscola: Boolean,
    val haNumero: Boolean,
    val haCarattereSpeciale: Boolean,
    val nessunSpazio: Boolean
) {
    val isValida: Boolean
        get() = haLunghezzaMinima &&
                haMaiuscola &&
                haMinuscola &&
                haNumero &&
                haCarattereSpeciale &&
                nessunSpazio

    val requisitiSoddisfatti: Int
        get() = listOf(
            haLunghezzaMinima,
            haMaiuscola,
            haMinuscola,
            haNumero,
            haCarattereSpeciale
        ).count { it }

    val progressoSicurezza: Float
        get() = if (!nessunSpazio) 0f else (requisitiSoddisfatti / 5f).coerceIn(0f, 1f)

    val etichettaSicurezza: String
        get() = when {
            !nessunSpazio -> "Non valida (niente spazi)"
            requisitiSoddisfatti <= 2 -> "Debole"
            requisitiSoddisfatti == 3 -> "Discreta"
            requisitiSoddisfatti == 4 -> "Quasi pronta"
            else -> "Medio-Forte"
        }

    fun primoErrore(): String? {
        if (!nessunSpazio) return "La password non può contenere spazi."
        if (!haLunghezzaMinima) return "La password deve contenere almeno 8 caratteri."
        if (!haMaiuscola) return "Inserisci almeno una lettera maiuscola (A-Z)."
        if (!haMinuscola) return "Inserisci almeno una lettera minuscola (a-z)."
        if (!haNumero) return "Inserisci almeno un numero (0-9)."
        if (!haCarattereSpeciale) return "Inserisci almeno un carattere speciale (es. ! @ # $ % & *)."
        return null
    }
}

object RoutyPasswordValidator {
    const val LUNGHEZZA_MINIMA = 8

    fun analizza(password: String): RisultatoValidazionePassword {
        return RisultatoValidazionePassword(
            haLunghezzaMinima = password.length >= LUNGHEZZA_MINIMA,
            haMaiuscola = password.any { it.isUpperCase() },
            haMinuscola = password.any { it.isLowerCase() },
            haNumero = password.any { it.isDigit() },
            haCarattereSpeciale = password.any { !it.isLetterOrDigit() && !it.isWhitespace() },
            nessunSpazio = password.none { it.isWhitespace() }
        )
    }

    fun valida(password: String): String? = analizza(password).primoErrore()
}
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

// ============================================================================
// SISTEMA LIVELLI ED ESPERIENZA (EXP)
// ============================================================================

data class StatoLivello(
    val livello: Int,
    val titoloRango: String,
    val expTotali: Int,
    val expNelLivelloCorrente: Int,
    val expNecessariaProssimoLivello: Int,
    val progressoLivello: Float,
    val isLivelloMax: Boolean
)

object RoutyProgressioneExp {
    const val LIVELLO_MIN = 0
    const val LIVELLO_MAX = 100

    /**
     * PROGRESSIONE ESPONENZIALE DEI LIVELLI:
     * Formula per passare dal livello L al livello L + 1:
     *     EXP_necessaria(L) = round(EXP_BASE * (FATTORE_CRESCITA ^ L))
     *
     * Parametri scelti:
     * - EXP_BASE = 100.0 (passare da Lv. 0 a Lv. 1 richiede 100 EXP)
     * - FATTORE_CRESCITA = 1.045 (+4.5% di EXP in più a ogni livello successivo)
     *
     * Esempi di soglie risultanti:
     * - Lv. 0  -> Lv. 1:   100 EXP  (Totale cumulativo: 0 EXP - Rango: Turista)
     * - Lv. 15 -> Lv. 16: ~194 EXP  (Totale cumulativo: ~2.078 EXP - Rango: Viandante)
     * - Lv. 40 -> Lv. 41: ~582 EXP  (Totale cumulativo: ~10.703 EXP - Rango: Esploratore)
     * - Lv. 60 -> Lv. 61: ~1.403 EXP (Totale cumulativo: ~28.960 EXP - Rango: Navigatore)
     * - Lv. 80 -> Lv. 81: ~3.383 EXP (Totale cumulativo: ~72.955 EXP - Rango: Pioniere)
     * - Lv. 99 -> Lv. 100: ~7.810 EXP (Totale cumulativo: ~179.170 EXP - Rango: Maestro di Rotta MAX)
     */
    private const val EXP_BASE = 100.0
    private const val FATTORE_CRESCITA = 1.045

    fun expRichiestaPerLivello(livello: Int): Int {
        if (livello >= LIVELLO_MAX) return 0
        val livSicuro = livello.coerceAtLeast(LIVELLO_MIN)
        return (EXP_BASE * FATTORE_CRESCITA.pow(livSicuro.toDouble())).roundToInt()
    }

    fun ottieniTitoloRango(livello: Int): String {
        return when {
            livello >= 100 -> "Maestro di Rotta"
            livello >= 80 -> "Pioniere"
            livello >= 60 -> "Navigatore"
            livello >= 40 -> "Esploratore"
            livello >= 15 -> "Viandante"
            else -> "Turista"
        }
    }

    fun calcolaStatoLivello(expTotali: Int): StatoLivello {
        val expSicura = expTotali.coerceAtLeast(0)
        var livelloCorrente = LIVELLO_MIN
        var expResidua = expSicura

        while (livelloCorrente < LIVELLO_MAX) {
            val expPerSalire = expRichiestaPerLivello(livelloCorrente)
            if (expResidua >= expPerSalire) {
                expResidua -= expPerSalire
                livelloCorrente++
            } else {
                break
            }
        }

        val isMax = livelloCorrente >= LIVELLO_MAX
        val expNecessaria = if (isMax) 0 else expRichiestaPerLivello(livelloCorrente)
        val progresso = if (isMax) {
            1f
        } else {
            (expResidua.toFloat() / expNecessaria.toFloat()).coerceIn(0f, 1f)
        }

        return StatoLivello(
            livello = livelloCorrente,
            titoloRango = ottieniTitoloRango(livelloCorrente),
            expTotali = expSicura,
            expNelLivelloCorrente = if (isMax) 0 else expResidua,
            expNecessariaProssimoLivello = expNecessaria,
            progressoLivello = progresso,
            isLivelloMax = isMax
        )
    }
}

// ============================================================================
// SISTEMA BADGE (LIVELLI, AZIONI SPECIALI E COMPLETAMENTO)
// ============================================================================

sealed class CondizioneBadge {
    // Badge legati direttamente al raggiungimento di una soglia di livello
    data class RaggiungiLivello(val livelloRichiesto: Int) : CondizioneBadge()

    // Badge legato alla ricalibrazione del profilo (ripetizione questionario)
    data object QuestionarioRifatto : CondizioneBadge()

    // Badge platino: sbloccato solo quando tutti gli altri badge sono stati ottenuti
    data object TuttiIBadgeCompletati : CondizioneBadge()

    // Predisposto per futuri badge indipendenti dall'EXP (viaggi e tappe)
    data class ViaggiCompletati(val numeroViaggi: Int) : CondizioneBadge()
}

data class BadgeDefinizione(
    val id: String,
    val nome: String,
    val requisitoBreve: String,
    val descrizioneSblocco: String,
    val condizione: CondizioneBadge
)

object CatalogoBadgeRouty {
    val tuttiIBadge: List<BadgeDefinizione> = listOf(
        BadgeDefinizione(
            id = "rank_turista",
            nome = "Turista",
            requisitoBreve = "Lv. 0",
            descrizioneSblocco = "Sbloccato automaticamente iniziando la tua avventura su Routy al livello 0.",
            condizione = CondizioneBadge.RaggiungiLivello(0)
        ),
        BadgeDefinizione(
            id = "rank_viandante",
            nome = "Viandante",
            requisitoBreve = "Lv. 15",
            descrizioneSblocco = "Raggiungi il livello 15 accumulando punti esperienza esplorando nuove mete.",
            condizione = CondizioneBadge.RaggiungiLivello(15)
        ),
        BadgeDefinizione(
            id = "rank_esploratore",
            nome = "Esploratore",
            requisitoBreve = "Lv. 40",
            descrizioneSblocco = "Raggiungi il livello 40 completando itinerari e scoprendo luoghi fuori dalle solite rotte.",
            condizione = CondizioneBadge.RaggiungiLivello(40)
        ),
        BadgeDefinizione(
            id = "rank_navigatore",
            nome = "Navigatore",
            requisitoBreve = "Lv. 60",
            descrizioneSblocco = "Raggiungi il livello 60 dimostrando grande esperienza nella pianificazione dei percorsi.",
            condizione = CondizioneBadge.RaggiungiLivello(60)
        ),
        BadgeDefinizione(
            id = "rank_pioniere",
            nome = "Pioniere",
            requisitoBreve = "Lv. 80",
            descrizioneSblocco = "Raggiungi il livello 80 conquistando decine di destinazioni e gemme nascoste.",
            condizione = CondizioneBadge.RaggiungiLivello(80)
        ),
        BadgeDefinizione(
            id = "rank_maestro_rotta",
            nome = "Maestro di Rotta",
            requisitoBreve = "Lv. 100 MAX",
            descrizioneSblocco = "Raggiungi il livello massimo 100 (MAX): il riconoscimento supremo per i viaggiatori di Routy.",
            condizione = CondizioneBadge.RaggiungiLivello(100)
        ),
        BadgeDefinizione(
            id = "special_cambio_rotta",
            nome = "Cambio di Rotta",
            requisitoBreve = "Questionario x2",
            descrizioneSblocco = "Ripeti il questionario delle preferenze dalle Impostazioni per ricalibrare i tuoi gusti di viaggio.",
            condizione = CondizioneBadge.QuestionarioRifatto
        ),
        BadgeDefinizione(
            id = "special_leggenda_routy",
            nome = "Leggenda di Routy",
            requisitoBreve = "100% Badge",
            descrizioneSblocco = "Collezionista assoluto: sblocca tutti gli altri badge presenti su Routy.",
            condizione = CondizioneBadge.TuttiIBadgeCompletati
        )
    )

    fun isBadgeSbloccato(
        badge: BadgeDefinizione,
        livelloUtente: Int,
        viaggiCompletati: Int = 0,
        haRifattoQuestionario: Boolean = false
    ): Boolean {
        return when (val cond = badge.condizione) {
            is CondizioneBadge.RaggiungiLivello -> livelloUtente >= cond.livelloRichiesto
            is CondizioneBadge.QuestionarioRifatto -> haRifattoQuestionario
            is CondizioneBadge.ViaggiCompletati -> viaggiCompletati >= cond.numeroViaggi
            is CondizioneBadge.TuttiIBadgeCompletati -> {
                tuttiIBadge
                    .filter { it.condizione !is CondizioneBadge.TuttiIBadgeCompletati }
                    .all { altroBadge ->
                        isBadgeSbloccato(
                            badge = altroBadge,
                            livelloUtente = livelloUtente,
                            viaggiCompletati = viaggiCompletati,
                            haRifattoQuestionario = haRifattoQuestionario
                        )
                    }
            }
        }
    }
}

// ============================================================================
// MODELLI UTENTE, QUESTIONARIO E VIAGGI
// ============================================================================

data class Utente(
    val nome: String,
    val cognome: String,
    val dataDiNascita: String,
    val nomeUtente: String,
    val email: String,
    val password: String,
    val risposteQuestionario: Map<Int, Int> = emptyMap(),
    val expTotali: Int = 0,
    val haCompletatoPrimoQuestionario: Boolean = false,
    val haRifattoQuestionario: Boolean = false
)

data class DomandaQuestionario(
    val id: Int,
    val testoDomanda: String,
    val opzioni: List<String>
)

enum class CategoriaViaggio {
    IN_CORSO,
    CRONOLOGIA,
    LISTA_DESIDERI
}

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

    // Utente demo con 2350 EXP (~Lv. 16 Viandante) per mostrare subito badge sbloccati e bloccati
    private val utentiRegistrati = mutableStateListOf(
        Utente(
            nome = "Mario",
            cognome = "Rossi",
            dataDiNascita = "15/05/1998",
            nomeUtente = "mario_explorer",
            email = "mario@routy.app",
            password = "Password123",
            expTotali = 2350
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

    val RoutyClient = RetrofitClient.create(application)

    val listaViaggi = mutableStateListOf(
        Viaggio(1, "Costiera Amalfitana", "Italia", "In corso • 4 giorni", CategoriaViaggio.IN_CORSO, 6),
        Viaggio(2, "Kyoto e Nara", "Giappone", "Ottobre 2025", CategoriaViaggio.CRONOLOGIA, 12),
        Viaggio(3, "Lisbona e Sintra", "Portogallo", "Giugno 2025", CategoriaViaggio.CRONOLOGIA, 8),
        Viaggio(4, "Fiordi Norvegesi", "Norvegia", "Da pianificare", CategoriaViaggio.LISTA_DESIDERI, 10),
        Viaggio(5, "Patagonia", "Argentina / Cile", "Da pianificare", CategoriaViaggio.LISTA_DESIDERI, 14)
    )

    // Aggiunge punti esperienza all'utente loggato e aggiorna la sessione salvata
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
    fun cambiaNumeroPuntiInteresse(nuovoNumero: Int) {
        val valoreValido = ((nuovoNumero / 5.0).roundToInt() * 5).coerceIn(5, 20)
        numeroPuntiInteresse = valoreValido
        prefs.edit().putInt("numero_punti_interesse", valoreValido).apply()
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
        val errorePassword = RoutyPasswordValidator.valida(nuovoUtente.password)
        if (errorePassword != null) {
            return errorePassword
        }
        utentiRegistrati.add(nuovoUtente)
        utenteCorrente = nuovoUtente
        salvaSessione(nuovoUtente)
        return null
    }

    // Restituisce null se l'aggiornamento riesce, altrimenti il messaggio di errore
    fun aggiornaCredenziali(nuovoNomeUtente: String, nuovaPassword: String): String? {
        val corrente = utenteCorrente ?: return "Nessun utente connesso."
        val nomeOccupato = utentiRegistrati.any {
            it.email != corrente.email && it.nomeUtente.equals(nuovoNomeUtente, ignoreCase = true)
        }
        if (nomeOccupato) return "Nome utente già utilizzato da un altro account."

        // Controlla i requisiti medio-forti se la password viene modificata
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
            .remove("expTotali")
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
            .putInt("expTotali", utente.expTotali)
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
                password = prefs.getString("password", "") ?: "",
                expTotali = prefs.getInt("expTotali", 2350)
            )
            utenteCorrente = utenteSalvato

            if (utentiRegistrati.none { it.email.equals(email, ignoreCase = true) }) {
                utentiRegistrati.add(utenteSalvato)
            }
        }
    }
}