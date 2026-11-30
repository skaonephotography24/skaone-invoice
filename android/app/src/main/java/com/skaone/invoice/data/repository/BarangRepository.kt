package com.skaone.invoice.data.repository

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.skaone.invoice.data.model.Barang

class BarangRepository(context: Context) {
    val items: List<Barang>
    val loadError: String?

    init {
        var loaded = emptyList<Barang>()
        var error: String? = null
        try {
            val json = context.assets.open("barang.json").bufferedReader().use { it.readText() }
            loaded = Gson().fromJson(json, Array<Barang>::class.java).toList()
            if (loaded.isEmpty()) error = "Katalog barang kosong"
        } catch (e: Exception) {
            Log.e(TAG, "Gagal memuat katalog barang", e)
            error = "Gagal memuat katalog barang"
        }
        items = loaded
        loadError = error
    }

    companion object {
        private const val TAG = "BarangRepository"
    }
}
