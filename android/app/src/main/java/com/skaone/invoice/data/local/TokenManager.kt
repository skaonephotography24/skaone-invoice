package com.skaone.invoice.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class TokenManager(context: Context) {
    // Null bila Keystore/EncryptedSharedPreferences gagal (umum di emulator).
    // Token lalu hanya disimpan di memori (hilang saat aplikasi ditutup) — sengaja
    // tidak memakai prefs plaintext.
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
    } catch (t: Throwable) {
        null
    }

    private var memoryToken: String? = null

    fun save(token: String) {
        val securePrefs = prefs ?: run {
            memoryToken = token
            return
        }
        try {
            securePrefs.edit().putString(KEY, token).apply()
        } catch (t: Throwable) {
            // Keystore bisa bermasalah saat runtime (mis. setelah reinstall/data dihapus).
            memoryToken = token
        }
    }

    fun get(): String? = try {
        prefs?.getString(KEY, null) ?: memoryToken
    } catch (t: Throwable) {
        memoryToken
    }

    fun clear() {
        try {
            prefs?.edit()?.remove(KEY)?.apply()
        } catch (t: Throwable) {
            // Abaikan: token tetap dihapus dari memori di bawah.
        }
        memoryToken = null
    }

    companion object {
        private const val KEY = "session_token"
    }
}
