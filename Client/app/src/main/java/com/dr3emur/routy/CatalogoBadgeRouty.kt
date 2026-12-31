package com.dr3emur.routy

import com.dr3emur.routy.models.BadgeUserData

// ============================================================================
// SISTEMA BADGE (LIVELLI, TRAGUARDI, AZIONI SPECIALI E COMPLETAMENTO)
// ============================================================================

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
        // --- Nuovi badge basati sui dati del server (BadgeUserData) ---
        BadgeDefinizione(
            id = "musei_3",
            nome = "Occhio Curioso",
            requisitoBreve = "3 Musei",
            descrizioneSblocco = "Convalida almeno 3 punti di interesse nella categoria Musei.",
            condizione = CondizioneBadge.PoiMuseiConvalidati(3)
        ),
        BadgeDefinizione(
            id = "musei_10",
            nome = "Mecenate del Sapere",
            requisitoBreve = "10 Musei",
            descrizioneSblocco = "Convalida almeno 10 punti di interesse nella categoria Musei.",
            condizione = CondizioneBadge.PoiMuseiConvalidati(10)
        ),
        BadgeDefinizione(
            id = "monumenti_3",
            nome = "Testimone della Storia",
            requisitoBreve = "3 Monumenti",
            descrizioneSblocco = "Convalida almeno 3 punti di interesse nella categoria Monumenti.",
            condizione = CondizioneBadge.PoiMonumentiConvalidati(3)
        ),
        BadgeDefinizione(
            id = "monumenti_10",
            nome = "Custode della Memoria",
            requisitoBreve = "10 Monumenti",
            descrizioneSblocco = "Convalida almeno 10 punti di interesse nella categoria Monumenti.",
            condizione = CondizioneBadge.PoiMonumentiConvalidati(10)
        ),
        BadgeDefinizione(
            id = "natura_3",
            nome = "Passo Verde",
            requisitoBreve = "3 Natura",
            descrizioneSblocco = "Convalida almeno 3 punti di interesse nella categoria Natura.",
            condizione = CondizioneBadge.PoiNaturaConvalidati(3)
        ),
        BadgeDefinizione(
            id = "natura_10",
            nome = "Guardiano dei Sentieri",
            requisitoBreve = "10 Natura",
            descrizioneSblocco = "Convalida almeno 10 punti di interesse nella categoria Natura.",
            condizione = CondizioneBadge.PoiNaturaConvalidati(10)
        ),
        BadgeDefinizione(
            id = "svago_3",
            nome = "Cacciatore di Emozioni",
            requisitoBreve = "3 Svago",
            descrizioneSblocco = "Convalida almeno 3 punti di interesse nella categoria Svago.",
            condizione = CondizioneBadge.PoiSvagoConvalidati(3)
        ),
        BadgeDefinizione(
            id = "svago_10",
            nome = "Re del Divertimento",
            requisitoBreve = "10 Svago",
            descrizioneSblocco = "Convalida almeno 10 punti di interesse nella categoria Svago.",
            condizione = CondizioneBadge.PoiSvagoConvalidati(10)
        ),
        BadgeDefinizione(
            id = "poi_50",
            nome = "Collezionista di Tappe",
            requisitoBreve = "50 POI",
            descrizioneSblocco = "Convalida in totale almeno 50 punti di interesse.",
            condizione = CondizioneBadge.PoiTotaliConvalidati(50)
        ),
        BadgeDefinizione(
            id = "viaggi_completati_5",
            nome = "Esploratore Instancabile",
            requisitoBreve = "5 Viaggi",
            descrizioneSblocco = "Completa almeno 5 viaggi.",
            condizione = CondizioneBadge.ViaggiCompletati(5)
        ),
        BadgeDefinizione(
            id = "viaggi_iniziati_10",
            nome = "Dieci Partenze",
            requisitoBreve = "10 Iniziati",
            descrizioneSblocco = "Inizia almeno 10 viaggi convalidando almeno un punto di interesse per ciascuno.",
            condizione = CondizioneBadge.ViaggiIniziati(10)
        ),
        BadgeDefinizione(
            id = "special_leggenda_routy",
            nome = "Leggenda di Routy",
            requisitoBreve = "100% Badge",
            descrizioneSblocco = "Collezionista assoluto: sblocca tutti gli altri badge presenti su Routy.",
            condizione = CondizioneBadge.TuttiIBadgeCompletati
        )
    )

    private val badgeOrdinari: List<BadgeDefinizione> by lazy {
        tuttiIBadge.filter { it.condizione !is CondizioneBadge.TuttiIBadgeCompletati }
    }

    fun isBadgeSbloccato(
        badge: BadgeDefinizione,
        livelloUtente: Int,
        badgeUserData: BadgeUserData = BadgeUserData(
            poiMuseiConvalidati = 0,
            poiMonumentiConvalidati = 0,
            poiSvagoConvalidati = 0,
            poiNaturaConvalidati = 0,
            poiConvalidati = 0,
            viaggiCompletati = 0,
            viaggiIniziati = 0
        ),
    ): Boolean {
        return when (val cond = badge.condizione) {
            is CondizioneBadge.RaggiungiLivello -> livelloUtente >= cond.livelloRichiesto
            is CondizioneBadge.PoiMuseiConvalidati -> badgeUserData.poiMuseiConvalidati >= cond.numeroPoi
            is CondizioneBadge.PoiMonumentiConvalidati -> badgeUserData.poiMonumentiConvalidati >= cond.numeroPoi
            is CondizioneBadge.PoiNaturaConvalidati -> badgeUserData.poiNaturaConvalidati >= cond.numeroPoi
            is CondizioneBadge.PoiSvagoConvalidati -> badgeUserData.poiSvagoConvalidati >= cond.numeroPoi
            is CondizioneBadge.PoiTotaliConvalidati -> badgeUserData.poiConvalidati >= cond.numeroPoi
            is CondizioneBadge.ViaggiCompletati -> badgeUserData.viaggiCompletati >= cond.numeroViaggi
            is CondizioneBadge.ViaggiIniziati -> badgeUserData.viaggiIniziati >= cond.numeroViaggi
            is CondizioneBadge.TuttiIBadgeCompletati -> {
                badgeOrdinari.isNotEmpty() && badgeOrdinari.all { altroBadge ->
                    isBadgeSbloccato(
                        badge = altroBadge,
                        livelloUtente = livelloUtente,
                        badgeUserData = badgeUserData
                    )
                }
            }
        }
    }

    /** Restituisce tutti i badge attualmente sbloccati, incluso special_leggenda_routy se completati gli altri 17. */
    fun badgeSbloccati(
        livelloUtente: Int,
        badgeUserData: BadgeUserData
    ): List<BadgeDefinizione> = tuttiIBadge.filter { badge ->
        isBadgeSbloccato(
            badge = badge,
            livelloUtente = livelloUtente,
            badgeUserData = badgeUserData
        )
    }

    /** Confronta stato prima e dopo la convalida di un POI e restituisce solo i badge appena sbloccati. */
    fun nuoviBadgeSbloccati(
        livelloPrima: Int,
        datiPrima: BadgeUserData,
        livelloDopo: Int,
        datiDopo: BadgeUserData
    ): List<BadgeDefinizione> {
        val idGiaSbloccati = badgeSbloccati(livelloPrima, datiPrima).map { it.id }.toSet()
        return badgeSbloccati(livelloDopo, datiDopo).filter { it.id !in idGiaSbloccati }
    }

    fun progressoBadge(
        badge: BadgeDefinizione,
        badgeUserData: BadgeUserData,
        livelloUtente: Int = 0
    ): Pair<Int, Int>? = when (val cond = badge.condizione) {
        is CondizioneBadge.PoiMuseiConvalidati ->
            badgeUserData.poiMuseiConvalidati.coerceAtMost(cond.numeroPoi) to cond.numeroPoi
        is CondizioneBadge.PoiMonumentiConvalidati ->
            badgeUserData.poiMonumentiConvalidati.coerceAtMost(cond.numeroPoi) to cond.numeroPoi
        is CondizioneBadge.PoiNaturaConvalidati ->
            badgeUserData.poiNaturaConvalidati.coerceAtMost(cond.numeroPoi) to cond.numeroPoi
        is CondizioneBadge.PoiSvagoConvalidati ->
            badgeUserData.poiSvagoConvalidati.coerceAtMost(cond.numeroPoi) to cond.numeroPoi
        is CondizioneBadge.PoiTotaliConvalidati ->
            badgeUserData.poiConvalidati.coerceAtMost(cond.numeroPoi) to cond.numeroPoi
        is CondizioneBadge.ViaggiCompletati ->
            badgeUserData.viaggiCompletati.coerceAtMost(cond.numeroViaggi) to cond.numeroViaggi
        is CondizioneBadge.ViaggiIniziati ->
            badgeUserData.viaggiIniziati.coerceAtMost(cond.numeroViaggi) to cond.numeroViaggi
        is CondizioneBadge.TuttiIBadgeCompletati -> {
            val sbloccati = badgeOrdinari.count { altroBadge ->
                isBadgeSbloccato(
                    badge = altroBadge,
                    livelloUtente = livelloUtente,
                    badgeUserData = badgeUserData
                )
            }
            sbloccati to badgeOrdinari.size
        }
        is CondizioneBadge.RaggiungiLivello -> null
    }
}

sealed class CondizioneBadge {
    data class RaggiungiLivello(val livelloRichiesto: Int) : CondizioneBadge()
    data class PoiMuseiConvalidati(val numeroPoi: Int) : CondizioneBadge()
    data class PoiMonumentiConvalidati(val numeroPoi: Int) : CondizioneBadge()
    data class PoiNaturaConvalidati(val numeroPoi: Int) : CondizioneBadge()
    data class PoiSvagoConvalidati(val numeroPoi: Int) : CondizioneBadge()
    data class PoiTotaliConvalidati(val numeroPoi: Int) : CondizioneBadge()
    data class ViaggiCompletati(val numeroViaggi: Int) : CondizioneBadge()
    data class ViaggiIniziati(val numeroViaggi: Int) : CondizioneBadge()
    data object TuttiIBadgeCompletati : CondizioneBadge()
}

data class BadgeDefinizione(
    val id: String,
    val nome: String,
    val requisitoBreve: String,
    val descrizioneSblocco: String,
    val condizione: CondizioneBadge
)
