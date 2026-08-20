package com.yong.imagelabelling.main

import android.graphics.Bitmap

/**
 * UI State for Main ViewModel
 */
data class MainUiState(
    // Selected image
    val imageBitmap: Bitmap? = null,
)