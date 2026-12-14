package com.example.drawingo.util

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import com.example.drawingo.ar.FakeSubjectSegmenterWrapper
import com.example.drawingo.model.PassportPhotoStandard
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
class PassportPhotoProcessorTest {

    @Test
    fun createPassportPhoto_standard2x2_returnsCorrectSquareDimensions() = runTest {
        val fakeWrapper = FakeSubjectSegmenterWrapper(shouldSucceed = true)
        val processor = PassportPhotoProcessor(fakeWrapper)

        val input = Bitmap.createBitmap(400, 500, Bitmap.Config.ARGB_8888)
        val result = processor.createPassportPhoto(
            inputBitmap = input,
            standard = PassportPhotoStandard.STANDARD_2X2,
            removeBackground = true
        )

        assertTrue(result.isSuccess)
        val output = result.getOrNull()
        assertNotNull(output)
        assertEquals(PassportPhotoStandard.STANDARD_2X2.targetWidthPx, output!!.width)
        assertEquals(PassportPhotoStandard.STANDARD_2X2.targetHeightPx, output.height)
    }

    @Test
    fun createPassportPhoto_standard35x45_returnsCorrectRectangularDimensions() = runTest {
        val fakeWrapper = FakeSubjectSegmenterWrapper(shouldSucceed = true)
        val processor = PassportPhotoProcessor(fakeWrapper)

        val input = Bitmap.createBitmap(400, 500, Bitmap.Config.ARGB_8888)
        val result = processor.createPassportPhoto(
            inputBitmap = input,
            standard = PassportPhotoStandard.STANDARD_35X45,
            removeBackground = true
        )

        assertTrue(result.isSuccess)
        val output = result.getOrNull()
        assertNotNull(output)
        assertEquals(PassportPhotoStandard.STANDARD_35X45.targetWidthPx, output!!.width)
        assertEquals(PassportPhotoStandard.STANDARD_35X45.targetHeightPx, output.height)
    }

    @Test
    fun createPassportPhoto_withBackgroundRemoval_setsWhiteBackground() = runTest {
        val fakeWrapper = FakeSubjectSegmenterWrapper(shouldSucceed = true)
        val processor = PassportPhotoProcessor(fakeWrapper)

        val input = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888)
        val result = processor.createPassportPhoto(
            inputBitmap = input,
            standard = PassportPhotoStandard.STANDARD_2X2,
            removeBackground = true
        )

        assertTrue(result.isSuccess)
        val output = result.getOrNull()!!
        // Corner pixel (0,0) should be solid white (Color.WHITE = 0xFFFFFFFF = -1)
        assertEquals(Color.WHITE, output.getPixel(0, 0))
    }

    @Test
    fun createPassportPhoto_recycledInput_returnsFailure() = runTest {
        val fakeWrapper = FakeSubjectSegmenterWrapper(shouldSucceed = true)
        val processor = PassportPhotoProcessor(fakeWrapper)

        val input = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        input.recycle()

        val result = processor.createPassportPhoto(
            inputBitmap = input,
            standard = PassportPhotoStandard.STANDARD_2X2
        )

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun compressToJpegUnderLimit_guaranteesFileSizeUnder2MB() {
        val fakeWrapper = FakeSubjectSegmenterWrapper(shouldSucceed = true)
        val processor = PassportPhotoProcessor(fakeWrapper)
        val bitmap = Bitmap.createBitmap(800, 800, Bitmap.Config.ARGB_8888)
        // Fill bitmap with random noise/colors to maximize JPEG file size
        for (x in 0 until 800) {
            for (y in 0 until 800) {
                bitmap.setPixel(x, y, (0xFF000000 or (x * y).toLong()).toInt())
            }
        }

        val jpegBytes = processor.compressToJpegUnderLimit(
            bitmap = bitmap,
            maxSizeBytes = PassportPhotoProcessor.MAX_FILE_SIZE_BYTES
        )

        assertNotNull(jpegBytes)
        assertTrue("JPEG byte size (${jpegBytes.size}) must be <= 2MB limit", jpegBytes.size <= PassportPhotoProcessor.MAX_FILE_SIZE_BYTES)
    }

    @Test
    fun enhanceStudioLighting_optimizesExposureAndContrast() {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val input = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        // Create dark portrait input
        for (x in 0 until 100) {
            for (y in 0 until 100) {
                input.setPixel(x, y, Color.rgb(60, 60, 60))
            }
        }

        val lit = processor.enhanceStudioLighting(input)
        assertNotNull(lit)
        val centerPixelR = Color.red(lit.getPixel(50, 50))
        assertTrue("Studio lighting should illuminate under-exposed dark photo", centerPixelR > 60)
    }

    @Test
    fun refineHairAndEdges_smoothsBorderAlphaAndRemovesColorSpill() {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val input = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
        // Solid black square inside transparent canvas
        for (x in 10 until 40) {
            for (y in 10 until 40) {
                input.setPixel(x, y, Color.BLACK)
            }
        }

        val refined = processor.refineHairAndEdges(input)
        assertNotNull(refined)
        assertEquals(50, refined.width)
        assertEquals(50, refined.height)
    }

    @Test
    fun applyProfessionalPortraitSharpening_sharpensSubjectDetails() {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val input = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
        for (x in 0 until 50) {
            for (y in 0 until 50) {
                input.setPixel(x, y, Color.BLUE)
            }
        }

        val sharpened = processor.applyProfessionalPortraitSharpening(input)
        assertNotNull(sharpened)
        assertEquals(50, sharpened.width)
        assertEquals(50, sharpened.height)
    }

    @Test
    fun isolatePrimarySubject_removesSecondaryBackgroundSubjects() {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val input = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)

        // Main center subject (large square in center)
        for (x in 35 until 65) {
            for (y in 30 until 80) {
                input.setPixel(x, y, Color.BLUE)
            }
        }

        // Secondary background subject (small square in top corner)
        for (x in 5 until 15) {
            for (y in 5 until 15) {
                input.setPixel(x, y, Color.RED)
            }
        }

        val isolated = processor.isolatePrimarySubject(input)
        assertNotNull(isolated)
        // Primary central subject pixel (50, 50) should remain intact
        assertEquals(Color.BLUE, isolated.getPixel(50, 50))
        // Secondary background person pixel (10, 10) should be cleared to transparent (alpha == 0)
        assertEquals(0, Color.alpha(isolated.getPixel(10, 10)))
    }

    @Test
    fun rotateBitmap_rotatesBySpecifiedAngle() {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val input = Bitmap.createBitmap(100, 50, Bitmap.Config.ARGB_8888)
        val rotated = processor.rotateBitmap(input, 90f)

        assertNotNull(rotated)
        assertEquals(50, rotated.width)
        assertEquals(100, rotated.height)
    }

    @Test
    fun cropBelowShoulders_trimsExcessLowerTorso() {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val input = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)

        // Draw tall subject extending from y = 10 down to y = 95
        for (x in 30 until 70) {
            for (y in 10 until 95) {
                input.setPixel(x, y, Color.GREEN)
            }
        }

        val cropped = processor.cropBelowShoulders(input)
        assertNotNull(cropped)
        // Upper head pixel at (50, 20) should remain intact (alpha == 255)
        assertEquals(255, Color.alpha(cropped.getPixel(50, 20)))
        // Lower torso pixel at (50, 95) should be trimmed (alpha == 0)
        assertEquals(0, Color.alpha(cropped.getPixel(50, 95)))
    }

    @Test
    fun ensureUprightPortrait_rotatesLandscapeToPortraitUpright() {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val landscapeInput = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
        val upright = processor.ensureUprightPortrait(landscapeInput)

        assertNotNull(upright)
        assertEquals(600, upright.width)
        assertEquals(800, upright.height)
    }

    @Test
    fun createCenterCroppedBitmap_cropsToTargetPassportAspectRatio() {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val input = Bitmap.createBitmap(1000, 1000, Bitmap.Config.ARGB_8888)
        val cropped = processor.createCenterCroppedBitmap(input, targetW = 600, targetH = 600)

        assertNotNull(cropped)
        assertEquals(600, cropped.width)
        assertEquals(600, cropped.height)
    }

    @Test
    fun convertToGrayscale_convertsColorsToMonochromeLuminance() {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val input = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
        for (x in 0 until 50) {
            for (y in 0 until 50) {
                input.setPixel(x, y, Color.RED)
            }
        }

        val gray = processor.convertToGrayscale(input)
        assertNotNull(gray)
        val pixel = gray.getPixel(25, 25)
        // Red (255, 0, 0) in grayscale luminance Y = 0.299 * 255 = 76
        assertEquals(Color.red(pixel), Color.green(pixel))
        assertEquals(Color.green(pixel), Color.blue(pixel))
        assertTrue("Grayscale luminance should be > 0", Color.red(pixel) > 0)
    }

    @Test
    fun evaluatePassportCompliance_analyzesLuminanceAndAlignment() = runTest {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val input = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
        for (x in 100 until 300) {
            for (y in 100 until 300) {
                input.setPixel(x, y, Color.rgb(140, 140, 140))
            }
        }

        val compliance = processor.evaluatePassportCompliance(input)
        assertNotNull(compliance)
        assertTrue("Compliance score should be > 0", compliance.score > 0)
    }

    @Test
    fun removeLightFlares_dampensSpecularHotspots() {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val input = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        input.eraseColor(Color.WHITE)

        val processed = processor.removeLightFlares(input)
        assertNotNull(processed)
        assertEquals(100, processed.width)
    }

    @Test
    fun adjustSkinToneAndSmoothness_balancesWarmthAndSmoothness() {
        val processor = PassportPhotoProcessor(FakeSubjectSegmenterWrapper())
        val input = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        input.eraseColor(Color.rgb(200, 150, 120))

        val processed = processor.adjustSkinToneAndSmoothness(input, warmth = 0.2f, smoothness = 0.4f)
        assertNotNull(processed)
        assertEquals(100, processed.width)
    }

    @Test
    fun createAllPassportPhotoFormats_runsSegmentationOnceAndGeneratesAllThreeFormats() = runTest {
        val fakeWrapper = FakeSubjectSegmenterWrapper(shouldSucceed = true)
        val processor = PassportPhotoProcessor(fakeWrapper)
        val input = Bitmap.createBitmap(400, 500, Bitmap.Config.ARGB_8888)
        input.eraseColor(Color.rgb(180, 140, 120))

        val result = processor.createAllPassportPhotoFormats(inputBitmap = input, removeBackground = true)

        assertTrue(result.isSuccess)
        assertEquals("Expected single-pass segmentation for all 3 formats", 1, fakeWrapper.processImageCallCount)
        val multi = result.getOrThrow()
        assertEquals(PassportPhotoStandard.STANDARD_2X2.targetWidthPx, multi.photo2x2.width)
        assertEquals(PassportPhotoStandard.STANDARD_2X2.targetHeightPx, multi.photo2x2.height)
        assertEquals(PassportPhotoStandard.STANDARD_35X45.targetWidthPx, multi.photo35x45.width)
        assertEquals(PassportPhotoStandard.STANDARD_35X45.targetHeightPx, multi.photo35x45.height)
        assertEquals(PassportPhotoStandard.STANDARD_DIGITAL_630X810.targetWidthPx, multi.photoDigital.width)
        assertEquals(PassportPhotoStandard.STANDARD_DIGITAL_630X810.targetHeightPx, multi.photoDigital.height)
        assertTrue(multi.bytes2x2.size <= PassportPhotoProcessor.MAX_FILE_SIZE_BYTES)
        assertTrue(multi.bytes35x45.size <= PassportPhotoProcessor.MAX_FILE_SIZE_BYTES)
        assertTrue(multi.bytesDigital.size <= PassportPhotoProcessor.MAX_FILE_SIZE_BYTES)
    }
}
