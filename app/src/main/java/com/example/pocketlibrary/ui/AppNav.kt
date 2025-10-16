package com.example.pocketlibrary.ui

import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.pocketlibrary.ui.screens.*
import com.example.pocketlibrary.vm.SearchViewModel

@Composable
fun AppNav(vm: SearchViewModel) {
    val nav = rememberNavController()
    Surface(color = MaterialTheme.colors.background) {
        NavHost(nav, startDestination = "search") {
            composable("search") {
                SearchScreen(vm,
                    onGoLibrary = { nav.navigate("library") },
                    onManualEntry = { nav.navigate("manual") })
            }
            composable("manual") {
                ManualEntryScreen(vm, onDone = { nav.popBackStack() })
            }
            composable("library") {
                LibraryScreen(vm, onOpenDetail = { id -> nav.navigate("detail/$id") }, onBack = { nav.popBackStack() })
            }
            composable("detail/{id}") { back ->
                val id = back.arguments?.getString("id") ?: ""
                BookDetailScreen(vm, id, onBack = { nav.popBackStack() })
            }
        }
    }
}
