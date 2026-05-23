package com.example.skillswap.data.local

import android.content.Context

class AppPreferencesDataSource(context: Context) {
    private val preferences = context.getSharedPreferences("skillswap_preferences", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        preferences.edit().putString("auth_token", token).apply()
    }

    fun token(): String = preferences.getString("auth_token", "").orEmpty()

    fun clear() {
        preferences.edit().clear().apply()
    }
}
