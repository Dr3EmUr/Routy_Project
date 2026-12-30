package com.dr3emur.routy.models

import com.dr3emur.routy.MotoreProfilazioneRouty
import com.google.maps.android.compose.MapType
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeoutException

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

// ============================================================================
// SISTEMA ARCHETIPI E PROFILAZIONE VIAGGIATORE (SOMMA ATTRIBUTI = 1.0)
// ============================================================================

enum class ArchetipoViaggiatore(
    val titolo: String,
    val descrizioneAbitudini: String
) {
    CACCIATORE_ARTE(
        titolo = "Cacciatore d'arte",
        descrizioneAbitudini = "Non perdi mai una mostra, una galleria o un museo: viaggi per lasciarti ispirare da opere, collezioni ed esposizioni d'arte."
    ),
    CULTORE_PATRIMONIO(
        titolo = "Cultore del patrimonio",
        descrizioneAbitudini = "Ami camminare nella storia tra castelli, monumenti iconici, rovine antiche e belvedere culturali carichi di memoria."
    ),
    ANIMA_VERDE(
        titolo = "Anima verde",
        descrizioneAbitudini = "Ti rigeneri lontano dal cemento, tra parchi nazionali, sentieri panoramici, spiagge selvagge e notti immerse nella natura."
    ),
    CERCATORE_ESPERIENZE(
        titolo = "Cercatore di esperienze",
        descrizioneAbitudini = "Cerchi il lato più vivace e scenografico di ogni meta: punti panoramici, attrazioni turistiche, giardini botanici e parchi divertimento."
    ),
    UMANISTA(
        titolo = "Umanista",
        descrizioneAbitudini = "Un perfetto equilibrio tra bellezza artistica e radici storiche: alterni con naturalezza sale museali, monumenti e architetture d'epoca."
    ),
    SPIRITO_LIBERO(
        titolo = "Spirito libero",
        descrizioneAbitudini = "Segui l'istinto tra paesaggi all'aria aperta e puro svago, unendo escursioni nella natura, spiagge e attrazioni dinamiche."
    ),
    GIRAMONDO(
        titolo = "Giramondo",
        descrizioneAbitudini = "Curioso e versatile: ami assaporare ogni sfumatura del viaggio mescolando cultura, storia, natura e divertimento senza etichette."
    )
}

// ============================================================================
// MODELLI UTENTE, QUESTIONARIO E VIAGGI
// ============================================================================

data class Utente(
    val userId : Int,
    val nome: String,
    val cognome: String,
    val dataDiNascita: String,
    val username: String,
    val email: String, // TODO CHIll:controllo correttezza mail
    val password: String?,
    // Attributi di profilazione viaggiatore (partono uguali, la loro somma è sempre 1.0)
    val musei: Double = 0.25,
    val monumenti: Double = 0.25,
    val natura: Double = 0.25,
    val svago: Double = 0.25,
    val expTotali: Int = 0,
) {
    val archetipo: ArchetipoViaggiatore
        get() = MotoreProfilazioneRouty.determinaArchetipo(
            musei = musei,
            monumenti = monumenti,
            natura = natura,
            svago = svago
        )
}

data class BadgeUserData(
    val poiMuseiConvalidati: Int,
    val poiMonumentiConvalidati: Int,
    val poiSvagoConvalidati: Int,
    val poiNaturaConvalidati: Int,
    val poiConvalidati : Int,
    val viaggiCompletati : Int,
    val viaggiIniziati: Int, // un singolo POI convalidato o più
)


enum class CategoriaViaggio {
    IN_CORSO,
    CRONOLOGIA,
    LISTA_DESIDERI
}

data class PuntoInteresse(
    val id: String,
    val ordine: Int,
    val nome: String,
    val categoria: String, // Es. "Monumenti", "Musei", "Natura", "Svago"
    val descrizione: String?,
    val indirizzo: String,
    val latitudine: Double,
    val longitudine: Double,
    val convalidato: Boolean = false,
    val expPremio: Int,
    val durataStimataMinuti: Int? = null
)

data class Viaggio(
    val id: Int,
    val destinazione: String,
    val paese: String,
    val periodo: String,
    val categoria: CategoriaViaggio,
    val tappePreviste: Int,
    val placeId: String? = null, // ?
    val latitudine: Double? = null,
    val longitudine: Double? = null,
    val raggioMetri: Double? = null,
    val puntiDiInteresse: List<PuntoInteresse> = emptyList(),
    val numTappeListaDesideri : Int = 0
) {
    val expGuadagnati: Int
        get() = puntiDiInteresse.filter { it.convalidato }.sumOf { it.expPremio }
}

// ============================================================================
// SISTEMA CENTRALIZZATO GESTIONE ERRORI (SERVER & CLIENT)
// ============================================================================

enum class TipoErroreRouty {
    CONNESSIONE_ASSENTE,
    SERVER_NON_DISPONIBILE,
    TIMEOUT_RALLENTAMENTO,
    ERRORE_GENERICO
}

data class ErroreApp(
    val tipo: TipoErroreRouty,
    val titolo: String,
    val messaggio: String,
    val dettaglioTecnico: String? = null,
    val onRiprova: (() -> Unit)? = null,
    val onAzioneSecondaria: (() -> Unit)? = null,
    val testoAzioneSecondaria: String = "Torna indietro"
) {
    companion object {
        fun daEccezione(
            throwable: Throwable,
            messaggioUtente: String? = null,
            onRiprova: (() -> Unit)? = null
        ): ErroreApp {
            return when (throwable) {
                is UnknownHostException, is ConnectException -> ErroreApp(
                    tipo = TipoErroreRouty.CONNESSIONE_ASSENTE,
                    titolo = "Connessione assente",
                    messaggio = messaggioUtente
                        ?: "Sembra che tu sia offline o che la rete sia instabile. Controlla la connessione e riprova.",
                    dettaglioTecnico = "${throwable::class.simpleName}: ${throwable.localizedMessage ?: "Host non raggiungibile"}",
                    onRiprova = onRiprova
                )

                is SocketTimeoutException, is TimeoutException -> ErroreApp(
                    tipo = TipoErroreRouty.TIMEOUT_RALLENTAMENTO,
                    titolo = "Risposta troppo lenta",
                    messaggio = messaggioUtente
                        ?: "Il server o l'operazione stanno impiegando più tempo del previsto. Riprova tra qualche istante.",
                    dettaglioTecnico = "${throwable::class.simpleName}: ${throwable.localizedMessage ?: "Tempo limite scaduto"}",
                    onRiprova = onRiprova
                )

                else -> ErroreApp(
                    tipo = TipoErroreRouty.ERRORE_GENERICO,
                    titolo = "Qualcosa è andato storto",
                    messaggio = messaggioUtente
                        ?: "Si è verificato un imprevisto durante l'operazione. Puoi riprovare subito o tornare indietro.",
                    dettaglioTecnico = "${throwable::class.simpleName}: ${throwable.localizedMessage ?: "Errore sconosciuto"}",
                    onRiprova = onRiprova
                )
            }
        }

        fun erroreServer(
            codiceHttp: Int? = null,
            messaggioUtente: String = "Il server di Routy sta avendo qualche difficoltà temporanea. Riprova tra poco.",
            dettaglio: String? = null,
            onRiprova: (() -> Unit)? = null
        ): ErroreApp {
            val infoCodice = codiceHttp?.let { "HTTP $it" }
            val dettaglioCompleto = listOfNotNull(infoCodice, dettaglio).joinToString(" • ").ifBlank { null }
            return ErroreApp(
                tipo = TipoErroreRouty.SERVER_NON_DISPONIBILE,
                titolo = "Server temporaneamente non disponibile",
                messaggio = messaggioUtente,
                dettaglioTecnico = dettaglioCompleto,
                onRiprova = onRiprova
            )
        }
    }
}

data class StatoCaricamento(
    val messaggio: String = "Caricamento in corso...",
    val sottotitolo: String? = null
)