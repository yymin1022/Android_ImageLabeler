package com.yong.imagelabelling.main

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yong.imagelabelling.processor.ImageLabelProcessor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Main ViewModel
 */
class MainViewModel: ViewModel() {
    // UI State
    private val _uiState: MutableStateFlow<MainUiState> = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    // Selected image source
    private var imageUri: Uri? = null
    // Selected image bitmap
    private var imageBitmap: Bitmap? = null

    // Flag for analyzing status
    private var isAnalyzing = false
    // Label processor instance
    private val labelProcessor = ImageLabelProcessor()

    /**
     * Update selected [uri] related data
     */
    fun onImageSelected(uri: Uri, context: Context) {
        val bitmap = context.decodeBitmap(uri)
        imageUri = uri
        imageBitmap = bitmap
        _uiState.update { it.copy(imageBitmap = bitmap) }
    }

    /**
     * On clicked analyze button
     * - Start image labeling, and update result as UI State
     */
    fun onBtnAnalyze() {
        // Check if already analyzing
        if (isAnalyzing) return

        // Get target image
        val targetImage = imageBitmap ?: return

        viewModelScope.launch {
            isAnalyzing = true
            _uiState.update { it.copy(isAnalyzing = isAnalyzing, labels = emptyList()) }

            // Get label result
            val labelResults = labelProcessor.process(targetImage)
                .sortedByDescending { it.confidence }

            isAnalyzing = false
            _uiState.update { it.copy(isAnalyzing = isAnalyzing, labels = labelResults) }
        }
    }

    /**
     * Decode [uri] into a [Bitmap]
     */
    private fun Context.decodeBitmap(uri: Uri): Bitmap? {
        return try {
            val source = ImageDecoder.createSource(contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } catch (e: Exception) {
            null
        }
    }
}