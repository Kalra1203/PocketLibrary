package com.example.pocketlibrary.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pocketlibrary.data.remote.OpenLibraryDoc
import com.example.pocketlibrary.data.remote.coverUrl
import com.example.pocketlibrary.vm.SearchViewModel
import kotlinx.coroutines.launch
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

@Composable
fun SearchScreen(
    vm: SearchViewModel,
    onGoLibrary: () -> Unit,
    onManualEntry: () -> Unit,
) {
    val results = vm.remoteResults
    val scaffoldState = rememberScaffoldState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        scaffoldState = scaffoldState,
        topBar = {
            TopAppBar(
                title = { Text("Pocket Library") },
                actions = {
                    TextButton(onClick = onGoLibrary) {
                        Text("My Library", color = MaterialTheme.colors.onPrimary)
                    }
                    TextButton(onClick = {
                        Firebase.auth.signOut()
                        android.widget.Toast
                            .makeText(
                                context,
                                "Logged out successfully",
                                android.widget.Toast.LENGTH_SHORT
                            )
                            .show()
                        (context as? android.app.Activity)?.recreate()
                    }) {
                        Text("Logout", color = MaterialTheme.colors.onPrimary)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(it) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = vm.query,
                    onValueChange = vm::onQueryChanged,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search title or author") }
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = { vm.searchRemote() }) {
                    Text("Search")
                }
            }

            Spacer(Modifier.height(10.dp))
            Row {
                Button(onClick = onManualEntry) { Text("Add manually") }
            }

            Spacer(Modifier.height(12.dp))

            when {
                vm.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                results.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No results yet. Try searching for a book.")
                    }
                }

                else -> {
                    LazyColumn {
                        items(results.size) { index ->
                            val doc = results[index]
                            SearchResultCard(doc) {
                                vm.saveDocFromRemote(doc)
                                scope.launch {
                                    scaffoldState.snackbarHostState.showSnackbar("Book saved successfully!")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultCard(doc: OpenLibraryDoc, onSave: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = coverUrl(doc.cover_i),
                contentDescription = "Cover for ${doc.title}",
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(doc.title ?: "Untitled", style = MaterialTheme.typography.subtitle1)
                Text(
                    doc.author_name?.joinToString(", ") ?: "Unknown",
                    style = MaterialTheme.typography.body2
                )
                doc.first_publish_year?.let {
                    Text("First: $it", style = MaterialTheme.typography.caption)
                }
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onSave) { Text("Save") }
        }
    }
}
