package com.example.pocketlibrary.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pocketlibrary.data.local.BookEntity
import com.example.pocketlibrary.ui.components.ShareHelpers
import com.example.pocketlibrary.util.Base64ImageUtil
import com.example.pocketlibrary.vm.SearchViewModel

@Composable
fun LibraryScreen(vm: SearchViewModel, onOpenDetail: (String) -> Unit, onBack: () -> Unit) {
    var q by rememberSaveable { mutableStateOf("") }
    val allBooks by remember { derivedStateOf { vm.localBooks } }
    val books = remember(q, allBooks) {
        allBooks.filter {
            it.title.contains(q, true) || it.authors.contains(
                q, true
            )
        }
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = vm.libraryScrollIndex)
    LaunchedEffect(listState.firstVisibleItemIndex) { vm.saveLibraryScroll(listState.firstVisibleItemIndex) }

    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("My Library", style = MaterialTheme.typography.h6)
            Button(onClick = onBack) { Text("Back") }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = q,
            onValueChange = { q = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search saved books") })
        Spacer(Modifier.height(8.dp))
        LazyColumn(state = listState) {
            items(books) { b ->
                LibraryRow(
                    b,
                    onDelete = { vm.deleteBook(b) },
                    onOpen = { onOpenDetail(b.id) },
                    onAttachPhoto = { uri ->
                        // convert uri -> base64 and attach
                        val base64 = Base64ImageUtil.uriToBase64(context, uri)
                        base64?.let { vm.attachPhotoToBook(b.id, it) }
                    })
            }
        }
    }
}

@Composable
fun LibraryRow(
    book: BookEntity,
    onDelete: () -> Unit,
    onOpen: () -> Unit,
    onAttachPhoto: (Uri) -> Unit,
) {
    val context = LocalContext.current


    val bitmap = remember(book.photoBase64) {
        if (book.photoBase64.isNullOrBlank()) {
            null
        } else {
            try {
                val bytes =
                    android.util.Base64.decode(book.photoBase64, android.util.Base64.DEFAULT)
                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    Row(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        // Now, decide which composable to show based on the 'bitmap' state.
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Cover of ${book.title}",
                modifier = Modifier.size(64.dp)
            )
        } else {
            AsyncImage(
                model = book.coverUrl,
                contentDescription = "Cover of ${book.title}",
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(book.title)
            Text(book.authors, style = MaterialTheme.typography.body2)
        }

        Column {
            ShareHelpers.ShareBookButton(book)
            Spacer(Modifier.height(4.dp))
        }
    }
}
