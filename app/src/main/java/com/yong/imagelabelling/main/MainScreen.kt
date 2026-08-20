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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import android.content.ClipData
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yong.imagelabelling.processor.ImageLabelResult
import kotlinx.coroutines.launch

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

        // Analyze Button UI
        AnalyzeButton(
            modifier = Modifier
                .padding(top = 16.dp),
            isAnalyzing = uiState.isAnalyzing,
            isImageSelected = uiState.imageBitmap != null,
            onBtnAnalyze = viewModel::onBtnAnalyze,
        )

        // Analyze Result UI
        if (!uiState.isAnalyzing) {
            CopyButton(
                modifier = Modifier
                    .padding(top = 16.dp),
                labels = uiState.labels,
            )

            AnalyzeResult(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp),
                labels = uiState.labels,
            )
        }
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

/**
 * Analyze Button UI
 * - Start analyze when clicked
 */
@Composable
private fun AnalyzeButton(
    modifier: Modifier = Modifier,
    isAnalyzing: Boolean,
    isImageSelected: Boolean,
    onBtnAnalyze: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Button(
            modifier = Modifier
                .fillMaxWidth(),
            onClick = onBtnAnalyze,
            enabled = isImageSelected && !isAnalyzing,
        ) {
            Text("Start Analyze")
        }

        if (isAnalyzing) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(top = 16.dp),
            )
        }
    }
}

/**
 * Copy Button UI
 */
@Composable
private fun CopyButton(
    modifier: Modifier = Modifier,
    labels: List<ImageLabelResult>,
) {
    val clipboard = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()

    Button(
        modifier = modifier
            .fillMaxWidth(),
        enabled = labels.isNotEmpty(),
        onClick = {
            val text = labels.joinToString("\n") { it.label }
            coroutineScope.launch {
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Image Labels", text)))
            }
        },
    ) {
        Text("Copy Result")
    }
}

/**
 * Analyze Result UI
 * - Show label result as a scrollable list
 */
@Composable
private fun AnalyzeResult(
    modifier: Modifier = Modifier,
    labels: List<ImageLabelResult>,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        items(labels) { label ->
            AnalyzeResultItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                label = label,
            )
        }
    }
}

/**
 * Analyze Result Item
 * - Represents each label item
 */
@Composable
private fun AnalyzeResultItem(
    modifier: Modifier = Modifier,
    label: ImageLabelResult,
) {
    Text(
        modifier = modifier,
        text = "${label.label} (${"%.2f".format(label.confidence)})",
    )
}