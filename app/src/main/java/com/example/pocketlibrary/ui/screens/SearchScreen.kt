package com.example.pocketlibrary.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pocketlibrary.auth.AuthManager
import com.example.pocketlibrary.data.remote.OpenLibraryDoc
import com.example.pocketlibrary.data.remote.coverUrl
import com.example.pocketlibrary.vm.SearchViewModel

@Composable
fun SearchScreen(vm: SearchViewModel, onGoLibrary: () -> Unit, onManualEntry: () -> Unit) {
    val results = vm.remoteResults
    val config = LocalConfiguration.current
    val isLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE
    val columns = if (isLandscape) 2 else 1
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = vm.searchScrollIndex)
    LaunchedEffect(listState.firstVisibleItemIndex) { vm.saveSearchScroll(listState.firstVisibleItemIndex) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pocket Library") },
                actions = {
                    TextButton(onClick = onGoLibrary) {
                        Text("My Library", color = MaterialTheme.colors.onPrimary)
                        val ctx = LocalContext.current
                        TextButton(onClick = {
                            AuthManager.logout()
                            (ctx as? android.app.Activity)?.recreate()
                        }) {
                            Text("Logout", color = MaterialTheme.colors.onPrimary)
                        }
                    }
                }
            )

        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Row {
                OutlinedTextField(
                    value = vm.query,
                    onValueChange = vm::onQueryChanged,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search title or author") })
                Spacer(Modifier.width(8.dp))
                Button(onClick = { vm.searchRemote() }) { Text("Search") }
            }
            Spacer(Modifier.height(10.dp))
            Row {
                Button(onClick = onManualEntry) { Text("Add manually") }
                Spacer(Modifier.width(8.dp))
                // Optionally add refresh or settings
            }
            Spacer(Modifier.height(12.dp))

            if (results.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text("No results yet. Try searching for a book.")
                }
            } else {
                if (columns == 1) {
                    LazyColumn(state = listState) {
                        items(results) { doc ->
                            SearchResultCard(doc, onSave = { vm.saveDocFromRemote(doc) })
                        }
                    }
                } else {
                    LazyVerticalGrid(columns = GridCells.Fixed(columns)) {
                        items(results) { doc ->
                            Card(
                                modifier = Modifier.padding(8.dp).fillMaxWidth(),
                                elevation = 6.dp
                            ) {
                                SearchResultCard(doc, onSave = { vm.saveDocFromRemote(doc) })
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
        elevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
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
                    Text(
                        "First: $it",
                        style = MaterialTheme.typography.caption
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onSave) { Text("Save") }
        }
    }
}
