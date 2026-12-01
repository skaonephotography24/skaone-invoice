package com.skaone.invoice.data.repository

import com.google.gson.Gson
import com.skaone.invoice.data.local.TelegramConfigStore
import com.skaone.invoice.data.model.InvoiceMeta
import com.skaone.invoice.util.TelegramCaption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class InvoiceRepository(
    private val config: TelegramConfigStore,
    private val client: OkHttpClient = OkHttpClient()
) {
    private val gson = Gson()

    suspend fun sendToTelegram(file: File, meta: InvoiceMeta): Result<Long?> =
        withContext(Dispatchers.IO) {
            val botToken = config.getBotToken()
            val chatId = config.getChatId()
            val topicId = config.getTopicId()

            if (botToken.isBlank() || chatId.isBlank()) {
                return@withContext Result.failure(
                    Exception("Konfigurasi Telegram belum lengkap. Isi telegram.properties sebelum build.")
                )
            }

            try {
                val bodyBuilder = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("chat_id", chatId)
                    .addFormDataPart(
                        "document",
                        file.name,
                        file.asRequestBody("application/pdf".toMediaType())
                    )
                    .addFormDataPart("caption", TelegramCaption.build(meta))

                if (topicId.isNotBlank()) {
                    bodyBuilder.addFormDataPart("message_thread_id", topicId)
                }

                val request = Request.Builder()
                    .url("https://api.telegram.org/bot$botToken/sendDocument")
                    .post(bodyBuilder.build())
                    .build()

                client.newCall(request).execute().use { response ->
                    val raw = response.body?.string().orEmpty()
                    val parsed = runCatching {
                        gson.fromJson(raw, TelegramApiResponse::class.java)
                    }.getOrNull()

                    if (response.isSuccessful && parsed?.ok == true) {
                        Result.success(parsed.result?.message_id)
                    } else {
                        val message = parsed?.description
                            ?: "Telegram menolak pengiriman (${response.code})"
                        Result.failure(Exception(message))
                    }
                }
            } catch (_: UnknownHostException) {
                Result.failure(Exception("Tidak ada koneksi internet untuk mengirim ke Telegram"))
            } catch (_: SocketTimeoutException) {
                Result.failure(Exception("Koneksi ke Telegram timeout"))
            } catch (_: IOException) {
                Result.failure(Exception("Tidak dapat terhubung ke Telegram"))
            } catch (e: Exception) {
                Result.failure(Exception(e.message ?: "Gagal mengirim ke Telegram"))
            }
        }

    private data class TelegramApiResponse(
        val ok: Boolean? = null,
        val description: String? = null,
        val result: TelegramResult? = null
    )

    private data class TelegramResult(
        val message_id: Long? = null
    )
}
