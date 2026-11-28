package com.skaone.invoice.data.model

data class Barang(
    val id: Int,
    val nama: String,
    val harga: Long
)

data class InvoiceItem(
    val nama: String,
    val harga: Long,
    var jumlah: Int
)

data class InvoiceMeta(
    val invoiceNumber: String,
    val nama: String,
    val alamat: String,
    val tanggal: String,
    val jatuhTempo: String,
    val subtotal: String,
    val dp: String,
    val sisa: String,
    val status: String
)
