package com.skaone.invoice.data.api

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap

data class LoginRequest(val username: String, val password: String)

data class LoginResponse(
    val ok: Boolean = false,
    val token: String? = null,
    val message: String? = null
)

data class TelegramResponse(
    val ok: Boolean? = null,
    val message_id: Long? = null,
    val message: String? = null
)

data class ErrorResponse(val message: String? = null)

interface ApiService {
    @POST("api/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("api/session")
    suspend fun session(): Response<Unit>

    @POST("api/logout")
    suspend fun logout(): Response<Unit>

    @Multipart
    @POST("api/telegram")
    suspend fun sendTelegram(
        @Part pdf: MultipartBody.Part,
        @PartMap meta: Map<String, RequestBody>
    ): TelegramResponse
}
