package com.dr3emur.routy.httpclient

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey

class TokenManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("routy_session_prefs", Context.MODE_PRIVATE)

    suspend fun saveToken(token: String) {
        prefs.edit().putString("jwtKey",token).apply()
    }

    suspend fun getToken(): String? {
        return prefs.getString("jwtKey",null)
    }

    suspend fun clearToken() {
        prefs.edit().remove("jwtKey").apply()
    }
}
