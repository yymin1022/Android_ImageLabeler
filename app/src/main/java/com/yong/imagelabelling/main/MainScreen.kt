package com.yong.imagelabelling.main

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private const val MIMETYPE_IMAGE = "image/*"

/**
 * Main Screen UI
 */
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel(),
) {
    // UI State
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
    ) {
        // Image Select UI
        ImageSelect(
            modifier = Modifier,
            imageBitmap = uiState.imageBitmap,
            onImageSelected = viewModel::onImageSelected,
        )
    }
}

/**
 * Image Select UI
 * - Show selected image bitmap
 * - Button for open image picker
 */
@Composable
private fun ImageSelect(
    modifier: Modifier = Modifier,
    imageBitmap: Bitmap?,
    onImageSelected: (uri: Uri, context: Context) -> Unit,
) {
    // Context
    val context = LocalContext.current

    // Launch system file picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let { onImageSelected(it, context) } }

    Column(
        modifier = modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        ) {
            imageBitmap?.let {
                Image(
                    modifier = Modifier
                        .fillMaxSize(),
                    bitmap = it.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                )
            }
        }

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            onClick = { imagePickerLauncher.launch(arrayOf(MIMETYPE_IMAGE)) },
        ) {
            Text("Select Image")
        }
    }
}