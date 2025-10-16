package com.example.pocketlibrary.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream

object Base64ImageUtil {
    fun uriToBase64(context: Context, uri: Uri, maxWidth: Int = 1024, quality: Int = 70): String? {
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            var bmp = BitmapFactory.decodeStream(input)
            input.close()

            // downscale if needed
            val ratio = if (bmp.width > maxWidth) maxWidth.toFloat() / bmp.width else 1f
            if (ratio < 1f) {
                val newW = (bmp.width * ratio).toInt()
                val newH = (bmp.height * ratio).toInt()
                bmp = Bitmap.createScaledBitmap(bmp, newW, newH, true)
            }

            val baos = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            val bytes = baos.toByteArray()
            android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
