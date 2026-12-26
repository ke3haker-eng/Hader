package com.hader.attendance.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.util.UUID

object QrGenerator {
    fun generateUniqueCode(prefix: String = "HDR"): String {
        val token = UUID.randomUUID().toString().replace("-", "").take(8).uppercase()
        return "$prefix-$token"
    }

    fun generateUniqueNotIn(existingCodes: Set<String>, prefix: String = "HDR"): String {
        val existingUpper = existingCodes.map { it.trim().uppercase() }.toSet()
        repeat(50) {
            val candidate = generateUniqueCode(prefix)
            if (candidate.uppercase() !in existingUpper) return candidate
        }
        return "$prefix-${UUID.randomUUID().toString().replace("-", "").take(10).uppercase()}"
    }

    fun createQrBitmap(content: String, sizePx: Int = 512): Bitmap {
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.MARGIN to 1
        )
        val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.parseColor("#064E3B") else Color.WHITE)
            }
        }
        return bitmap
    }
}
