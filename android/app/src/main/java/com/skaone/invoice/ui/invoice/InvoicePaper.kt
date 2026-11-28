package com.skaone.invoice.ui.invoice

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skaone.invoice.R
import com.skaone.invoice.data.model.InvoiceItem
import com.skaone.invoice.data.model.InvoiceMeta
import com.skaone.invoice.util.Format

/** Kertas invoice. Sengaja solid putih agar identik dengan hasil PDF. */
@Composable
fun InvoicePaper(meta: InvoiceMeta, items: List<InvoiceItem>) {
    val muted = Color(0xFF6B7280)

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween) {
                Column {
                    Image(
                        painter = painterResource(R.drawable.skaone_logo),
                        contentDescription = "SkaOne Photography",
                        modifier = Modifier.width(124.dp).height(56.dp)
                    )
                    Text("Kalinampu, Seloharjo, Pundong,", fontSize = 9.sp, color = muted)
                    Text("Bantul, Yogyakarta", fontSize = 9.sp, color = muted)
                    Text("0857-1213-0175", fontSize = 9.sp, color = muted)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("INVOICE", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Invoice #: ${meta.invoiceNumber}", fontSize = 10.sp, color = Color.Black)
                    Text("Tanggal: ${meta.tanggal}", fontSize = 10.sp, color = Color.Black)
                    Text("Jatuh Tempo: ${meta.jatuhTempo}", fontSize = 10.sp, color = Color.Black)
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("Status: ${meta.status}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(Modifier.height(8.dp))
            Text("Nama Pemesan: ${meta.nama}", fontSize = 11.sp, color = Color.Black)
            Text("Alamat: ${meta.alamat}", fontSize = 11.sp, color = Color.Black)
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF444444))
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                Text("No", Modifier.weight(0.5f), fontSize = 9.sp, color = Color.White)
                Text("Deskripsi", Modifier.weight(2.6f), fontSize = 9.sp, color = Color.White)
                Text("Qty", Modifier.weight(0.6f), fontSize = 9.sp, color = Color.White, textAlign = TextAlign.Right)
                Text("Harga", Modifier.weight(1.2f), fontSize = 9.sp, color = Color.White, textAlign = TextAlign.Right)
                Text("Total", Modifier.weight(1.3f), fontSize = 9.sp, color = Color.White, textAlign = TextAlign.Right)
            }

            items.forEachIndexed { index, item ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp)) {
                    Text("${index + 1}", Modifier.weight(0.5f), fontSize = 9.sp, color = Color.Black)
                    Text(item.nama, Modifier.weight(2.6f), fontSize = 9.sp, color = Color.Black)
                    Text("${item.jumlah}", Modifier.weight(0.6f), fontSize = 9.sp, color = Color.Black, textAlign = TextAlign.Right)
                    Text(Format.rupiah(item.harga), Modifier.weight(1.2f), fontSize = 9.sp, color = Color.Black, textAlign = TextAlign.Right)
                    Text(
                        Format.rupiah(item.harga * item.jumlah),
                        Modifier.weight(1.3f),
                        fontSize = 9.sp,
                        color = Color.Black,
                        textAlign = TextAlign.Right
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                Spacer(Modifier.weight(1f))
                Column(Modifier.width(190.dp)) {
                    TotalLine("Sub Total", meta.subtotal, false)
                    TotalLine("Uang Muka", meta.dp, false)
                    TotalLine("Total Sisa Tagihan", meta.sisa, true)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "Terimakasih telah menggunakan jasa SkaOne Photography \"Teman disetiap momen kamu\"",
                fontSize = 9.sp,
                color = muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "skaonephotography@gmail.com",
                fontSize = 9.sp,
                color = muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TotalLine(label: String, value: String, bold: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(
            label,
            Modifier.weight(1f),
            fontSize = 10.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = Color.Black
        )
        Text(
            value,
            fontSize = 10.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = Color.Black
        )
    }
}
