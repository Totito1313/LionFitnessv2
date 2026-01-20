package com.schwarckstudio.lionfitness.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.WriterException
import com.schwarckstudio.lionfitness.data.model.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class QrCodeGenerator @Inject constructor() {

    suspend fun generateQrCode(content: String, width: Int = 512, height: Int = 512): Resource<Bitmap> {
        return withContext(Dispatchers.Default) {
            try {
                val bitMatrix = MultiFormatWriter().encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    width,
                    height
                )
                val matrixWidth = bitMatrix.width
                val matrixHeight = bitMatrix.height
                val pixels = IntArray(matrixWidth * matrixHeight)

                for (y in 0 until matrixHeight) {
                    val offset = y * matrixWidth
                    for (x in 0 until matrixWidth) {
                        // Use app colors if needed, but standard B&W is safest for scanners
                        // Black (0xFF000000) and White (0xFFFFFFFF)
                        pixels[offset + x] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
                    }
                }

                val bitmap = Bitmap.createBitmap(matrixWidth, matrixHeight, Bitmap.Config.RGB_565)
                bitmap.setPixels(pixels, 0, matrixWidth, 0, 0, matrixWidth, matrixHeight)

                Resource.Success(bitmap)
            } catch (e: WriterException) {
                Resource.Error("Failed to generate QR Code: ${e.message}")
            }
        }
    }
}
