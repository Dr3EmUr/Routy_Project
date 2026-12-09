package com.dr3emur.routy

// ============================================================================
// VALIDATORE PASSWORD MEDIO-FORTE (REGISTRAZIONE E CAMBIO CREDENZIALI)
// ============================================================================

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