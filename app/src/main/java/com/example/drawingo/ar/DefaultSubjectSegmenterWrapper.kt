package com.example.drawingo.ar

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

/**
 * Production implementation of [SubjectSegmenterWrapper] powered by Google ML Kit Subject Segmentation.
 * Runs 100% on-device and extracts isolated foreground subject bitmaps with transparent backgrounds.
 * Handles Play Services model download delays gracefully with retries and native crash safety.
 */
class DefaultSubjectSegmenterWrapper : SubjectSegmenterWrapper {

    private val singleOptions = SubjectSegmenterOptions.Builder()
        .enableForegroundBitmap()
        .build()

    private val singleSegmenter = SubjectSegmentation.getClient(singleOptions)

    override suspend fun processImage(inputBitmap: Bitmap): Result<Bitmap> {
        val inputImage = InputImage.fromBitmap(inputBitmap, 0)

        var attempts = 0
        val maxAttempts = 10

        while (attempts < maxAttempts) {
            try {
                val result = singleSegmenter.process(inputImage).await()
                val foregroundBitmap = result.foregroundBitmap
                    ?: throw IllegalStateException("ML Kit Subject Segmenter produced no foreground bitmap.")
                return Result.success(foregroundBitmap)
            } catch (e: Throwable) {
                attempts++
                val msg = e.message.orEmpty().lowercase()
                val isDownloading = msg.contains("waiting for") ||
                        msg.contains("download") ||
                        msg.contains("optional module") ||
                        (e is MlKitException && e.errorCode == MlKitException.UNAVAILABLE)

                if (isDownloading && attempts < maxAttempts) {
                    delay(3000L) // Wait 3s for Google Play Services model download to complete
                } else {
                    return Result.failure(e)
                }
            }
        }

        return Result.failure(IllegalStateException("Timed out waiting for ML Kit Subject Segmentation model download."))
    }

    override suspend fun detectMultipleSubjects(inputBitmap: Bitmap): Result<List<DetectedSubject>> {
        // Fallback safely to stable single-subject segmentation to prevent C++ drishti native SIGBUS crashes
        val singleResult = processImage(inputBitmap)
        return singleResult.map { bitmap ->
            val bounds = Rect(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat())
            listOf(DetectedSubject(id = 0, bounds = bounds, bitmap = bitmap))
        }
    }
}
