package com.yong.imagelabelling.main

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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