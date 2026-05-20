package com.example.econototal.data.local

import android.content.Context
import android.content.SharedPreferences

class AppSettings(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("econototal_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_GEMINI_API_KEY = "gemini_api_key"
        private const val KEY_SHEETS_URL = "sheets_url"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_IS_SYNC_ENABLED = "is_sync_enabled"
    }

    var geminiApiKey: String
        get() = prefs.getString(KEY_GEMINI_API_KEY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_GEMINI_API_KEY, value).apply()

    var sheetsUrl: String
        get() = prefs.getString(KEY_SHEETS_URL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_SHEETS_URL, value).apply()

    var userEmail: String
        get() = prefs.getString(KEY_USER_EMAIL, "usuario@econototal.com") ?: "usuario@econototal.com"
        set(value) = prefs.edit().putString(KEY_USER_EMAIL, value).apply()

    var isSyncEnabled: Boolean
        get() = prefs.getBoolean(KEY_IS_SYNC_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_SYNC_ENABLED, value).apply()
}
