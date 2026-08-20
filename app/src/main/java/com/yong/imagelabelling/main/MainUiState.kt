package com.yong.imagelabelling.main

import android.graphics.Bitmap
import com.yong.imagelabelling.processor.ImageLabelResult

/**
 * UI State for Main ViewModel
 */
data class MainUiState(
    // Selected image
    val imageBitmap: Bitmap? = null,

    // Analyze result
    val isAnalyzing: Boolean = false,
    val labels: List<ImageLabelResult> = emptyList(),
)