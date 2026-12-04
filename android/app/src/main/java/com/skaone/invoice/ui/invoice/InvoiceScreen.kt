package com.skaone.invoice.ui.invoice

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Snackbar

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skaone.invoice.R
import com.skaone.invoice.data.model.InvoiceMeta
import com.skaone.invoice.ui.components.GlassBackdrop
import com.skaone.invoice.ui.components.GlassButton
import com.skaone.invoice.ui.components.GlassCard
import com.skaone.invoice.ui.components.GlassTextField
import com.skaone.invoice.ui.components.StatusPill
import com.skaone.invoice.ui.components.glassOutlinedTextFieldColors
import com.skaone.invoice.util.Format
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceScreen() {
    val viewModel: InvoiceViewModel = viewModel()
    val hazeState = remember { HazeState() }
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            viewModel.savePdfToUri(context, uri)
        } else {
            viewModel.onSaveCancelled()
        }
    }

    LaunchedEffect(viewModel.pendingSave) {
        val pending = viewModel.pendingSave ?: return@LaunchedEffect
        saveLauncher.launch(pending.suggestedName)
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var dateTarget by remember { mutableStateOf("tanggal") }

    if (showDatePicker) {
        val today = LocalDate.now()
        val minDate = when (dateTarget) {
            "jatuhTempo" -> runCatching { LocalDate.parse(viewModel.tanggal) }
                .getOrDefault(today)
                .coerceAtLeast(today)
            else -> today
        }
        val minDateUtcMillis = minDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        val initial = runCatching {
            val raw = if (dateTarget == "tanggal") viewModel.tanggal
            else viewModel.jatuhTempo.ifBlank { viewModel.tanggal }
            LocalDate.parse(raw)
        }.getOrDefault(minDate).coerceAtLeast(minDate)

        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis >= minDateUtcMillis

                override fun isSelectableYear(year: Int): Boolean = year >= minDate.year
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { millis ->
                        val iso = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC).toLocalDate().toString()
                        if (dateTarget == "tanggal") viewModel.updateTanggal(iso)
                        else viewModel.updateJatuhTempo(iso)
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    var expanded by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var qty by remember { mutableStateOf("1") }
    var manualNama by remember { mutableStateOf("") }
    var manualHarga by remember { mutableStateOf("") }
    var manualQty by remember { mutableStateOf("1") }

    val meta = InvoiceMeta(
        invoiceNumber = viewModel.invoiceNumber,
        nama = viewModel.nama,
        alamat = viewModel.alamat,
        tanggal = viewModel.tanggal,
        jatuhTempo = viewModel.jatuhTempo,
        subtotal = Format.rupiah(viewModel.subtotal),
        dp = Format.rupiah(viewModel.dp),
        sisa = Format.rupiah(viewModel.sisa),
        status = viewModel.status
    )

    GlassBackdrop(hazeState, dark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            // Top bar
            GlassCard(hazeState = hazeState, dark = dark) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (dark) Color.White.copy(alpha = 0.92f)
                                    else Color.Transparent
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.skaone_logo),
                                contentDescription = "SkaOne",
                                modifier = Modifier.width(94.dp).height(42.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "SKAONE INVOICE",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                viewModel.invoiceNumber,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Informasi invoice
            GlassCard(hazeState = hazeState, dark = dark) {
                Text(
                    "Informasi Invoice",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        GlassTextField(
                            label = "Nomor Invoice",
                            value = viewModel.invoiceNumber,
                            onValueChange = viewModel::updateInvoiceNumber
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    GlassButton(
                        text = "Auto",
                        onClick = { viewModel.updateInvoiceNumber(Format.invoiceNumber()) },
                        modifier = Modifier.width(88.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row {
                    Box(Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = viewModel.tanggal,
                            onValueChange = {},
                            label = { Text("Tanggal") },
                            readOnly = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = glassOutlinedTextFieldColors(),
                            trailingIcon = {
                                IconButton(onClick = {
                                    dateTarget = "tanggal"
                                    showDatePicker = true
                                }) {
                                    Icon(Icons.Default.DateRange, "Pilih tanggal")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dateTarget = "tanggal"
                                    showDatePicker = true
                                }
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = viewModel.jatuhTempo,
                            onValueChange = {},
                            label = { Text("Jatuh Tempo") },
                            readOnly = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = glassOutlinedTextFieldColors(),
                            trailingIcon = {
                                IconButton(onClick = {
                                    dateTarget = "jatuhTempo"
                                    showDatePicker = true
                                }) {
                                    Icon(Icons.Default.DateRange, "Pilih jatuh tempo")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dateTarget = "jatuhTempo"
                                    showDatePicker = true
                                }
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Data pemesan
            GlassCard(hazeState = hazeState, dark = dark) {
                Text(
                    "Data Pemesan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(14.dp))
                GlassTextField("Nama Pemesan", viewModel.nama, viewModel::updateNama)
                Spacer(Modifier.height(10.dp))
                GlassTextField("Alamat", viewModel.alamat, viewModel::updateAlamat)
            }

            Spacer(Modifier.height(14.dp))

            // Tambah barang
            GlassCard(hazeState = hazeState, dark = dark) {
                Text(
                    "Tambah Barang",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(14.dp))

                if (viewModel.barang.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = viewModel.barang[selectedIndex].nama,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih Barang") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            shape = RoundedCornerShape(16.dp),
                            colors = glassOutlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            viewModel.barang.forEachIndexed { index, item ->
                                DropdownMenuItem(
                                    text = { Text("${item.nama} - ${Format.rupiah(item.harga)}") },
                                    onClick = {
                                        selectedIndex = index
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            GlassTextField(
                                label = "Jumlah",
                                value = qty,
                                onValueChange = { qty = it },
                                keyboardType = KeyboardType.Number
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1.4f)) {
                            GlassButton(
                                text = "Tambah Barang",
                                onClick = {
                                    viewModel.addBarang(
                                        viewModel.barang[selectedIndex],
                                        qty.toIntOrNull() ?: 0
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    "Input Manual",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))
                GlassTextField("Nama Barang", manualNama, { manualNama = it })
                Spacer(Modifier.height(10.dp))
                GlassTextField(
                    label = "Harga",
                    value = manualHarga,
                    onValueChange = { manualHarga = Format.grouped(Format.digits(it)) },
                    keyboardType = KeyboardType.Number
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        GlassTextField(
                            label = "Jumlah",
                            value = manualQty,
                            onValueChange = { manualQty = it },
                            keyboardType = KeyboardType.Number
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.weight(1.4f)) {
                        GlassButton(
                            text = "Tambah Manual",
                            onClick = {
                                viewModel.addManual(
                                    manualNama,
                                    Format.digits(manualHarga),
                                    manualQty.toIntOrNull() ?: 0
                                )
                                manualNama = ""
                                manualHarga = ""
                                manualQty = "1"
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                viewModel.items.forEachIndexed { index, item ->
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x22FFFFFF))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${item.nama}  ×${item.jumlah}",
                            Modifier.weight(1f),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            Format.rupiah(item.harga * item.jumlah),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = { viewModel.removeAt(index) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus",
                                tint = Color(0xFFDC2626)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Pembayaran
            GlassCard(hazeState = hazeState, dark = dark) {
                Text(
                    "Pembayaran",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(14.dp))
                SummaryRow("Subtotal", Format.rupiah(viewModel.subtotal))
                Spacer(Modifier.height(10.dp))
                GlassTextField(
                    label = "Uang Muka (DP)",
                    value = viewModel.dpInput,
                    onValueChange = viewModel::updateDpInput,
                    keyboardType = KeyboardType.Number
                )
                Spacer(Modifier.height(10.dp))
                SummaryRow("Sisa Tagihan", Format.rupiah(viewModel.sisa), bold = true)
                Spacer(Modifier.height(12.dp))
                StatusPill(viewModel.status)
            }

            Spacer(Modifier.height(18.dp))

            // Preview (paling bawah, sebelum aksi)
            Text(
                "Preview Invoice",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            InvoicePaper(meta = meta, items = viewModel.items)

            Spacer(Modifier.height(14.dp))

            // Aksi tepat di bawah preview
            GlassCard(hazeState = hazeState, dark = dark) {
                Text(
                    "Aksi",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassButton(
                        text = "Download PDF",
                        onClick = { viewModel.exportPdf(context) },
                        enabled = !viewModel.busy,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    GlassButton(
                        text = "Reset",
                        onClick = { viewModel.reset() },
                        compact = true,
                        danger = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }

        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            viewModel.toast?.let { (message, isError) ->
                Snackbar(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    containerColor = if (isError) Color(0xFFDC2626) else Color(0xFF16A34A)
                ) {
                    Text(message)
                }
                LaunchedEffect(message) {
                    delay(3600)
                    viewModel.clearToast()
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            label,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            value,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
