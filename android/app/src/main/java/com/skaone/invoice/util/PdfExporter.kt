package com.skaone.invoice.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.ContextCompat
import com.skaone.invoice.R
import com.skaone.invoice.data.model.InvoiceItem
import com.skaone.invoice.data.model.InvoiceMeta
import java.io.File
import java.io.FileOutputStream

/** Render invoice ke PDF A4 native. Baris tabel tidak dipotong di tengah halaman. */
object PdfExporter {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 36
    private const val BOTTOM = PAGE_H - 52
    private const val ROW_H = 26

    private fun paint(size: Float, bold: Boolean = false, align: Paint.Align = Paint.Align.LEFT) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            color = Color.rgb(17, 24, 39)
            textAlign = align
        }

    private fun safeName(value: String) =
        value.ifBlank { "invoice" }.replace(Regex("[^a-zA-Z0-9._-]"), "_")

    fun export(context: Context, meta: InvoiceMeta, items: List<InvoiceItem>): File {
        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNumber).create())
        var canvas = page.canvas

        var y = drawHeader(context, canvas, meta)
        y = drawCustomer(canvas, meta, y)
        y = drawTableHeader(canvas, y)

        items.forEachIndexed { index, item ->
            if (y + ROW_H > BOTTOM) {
                document.finishPage(page)
                pageNumber++
                page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNumber).create())
                canvas = page.canvas
                y = drawContinuationHeader(canvas, meta)
                y = drawTableHeader(canvas, y)
            }
            drawRow(canvas, y, index + 1, item)
            y += ROW_H
        }

        if (y + 110 > BOTTOM) {
            document.finishPage(page)
            pageNumber++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNumber).create())
            canvas = page.canvas
            y = drawContinuationHeader(canvas, meta)
        }

        y = drawTotals(canvas, meta, y + 16)
        drawFooter(canvas, y + 34)

        document.finishPage(page)

        val file = File(context.cacheDir, "${safeName(meta.invoiceNumber)}.pdf")
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }

    private fun drawHeader(context: Context, canvas: Canvas, meta: InvoiceMeta): Int {
        val drawable = ContextCompat.getDrawable(context, R.drawable.skaone_logo)
        var y = MARGIN + 10f

        if (drawable != null) {
            val bitmap = Bitmap.createBitmap(
                drawable.intrinsicWidth.coerceAtLeast(1),
                drawable.intrinsicHeight.coerceAtLeast(1),
                Bitmap.Config.ARGB_8888
            )
            val logoCanvas = Canvas(bitmap)
            drawable.setBounds(0, 0, bitmap.width, bitmap.height)
            drawable.draw(logoCanvas)

            val width = 140
            val height = (bitmap.height * width.toFloat() / bitmap.width).toInt()
            canvas.drawBitmap(
                Bitmap.createScaledBitmap(bitmap, width, height, true),
                MARGIN.toFloat(),
                y,
                null
            )
            y += height + 6
        }

        canvas.drawText(
            "Kalinampu, Seloharjo, Pundong, Bantul, Yogyakarta",
            MARGIN.toFloat(), y, paint(8f)
        )
        y += 13
        canvas.drawText("0857-1213-0175", MARGIN.toFloat(), y, paint(8f))

        val right = PAGE_W - MARGIN
        canvas.drawText("INVOICE", right.toFloat(), MARGIN + 20f, paint(20f, true, Paint.Align.RIGHT))
        canvas.drawText(
            "Invoice #: ${meta.invoiceNumber}",
            right.toFloat(), MARGIN + 42f, paint(9f, align = Paint.Align.RIGHT)
        )
        canvas.drawText(
            "Tanggal: ${meta.tanggal}",
            right.toFloat(), MARGIN + 56f, paint(9f, align = Paint.Align.RIGHT)
        )
        canvas.drawText(
            "Jatuh Tempo: ${meta.jatuhTempo}",
            right.toFloat(), MARGIN + 70f, paint(9f, align = Paint.Align.RIGHT)
        )

        y = y.coerceAtLeast(MARGIN + 86f) + 14f
        canvas.drawText("Status: ${meta.status}", MARGIN.toFloat(), y, paint(10f, true))
        return (y + 12).toInt()
    }

    private fun drawContinuationHeader(canvas: Canvas, meta: InvoiceMeta): Int {
        canvas.drawText(
            "INVOICE ${meta.invoiceNumber} (lanjutan)",
            MARGIN.toFloat(), MARGIN + 16f, paint(12f, true)
        )
        return MARGIN + 34
    }

    private fun drawCustomer(canvas: Canvas, meta: InvoiceMeta, y: Int): Int {
        var current = y + 6f
        canvas.drawText("Nama Pemesan: ${meta.nama}", MARGIN.toFloat(), current, paint(10f))
        current += 15
        canvas.drawText("Alamat: ${meta.alamat}", MARGIN.toFloat(), current, paint(10f))
        return (current + 18).toInt()
    }

    private fun drawTableHeader(canvas: Canvas, y: Int): Int {
        val top = y.toFloat()
        val bottom = (y + 22).toFloat()
        canvas.drawRect(
            MARGIN.toFloat(), top, (PAGE_W - MARGIN).toFloat(), bottom,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(68, 68, 68) }
        )
        val textPaint = paint(9f, true, Paint.Align.RIGHT).apply { color = Color.WHITE }
        val leftPaint = paint(9f, true).apply { color = Color.WHITE }
        val baseline = y + 15f
        canvas.drawText("No", (MARGIN + 6).toFloat(), baseline, leftPaint)
        canvas.drawText("Deskripsi", (MARGIN + 44).toFloat(), baseline, leftPaint)
        canvas.drawText("Jumlah", 350f, baseline, textPaint)
        canvas.drawText("Harga", 440f, baseline, textPaint)
        canvas.drawText("Total Harga", (PAGE_W - MARGIN - 6).toFloat(), baseline, textPaint)
        return y + 24
    }

    private fun drawRow(canvas: Canvas, y: Int, number: Int, item: InvoiceItem) {
        val baseline = y + 16f
        canvas.drawText(number.toString(), (MARGIN + 6).toFloat(), baseline, paint(9f))
        canvas.drawText(item.nama, (MARGIN + 44).toFloat(), baseline, paint(9f))
        val right = paint(9f, align = Paint.Align.RIGHT)
        canvas.drawText(item.jumlah.toString(), 350f, baseline, right)
        canvas.drawText(Format.rupiah(item.harga), 440f, baseline, right)
        canvas.drawText(
            Format.rupiah(item.harga * item.jumlah),
            (PAGE_W - MARGIN - 6).toFloat(), baseline, right
        )
        canvas.drawLine(
            MARGIN.toFloat(), (y + ROW_H).toFloat(), (PAGE_W - MARGIN).toFloat(), (y + ROW_H).toFloat(),
            Paint().apply { color = Color.rgb(221, 221, 221) }
        )
    }

    private fun drawTotals(canvas: Canvas, meta: InvoiceMeta, startY: Int): Int {
        val left = PAGE_W - MARGIN - 190
        val right = PAGE_W - MARGIN - 6
        var y = startY.toFloat()
        val label = paint(10f)
        val value = paint(10f, true, Paint.Align.RIGHT)

        canvas.drawText("Sub Total", left.toFloat(), y, label)
        canvas.drawText(meta.subtotal, right.toFloat(), y, value)
        y += 18
        canvas.drawText("Uang Muka", left.toFloat(), y, label)
        canvas.drawText(meta.dp, right.toFloat(), y, value)
        y += 20
        canvas.drawText("Total Sisa Tagihan", left.toFloat(), y, paint(11f, true))
        canvas.drawText(meta.sisa, right.toFloat(), y, value)
        return y.toInt()
    }

    private fun drawFooter(canvas: Canvas, y: Int) {
        val center = paint(8f, align = Paint.Align.CENTER).apply {
            color = Color.rgb(107, 114, 128)
        }
        canvas.drawText(
            "Terimakasih telah menggunakan jasa SkaOne Photography",
            (PAGE_W / 2).toFloat(), y.toFloat(), center
        )
        canvas.drawText(
            "skaonephotography@gmail.com",
            (PAGE_W / 2).toFloat(), (y + 13).toFloat(), center
        )
    }
}
