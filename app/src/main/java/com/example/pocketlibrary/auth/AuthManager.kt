package com.example.pocketlibrary.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.userProfileChangeRequest
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

object AuthManager {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    fun currentUid(): String? = auth.currentUser?.uid

    fun isSignedIn(): Boolean = auth.currentUser != null

    suspend fun registerEmail(email: String, password: String, displayName: String? = null): Result<String> {
        return try {
            val res = auth.createUserWithEmailAndPassword(email, password).await()
            displayName?.let {
                val profile = userProfileChangeRequest { this.displayName = it }
                res.user?.updateProfile(profile)?.await()
            }
            Result.success(res.user?.uid ?: "")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginEmail(email: String, password: String): Result<String> {
        return try {
            val res = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(res.user?.uid ?: "")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }

    // optional: sign in anonymously (fallback) -- not used if user uses email/password
    suspend fun signInAnonymouslyIfNeeded() {
        if (auth.currentUser == null) {
            auth.signInAnonymously().await()
        }
    }
}
