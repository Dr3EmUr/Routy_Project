package com.dr3emur.routy

import com.dr3emur.routy.models.ArchetipoViaggiatore
import kotlin.math.roundToInt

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