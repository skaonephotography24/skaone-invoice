package com.skaone.invoice.data.repository

import com.google.gson.Gson
import com.skaone.invoice.data.api.ApiService
import com.skaone.invoice.data.api.ErrorResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File

class InvoiceRepository(private val api: ApiService) {
    suspend fun sendToTelegram(file: File, meta: Map<String, String>): Result<Long?> =
        withContext(Dispatchers.IO) {
            try {
                val pdfPart = MultipartBody.Part.createFormData(
                    "pdf",
                    file.name,
                    file.asRequestBody("application/pdf".toMediaType())
                )
                val metaParts = meta.mapValues { (_, value) ->
                    value.toRequestBody("text/plain".toMediaType())
                }
                val response = api.sendTelegram(pdfPart, metaParts)
                if (response.ok == true) {
                    Result.success(response.message_id)
                } else {
                    Result.failure(Exception(response.message ?: "Gagal mengirim ke Telegram"))
                }
            } catch (e: HttpException) {
                val message = try {
                    val body = e.response()?.errorBody()?.string().orEmpty()
                    Gson().fromJson(body, ErrorResponse::class.java)?.message
                } catch (ex: Exception) {
                    null
                }
                Result.failure(Exception(message ?: "Gagal mengirim ke Telegram"))
            } catch (e: Exception) {
                Result.failure(Exception("Tidak dapat terhubung ke server"))
            }
        }
}
