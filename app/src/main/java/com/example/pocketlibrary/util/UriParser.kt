package com.example.pocketlibrary.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object UriParser {
    fun normalizeToFile(context: Context, uriStr: String): String {
        val uri = Uri.parse(uriStr)
        return if (uri.scheme == "file") {
            uri.path ?: throw IllegalArgumentException("No path")
        } else {
            val input = context.contentResolver.openInputStream(uri) ?: throw IllegalArgumentException("Cannot open uri")
            val outFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { out -> input.copyTo(out) }
            outFile.absolutePath
        }
    }
}
