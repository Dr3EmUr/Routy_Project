package com.dr3emur.routy

import android.content.Context
import android.util.Log
import com.dr3emur.routy.httpclient.ApiInterface
import com.dr3emur.routy.httpclient.ApiModels.LoginRequest
import com.dr3emur.routy.httpclient.ApiModels.RegisterRequest
import com.dr3emur.routy.httpclient.RetrofitClient
import com.dr3emur.routy.httpclient.TokenManager
import com.dr3emur.routy.models.Utente
import retrofit2.HttpException

class AuthLayer(context : Context, routyClient : ApiInterface, tokenManager: TokenManager)
{
    val tokenManager = tokenManager
    val routyClient = routyClient
    private val prefs = context.getSharedPreferences("routy_session_prefs", Context.MODE_PRIVATE)

    // non lancia eccezioni e restituisce bool per recompatibilità
    suspend fun login(identificativo: String, password: String): Boolean {
        try {
            val loginRequest = LoginRequest(identificativo,password)
            val risposta = routyClient.loginCall(loginRequest)
            tokenManager.saveToken(risposta.token)
            salvaSessione(risposta.utente)
            return true
        }
        catch (Ex : Exception)
        {
            Log.w("LoginAttempt","c'è stato un errore durante il login")
            Log.w("LoginAttempt",Ex.message.toString())
            return false
        }


    }

    // Non lancia eccezioni e restituisce un messaggio di errore per retrocompatibilità
    // (Errore restituito dal server)
    suspend fun registraUtente(nuovoUtente: Utente): String? {

        if (nuovoUtente.password == null)
            return "La password non può essere vuota"

        val errorePassword = RoutyPasswordValidator.valida(nuovoUtente.password)
        if (errorePassword != null)
            return errorePassword

        val utenteInizializzato = nuovoUtente.copy(
            musei = 0.25,
            monumenti = 0.25,
            natura = 0.25,
            svago = 0.25
        )
        try
        {
            val response = routyClient.registerCall(RegisterRequest(utenteInizializzato))
            salvaSessione(response.utente)
            return null
        }
        catch (Ex : HttpException)
        {
            Log.w("RegisterAttempt","C'è stato un errore durante la registrazione:")
            Log.w("RegisterAttempt",Ex.message())
            val code = Ex.code()
            val messaggioErrore = when(code) {
                // da aggiungere altri messaggi di errore nel caso
                409 -> "L'utente specificato esiste già (email duplicata)"
                else -> "c'è stato un errore"
            }

            return messaggioErrore
        }
        catch (Ex : Exception)
        {
            Log.w("RegisterAttempt","C'è stato un errore durante la registrazione:")
            Log.w("RegisterAttempt",Ex.message.toString())
            return "Spiacenti, c'è stato un errore"
        }
    }
    /*
    // TODO: Capire come sistemare salvaRisposteQuestionario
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
    }*/

    // IMO abbastanza opzionale, da implementare se ce n'è bisogno
    /*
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
    }*/

    // probabilmente non è una best practice, ha livelli di sicurezza abbastanza scarsi,
    // ma per motivi di tempo eliminiamo semplicemente i dati lato client
    suspend fun logout() {

        tokenManager.clearToken()

        prefs.edit()
            .remove("userId")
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
            .putInt("userId",utente.userId)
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
            /*.putBoolean("haCompletatoPrimoQuestionario", utente.haCompletatoPrimoQuestionario)
            .putBoolean("haRifattoQuestionario", utente.haRifattoQuestionario)*/
            .apply()
    }

    fun getUtenteCorrente() : Utente?
    {
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)
        if (!isLoggedIn)
            return null;

        val userId = prefs.getInt("userId",-1)
        if (userId == -1)
            return null;

        val nome = prefs.getString("nome",null)
        val cognome = prefs.getString("cognome", null)
        val password = prefs.getString("password", null)
        val dataDiNascita = prefs.getString("dataDiNascita", null)
        val nomeUtente = prefs.getString("nomeUtente", null)
        val email = prefs.getString("email", null)
        val musei = prefs.getFloat("musei", 0f)
        val monumenti = prefs.getFloat("monumenti", 0f)
        val natura = prefs.getFloat("natura", 0f)
        val svago = prefs.getFloat("svago", 0f)
        val expTotali = prefs.getInt("expTotali", 0)
        /*val haCompletatoPrimoQuestionario = prefs.getBoolean("haCompletatoPrimoQuestionario", false)
        val haRifattoQuestionario = prefs.getBoolean("haRifattoQuestionario", false)*/

        if (
            nomeUtente == null
            || email == null
            || dataDiNascita == null)
            return null;

        val utente = Utente(
            userId = userId,
            nome = nome,
            cognome = cognome,
            dataDiNascita = dataDiNascita,
            nomeUtente = nomeUtente,
            email = email,
            password = password,
            musei = musei.toDouble(),
            monumenti = monumenti.toDouble(),
            natura = natura.toDouble(),
            svago = svago.toDouble(),
            expTotali = expTotali
            )

        return utente
    }
}