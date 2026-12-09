package com.dr3emur.routy

import com.dr3emur.routy.RoutyProgressioneExp.expRichiestaPerLivello
import kotlin.math.pow
import kotlin.math.roundToInt

// ============================================================================
// SISTEMA LIVELLI ED ESPERIENZA (EXP)
// ============================================================================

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

    // TODO: Sistema aggiungiExp
    /*fun aggiungiExp(puntiExp: Int) {
        if (puntiExp <= 0) return
        val corrente = utenteCorrente ?: return
        val aggiornato = corrente.copy(expTotali = corrente.expTotali + puntiExp)
        utenteCorrente = aggiornato
        val index = utentiRegistrati.indexOfFirst { it.email == corrente.email }
        if (index != -1) utentiRegistrati[index] = aggiornato
        salvaSessione(aggiornato)
    }*/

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
data class StatoLivello(
    val livello: Int,
    val titoloRango: String,
    val expTotali: Int,
    val expNelLivelloCorrente: Int,
    val expNecessariaProssimoLivello: Int,
    val progressoLivello: Float,
    val isLivelloMax: Boolean
)