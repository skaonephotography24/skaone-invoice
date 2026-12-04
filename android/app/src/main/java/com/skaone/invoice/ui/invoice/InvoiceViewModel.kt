package com.skaone.invoice.ui.invoice

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.skaone.invoice.data.ServiceLocator
import com.skaone.invoice.data.model.Barang
import com.skaone.invoice.data.model.InvoiceItem
import com.skaone.invoice.data.model.InvoiceMeta
import com.skaone.invoice.util.Format
import com.skaone.invoice.util.PdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class InvoiceViewModel(app: Application) : AndroidViewModel(app) {
    val barang: List<Barang> = ServiceLocator.barang().items
    val items = mutableStateListOf<InvoiceItem>()

    var invoiceNumber by mutableStateOf(Format.invoiceNumber())
        private set
    var tanggal by mutableStateOf(Format.todayISO())
        private set
    var jatuhTempo by mutableStateOf("")
        private set
    var nama by mutableStateOf("")
        private set
    var alamat by mutableStateOf("")
        private set
    var dpInput by mutableStateOf("0")
        private set

    var busy by mutableStateOf(false)
        private set
    var toast by mutableStateOf<Pair<String, Boolean>?>(null)
        private set
    var pendingSave by mutableStateOf<PendingSave?>(null)
        private set

    private var lastPdf: File? = null

    data class PendingSave(val file: File, val suggestedName: String)

    init {
        ServiceLocator.barang().loadError?.let { showMessage(it, true) }
    }

    val subtotal: Long get() = items.sumOf { it.harga * it.jumlah }
    val dp: Long get() = minOf(Format.digits(dpInput), subtotal)
    val sisa: Long get() = (subtotal - dp).coerceAtLeast(0)
    val status: String
        get() = when {
            subtotal <= 0L -> "Belum Dibayar"
            dp >= subtotal -> "Lunas"
            dp > 0L -> "Belum Lunas (DP)"
            else -> "Belum Dibayar"
        }

    fun updateInvoiceNumber(value: String) {
        invoiceNumber = value
    }

    fun updateTanggal(value: String) {
        val today = Format.todayISO()
        val safeValue = if (value < today) {
            showMessage("Tanggal tidak boleh sebelum hari ini", true)
            today
        } else {
            value
        }
        tanggal = safeValue
        if (jatuhTempo.isNotBlank() && jatuhTempo < safeValue) {
            jatuhTempo = safeValue
            showMessage("Jatuh tempo disesuaikan ke $safeValue", false)
        }
    }

    fun updateJatuhTempo(value: String) {
        if (value.isNotBlank() && value < tanggal) {
            jatuhTempo = tanggal
            showMessage("Jatuh tempo tidak boleh sebelum tanggal pemesanan", true)
        } else {
            jatuhTempo = value
        }
    }

    fun updateNama(value: String) {
        nama = value
    }

    fun updateAlamat(value: String) {
        alamat = value
    }

    fun updateDpInput(value: String) {
        val digits = Format.digits(value)
        dpInput = if (digits > 0L) Format.grouped(digits) else "0"
    }

    fun addBarang(barangItem: Barang, qty: Int) {
        if (qty <= 0) {
            showMessage("Jumlah harus lebih dari 0", true)
            return
        }
        addItem(barangItem.nama, barangItem.harga, qty)
    }

    fun addManual(inputNama: String, inputHarga: Long, qty: Int) {
        val cleanNama = inputNama.trim()
        if (cleanNama.isBlank()) {
            showMessage("Nama barang wajib diisi", true)
            return
        }
        if (inputHarga <= 0L || qty <= 0) {
            showMessage("Harga dan jumlah harus valid", true)
            return
        }
        addItem(cleanNama, inputHarga, qty)
    }

    private fun addItem(namaItem: String, harga: Long, qty: Int) {
        val index = items.indexOfFirst { it.nama == namaItem }
        if (index >= 0) {
            val updated = items[index].copy(jumlah = items[index].jumlah + qty)
            items[index] = updated
            showMessage("$namaItem ditambahkan — qty sekarang ${updated.jumlah}", false)
        } else {
            items.add(InvoiceItem(namaItem, harga, qty))
            showMessage("$namaItem ditambahkan (qty $qty)", false)
        }
    }

    fun removeAt(index: Int) {
        if (index in items.indices) items.removeAt(index)
    }

    fun reset() {
        items.clear()
        invoiceNumber = Format.invoiceNumber()
        tanggal = Format.todayISO()
        jatuhTempo = ""
        nama = ""
        alamat = ""
        dpInput = "0"
        lastPdf = null
        showMessage("Invoice direset", false)
    }

    private fun meta(): InvoiceMeta = InvoiceMeta(
        invoiceNumber = invoiceNumber,
        nama = nama,
        alamat = alamat,
        tanggal = tanggal,
        jatuhTempo = jatuhTempo,
        subtotal = Format.rupiah(subtotal),
        dp = Format.rupiah(dp),
        sisa = Format.rupiah(sisa),
        status = status
    )

    private fun validate(): Boolean {
        val today = Format.todayISO()
        if (tanggal < today) {
            showMessage("Tanggal invoice tidak boleh sebelum hari ini", true)
            return false
        }
        if (jatuhTempo.isNotBlank() && jatuhTempo < tanggal) {
            showMessage("Jatuh tempo tidak boleh sebelum tanggal invoice", true)
            return false
        }
        return true
    }

    fun exportPdf(context: Context) {
        if (busy || !validate()) return

        busy = true
        val appContext = context.applicationContext

        viewModelScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    PdfExporter.export(appContext, meta(), items.toList())
                }
                lastPdf = file
                pendingSave = PendingSave(file, file.name)
                // Tetap auto-kirim ke Telegram; picker simpan dipicu oleh UI via pendingSave.
                sendTelegramInternal(file)
            } catch (e: Exception) {
                busy = false
                showMessage(e.message ?: "Gagal membuat PDF", true)
            }
        }
    }

    fun savePdfToUri(context: Context, uri: Uri) {
        val pending = pendingSave ?: return
        pendingSave = null
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        pending.file.inputStream().use { it.copyTo(out) }
                    } ?: error("Tidak dapat membuka lokasi penyimpanan")
                }
                showMessage("PDF disimpan", false)
            } catch (e: Exception) {
                showMessage(e.message ?: "Gagal menyimpan PDF", true)
            }
        }
    }

    fun onSaveCancelled() {
        if (pendingSave != null) {
            pendingSave = null
            showMessage("Penyimpanan dibatalkan. PDF tetap dikirim ke Telegram.", false)
        }
    }

    /** Dipakai bila kemudian tombol kirim manual diperlukan lagi. */
    fun sendTelegram(file: File) {
        if (busy) return
        sendTelegramInternal(file)
    }

    private fun sendTelegramInternal(file: File) {
        busy = true
        viewModelScope.launch {
            try {
                val result = ServiceLocator.invoice().sendToTelegram(file, meta())
                result.fold(
                    onSuccess = { showMessage("Invoice berhasil dikirim ke Telegram", false) },
                    onFailure = { showMessage(it.message ?: "Gagal mengirim ke Telegram", true) }
                )
            } catch (e: Exception) {
                showMessage(e.message ?: "Gagal mengirim ke Telegram", true)
            } finally {
                busy = false
            }
        }
    }

    fun clearToast() {
        toast = null
    }

    private fun showMessage(message: String, isError: Boolean) {
        toast = message to isError
    }
}
