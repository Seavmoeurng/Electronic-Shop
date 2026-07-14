package com.example.phoneshopsm.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

object QrCodeGenerator {
    fun generateQrCode(content: String, size: Int = 512): Bitmap? {
        if (content.isBlank()) return null
        return try {
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Helper to build a standard KHQR-like payload (dummy version for now).
     * In a real production app, this would follow the EMVCo standard for KHQR payload construction.
     */
    fun buildKhqrPayload(
        bakongId: String,
        merchantName: String,
        amount: Double,
        currency: String = "USD"
    ): String {
        // This is a simplified dummy string just for demonstration of generating a QR payload.
        // True KHQR payload requires specific TLV (Tag-Length-Value) encodings and CRC checksum.
        return "khqr://pay?id=$bakongId&name=${merchantName.replace(" ", "%20")}&amount=$amount&currency=$currency"
    }
}
