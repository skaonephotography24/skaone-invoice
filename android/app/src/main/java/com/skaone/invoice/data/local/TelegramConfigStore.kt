package com.skaone.invoice.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.skaone.invoice.BuildConfig

class TelegramConfigStore(context: Context) {
    private val prefs: SharedPreferences? = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "skaone_telegram_secure",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (_: Throwable) {
        null
    }

    @Volatile
    private var memoryBotToken: String = ""

    @Volatile
    private var memoryChatId: String = ""

    @Volatile
    private var memoryTopicId: String = ""

    fun seedIfNeeded() {
        val currentToken = getBotToken()
        val currentChatId = getChatId()
        val currentTopicId = getTopicId()

        val seededToken = currentToken.ifBlank { BuildConfig.TELEGRAM_BOT_TOKEN.trim() }
        val seededChatId = currentChatId.ifBlank { BuildConfig.TELEGRAM_CHAT_ID.trim() }
        val seededTopicId = currentTopicId.ifBlank { BuildConfig.TELEGRAM_TOPIC_ID.trim() }

        if (seededToken != currentToken || seededChatId != currentChatId || seededTopicId != currentTopicId) {
            save(seededToken, seededChatId, seededTopicId)
        }
    }

    fun save(botToken: String, chatId: String, topicId: String) {
        val cleanToken = botToken.trim()
        val cleanChatId = chatId.trim()
        val cleanTopicId = topicId.trim()
        val securePrefs = prefs
        if (securePrefs != null) {
            try {
                securePrefs.edit()
                    .putString(KEY_BOT_TOKEN, cleanToken)
                    .putString(KEY_CHAT_ID, cleanChatId)
                    .putString(KEY_TOPIC_ID, cleanTopicId)
                    .apply()
            } catch (_: Throwable) {
                memoryBotToken = cleanToken
                memoryChatId = cleanChatId
                memoryTopicId = cleanTopicId
                return
            }
        }
        memoryBotToken = cleanToken
        memoryChatId = cleanChatId
        memoryTopicId = cleanTopicId
    }

    fun getBotToken(): String = read(KEY_BOT_TOKEN, memoryBotToken)

    fun getChatId(): String = read(KEY_CHAT_ID, memoryChatId)

    fun getTopicId(): String = read(KEY_TOPIC_ID, memoryTopicId)

    fun isConfigured(): Boolean = getBotToken().isNotBlank() && getChatId().isNotBlank()

    private fun read(key: String, fallback: String): String = try {
        prefs?.getString(key, null)?.takeIf { it.isNotBlank() } ?: fallback
    } catch (_: Throwable) {
        fallback
    }

    companion object {
        private const val KEY_BOT_TOKEN = "bot_token"
        private const val KEY_CHAT_ID = "chat_id"
        private const val KEY_TOPIC_ID = "topic_id"
    }
}