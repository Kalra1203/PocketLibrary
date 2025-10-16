package com.example.pocketlibrary.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pocketlibrary.data.local.BookEntity
import com.example.pocketlibrary.util.Base64ImageUtil
import com.example.pocketlibrary.vm.SearchViewModel
import java.util.UUID
import android.widget.Toast

import java.io.File
import androidx.core.content.FileProvider
import androidx.compose.ui.platform.LocalContext

@Composable
fun ManualEntryScreen(vm: SearchViewModel, onDone: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var authors by remember { mutableStateOf("") }
    var yearStr by remember { mutableStateOf("") }
    var photoBase64 by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val tmpFile = remember { File(context.cacheDir, "manual_photo_${System.currentTimeMillis()}.jpg") }
    val photoUri = remember { FileProvider.getUriForFile(context, "${context.packageName}.provider", tmpFile) }


    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            val b64 = Base64ImageUtil.uriToBase64(context, photoUri)
            photoBase64 = b64
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Add book manually", style = MaterialTheme.typography.h6)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = authors, onValueChange = { authors = it }, label = { Text("Author(s)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = yearStr, onValueChange = { yearStr = it }, label = { Text("Year (optional)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        Row {
            val permission = android.Manifest.permission.CAMERA
            val permissionLauncher =
                rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                    if (granted) launcher.launch(photoUri)
                }

            Button(onClick = {
                val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                    context, permission
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                if (granted) {
                    if (!tmpFile.exists()) tmpFile.createNewFile()
                    // Grant URI permissions explicitly for camera apps
                    val pm = context.packageManager
                    val resInfoList = pm.queryIntentActivities(
                        android.content.Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE), 0
                    )
                    for (resolveInfo in resInfoList) {
                        val packageName = resolveInfo.activityInfo.packageName
                        context.grantUriPermission(
                            packageName, photoUri,
                            android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                    launcher.launch(photoUri)
                } else {
                    permissionLauncher.launch(permission)
                }
            }) {
                Text("Take photo")
            }


            Spacer(Modifier.width(12.dp))
            if (photoBase64 != null) Text("Photo attached", color = MaterialTheme.colors.primary)
        }

        Spacer(Modifier.height(16.dp))
        Row {
            Button(onClick = {
                val id = "manual_${java.util.UUID.randomUUID()}"
                val y = yearStr.toIntOrNull()
                val book = com.example.pocketlibrary.data.local.BookEntity(
                    id = id,
                    title = title.ifBlank { "Untitled" },
                    authors = authors.ifBlank { "Unknown" },
                    year = y,
                    coverUrl = null,
                    photoBase64 = photoBase64,
                    synced = false
                )
                vm.saveManualBook(book)
                Toast.makeText(context, "Book saved successfully!", Toast.LENGTH_SHORT).show()
                onDone()
            }, enabled = title.isNotBlank()) {
                Text("Save")
            }

            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = onDone) { Text("Cancel") }
        }
    }
}
