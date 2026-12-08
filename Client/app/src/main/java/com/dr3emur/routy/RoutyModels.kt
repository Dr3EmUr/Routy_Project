package com.dr3emur.routy

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.dr3emur.routy.httpclient.RetrofitClient
import com.google.maps.android.compose.MapType
import kotlin.math.pow
import kotlin.math.roundToInt
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeoutException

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
            else -> "Medio-forte"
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

data class ProfiloAttributiUtente(
    val musei: Double,
    val monumenti: Double,
    val natura: Double,
    val svago: Double
)

data class OpzioneProfilazione(
    val testo: String,
    val deltaMusei: Double,
    val deltaMonumenti: Double,
    val deltaNatura: Double,
    val deltaSvago: Double
)

data class DomandaProfilazione(
    val id: Int,
    val testoDomanda: String,
    val opzioni: List<OpzioneProfilazione>,
    val isApprofondimento: Boolean = false
)

object MotoreProfilazioneRouty {
    const val TOTALE_DOMANDE_QUESTIONARIO = 12

    /**
     * FORMULA DI CALCOLO DINAMICO DEGLI ATTRIBUTI UTENTE:
     * 1. Ogni attributo (musei, monumenti, natura, svago) parte da un punteggio grezzo
     *    iniziale uguale: BASE_INIZIALE = 10.0 (che corrisponde a 0.25 ciascuno).
     * 2. Per ogni risposta data nelle 12 domande (10 base + 2 di approfondimento dinamico),
     *    si sommano i rispettivi pesi (deltaMusei, deltaMonumenti, deltaNatura, deltaSvago).
     * 3. Si normalizza dividendo ciascun punteggio grezzo per la somma totale dei 4 punteggi,
     *    arrotondando ai centesimi e compensando l'ultimo valore affinché:
     *        musei + monumenti + natura + svago == 1.0 (esatto).
     */
    private const val BASE_INIZIALE = 10.0

    // 10 DOMANDE DI BASE (situazionali, non scontate, 4 risposte ciascuna)
    val domandeBase: List<DomandaProfilazione> = listOf(
        DomandaProfilazione(
            id = 1,
            testoDomanda = "Hai un pomeriggio libero in una città nuova e inizia a piovere leggermente. Cosa fai d'istinto?",
            opzioni = listOf(
                OpzioneProfilazione("Mi rifugio in un'esposizione d'arte o in una galleria per lasciarmi ispirare", 4.3, 0.5, 0.0, 0.2),
                OpzioneProfilazione("Esploro le sale interne di un antico castello o di un palazzo storico", 0.7, 4.3, 0.0, 0.0),
                OpzioneProfilazione("Indosso la giacca antipioggia e vado comunque a vedere il paesaggio cambiare", 0.0, 0.2, 4.6, 0.2),
                OpzioneProfilazione("Cerco un'attrazione al chiuso, un grande acquario o un osservatorio coperto", 0.2, 0.0, 0.2, 4.6)
            )
        ),
        DomandaProfilazione(
            id = 2,
            testoDomanda = "Quale scatto fotografico non può mai mancare nella tua galleria a fine viaggio?",
            opzioni = listOf(
                OpzioneProfilazione("Il dettaglio di un quadro o un gioco di luci dentro una sala espositiva", 4.5, 0.5, 0.0, 0.0),
                OpzioneProfilazione("Una facciata storica imponente, un arco antico o un borgo fortificato", 0.5, 4.5, 0.0, 0.0),
                OpzioneProfilazione("Un sentiero immerso nel verde, una scogliera o un tramonto selvaggio", 0.0, 0.0, 4.8, 0.2),
                OpzioneProfilazione("Lo skyline visto da una ruota panoramica o un momento di puro svago", 0.0, 0.2, 0.2, 4.6)
            )
        ),
        DomandaProfilazione(
            id = 3,
            testoDomanda = "Stai sfogliando una guida prima di partire: quale paragrafo cattura subito la tua attenzione?",
            opzioni = listOf(
                OpzioneProfilazione("Le collezioni permanenti e le mostre temporanee da non perdere", 4.5, 0.5, 0.0, 0.0),
                OpzioneProfilazione("Le leggende legate a rovine, fortezze e quartieri più antichi", 0.5, 4.5, 0.0, 0.0),
                OpzioneProfilazione("I percorsi escursionistici, le riserve naturali e le calette meno battute", 0.0, 0.0, 4.8, 0.2),
                OpzioneProfilazione("I parchi divertimenti, i giardini botanici e le attrazioni più originali", 0.0, 0.0, 0.4, 4.6)
            )
        ),
        DomandaProfilazione(
            id = 4,
            testoDomanda = "Arrivi in un punto sopraelevato della destinazione: cosa speri di osservare?",
            opzioni = listOf(
                OpzioneProfilazione("Il profilo di cupole, torri medievali e mura che raccontano il passato", 0.4, 4.4, 0.2, 0.0),
                OpzioneProfilazione("Una vallata infinita, una catena montuosa o la costa selvaggia", 0.0, 0.0, 4.8, 0.2),
                OpzioneProfilazione("La città moderna vista da una piattaforma panoramica o torre d'osservazione", 0.2, 0.2, 0.0, 4.6),
                OpzioneProfilazione("Entro subito nel padiglione espositivo lì accanto per vedere la collezione", 4.4, 0.4, 0.0, 0.2)
            )
        ),
        DomandaProfilazione(
            id = 5,
            testoDomanda = "Quale biglietto conserveresti più volentieri nel portafoglio come ricordo?",
            opzioni = listOf(
                OpzioneProfilazione("Il pass di una retrospettiva d'arte o di un museo archeologico", 4.5, 0.5, 0.0, 0.0),
                OpzioneProfilazione("L'ingresso a una rocca storica o a un sito monumentale millenario", 0.5, 4.5, 0.0, 0.0),
                OpzioneProfilazione("Il permesso d'accesso a un parco nazionale o a un'area camping in quota", 0.0, 0.0, 4.8, 0.2),
                OpzioneProfilazione("Il braccialetto di un parco acquatico, di uno zoo o di un parco tematico", 0.0, 0.0, 0.2, 4.8)
            )
        ),
        DomandaProfilazione(
            id = 6,
            testoDomanda = "Hai un'intera mattinata con il sole alto e zero impegni: come la riempi?",
            opzioni = listOf(
                OpzioneProfilazione("Passeggio tra serre tropicali e piante rare in un giardino botanico", 0.2, 0.0, 1.0, 3.8),
                OpzioneProfilazione("Affronto un percorso di hiking fino a un belvedere naturale panoramico", 0.0, 0.0, 4.8, 0.2),
                OpzioneProfilazione("Seguo un itinerario a piedi tra piazze storiche, chiostri e bastioni", 0.6, 4.2, 0.0, 0.2),
                OpzioneProfilazione("Dedico le ore più tranquille a visitare con calma un grande museo", 4.5, 0.5, 0.0, 0.0)
            )
        ),
        DomandaProfilazione(
            id = 7,
            testoDomanda = "Che tipo di atmosfera ti rigenera davvero quando sei lontano da casa?",
            opzioni = listOf(
                OpzioneProfilazione("Il silenzio concentrato di una sala dove ogni opera racconta una storia", 4.5, 0.3, 0.0, 0.2),
                OpzioneProfilazione("Il fascino solenne della pietra antica che ha attraversato i secoli", 0.5, 4.5, 0.0, 0.0),
                OpzioneProfilazione("Il vento tra gli alberi, le onde del mare o una notte in tenda sotto le stelle", 0.0, 0.0, 5.0, 0.0),
                OpzioneProfilazione("L'energia contagiosa di un luogo ricco di attrazioni e stimoli divertenti", 0.0, 0.0, 0.2, 4.8)
            )
        ),
        DomandaProfilazione(
            id = 8,
            testoDomanda = "Se dovessi scegliere un'attività pomeridiana per sorprendere chi viaggia con te:",
            opzioni = listOf(
                OpzioneProfilazione("La scoperta dei segreti di un castello o di un belvedere storico", 0.4, 4.4, 0.2, 0.0),
                OpzioneProfilazione("Una giornata tra scivoli d'acqua, giostre panoramiche o un bioparco", 0.0, 0.0, 0.4, 4.6),
                OpzioneProfilazione("Un picnic sull'erba di un grande parco seguito da un sentiero nella natura", 0.0, 0.0, 4.6, 0.4),
                OpzioneProfilazione("Una mostra d'arte contemporanea o un atelier fuori dai circuiti classici", 4.5, 0.3, 0.0, 0.2)
            )
        ),
        DomandaProfilazione(
            id = 9,
            testoDomanda = "Quale frase descrive meglio il tuo modo di vivere una destinazione?",
            opzioni = listOf(
                OpzioneProfilazione("Voglio cogliere l'anima creativa del luogo attraverso le sue opere d'arte", 4.5, 0.5, 0.0, 0.0),
                OpzioneProfilazione("Amo camminare dove è passata la storia, tra monumenti e vestigia", 0.5, 4.5, 0.0, 0.0),
                OpzioneProfilazione("Più mi allontano dal cemento e mi immergo in parchi o spiagge, meglio sto", 0.0, 0.0, 4.8, 0.2),
                OpzioneProfilazione("Cerco attrazioni memorabili, punti di osservazione e puro divertimento", 0.0, 0.0, 0.2, 4.8)
            )
        ),
        DomandaProfilazione(
            id = 10,
            testoDomanda = "Ultimo giorno di viaggio, hai tempo solo per un'ultima tappa prima di ripartire:",
            opzioni = listOf(
                OpzioneProfilazione("Un ultimo sguardo a un'esposizione che avevo segnato sulla mappa", 4.5, 0.3, 0.0, 0.2),
                OpzioneProfilazione("Una sosta davanti al monumento simbolo della città per salutarla", 0.4, 4.4, 0.0, 0.2),
                OpzioneProfilazione("Una boccata d'aria pura in un parco o lungo una spiaggia prima del rientro", 0.0, 0.0, 4.8, 0.2),
                OpzioneProfilazione("Un giro su un'attrazione iconica o tra giardini botanici e osservatori", 0.0, 0.0, 0.4, 4.6)
            )
        )
    )

    // RAMI DI APPROFONDIMENTO DINAMICO (Domande 11 e 12)
    private val approfondimentoMusei = listOf(
        DomandaProfilazione(
            id = 101,
            isApprofondimento = true,
            testoDomanda = "Davanti a un'esposizione molto ampia, qual è il tuo approccio naturale?",
            opzioni = listOf(
                OpzioneProfilazione("Approfondisco tutte le sale e le opere senza guardare l'orologio", 5.2, 0.2, 0.0, 0.0),
                OpzioneProfilazione("Guardo i capolavori principali e poi esco ad ammirare i monumenti intorno", 2.2, 3.0, 0.0, 0.0),
                OpzioneProfilazione("Dopo un po' al chiuso sento il bisogno di uscire in un parco all'aria aperta", 0.8, 0.0, 3.6, 0.6),
                OpzioneProfilazione("Preferisco esperienze interattive e attrazioni visive più dinamiche", 1.2, 0.0, 0.0, 3.8)
            )
        ),
        DomandaProfilazione(
            id = 102,
            isApprofondimento = true,
            testoDomanda = "Scopri che in città c'è una mostra temporanea poco pubblicizzata:",
            opzioni = listOf(
                OpzioneProfilazione("Cambio programma pur di visitarla: le chicche espositive sono la mia passione", 5.2, 0.2, 0.0, 0.0),
                OpzioneProfilazione("La inserisco solo se si trova dentro un castello o un palazzo storico", 2.0, 3.2, 0.0, 0.0),
                OpzioneProfilazione("La salto se significa rinunciare a un belvedere naturale o a una spiaggia", 0.2, 0.0, 4.0, 0.8),
                OpzioneProfilazione("Preferisco qualcosa di più movimentato come un parco tematico o un osservatorio", 0.2, 0.0, 0.0, 4.8)
            )
        )
    )

    private val approfondimentoMonumenti = listOf(
        DomandaProfilazione(
            id = 201,
            isApprofondimento = true,
            testoDomanda = "Ti trovi davanti alle rovine di un'antica fortezza su un'altura:",
            opzioni = listOf(
                OpzioneProfilazione("Esploro ogni bastione, torre e belvedere storico immaginando com'era nei secoli", 0.2, 5.2, 0.0, 0.0),
                OpzioneProfilazione("Cerco subito il museo interno per studiare i reperti ritrovati negli scavi", 3.2, 2.0, 0.0, 0.0),
                OpzioneProfilazione("Mi interessa soprattutto il sentiero naturalistico che circonda la collina", 0.0, 1.0, 4.0, 0.0),
                OpzioneProfilazione("Scatto una foto veloce e scendo verso le attrazioni turistiche più vivaci", 0.0, 0.8, 0.0, 4.2)
            )
        ),
        DomandaProfilazione(
            id = 202,
            isApprofondimento = true,
            testoDomanda = "Quanto peso hanno i luoghi storici nella scelta della tua prossima meta?",
            opzioni = listOf(
                OpzioneProfilazione("Sono il cuore del viaggio: castelli, cattedrali e siti storici guidano ogni tappa", 0.2, 5.2, 0.0, 0.0),
                OpzioneProfilazione("Li affianco sempre a musei e gallerie per avere un quadro culturale completo", 3.0, 2.2, 0.0, 0.0),
                OpzioneProfilazione("Mi piacciono, ma li alterno volentieri a parchi naturali e giornate al mare", 0.0, 1.2, 3.6, 0.2),
                OpzioneProfilazione("Li vedo volentieri di passaggio mentre mi sposto tra attrazioni e punti panoramici", 0.0, 1.0, 0.2, 3.8)
            )
        )
    )

    private val approfondimentoNatura = listOf(
        DomandaProfilazione(
            id = 301,
            isApprofondimento = true,
            testoDomanda = "Ti propongono un'escursione in un parco nazionale con un po' di dislivello:",
            opzioni = listOf(
                OpzioneProfilazione("Accetto al volo: sentieri, aree hiking e belvedere naturali sono il mio habitat", 0.0, 0.0, 5.2, 0.2),
                OpzioneProfilazione("Preferisco una passeggiata più comoda tra giardini botanici e punti panoramici", 0.0, 0.0, 1.6, 3.6),
                OpzioneProfilazione("Vado volentieri solo se in cima c'è un antico castello o un sito storico", 0.0, 3.6, 1.4, 0.0),
                OpzioneProfilazione("Meglio restare in città tra mostre d'arte e sale espositive", 4.2, 0.4, 0.4, 0.0)
            )
        ),
        DomandaProfilazione(
            id = 302,
            isApprofondimento = true,
            testoDomanda = "Come immagini la tua sosta ideale a contatto con l'ambiente?",
            opzioni = listOf(
                OpzioneProfilazione("Camping sotto le stelle, spiagge selvagge o parchi immersi nella natura pura", 0.0, 0.0, 5.2, 0.0),
                OpzioneProfilazione("Un grande parco attrezzato con attrazioni, zoo o percorsi osservativi", 0.0, 0.0, 1.4, 3.8),
                OpzioneProfilazione("Un parco storico decorato con statue, archi monumentali e rovine antiche", 0.4, 3.6, 1.0, 0.0),
                OpzioneProfilazione("Un padiglione espositivo immerso nel verde che ospita sculture e arte", 3.6, 0.4, 1.0, 0.0)
            )
        )
    )

    private val approfondimentoSvago = listOf(
        DomandaProfilazione(
            id = 401,
            isApprofondimento = true,
            testoDomanda = "Hai a disposizione un intero giorno dedicato al puro tempo libero:",
            opzioni = listOf(
                OpzioneProfilazione("Parchi divertimenti, parchi acquatici o grandi attrazioni: voglio il massimo dello svago", 0.0, 0.0, 0.0, 5.2),
                OpzioneProfilazione("Un mix tra giardini botanici, zoo e una spiaggia dove rilassarmi all'aria aperta", 0.0, 0.0, 2.8, 2.4),
                OpzioneProfilazione("Salgo su una torre storica o visito un castello ricco di leggende", 0.2, 3.6, 0.0, 1.2),
                OpzioneProfilazione("Scelgo un museo o un'esposizione artistica originale e fuori dagli schemi", 3.6, 0.2, 0.0, 1.2)
            )
        ),
        DomandaProfilazione(
            id = 402,
            isApprofondimento = true,
            testoDomanda = "Cosa rende davvero indimenticabile un'attrazione turistica secondo te?",
            opzioni = listOf(
                OpzioneProfilazione("L'effetto meraviglia: punti di osservazione spettacolari, giostre o esperienze uniche", 0.0, 0.0, 0.2, 5.0),
                OpzioneProfilazione("Il contatto diretto con animali, piante esotiche o paesaggi naturali intorno", 0.0, 0.0, 3.0, 2.2),
                OpzioneProfilazione("Il fatto di trovarsi dentro un monumento carico di storia", 0.2, 3.8, 0.0, 1.0),
                OpzioneProfilazione("Il valore artistico e creativo delle opere esposte al suo interno", 3.8, 0.2, 0.0, 1.0)
            )
        )
    )

    private val approfondimentoBilanciato = listOf(
        DomandaProfilazione(
            id = 501,
            isApprofondimento = true,
            testoDomanda = "Se dovessi scegliere tra due weekend tematici diversi, quale prenoteresti?",
            opzioni = listOf(
                OpzioneProfilazione("Un weekend tra grandi musei, mostre d'arte e castelli storici", 2.8, 2.8, 0.0, 0.0),
                OpzioneProfilazione("Un weekend tra parchi naturali, spiagge e parchi divertimenti", 0.0, 0.0, 2.8, 2.8),
                OpzioneProfilazione("Un weekend equilibrato in cui provo un po' di tutto senza etichette", 1.3, 1.3, 1.3, 1.3),
                OpzioneProfilazione("Un weekend immerso esclusivamente tra sentieri di montagna e camping", 0.0, 0.0, 5.0, 0.2)
            )
        ),
        DomandaProfilazione(
            id = 502,
            isApprofondimento = true,
            testoDomanda = "Alla fine di un viaggio perfetto, qual è la sensazione che ti lascia più soddisfatto?",
            opzioni = listOf(
                OpzioneProfilazione("Aver nutrito la mente tra arte, storia, musei e monumenti indimenticabili", 2.8, 2.8, 0.0, 0.0),
                OpzioneProfilazione("Aver staccato la spina tra natura rigogliosa, attrazioni e divertimento puro", 0.0, 0.0, 2.8, 2.8),
                OpzioneProfilazione("Aver alternato cultura, paesaggi e svago in perfetta armonia", 1.3, 1.3, 1.3, 1.3),
                OpzioneProfilazione("Aver scoperto una collezione artistica che mi ha emozionato profondamente", 5.0, 0.2, 0.0, 0.0)
            )
        )
    )

    private val mappaTutteLeDomande: Map<Int, DomandaProfilazione> = (
            domandeBase +
                    approfondimentoMusei +
                    approfondimentoMonumenti +
                    approfondimentoNatura +
                    approfondimentoSvago +
                    approfondimentoBilanciato
            ).associateBy { it.id }

    // Seleziona dinamicamente le 2 domande finali in base ai risultati provvisori delle prime 10
    fun selezionaDomandeApprofondimento(risposteParziali: Map<Int, Int>): List<DomandaProfilazione> {
        val provvisorio = calcolaAttributiDaRisposte(risposteParziali)
        val punteggi = listOf(
            "MUSEI" to provvisorio.musei,
            "MONUMENTI" to provvisorio.monumenti,
            "NATURA" to provvisorio.natura,
            "SVAGO" to provvisorio.svago
        )
        val (categoriaTop, valoreTop) = punteggi.maxBy { it.second }

        return if (valoreTop < 0.31) {
            approfondimentoBilanciato
        } else {
            when (categoriaTop) {
                "MUSEI" -> approfondimentoMusei
                "MONUMENTI" -> approfondimentoMonumenti
                "NATURA" -> approfondimentoNatura
                "SVAGO" -> approfondimentoSvago
                else -> approfondimentoBilanciato
            }
        }
    }

    fun calcolaAttributiDaRisposte(risposte: Map<Int, Int>): ProfiloAttributiUtente {
        if (risposte.isEmpty()) {
            return ProfiloAttributiUtente(0.25, 0.25, 0.25, 0.25)
        }

        var grezzoMusei = BASE_INIZIALE
        var grezzoMonumenti = BASE_INIZIALE
        var grezzoNatura = BASE_INIZIALE
        var grezzoSvago = BASE_INIZIALE

        risposte.forEach { (idDomanda, indiceRisposta) ->
            val opzione = mappaTutteLeDomande[idDomanda]?.opzioni?.getOrNull(indiceRisposta)
            if (opzione != null) {
                grezzoMusei += opzione.deltaMusei
                grezzoMonumenti += opzione.deltaMonumenti
                grezzoNatura += opzione.deltaNatura
                grezzoSvago += opzione.deltaSvago
            }
        }

        val sommaTotale = (grezzoMusei + grezzoMonumenti + grezzoNatura + grezzoSvago)
            .coerceAtLeast(0.0001)

        val m = ((grezzoMusei / sommaTotale) * 100.0).roundToInt() / 100.0
        val mo = ((grezzoMonumenti / sommaTotale) * 100.0).roundToInt() / 100.0
        val n = ((grezzoNatura / sommaTotale) * 100.0).roundToInt() / 100.0
        // Garantisce che la somma dei 4 attributi sia sempre esattamente 1.0
        val s = (((1.0 - (m + mo + n)).coerceIn(0.0, 1.0)) * 100.0).roundToInt() / 100.0

        return ProfiloAttributiUtente(
            musei = m,
            monumenti = mo,
            natura = n,
            svago = s
        )
    }

    fun determinaArchetipo(
        musei: Double,
        monumenti: Double,
        natura: Double,
        svago: Double
    ): ArchetipoViaggiatore {
        return when {
            musei >= 0.5 -> ArchetipoViaggiatore.CACCIATORE_ARTE
            monumenti >= 0.5 -> ArchetipoViaggiatore.CULTORE_PATRIMONIO
            natura >= 0.5 -> ArchetipoViaggiatore.ANIMA_VERDE
            svago >= 0.5 -> ArchetipoViaggiatore.CERCATORE_ESPERIENZE
            musei >= 0.35 && monumenti >= 0.35 -> ArchetipoViaggiatore.UMANISTA
            natura >= 0.35 && svago >= 0.35 -> ArchetipoViaggiatore.SPIRITO_LIBERO
            else -> ArchetipoViaggiatore.GIRAMONDO
        }
    }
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
    data class RaggiungiLivello(val livelloRichiesto: Int) : CondizioneBadge()
    data object QuestionarioRifatto : CondizioneBadge()
    data object TuttiIBadgeCompletati : CondizioneBadge()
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
    // Attributi di profilazione viaggiatore (partono uguali, la loro somma è sempre 1.0)
    val musei: Double = 0.25,
    val monumenti: Double = 0.25,
    val natura: Double = 0.25,
    val svago: Double = 0.25,
    val risposteQuestionario: Map<Int, Int> = emptyMap(),
    val expTotali: Int = 0,
    val haCompletatoPrimoQuestionario: Boolean = false,
    val haRifattoQuestionario: Boolean = false
) {
    val archetipo: ArchetipoViaggiatore
        get() = MotoreProfilazioneRouty.determinaArchetipo(
            musei = musei,
            monumenti = monumenti,
            natura = natura,
            svago = svago
        )
}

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
    val descrizione: String,
    val indirizzo: String,
    val latitudine: Double,
    val longitudine: Double,
    val durataStimataMinuti: Int? = 45
)

data class Viaggio(
    val id: Int,
    val destinazione: String,
    val paese: String,
    val periodo: String,
    val categoria: CategoriaViaggio,
    val tappePreviste: Int,
    val placeId: String? = null,
    val latitudine: Double? = null,
    val longitudine: Double? = null,
    val puntiInteresse: List<PuntoInteresse> = emptyList()
)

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
    val RoutyClient = RetrofitClient.create(application)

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

    val listaViaggi = mutableStateListOf(
        Viaggio(1, "Costiera Amalfitana", "Italia", "In corso • 4 giorni", CategoriaViaggio.IN_CORSO, 6),
        Viaggio(2, "Kyoto e Nara", "Giappone", "Ottobre 2025", CategoriaViaggio.CRONOLOGIA, 12),
        Viaggio(3, "Lisbona e Sintra", "Portogallo", "Giugno 2025", CategoriaViaggio.CRONOLOGIA, 8),
        Viaggio(4, "Fiordi Norvegesi", "Norvegia", "Da pianificare", CategoriaViaggio.LISTA_DESIDERI, 10),
        Viaggio(5, "Patagonia", "Argentina / Cile", "Da pianificare", CategoriaViaggio.LISTA_DESIDERI, 14)
    )
    var esplorazioneAttiva by mutableStateOf<Viaggio?>(null)
        private set

    fun avviaNuovaEsplorazione(
        destinazione: String,
        paese: String,
        tappe: Int,
        latitudine: Double?,
        longitudine: Double?,
        placeId: String?,
        puntiInteresse: List<PuntoInteresse>
    ) {
        val nuovoId = (listaViaggi.maxOfOrNull { it.id } ?: 0) + 1
        val nuovoViaggio = Viaggio(
            id = nuovoId,
            destinazione = destinazione.trim(),
            paese = paese.ifBlank { "Italia" },
            periodo = "In corso",
            categoria = CategoriaViaggio.IN_CORSO,
            tappePreviste = puntiInteresse.size.takeIf { it > 0 } ?: tappe,
            placeId = placeId,
            latitudine = latitudine,
            longitudine = longitudine,
            puntiInteresse = puntiInteresse
        )
        listaViaggi.add(0, nuovoViaggio)
        esplorazioneAttiva = nuovoViaggio
    }

    fun apriEsplorazione(viaggio: Viaggio) {
        esplorazioneAttiva = viaggio
    }

    fun chiudiSchermataEsplorazione() {
        // Esce dalla vista mappa/tappe ma lascia il viaggio salvato nella sezione "In corso"
        esplorazioneAttiva = null
    }

    fun annullaEsplorazioneCorrente() {
        // Elimina definitivamente l'esplorazione anche da "In corso"
        val corrente = esplorazioneAttiva ?: return
        listaViaggi.removeAll { it.id == corrente.id }
        esplorazioneAttiva = null
    }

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
}