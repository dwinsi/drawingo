package com.example.drawingo.ar

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.geometry.Rect

/**
 * Fake implementation of [SubjectSegmenterWrapper] for local unit tests.
 * Allows simulating successful cutout extraction or controlled failures without ML Kit dependencies.
 */
class FakeSubjectSegmenterWrapper(
    private val shouldSucceed: Boolean = true,
    private val failureException: Throwable = IllegalStateException("Test segmentation failed")
) : SubjectSegmenterWrapper {

    var processImageCallCount: Int = 0
        private set

    override suspend fun processImage(inputBitmap: Bitmap): Result<Bitmap> {
        processImageCallCount++
        if (!shouldSucceed) {
            return Result.failure(failureException)
        }

        // Create a test cutout bitmap matching input dimensions with a solid subject center and transparent edges
        val cutout = Bitmap.createBitmap(
            inputBitmap.width,
            inputBitmap.height,
            Bitmap.Config.ARGB_8888
        )

        val centerX = inputBitmap.width / 2
        val centerY = inputBitmap.height / 2
        val radius = minOf(inputBitmap.width, inputBitmap.height) / 4

        for (x in 0 until inputBitmap.width) {
            for (y in 0 until inputBitmap.height) {
                val dx = x - centerX
                val dy = y - centerY
                if (dx * dx + dy * dy <= radius * radius) {
                    // Inside subject circle -> solid color
                    cutout.setPixel(x, y, Color.RED)
                } else {
                    // Outside subject -> fully transparent
                    cutout.setPixel(x, y, Color.TRANSPARENT)
                }
            }
        }

        return Result.success(cutout)
    }

    override suspend fun detectMultipleSubjects(inputBitmap: Bitmap): Result<List<DetectedSubject>> {
        if (!shouldSucceed) {
            return Result.failure(failureException)
        }

        val subject1 = DetectedSubject(
            id = 0,
            bounds = Rect(10f, 10f, 50f, 50f),
            bitmap = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888)
        )
        val subject2 = DetectedSubject(
            id = 1,
            bounds = Rect(60f, 60f, 90f, 90f),
            bitmap = Bitmap.createBitmap(30, 30, Bitmap.Config.ARGB_8888)
        )

        return Result.success(listOf(subject1, subject2))
    }
}
