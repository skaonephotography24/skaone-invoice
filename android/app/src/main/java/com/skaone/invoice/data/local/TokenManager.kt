package com.skaone.invoice.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class TokenManager(context: Context) {
    // Null bila Keystore/EncryptedSharedPreferences gagal. Token lalu hanya disimpan
    // di memori (hilang saat aplikasi ditutup) — sengaja tidak memakai prefs plaintext.
    private val prefs: SharedPreferences? = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "skaone_secure",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        null
    }

    private var memoryToken: String? = null

    fun save(token: String) {
        if (prefs != null) {
            prefs.edit().putString(KEY, token).apply()
        } else {
            memoryToken = token
        }
    }

    fun get(): String? = prefs?.getString(KEY, null) ?: memoryToken

    fun clear() {
        prefs?.edit()?.remove(KEY)?.apply()
        memoryToken = null
    }

    companion object {
        private const val KEY = "session_token"
    }
}
