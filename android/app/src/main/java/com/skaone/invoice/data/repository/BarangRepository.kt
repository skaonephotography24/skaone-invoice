package com.skaone.invoice.data.repository

import android.content.Context
import com.google.gson.Gson
import com.skaone.invoice.data.model.Barang

class BarangRepository(context: Context) {
    val items: List<Barang> = try {
        val json = context.assets.open("barang.json").bufferedReader().use { it.readText() }
        Gson().fromJson(json, Array<Barang>::class.java).toList()
    } catch (e: Exception) {
        emptyList()
    }
}
