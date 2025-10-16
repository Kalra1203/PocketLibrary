package com.example.pocketlibrary.data.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.pocketlibrary.data.local.AppDatabase
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class UploadBookWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val bookId = inputData.getString("bookId") ?: return Result.failure()
        val db = AppDatabase.get(applicationContext)
        val book = db.bookDao().getById(bookId) ?: return Result.failure()

        try {
            val auth = Firebase.auth
            val uid = auth.currentUser?.uid ?: return Result.retry() // user must be signed in

            val fs = FirebaseFirestore.getInstance()
            val data = hashMapOf<String, Any?>(
                "title" to book.title,
                "authors" to book.authors,
                "year" to book.year,
                "coverUrl" to book.coverUrl,
                "photoBase64" to book.photoBase64,
                "updatedAt" to com.google.firebase.Timestamp.now()
            )
            fs.collection("users").document(uid).collection("books").document(book.id).set(data).await()

            // mark as synced locally
            val updated = book.copy(synced = true)
            db.bookDao().insert(updated)

            return Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            return Result.retry()
        }
    }
}
