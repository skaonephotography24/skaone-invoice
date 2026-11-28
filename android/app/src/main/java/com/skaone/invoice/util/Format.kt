package com.skaone.invoice.util

import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

object Format {
    private val locale = Locale("id", "ID")

    fun rupiah(value: Long): String = "Rp" + NumberFormat.getNumberInstance(locale).format(value)

    fun grouped(value: Long): String = NumberFormat.getNumberInstance(locale).format(value)

    fun digits(input: String): Long = input.filter { it.isDigit() }.toLongOrNull() ?: 0L

    fun todayISO(): String = LocalDate.now().toString()

    fun invoiceNumber(): String {
        val now = java.time.LocalDateTime.now()
        return "SKA" + now.format(
            java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
        )
    }
}
