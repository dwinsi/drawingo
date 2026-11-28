package com.example.drawingo.ar

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
class DrawingoObjectProcessorTest {

    @Test
    fun processAndCrop_validBitmap_succeedsAndCropsMargins() = runTest {
        val fakeWrapper = FakeSubjectSegmenterWrapper(shouldSucceed = true)
        val processor = DrawingoObjectProcessor(fakeWrapper)

        val inputBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        val result = processor.processAndCrop(inputBitmap)

        assertTrue(result.isSuccess)
        val croppedBitmap = result.getOrNull()
        assertNotNull(croppedBitmap)

        // Fake wrapper creates a circle of radius 25 centered at (50, 50),
        // so non-transparent bounds span [25..75] -> trimmed width/height should be <= 51
        assertTrue(croppedBitmap!!.width < 100)
        assertTrue(croppedBitmap.height < 100)
    }

    @Test
    fun processAndCrop_recycledBitmap_returnsFailure() = runTest {
        val fakeWrapper = FakeSubjectSegmenterWrapper(shouldSucceed = true)
        val processor = DrawingoObjectProcessor(fakeWrapper)

        val inputBitmap = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
        inputBitmap.recycle()

        val result = processor.processAndCrop(inputBitmap)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun processAndCrop_segmenterFailure_returnsFailure() = runTest {
        val expectedError = IllegalStateException("ML Kit Model error")
        val fakeWrapper = FakeSubjectSegmenterWrapper(shouldSucceed = false, failureException = expectedError)
        val processor = DrawingoObjectProcessor(fakeWrapper)

        val inputBitmap = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
        val result = processor.processAndCrop(inputBitmap)

        assertTrue(result.isFailure)
        assertEquals(expectedError, result.exceptionOrNull())
    }

    @Test
    fun trimTransparentMargins_cropsTightlyAroundVisiblePixels() {
        val processor = DrawingoObjectProcessor(FakeSubjectSegmenterWrapper())

        // Create a 100x100 bitmap with a 20x20 solid square at (30, 40)
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        for (x in 30 until 50) {
            for (y in 40 until 60) {
                bitmap.setPixel(x, y, Color.BLUE)
            }
        }

        val trimmed = processor.trimTransparentMargins(bitmap)
        assertEquals(20, trimmed.width)
        assertEquals(20, trimmed.height)
    }

    @Test
    fun cropPolygonSelection_cropsInsidePolygonAndTrimsMargins() = runTest {
        val processor = DrawingoObjectProcessor(FakeSubjectSegmenterWrapper())

        // Create a 100x100 red bitmap
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        for (x in 0 until 100) {
            for (y in 0 until 100) {
                bitmap.setPixel(x, y, Color.RED)
            }
        }

        // Draw polygon selection around square [20, 20] to [50, 50]
        val polygon = listOf(
            androidx.compose.ui.geometry.Offset(20f, 20f),
            androidx.compose.ui.geometry.Offset(50f, 20f),
            androidx.compose.ui.geometry.Offset(50f, 50f),
            androidx.compose.ui.geometry.Offset(20f, 50f)
        )

        val cropped = processor.cropPolygonSelection(bitmap, polygon)

        assertNotNull(cropped)
        assertTrue("Cropped width should be > 0", cropped.width > 0)
        assertTrue("Cropped height should be > 0", cropped.height > 0)
    }

    @Test
    fun processSmartLassoCutout_cropsAndRefinesWithAi() = runTest {
        val fakeWrapper = FakeSubjectSegmenterWrapper(shouldSucceed = true)
        val processor = DrawingoObjectProcessor(fakeWrapper)

        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        for (x in 0 until 100) {
            for (y in 0 until 100) {
                bitmap.setPixel(x, y, Color.RED)
            }
        }

        val polygon = listOf(
            androidx.compose.ui.geometry.Offset(10f, 10f),
            androidx.compose.ui.geometry.Offset(80f, 10f),
            androidx.compose.ui.geometry.Offset(80f, 80f),
            androidx.compose.ui.geometry.Offset(10f, 80f)
        )

        val refined = processor.processSmartLassoCutout(bitmap, polygon)
        assertNotNull(refined)
        assertTrue("Refined width should be > 0", refined.width > 0)
        assertTrue("Refined height should be > 0", refined.height > 0)
    }

    @Test
    fun featherCutoutEdges_softensOuterBorderAlpha() {
        val processor = DrawingoObjectProcessor(FakeSubjectSegmenterWrapper())

        // Create a 50x50 solid red square on transparent background
        val bitmap = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
        for (x in 10 until 40) {
            for (y in 10 until 40) {
                bitmap.setPixel(x, y, Color.RED)
            }
        }

        val feathered = processor.featherCutoutEdges(bitmap, featherRadius = 4)
        assertNotNull(feathered)

        // Center pixel (25, 25) should remain fully opaque (255)
        assertEquals(255, Color.alpha(feathered.getPixel(25, 25)))

        // Outer border pixel (10, 10) should have softened alpha (< 255)
        val borderAlpha = Color.alpha(feathered.getPixel(10, 10))
        assertTrue("Border alpha should be softened (< 255)", borderAlpha < 255)
    }
}
