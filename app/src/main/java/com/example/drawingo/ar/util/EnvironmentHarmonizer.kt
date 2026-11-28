package com.example.drawingo.ar.util

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ColorMatrix

/**
 * On-device AI Environmental Harmonizer.
 * Analyzes the live camera background environment (luminance, color temperature, and tint)
 * and generates a 4x5 [ColorMatrix] to dynamically relight and blend cutout stickers
 * into any new real-world scene so they look natural and grounded.
 */
object EnvironmentHarmonizer {

    /**
     * Samples [cameraFrame] to estimate ambient room brightness, temperature, and tint,
     * returning a 4x5 [ColorMatrix] that harmonizes cutout stickers with the background scene.
     */
    fun calculateHarmonizationMatrix(cameraFrame: Bitmap?): ColorMatrix {
        if (cameraFrame == null || cameraFrame.isRecycled || cameraFrame.width == 0 || cameraFrame.height == 0) {
            return ColorMatrix()
        }

        // Sample center 20x20 pixel grid from camera background to estimate scene lighting
        val sampleW = 20
        val sampleH = 20
        val scaled = Bitmap.createScaledBitmap(cameraFrame, sampleW, sampleH, true)

        var totalR = 0L
        var totalG = 0L
        var totalB = 0L
        val count = sampleW * sampleH

        for (x in 0 until sampleW) {
            for (y in 0 until sampleH) {
                val pixel = scaled.getPixel(x, y)
                totalR += (pixel shr 16) and 0xFF
                totalG += (pixel shr 8) and 0xFF
                totalB += pixel and 0xFF
            }
        }
        scaled.recycle()

        val avgR = (totalR / count).toFloat()
        val avgG = (totalG / count).toFloat()
        val avgB = (totalB / count).toFloat()

        // Average luminance (perceived environmental brightness)
        val luminance = (0.299f * avgR + 0.587f * avgG + 0.114f * avgB) / 255f

        // Brightness gain factor (targets comfortable midtone luminance ~0.55)
        val brightnessScale = (0.55f / luminance.coerceIn(0.2f, 0.9f)).coerceIn(0.75f, 1.25f)

        // Color temperature tint factors (normalize around average channel intensity)
        val avgChannel = (avgR + avgG + avgB) / 3f
        val rFactor = (avgR / avgChannel.coerceAtLeast(1f)).coerceIn(0.85f, 1.20f)
        val gFactor = (avgG / avgChannel.coerceAtLeast(1f)).coerceIn(0.85f, 1.20f)
        val bFactor = (avgB / avgChannel.coerceAtLeast(1f)).coerceIn(0.85f, 1.20f)

        // Construct 4x5 ColorMatrix scaling R, G, B channels by environmental tint and brightness
        val array = floatArrayOf(
            rFactor * brightnessScale, 0f, 0f, 0f, 0f,
            0f, gFactor * brightnessScale, 0f, 0f, 0f,
            0f, 0f, bFactor * brightnessScale, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )

        return ColorMatrix(array)
    }
}
