package com.yong.imagelabelling.processor

import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabel
import com.google.mlkit.vision.label.ImageLabeler
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Image Label Result
 *
 * @property confidence confidence value of result
 * @property label label text
 */
data class ImageLabelResult(
    val confidence: Float,
    val label: String,
)

/**
 * Image Label Processor
 * - Labels contents of an image using ML Kit on-device Image Labeling.
 *
 * @param threshold Minimum threshold of each label confidence. Default is [DEFAULT_THRESHOLD]
 */
class ImageLabelProcessor(
    private val threshold: Float = DEFAULT_THRESHOLD
) {
    companion object {
        private const val TAG = "ImageLabelProcessor"

        // Default threshold value
        private const val DEFAULT_THRESHOLD = 0.2f
    }

    /**
     * Labels [bitmap] image and returns the detected [ImageLabelResult] list.
     */
    suspend fun process(bitmap: Bitmap): List<ImageLabelResult> = withContext(Dispatchers.Default) {
        // Labeler Option
        val options = ImageLabelerOptions.Builder()
            .setConfidenceThreshold(threshold)
            .build()

        // Init labeler instance
        val labeler = ImageLabeling.getClient(options)
        try {

            // Process image labeler
            val image = InputImage.fromBitmap(bitmap, 0)
            labeler.label(image).map {
                Log.d(TAG, "Label Result [${it.index}] text = ${it.text} / confidence = ${it.confidence}")
                it.toResult()
            }
        } catch (e: CancellationException) {
            // Keep coroutine cancellation propagate
            throw e
        } catch (e: Exception) {
            // Log error
            Log.e(TAG, "Failed to label image", e)
            emptyList()
        } finally {
            // Release labeler
            labeler.close()
        }
    }

    /**
     * Suspends until [ImageLabeler.process] completes for [image].
     */
    private suspend fun ImageLabeler.label(image: InputImage): List<ImageLabel> =
        suspendCancellableCoroutine { cont ->
            process(image)
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resumeWithException(it) }
        }

    /**
     * Convert [ImageLabel] to [ImageLabelResult]
     */
    private fun ImageLabel.toResult(): ImageLabelResult =
        ImageLabelResult(
            confidence = this.confidence,
            label = this.text,
        )
}
