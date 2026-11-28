package com.example.drawingo.ar.util

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
class EnvironmentHarmonizerTest {

    @Test
    fun calculateHarmonizationMatrix_nullBitmap_returnsDefaultMatrix() {
        val matrix = EnvironmentHarmonizer.calculateHarmonizationMatrix(null)
        assertNotNull(matrix)
    }

    @Test
    fun calculateHarmonizationMatrix_validWarmBitmap_returnsHarmonizedMatrix() {
        val bitmap = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
        for (x in 0 until 50) {
            for (y in 0 until 50) {
                bitmap.setPixel(x, y, Color.rgb(220, 180, 100)) // Warm golden indoor light
            }
        }

        val matrix = EnvironmentHarmonizer.calculateHarmonizationMatrix(bitmap)
        assertNotNull(matrix)
        assertNotNull(matrix.values)
    }
}
