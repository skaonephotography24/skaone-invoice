package com.skaone.invoice.data.repository

import com.google.gson.Gson
import com.skaone.invoice.data.api.ApiService
import com.skaone.invoice.data.api.ErrorResponse
import com.skaone.invoice.data.api.LoginRequest
import com.skaone.invoice.data.local.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class AuthRepository(
    private val api: ApiService,
    private val tokens: TokenManager
) {
    suspend fun login(username: String, password: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.login(LoginRequest(username.trim(), password))
                if (response.ok && !response.token.isNullOrBlank()) {
                    tokens.save(response.token!!)
                    Result.success(Unit)
                } else {
                    Result.failure(Exception(response.message ?: "Login gagal"))
                }
            } catch (e: HttpException) {
                Result.failure(Exception(messageOf(e) ?: "Username atau password salah"))
            } catch (e: Exception) {
                Result.failure(Exception("Tidak dapat terhubung ke server"))
            }
        }

    suspend fun hasSession(): Boolean = withContext(Dispatchers.IO) {
        try {
            api.session().isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun logoutRemote() {
        withContext(Dispatchers.IO) {
            try {
                api.logout()
            } catch (e: Exception) {
                // logout lokal tetap dilakukan
            }
        }
    }

    fun clearToken() = tokens.clear()

    private fun messageOf(e: HttpException): String? = try {
        val body = e.response()?.errorBody()?.string().orEmpty()
        Gson().fromJson(body, ErrorResponse::class.java)?.message
    } catch (e: Exception) {
        null
    }
}
