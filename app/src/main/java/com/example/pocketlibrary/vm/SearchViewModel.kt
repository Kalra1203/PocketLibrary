package com.example.pocketlibrary.vm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketlibrary.data.local.BookEntity
import com.example.pocketlibrary.data.remote.OpenLibraryDoc
import com.example.pocketlibrary.data.remote.coverUrl
import com.example.pocketlibrary.data.repository.BookRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.util.UUID

class SearchViewModel(
    private val repo: BookRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    var query by mutableStateOf(savedStateHandle.get<String>("query") ?: "")
        private set

    var remoteResults by mutableStateOf<List<OpenLibraryDoc>>(emptyList())
        private set

    var localBooks by mutableStateOf<List<BookEntity>>(emptyList())
        private set

    var searchScrollIndex by mutableStateOf(savedStateHandle.get<Int>("searchScrollIndex") ?: 0)
        private set
    var libraryScrollIndex by mutableStateOf(savedStateHandle.get<Int>("libraryScrollIndex") ?: 0)
        private set

    var isLoading by mutableStateOf(false)
        private set

    init {
        // Observe local books in Room
        viewModelScope.launch {
            repo.getLocalBooks().collect { list ->
                localBooks = list
            }
        }
    }

    fun onQueryChanged(q: String) {
        query = q
        savedStateHandle["query"] = q
    }

    fun saveSearchScroll(index: Int) {
        searchScrollIndex = index
        savedStateHandle["searchScrollIndex"] = index
    }

    fun saveLibraryScroll(index: Int) {
        libraryScrollIndex = index
        savedStateHandle["libraryScrollIndex"] = index
    }

    fun searchRemote() {
        if (query.isBlank()) return
        viewModelScope.launch {
            try {
                isLoading = true
                android.util.Log.d("PocketLib", "Searching OpenLibrary for: $query")

                val docs = repo.searchRemote(query)

                android.util.Log.d("PocketLib", "OpenLibrary returned ${docs.size} docs")
                remoteResults = docs
            } catch (e: Exception) {
                android.util.Log.e("PocketLib", "searchRemote failed", e)
                remoteResults = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    fun saveDocFromRemote(doc: OpenLibraryDoc) {
        viewModelScope.launch {
            val id = doc.key ?: UUID.randomUUID().toString()
            val book = BookEntity(
                id = id,
                title = doc.title ?: "Untitled",
                authors = doc.author_name?.joinToString(", ") ?: "Unknown",
                year = doc.first_publish_year,
                coverUrl = coverUrl(doc.cover_i, "M"),
                photoBase64 = null,
                synced = false
            )
            repo.saveLocal(book)
        }
    }

    fun saveManualBook(book: BookEntity) {
        viewModelScope.launch {
            repo.saveLocal(book)
        }
    }

    fun attachPhotoToBook(bookId: String, base64: String) {
        viewModelScope.launch {
            val b = repo.getLocalBookById(bookId)
            if (b != null) {
                val updated = b.copy(photoBase64 = base64, synced = false)
                repo.saveLocal(updated)
            }
        }
    }

    fun deleteBook(book: BookEntity) {
        viewModelScope.launch {
            repo.delete(book)
        }
    }
}
