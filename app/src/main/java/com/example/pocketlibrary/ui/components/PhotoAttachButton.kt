package com.example.pocketlibrary.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File
import androidx.core.content.FileProvider

@Composable
fun PhotoAttachButton(onPhotoCaptured: (Uri) -> Unit) {
    val context = LocalContext.current
    val tmpFile = remember { File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg") }
    val photoUri = remember { FileProvider.getUriForFile(context, "${context.packageName}.provider", tmpFile) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) onPhotoCaptured(photoUri)
    }

    Button(onClick = {
        if (!tmpFile.exists()) tmpFile.createNewFile()
        launcher.launch(photoUri)
    }) {
        Text("Attach Photo")
    }
}
