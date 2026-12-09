package com.dr3emur.routy

import android.content.Context

class DataLayer(context: Context)
{
    private val prefs = context.getSharedPreferences("routy_session_prefs", Context.MODE_PRIVATE)
}