package com.skaone.invoice.data

import android.content.Context
import com.skaone.invoice.R
import com.skaone.invoice.data.api.ApiService
import com.skaone.invoice.data.api.AuthInterceptor
import com.skaone.invoice.data.local.TokenManager
import com.skaone.invoice.data.repository.AuthRepository
import com.skaone.invoice.data.repository.BarangRepository
import com.skaone.invoice.data.repository.InvoiceRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ServiceLocator {
    @Volatile
    private var authRepo: AuthRepository? = null

    @Volatile
    private var barangRepo: BarangRepository? = null

    @Volatile
    private var invoiceRepo: InvoiceRepository? = null

    @Volatile
    private var tokens: TokenManager? = null

    fun init(context: Context) {
        val app = context.applicationContext
        tokens = TokenManager(app)

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokens!!))
            .build()

        val api = Retrofit.Builder()
            .baseUrl(app.getString(R.string.api_base_url))
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        authRepo = AuthRepository(api, tokens!!)
        barangRepo = BarangRepository(app)
        invoiceRepo = InvoiceRepository(api)
    }

    fun auth(): AuthRepository = authRepo ?: error("ServiceLocator.init() belum dipanggil")

    fun barang(): BarangRepository = barangRepo ?: error("ServiceLocator.init() belum dipanggil")

    fun invoice(): InvoiceRepository = invoiceRepo ?: error("ServiceLocator.init() belum dipanggil")

    fun tokens(): TokenManager = tokens ?: error("ServiceLocator.init() belum dipanggil")
}
