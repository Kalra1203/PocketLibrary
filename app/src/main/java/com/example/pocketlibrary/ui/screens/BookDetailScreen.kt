package com.example.pocketlibrary.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pocketlibrary.vm.SearchViewModel

@Composable
fun BookDetailScreen(vm: SearchViewModel, id: String, onBack: () -> Unit) {
    val book = vm.localBooks.find { it.id == id }
    if (book == null) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Text("Book not found")
            Spacer(Modifier.height(8.dp))
            Button(onClick = onBack) { Text("Back") }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onBack) { Text("Back") }
        Spacer(Modifier.height(12.dp))

        if (book.photoBase64 != null) {
            val bytes = Base64.decode(book.photoBase64, Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            Image(bitmap = bmp.asImageBitmap(), contentDescription = book.title, modifier = Modifier.fillMaxWidth().height(300.dp))
        } else {
            AsyncImage(model = book.coverUrl, contentDescription = book.title, modifier = Modifier.fillMaxWidth().height(300.dp))
        }

        Spacer(Modifier.height(12.dp))
        Text(book.title, style = MaterialTheme.typography.h6)
        Text(book.authors, style = MaterialTheme.typography.body1)
        book.year?.let { Text("First published: $it", style = MaterialTheme.typography.body2) }
    }
}
