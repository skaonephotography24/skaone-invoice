package com.skaone.invoice.util

import com.skaone.invoice.data.model.InvoiceMeta

object TelegramCaption {
    private val MONTHS = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    private fun cleanValue(value: String?): String {
        val raw = if (value.isNullOrBlank()) "-" else value
        return raw.replace(Regex("[\\r\\n]+"), " ").take(140)
    }

    private fun formatDate(value: String?): String {
        val text = cleanValue(value)
        val match = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$").matchEntire(text) ?: return text
        val monthIndex = match.groupValues[2].toIntOrNull()?.minus(1) ?: return text
        val month = MONTHS.getOrNull(monthIndex) ?: return text
        return "${match.groupValues[3]} $month ${match.groupValues[1]}"
    }

    private fun formatStatus(value: String?): String {
        val text = cleanValue(value)
        return when (text) {
            "Lunas" -> "🟢 $text"
            "Belum Lunas (DP)" -> "🟠 $text"
            else -> "⚪ $text"
        }
    }

    fun build(meta: InvoiceMeta): String {
        val lines = listOf(
            "🧾 INVOICE SKAONE",
            "• No. Invoice: ${cleanValue(meta.invoiceNumber)}",
            "• Tanggal: ${formatDate(meta.tanggal)}",
            "• Jatuh Tempo: ${formatDate(meta.jatuhTempo)}",
            "• Status: ${formatStatus(meta.status)}",
            "",
            "👤 Pemesan",
            "• Nama: ${cleanValue(meta.nama)}",
            "• Alamat: ${cleanValue(meta.alamat)}",
            "",
            "💰 Pembayaran",
            "• Subtotal: ${cleanValue(meta.subtotal)}",
            "• Uang Muka: ${cleanValue(meta.dp)}",
            "• Sisa Tagihan: ${cleanValue(meta.sisa)}",
            "",
            "Terima kasih telah menggunakan jasa SkaOne Photography."
        )
        return lines.joinToString("\n").take(1000)
    }
}