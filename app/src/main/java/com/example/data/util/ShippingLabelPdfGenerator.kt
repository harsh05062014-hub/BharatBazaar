package com.example.data.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.CourierPartner
import com.example.data.model.IndiaValidators
import com.example.data.model.MarketplaceOrder
import java.io.File
import java.io.FileOutputStream

object ShippingLabelPdfGenerator {

    /**
     * Generates a printable 4x6-inch (288x432 pt) Indian e-commerce shipping label PDF
     * with AWB barcode stripes, Courier badge, Seller Pickup Address, Customer Address,
     * Payment Mode (PREPAID UPI / COD Amount), and Order summary.
     */
    fun generateLabelPdf(context: Context, order: MarketplaceOrder): Result<File> {
        return try {
            val labelsDir = File(context.cacheDir, "labels").apply { mkdirs() }
            val safeOrder = order.orderNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val outputFile = File(labelsDir, "BharatBazaar_Label_${safeOrder}.pdf")

            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(288, 432, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            val bgPaint = Paint().apply { color = Color.WHITE }
            canvas.drawRect(0f, 0f, 288f, 432f, bgPaint)

            val borderPaint = Paint().apply {
                color = Color.BLACK
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
            canvas.drawRect(8f, 8f, 280f, 424f, borderPaint)

            val headerBg = Paint().apply { color = Color.rgb(19, 28, 43) }
            canvas.drawRect(8f, 8f, 280f, 52f, headerBg)

            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 13f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val subHeaderPaint = Paint().apply {
                color = Color.rgb(224, 159, 45)
                textSize = 8.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val labelBold = Paint().apply {
                color = Color.BLACK
                textSize = 9.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 8.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                isAntiAlias = true
            }
            val monoPaint = Paint().apply {
                color = Color.BLACK
                textSize = 10f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                isAntiAlias = true
            }

            val courierName = CourierPartner.fromCode(order.courierPartner)?.displayName ?: order.courierPartner
            canvas.drawText("BHARATBAZAAR INDIA", 16f, 28f, titlePaint)
            canvas.drawText("COURIER: ${courierName.uppercase()} • INDIA DOMESTIC", 16f, 42f, subHeaderPaint)

            // Payment mode & PIN strip
            canvas.drawLine(8f, 84f, 280f, 84f, borderPaint)
            val payTag = if (order.paymentMethod == "COD") {
                "COD - COLLECT ${IndiaValidators.formatInr(order.totalAmountInr)}"
            } else {
                "PREPAID (UPI VERIFIED)"
            }
            canvas.drawText(payTag, 16f, 68f, labelBold)
            canvas.drawText("DEST PIN: ${order.customerPinCode}", 186f, 68f, monoPaint)
            canvas.drawText("ORDER: ${order.orderNumber}", 16f, 80f, bodyPaint)

            // AWB Barcode graphic
            val awb = order.awbNumber.ifBlank { "PENDING-AWB" }
            canvas.drawText("AWB NO: $awb", 16f, 100f, monoPaint)
            val barPaint = Paint().apply { color = Color.BLACK }
            var x = 18f
            val seed = awb.hashCode().let { if (it == 0) 42 else it }
            for (i in 0 until 58) {
                val bit = ((seed shr (i % 24)) xor (i * 7)) and 3
                val w = if (bit == 0) 3.2f else if (bit == 1) 1.8f else 2.4f
                if (i % 2 == 0) {
                    canvas.drawRect(x, 106f, (x + w).coerceAtMost(270f), 146f, barPaint)
                }
                x += w + 1.8f
                if (x > 268f) break
            }
            canvas.drawLine(8f, 156f, 280f, 156f, borderPaint)

            // Deliver To
            canvas.drawText("DELIVER TO (CUSTOMER):", 16f, 172f, labelBold)
            canvas.drawText(order.customerName, 16f, 186f, labelBold)
            canvas.drawText("Mobile: +91 ${order.customerMobile}", 16f, 198f, bodyPaint)
            val addrLines = order.customerAddress.chunked(42).take(2)
            addrLines.forEachIndexed { idx, line ->
                canvas.drawText(line, 16f, 211f + idx * 12f, bodyPaint)
            }
            canvas.drawText("${order.customerCity}, ${order.customerState} - ${order.customerPinCode}", 16f, 236f, labelBold)
            canvas.drawLine(8f, 246f, 280f, 246f, borderPaint)

            // Ship From (Seller Pickup)
            canvas.drawText("PICKUP FROM (SELLER):", 16f, 262f, labelBold)
            canvas.drawText(order.sellerName, 16f, 275f, bodyPaint)
            canvas.drawText(order.sellerPickupAddress.take(44), 16f, 287f, bodyPaint)
            canvas.drawText("Pickup PIN: ${order.sellerPickupPinCode} | Pickup ID: ${order.pickupBookingId.ifBlank { "Scheduled" }}", 16f, 300f, bodyPaint)
            canvas.drawLine(8f, 310f, 280f, 310f, borderPaint)

            // Item & GST Table
            canvas.drawText("ITEM DETAILS (INR ₹)", 16f, 326f, labelBold)
            canvas.drawText("${order.productTitle.take(36)} x ${order.quantity}", 16f, 340f, bodyPaint)
            canvas.drawText("Item Subtotal: ${IndiaValidators.formatInr(order.unitPriceInr * order.quantity)}", 16f, 354f, bodyPaint)
            canvas.drawText("GST Included: ${IndiaValidators.formatInr(order.gstAmountInr)} | Shipping: ${IndiaValidators.formatInr(order.shippingFeeInr)}", 16f, 367f, bodyPaint)
            canvas.drawText("TOTAL PAYABLE: ${IndiaValidators.formatInr(order.totalAmountInr)}", 16f, 384f, labelBold)

            canvas.drawLine(8f, 396f, 280f, 396f, borderPaint)
            canvas.drawText("Return if undelivered to Seller Pickup Address • India Only", 16f, 412f, bodyPaint)

            pdf.finishPage(page)
            FileOutputStream(outputFile).use { fos ->
                pdf.writeTo(fos)
            }
            pdf.close()
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareOrOpenLabelPdf(context: Context, pdfFile: File): Boolean {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "BharatBazaar Shipping Label - ${pdfFile.name}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(
                Intent.createChooser(intent, "Download / Print Shipping Label PDF")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            true
        } catch (_: Exception) {
            false
        }
    }
}
