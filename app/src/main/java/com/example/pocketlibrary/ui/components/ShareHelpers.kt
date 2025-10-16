package com.example.pocketlibrary.ui.components

import android.content.Intent
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.pocketlibrary.data.local.BookEntity

object ShareHelpers {
    @Composable
    fun ShareBookButton(book: BookEntity) {
        val ctx = LocalContext.current
        Button(onClick = {
            val text = buildString {
                append("Recommendation: ${book.title}\n")
                append("Author(s): ${book.authors}\n")
                book.year?.let { append("Year: $it\n") }
                book.coverUrl?.let { append("Cover: $it\n") }
            }
            val send = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, text)
                type = "text/plain"
            }
            ctx.startActivity(Intent.createChooser(send, "Share book via"))
        }) {
            Text("Share")
        }
    }
}
