package com.s1ti.milky.util

import android.content.Context

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences("cocomelon_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString("jwt_token", "Bearer $token").apply()
    }

    fun getToken(): String? {
        return prefs.getString("jwt_token", null)
    }

    fun clearToken() {
        prefs.edit().remove("jwt_token").apply()
    }
}