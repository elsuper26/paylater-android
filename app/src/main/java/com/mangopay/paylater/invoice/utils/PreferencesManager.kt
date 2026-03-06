package com.mangopay.paylater.invoice.utils

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "paylater_prefs",
        Context.MODE_PRIVATE
    )

    fun saveString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun getString(key: String, defaultValue: String = ""): String {
        return prefs.getString(key, defaultValue) ?: defaultValue
    }

    fun saveBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return prefs.getBoolean(key, defaultValue)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val KEY_MERCHANT_ID = "merchant_id"
        const val KEY_API_TOKEN = "api_token"
        const val KEY_CLOVER_MERCHANT_ID = "clover_merchant_id"
        const val KEY_CLOVER_API_KEY = "clover_api_key"
        const val KEY_SENDGRID_API_KEY = "sendgrid_api_key"
        const val KEY_TWILIO_ACCOUNT_SID = "twilio_account_sid"
        const val KEY_TWILIO_AUTH_TOKEN = "twilio_auth_token"
        const val KEY_TENDER_INITIALIZED = "tender_initialized"
    }
}
