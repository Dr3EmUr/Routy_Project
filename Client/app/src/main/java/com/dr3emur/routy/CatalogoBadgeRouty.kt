package com.dr3emur.routy

// ============================================================================
// SISTEMA BADGE (LIVELLI, AZIONI SPECIALI E COMPLETAMENTO)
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