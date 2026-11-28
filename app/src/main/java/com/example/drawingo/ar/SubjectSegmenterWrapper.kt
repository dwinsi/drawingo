package com.example.drawingo.ar

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect

/**
 * Represents a single subject detected by ML Kit AI within a photo,
 * including its bounding box coordinates and transparent cutout bitmap.
 */
data class DetectedSubject(
    val id: Int,
    val bounds: Rect,
    val bitmap: Bitmap
)

/**
 * Interface wrapping subject segmentation processing to allow clean unit testing
 * with fakes without requiring live ML Kit dependencies or device hardware.
 */
interface SubjectSegmenterWrapper {
    /**
     * Processes an input [Bitmap] and returns a transparent cutout [Bitmap] containing
     * isolated foreground subjects, or an error if processing fails.
     */
    suspend fun processImage(inputBitmap: Bitmap): Result<Bitmap>

    /**
     * Detects all distinct subjects within [inputBitmap] and returns a list of [DetectedSubject] items.
     */
    suspend fun detectMultipleSubjects(inputBitmap: Bitmap): Result<List<DetectedSubject>>
}
