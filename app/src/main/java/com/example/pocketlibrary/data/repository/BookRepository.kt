package com.example.pocketlibrary.data.repository

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.pocketlibrary.data.local.BookDao
import com.example.pocketlibrary.data.local.BookEntity
import com.example.pocketlibrary.data.remote.OpenLibraryApi
import com.example.pocketlibrary.data.work.UploadBookWorker
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

class BookRepository(
    private val api: OpenLibraryApi,
    private val dao: BookDao,
    private val context: Context
) {
    fun getLocalBooks() = dao.getAllBooks()
    fun searchLocal(q: String) = dao.search(q)

    suspend fun searchRemote(q: String) = api.search(q).docs
    suspend fun getLocalBookById(id: String) = dao.getById(id)

    suspend fun saveLocal(book: BookEntity) {
        dao.insert(book)
        enqueueUploadWorker(book.id)
    }

    suspend fun delete(book: BookEntity) {
        dao.delete(book)
    }


    private fun enqueueUploadWorker(bookId: String) {
        val work = OneTimeWorkRequestBuilder<UploadBookWorker>()
            .setInputData(workDataOf("bookId" to bookId))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueue(work)
    }

    suspend fun fetchAndMergeFromFirestore() {
        try {
            val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
            val uid = auth.currentUser?.uid ?: return // user must be signed in
            val fs = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            val snapshot = fs.collection("users").document(uid).collection("books").get().await()
            for (doc in snapshot.documents) {
                val id = doc.id
                val title = doc.getString("title") ?: "Untitled"
                val authors = doc.getString("authors") ?: ""
                val year = doc.getLong("year")?.toInt()
                val coverUrl = doc.getString("coverUrl")
                val photoBase64 = doc.getString("photoBase64")
                val entity = BookEntity(id = id, title = title, authors = authors, year = year, coverUrl = coverUrl, photoBase64 = photoBase64, synced = true)
                dao.insert(entity)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}
