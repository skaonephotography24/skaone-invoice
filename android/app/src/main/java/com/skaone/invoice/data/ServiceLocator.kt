package com.skaone.invoice.data

import android.content.Context
import com.skaone.invoice.data.local.TelegramConfigStore
import com.skaone.invoice.data.repository.BarangRepository
import com.skaone.invoice.data.repository.InvoiceRepository
import okhttp3.OkHttpClient

object ServiceLocator {
    @Volatile
    private var barangRepo: BarangRepository? = null

    @Volatile
    private var invoiceRepo: InvoiceRepository? = null

    @Volatile
    private var telegramConfig: TelegramConfigStore? = null

    fun init(context: Context) {
        val app = context.applicationContext
        telegramConfig = TelegramConfigStore(app).also { it.seedIfNeeded() }
        barangRepo = BarangRepository(app)
        invoiceRepo = InvoiceRepository(telegramConfig!!, OkHttpClient())
    }

    fun barang(): BarangRepository = barangRepo ?: error("ServiceLocator.init() belum dipanggil")

    fun invoice(): InvoiceRepository = invoiceRepo ?: error("ServiceLocator.init() belum dipanggil")

    fun telegramConfig(): TelegramConfigStore =
        telegramConfig ?: error("ServiceLocator.init() belum dipanggil")
}
