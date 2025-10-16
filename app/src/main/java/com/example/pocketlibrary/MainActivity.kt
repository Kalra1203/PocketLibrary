package com.example.pocketlibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModelProvider
import androidx.savedstate.SavedStateRegistryOwner
import com.example.pocketlibrary.auth.AuthManager
import com.example.pocketlibrary.data.local.AppDatabase
import com.example.pocketlibrary.data.remote.NetworkClient
import com.example.pocketlibrary.data.repository.BookRepository
import com.example.pocketlibrary.ui.AppNav
import com.example.pocketlibrary.ui.screens.AuthScreen
import com.example.pocketlibrary.vm.SearchViewModel
import com.example.pocketlibrary.vm.SearchViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: SearchViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val api = NetworkClient.create()
        val db = AppDatabase.get(this)
        val repo = BookRepository(api, db.bookDao(), applicationContext)
        val factory = SearchViewModelFactory(application, repo, this as SavedStateRegistryOwner)
        viewModel = ViewModelProvider(this, factory).get(SearchViewModel::class.java)

        // Attempt to fetch remote books when app starts (if signed in)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Only fetch user's books if signed in
                if (AuthManager.isSignedIn()) {
                    repo.fetchAndMergeFromFirestore()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        setContent {
            val signedIn = remember { mutableStateOf(AuthManager.isSignedIn()) }

            if (signedIn.value) {
                AppNav(viewModel)
            } else {
                AuthScreen(onAuthSuccess = {
                    CoroutineScope(Dispatchers.IO).launch {
                        repo.fetchAndMergeFromFirestore()
                    }
                    signedIn.value = true
                })
            }
        }

    }
}
