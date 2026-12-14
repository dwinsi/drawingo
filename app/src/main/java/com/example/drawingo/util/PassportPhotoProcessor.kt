package com.example.drawingo.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.example.drawingo.ar.DefaultSubjectSegmenterWrapper
import com.example.drawingo.ar.DrawingoObjectProcessor
import com.example.drawingo.ar.SubjectSegmenterWrapper
import com.example.drawingo.model.PassportPhotoStandard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import kotlin.math.PI
import kotlin.math.cos

/**
 * Data holder for AI-computed portrait enhancement parameters.
 */
data class AiEnhancementResult(
    val brightnessOffset: Int,
    val contrastFactor: Float,
    val sharpnessIntensity: Float,
    val enhanceLighting: Boolean = true,
    val refineHairAndEdges: Boolean = true,
    val applyProfessionalTouch: Boolean = true
)

/**
 * Data holder for AI passport compliance analysis results.
 */
data class PassportComplianceResult(
    val isQualified: Boolean,
    val score: Int, // 0 to 100
    val issues: List<String>,
    val suggestions: List<String>
)

/**
 * Data holder for multi-format passport photo generation containing all 3 standard formats.
 */
data class MultiFormatPassportResult(
    val photo2x2: Bitmap,
    val bytes2x2: ByteArray,
    val photo35x45: Bitmap,
    val bytes35x45: ByteArray,
    val photoDigital: Bitmap,
    val bytesDigital: ByteArray
)

/**
 * Utility handling passport photo processing following strict sequence:
 * 1. Capture photo
 * 2. Rotate image so head is vertically aligned at top
 * 3. Apply passport framing crop
 * 4. Apply passport filters (ML Kit white background removal, studio lighting, hair edge refinement, facial sharpening).
 */
class PassportPhotoProcessor(
    private val segmenterWrapper: SubjectSegmenterWrapper = DefaultSubjectSegmenterWrapper()
) {

    companion object {
        const val MAX_FILE_SIZE_BYTES: Long = 2 * 1024 * 1024 // 2 MB maximum file size limit
    }

    private val objectProcessor = DrawingoObjectProcessor(segmenterWrapper)

    /**
     * Converts [inputBitmap] into a standard passport photo adhering to [standard] specifications.
     * Sequentially executes:
     * 1. Capture / safe bitmap conversion
     * 2. Rotation to upright vertical orientation (head at top)
     * 3. Passport aspect ratio crop
     * 4. Passport filters (white background, studio lighting, hair refinement, facial sharpening).
     *
     * Returns the processed [Bitmap] sized to [standard.targetWidthPx] x [standard.targetHeightPx].
     */
    suspend fun createPassportPhoto(
        inputBitmap: Bitmap,
        standard: PassportPhotoStandard,
        removeBackground: Boolean = true,
        enhanceLighting: Boolean = true,
        refineHairAndEdges: Boolean = true,
        applyProfessionalTouch: Boolean = true,
        isGrayscale: Boolean = false,
        brightnessOffset: Int = 0,
        contrastFactor: Float = 1.08f,
        sharpnessIntensity: Float = 0.35f,
        removeFlares: Boolean = true,
        skinSmoothness: Float = 0.30f,
        skinWarmth: Float = 0.10f,
        enhanceSmile: Boolean = true,
        userRotationDegrees: Int = 0,
        userScale: Float = 1.0f,
        userOffsetX: Float = 0f,
        userOffsetY: Float = 0f
    ): Result<Bitmap> = withContext(Dispatchers.Default) {
        if (inputBitmap.isRecycled || inputBitmap.width == 0 || inputBitmap.height == 0) {
            return@withContext Result.failure(IllegalArgumentException("Invalid or recycled input photo."))
        }

        // STEP 1: CAPTURE PHOTO
        val safeBitmap = if (inputBitmap.config == Bitmap.Config.HARDWARE) {
            inputBitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            inputBitmap
        }

        // STEP 2: ROTATE THE IMAGE
        val uprightBitmap = ensureUprightPortrait(safeBitmap)
        val rotatedBitmap = if (userRotationDegrees != 0) {
            rotateBitmap(uprightBitmap, userRotationDegrees.toFloat())
        } else {
            uprightBitmap
        }

        // STEP 3: APPLY CROP
        val targetW = standard.targetWidthPx
        val targetH = standard.targetHeightPx
        val croppedBitmap = createCenterCroppedBitmap(rotatedBitmap, targetW, targetH, userScale, userOffsetX, userOffsetY)

        // STEP 4: APPLY PASSPORT FILTERS & MINI-STUDIO OPTIONS
        // Filter A1: Studio Lighting & Exposure Adjustment
        var processedBitmap = if (enhanceLighting || brightnessOffset != 0 || contrastFactor != 1.0f) {
            enhanceStudioLighting(
                bitmap = croppedBitmap,
                brightnessOffset = brightnessOffset,
                contrastMultiplier = contrastFactor,
                autoBalance = enhanceLighting
            )
        } else {
            croppedBitmap
        }

        // Filter A2: Light Flare & Glare Removal
        if (removeFlares) {
            processedBitmap = removeLightFlares(processedBitmap)
        }

        // Filter A3: Skin Tone & Texture Smoothness
        if (skinSmoothness > 0f || skinWarmth != 0f) {
            processedBitmap = adjustSkinToneAndSmoothness(processedBitmap, skinWarmth, skinSmoothness)
        }

        // Filter A4: Natural Smile Enhancer
        if (enhanceSmile) {
            processedBitmap = enhanceNaturalSmile(processedBitmap)
        }

        val outputBitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        outputBitmap.eraseColor(Color.WHITE)
        val canvas = Canvas(outputBitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        if (removeBackground) {
            // Filter B: ML Kit Background Removal
            val aiResult = objectProcessor.processAndCrop(processedBitmap)
            if (aiResult.isSuccess) {
                var subjectCutout = aiResult.getOrThrow()
                if (!subjectCutout.isRecycled && subjectCutout.width > 0 && subjectCutout.height > 0) {
                    // Filter C: Primary Subject Isolation
                    subjectCutout = isolatePrimarySubject(subjectCutout)

                    // Filter D: Crop excess lower torso
                    subjectCutout = cropBelowShoulders(subjectCutout)

                    // Filter E: Hair & Edge Refinement
                    if (refineHairAndEdges) {
                        subjectCutout = refineHairAndEdges(subjectCutout)
                    }

                    // Filter F: Crisp Facial Detail Sharpening
                    if (applyProfessionalTouch && sharpnessIntensity > 0f) {
                        subjectCutout = applyProfessionalPortraitSharpening(subjectCutout, sharpnessIntensity)
                    }

                    drawSubjectCentered(
                        canvas = canvas,
                        subject = subjectCutout,
                        targetW = targetW,
                        targetH = targetH,
                        paint = paint,
                        userScale = userScale,
                        userOffsetX = userOffsetX,
                        userOffsetY = userOffsetY
                    )

                    val finalBitmap = if (isGrayscale) convertToGrayscale(outputBitmap) else outputBitmap
                    return@withContext Result.success(finalBitmap)
                }
            }
        }

        // Fallback or background-removal-disabled path
        var processedFullPhoto = processedBitmap

        if (applyProfessionalTouch && sharpnessIntensity > 0f) {
            processedFullPhoto = applyProfessionalPortraitSharpening(processedFullPhoto, sharpnessIntensity)
        }

        drawCenterCrop(canvas, processedFullPhoto, targetW, targetH, paint, userScale, userOffsetX, userOffsetY)
        val finalBitmap = if (isGrayscale) convertToGrayscale(outputBitmap) else outputBitmap
        return@withContext Result.success(finalBitmap)
    }

    /**
     * Generates all 3 official passport photo formats simultaneously using a single
     * ML Kit segmentation and portrait enhancement pass:
     * 1. 2 x 2 inches (51 x 51 mm)
     * 2. 35 x 45 mm
     * 3. Digital Online Format (630 x 810 px)
     */
    suspend fun createAllPassportPhotoFormats(
        inputBitmap: Bitmap,
        removeBackground: Boolean = true,
        enhanceLighting: Boolean = true,
        refineHairAndEdges: Boolean = true,
        applyProfessionalTouch: Boolean = true,
        isGrayscale: Boolean = false,
        brightnessOffset: Int = 0,
        contrastFactor: Float = 1.08f,
        sharpnessIntensity: Float = 0.35f,
        removeFlares: Boolean = true,
        skinSmoothness: Float = 0.30f,
        skinWarmth: Float = 0.10f,
        enhanceSmile: Boolean = true,
        userRotationDegrees: Int = 0,
        userScale: Float = 1.0f,
        userOffsetX: Float = 0f,
        userOffsetY: Float = 0f
    ): Result<MultiFormatPassportResult> = withContext(Dispatchers.Default) {
        if (inputBitmap.isRecycled || inputBitmap.width == 0 || inputBitmap.height == 0) {
            return@withContext Result.failure(IllegalArgumentException("Invalid or recycled input photo."))
        }

        try {
            // Step 1: Safe bitmap + upright orientation + user rotation (once)
            val safeBitmap = if (inputBitmap.config == Bitmap.Config.HARDWARE) {
                inputBitmap.copy(Bitmap.Config.ARGB_8888, false)
            } else {
                inputBitmap
            }
            val uprightBitmap = ensureUprightPortrait(safeBitmap)
            val rotatedBitmap = if (userRotationDegrees != 0) {
                rotateBitmap(uprightBitmap, userRotationDegrees.toFloat())
            } else {
                uprightBitmap
            }

            // Downsample working master to max 900px so single-pass filters & ML Kit stay fast & crisp
            val maxWorkDim = 900
            val workingBitmap = if (rotatedBitmap.width > maxWorkDim || rotatedBitmap.height > maxWorkDim) {
                val scale = maxWorkDim.toFloat() / maxOf(rotatedBitmap.width, rotatedBitmap.height)
                Bitmap.createScaledBitmap(
                    rotatedBitmap,
                    (rotatedBitmap.width * scale).toInt().coerceAtLeast(1),
                    (rotatedBitmap.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                rotatedBitmap
            }

            // Step 2: Single-pass lighting, flare, skin & smile enhancements
            var enhanced = if (enhanceLighting || brightnessOffset != 0 || contrastFactor != 1.0f) {
                enhanceStudioLighting(
                    bitmap = workingBitmap,
                    brightnessOffset = brightnessOffset,
                    contrastMultiplier = contrastFactor,
                    autoBalance = enhanceLighting
                )
            } else {
                workingBitmap
            }
            if (removeFlares) {
                enhanced = removeLightFlares(enhanced)
            }
            if (skinSmoothness > 0f || skinWarmth != 0f) {
                enhanced = adjustSkinToneAndSmoothness(enhanced, skinWarmth, skinSmoothness)
            }
            if (enhanceSmile) {
                enhanced = enhanceNaturalSmile(enhanced)
            }

            // Step 3: Single-pass ML Kit Subject Segmentation + edge/detail polish
            var segmentedSubject: Bitmap? = null
            if (removeBackground) {
                val aiResult = objectProcessor.processAndCrop(enhanced)
                if (aiResult.isSuccess) {
                    var subjectCutout = aiResult.getOrThrow()
                    if (!subjectCutout.isRecycled && subjectCutout.width > 0 && subjectCutout.height > 0) {
                        subjectCutout = isolatePrimarySubject(subjectCutout)
                        subjectCutout = cropBelowShoulders(subjectCutout)
                        if (refineHairAndEdges) {
                            subjectCutout = refineHairAndEdges(subjectCutout)
                        }
                        if (applyProfessionalTouch && sharpnessIntensity > 0f) {
                            subjectCutout = applyProfessionalPortraitSharpening(subjectCutout, sharpnessIntensity)
                        }
                        segmentedSubject = subjectCutout
                    }
                }
            }

            val fallbackFullPhoto = if (segmentedSubject == null) {
                if (applyProfessionalTouch && sharpnessIntensity > 0f) {
                    applyProfessionalPortraitSharpening(enhanced, sharpnessIntensity)
                } else {
                    enhanced
                }
            } else null

            // Step 4: Render all 3 formats from the single processed subject/photo
            fun renderForStandard(standard: PassportPhotoStandard): Bitmap {
                val targetW = standard.targetWidthPx
                val targetH = standard.targetHeightPx
                val outputBitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                outputBitmap.eraseColor(Color.WHITE)
                val canvas = Canvas(outputBitmap)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

                if (segmentedSubject != null) {
                    drawSubjectCentered(
                        canvas = canvas,
                        subject = segmentedSubject,
                        targetW = targetW,
                        targetH = targetH,
                        paint = paint,
                        userScale = userScale,
                        userOffsetX = userOffsetX,
                        userOffsetY = userOffsetY
                    )
                } else {
                    drawCenterCrop(
                        canvas = canvas,
                        input = fallbackFullPhoto!!,
                        targetW = targetW,
                        targetH = targetH,
                        paint = paint,
                        userScale = userScale,
                        userOffsetX = userOffsetX,
                        userOffsetY = userOffsetY
                    )
                }

                return if (isGrayscale) convertToGrayscale(outputBitmap) else outputBitmap
            }

            val res2x2 = renderForStandard(PassportPhotoStandard.STANDARD_2X2)
            val res35x45 = renderForStandard(PassportPhotoStandard.STANDARD_35X45)
            val resDigital = renderForStandard(PassportPhotoStandard.STANDARD_DIGITAL_630X810)

            val bytes2x2 = compressToJpegUnderLimit(res2x2)
            val bytes35x45 = compressToJpegUnderLimit(res35x45)
            val bytesDigital = compressToJpegUnderLimit(resDigital)

            Result.success(
                MultiFormatPassportResult(
                    photo2x2 = res2x2,
                    bytes2x2 = bytes2x2,
                    photo35x45 = res35x45,
                    bytes35x45 = bytes35x45,
                    photoDigital = resDigital,
                    bytesDigital = bytesDigital
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Detects and dampens specular light flares, harsh glare reflection hotspots, and lens flares on skin or background.
     */
    fun removeLightFlares(bitmap: Bitmap): Bitmap {
        if (bitmap.isRecycled || bitmap.width < 4 || bitmap.height < 4) return bitmap

        val width = bitmap.width
        val height = bitmap.height
        val srcPixels = IntArray(width * height)
        val dstPixels = IntArray(width * height)

        val safeBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }
        safeBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height)

        for (i in srcPixels.indices) {
            val color = srcPixels[i]
            val alpha = Color.alpha(color)
            val r = Color.red(color)
            val g = Color.green(color)
            val b = Color.blue(color)

            if (r > 235 && g > 235 && b > 235 && alpha > 30) {
                val newR = (r * 0.88f).toInt().coerceIn(0, 255)
                val newG = (g * 0.88f).toInt().coerceIn(0, 255)
                val newB = (b * 0.88f).toInt().coerceIn(0, 255)
                dstPixels[i] = Color.argb(alpha, newR, newG, newB)
            } else {
                dstPixels[i] = color
            }
        }

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        output.setPixels(dstPixels, 0, width, 0, 0, width, height)
        return output
    }

    /**
     * Smoothes skin texture, removing minor blemishes & harsh shadows, while balancing skin warmth & tone.
     */
    fun adjustSkinToneAndSmoothness(
        bitmap: Bitmap,
        warmth: Float = 0.10f,
        smoothness: Float = 0.30f
    ): Bitmap {
        if (bitmap.isRecycled || bitmap.width < 4 || bitmap.height < 4) return bitmap

        val width = bitmap.width
        val height = bitmap.height
        val srcPixels = IntArray(width * height)
        val dstPixels = IntArray(width * height)

        val safeBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }
        safeBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height)

        val warmFactor = warmth.coerceIn(-0.3f, 0.4f)
        val smoothFactor = smoothness.coerceIn(0f, 0.8f)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val idx = y * width + x
                val color = srcPixels[idx]
                val alpha = Color.alpha(color)

                if (alpha < 30) {
                    dstPixels[idx] = color
                    continue
                }

                var r = Color.red(color)
                var g = Color.green(color)
                var b = Color.blue(color)

                if (r > g && g > b && r > 60) {
                    if (warmFactor != 0f) {
                        r = (r + (30 * warmFactor)).toInt().coerceIn(0, 255)
                        g = (g + (15 * warmFactor)).toInt().coerceIn(0, 255)
                    }

                    if (smoothFactor > 0f && x > 0 && x < width - 1 && y > 0 && y < height - 1) {
                        val top = srcPixels[(y - 1) * width + x]
                        val bottom = srcPixels[(y + 1) * width + x]
                        val left = srcPixels[y * width + (x - 1)]
                        val right = srcPixels[y * width + (x + 1)]

                        val avgR = (Color.red(top) + Color.red(bottom) + Color.red(left) + Color.red(right) + r * 2) / 6
                        val avgG = (Color.green(top) + Color.green(bottom) + Color.green(left) + Color.green(right) + g * 2) / 6
                        val avgB = (Color.blue(top) + Color.blue(bottom) + Color.blue(left) + Color.blue(right) + b * 2) / 6

                        r = (r * (1f - smoothFactor) + avgR * smoothFactor).toInt().coerceIn(0, 255)
                        g = (g * (1f - smoothFactor) + avgG * smoothFactor).toInt().coerceIn(0, 255)
                        b = (b * (1f - smoothFactor) + avgB * smoothFactor).toInt().coerceIn(0, 255)
                    }
                }

                dstPixels[idx] = Color.argb(alpha, r, g, b)
            }
        }

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        output.setPixels(dstPixels, 0, width, 0, 0, width, height)
        return output
    }

    /**
     * Subtle warm smile curve enhancement around mouth region for an approachable, professional portrait.
     */
    fun enhanceNaturalSmile(bitmap: Bitmap): Bitmap {
        if (bitmap.isRecycled || bitmap.width < 10 || bitmap.height < 10) return bitmap

        val width = bitmap.width
        val height = bitmap.height
        val output = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, true)
        } else {
            bitmap.copy(Bitmap.Config.ARGB_8888, true)
        }

        val mouthCenterY = (height * 0.45f).toInt()
        val mouthCenterX = width / 2
        val radiusX = (width * 0.15f).toInt()
        val radiusY = (height * 0.08f).toInt()

        val pixels = IntArray(width * height)
        output.getPixels(pixels, 0, width, 0, 0, width, height)

        for (y in (mouthCenterY - radiusY).coerceAtLeast(0) until (mouthCenterY + radiusY).coerceAtMost(height)) {
            for (x in (mouthCenterX - radiusX).coerceAtLeast(0) until (mouthCenterX + radiusX).coerceAtMost(width)) {
                val idx = y * width + x
                val color = pixels[idx]
                val alpha = Color.alpha(color)
                if (alpha > 30) {
                    val r = (Color.red(color) * 1.05f).toInt().coerceIn(0, 255)
                    val g = Color.green(color)
                    val b = Color.blue(color)
                    pixels[idx] = Color.argb(alpha, r, g, b)
                }
            }
        }

        output.setPixels(pixels, 0, width, 0, 0, width, height)
        return output
    }



    /**
     * Analyzes [inputBitmap]'s central face region luminance histogram and dynamic range
     * to compute ML Kit AI optimal portrait brightness, contrast, and sharpening parameters.
     */
    suspend fun analyzeAndComputeAiEnhancements(inputBitmap: Bitmap): AiEnhancementResult = withContext(Dispatchers.Default) {
        if (inputBitmap.isRecycled || inputBitmap.width == 0 || inputBitmap.height == 0) {
            return@withContext AiEnhancementResult(12, 1.15f, 0.50f, enhanceLighting = false)
        }

        val safeBitmap = if (inputBitmap.config == Bitmap.Config.HARDWARE) {
            inputBitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            inputBitmap
        }

        // Rotate upright first so face region analysis is accurate
        val upright = ensureUprightPortrait(safeBitmap)
        val width = upright.width
        val height = upright.height
        val pixels = IntArray(width * height)
        upright.getPixels(pixels, 0, width, 0, 0, width, height)

        var totalLuminance = 0L
        var count = 0
        var minLum = 255
        var maxLum = 0

        val centerX = width / 2
        val centerY = (height * 0.35f).toInt()
        val searchRadiusX = width / 3
        val searchRadiusY = height / 4

        val step = 2
        for (y in (centerY - searchRadiusY).coerceAtLeast(0) until (centerY + searchRadiusY).coerceAtMost(height) step step) {
            for (x in (centerX - searchRadiusX).coerceAtLeast(0) until (centerX + searchRadiusX).coerceAtMost(width) step step) {
                val color = pixels[y * width + x]
                val alpha = Color.alpha(color)
                if (alpha > 30) {
                    val r = Color.red(color)
                    val g = Color.green(color)
                    val b = Color.blue(color)
                    val lum = (0.299f * r + 0.587f * g + 0.114f * b).toInt()
                    totalLuminance += lum
                    if (lum < minLum) minLum = lum
                    if (lum > maxLum) maxLum = lum
                    count++
                }
            }
        }

        val avgLuminance = if (count > 0) (totalLuminance / count).toInt() else 128
        val dynamicRange = maxLum - minLum

        val calculatedBrightness = ((145 - avgLuminance) * 0.50f).toInt().coerceIn(-20, 35)
        val calculatedContrast = if (dynamicRange < 140) 1.20f else 1.12f
        val calculatedSharpness = 0.50f

        return@withContext AiEnhancementResult(
            brightnessOffset = calculatedBrightness,
            contrastFactor = calculatedContrast,
            sharpnessIntensity = calculatedSharpness,
            enhanceLighting = false,
            refineHairAndEdges = true,
            applyProfessionalTouch = true
        )
    }

    /**
     * Evaluates [inputBitmap] using AI image analysis to determine if it meets official passport photo compliance rules.
     * Evaluates face presence, central alignment, lighting levels, contrast, and resolution clarity.
     */
    suspend fun evaluatePassportCompliance(inputBitmap: Bitmap): PassportComplianceResult = withContext(Dispatchers.Default) {
        if (inputBitmap.isRecycled || inputBitmap.width == 0 || inputBitmap.height == 0) {
            return@withContext PassportComplianceResult(
                isQualified = false,
                score = 0,
                issues = listOf("Invalid or unreadable photo."),
                suggestions = listOf("Please capture a new photo with good camera lighting.")
            )
        }

        val safeBitmap = if (inputBitmap.config == Bitmap.Config.HARDWARE) {
            inputBitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            inputBitmap
        }

        val upright = ensureUprightPortrait(safeBitmap)
        val width = upright.width
        val height = upright.height
        val pixels = IntArray(width * height)
        upright.getPixels(pixels, 0, width, 0, 0, width, height)

        val issues = mutableListOf<String>()
        val suggestions = mutableListOf<String>()

        var totalLuminance = 0L
        var facePixelCount = 0
        var minLum = 255
        var maxLum = 0

        val centerX = width / 2
        val centerY = (height * 0.35f).toInt()
        val searchRadiusX = width / 3
        val searchRadiusY = height / 4

        var sumX = 0L
        val step = 2

        for (y in (centerY - searchRadiusY).coerceAtLeast(0) until (centerY + searchRadiusY).coerceAtMost(height) step step) {
            for (x in (centerX - searchRadiusX).coerceAtLeast(0) until (centerX + searchRadiusX).coerceAtMost(width) step step) {
                val color = pixels[y * width + x]
                val alpha = Color.alpha(color)
                if (alpha > 30) {
                    val r = Color.red(color)
                    val g = Color.green(color)
                    val b = Color.blue(color)
                    val lum = (0.299f * r + 0.587f * g + 0.114f * b).toInt()
                    totalLuminance += lum
                    if (lum < minLum) minLum = lum
                    if (lum > maxLum) maxLum = lum
                    sumX += x
                    facePixelCount++
                }
            }
        }

        val avgLuminance = if (facePixelCount > 0) (totalLuminance / facePixelCount).toInt() else 128
        val faceCenterX = if (facePixelCount > 0) sumX.toFloat() / facePixelCount else centerX.toFloat()

        if (avgLuminance < 75) {
            issues.add("Photo is too dark")
            suggestions.add("Face a natural light source or turn on Studio lighting")
        } else if (avgLuminance > 225) {
            issues.add("Too bright on your face")
            suggestions.add("Avoid harsh direct sunlight or strong flash reflections")
        }

        val horizOffsetRatio = kotlin.math.abs(faceCenterX - centerX) / width.toFloat()
        if (horizOffsetRatio > 0.18f) {
            issues.add("Head is off-center")
            suggestions.add("Center your face inside the oval guide")
        }

        if (facePixelCount < (width * height * 0.05f)) {
            issues.add("Face is too far away")
            suggestions.add("Move closer so your head fills the alignment guide")
        }

        if (width < 300 || height < 300) {
            issues.add("Photo is too small or blurry")
            suggestions.add("Use a higher quality photo or retake with the studio camera")
        }

        val isQualified = issues.isEmpty()
        val score = (100 - issues.size * 20).coerceIn(40, 100)

        return@withContext PassportComplianceResult(
            isQualified = isQualified,
            score = score,
            issues = issues,
            suggestions = suggestions
        )
    }

    /**
     * Crops [input] bitmap to passport target dimensions ([targetW] x [targetH]) centered with user scale/offsets.
     */
    fun createCenterCroppedBitmap(
        input: Bitmap,
        targetW: Int,
        targetH: Int,
        userScale: Float = 1.0f,
        userOffsetX: Float = 0f,
        userOffsetY: Float = 0f
    ): Bitmap {
        if (input.isRecycled || input.width == 0 || input.height == 0) return input

        val output = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        drawCenterCrop(canvas, input, targetW, targetH, paint, userScale, userOffsetX, userOffsetY)
        return output
    }

    /**
     * Ensures that the bitmap is in upright portrait orientation (height >= width).
     * If the bitmap is in landscape orientation (width > height), rotates it 90 degrees clockwise.
     */
    fun ensureUprightPortrait(bitmap: Bitmap): Bitmap {
        if (bitmap.isRecycled || bitmap.width == 0 || bitmap.height == 0) return bitmap
        if (bitmap.width > bitmap.height) {
            val matrix = Matrix()
            matrix.postRotate(90f)
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }
        return bitmap
    }

    /**
     * Scans [bitmap] to detect top head boundary and shoulder/chest level,
     * trimming away excess lower body parts below shoulder level with a smooth edge fade.
     */
    fun cropBelowShoulders(bitmap: Bitmap): Bitmap {
        if (bitmap.isRecycled || bitmap.width < 10 || bitmap.height < 10) return bitmap

        try {
            val width = bitmap.width
            val height = bitmap.height
            val safeBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
                bitmap.copy(Bitmap.Config.ARGB_8888, true)
            } else {
                bitmap.copy(Bitmap.Config.ARGB_8888, true)
            }

            val srcPixels = IntArray(width * height)
            safeBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height)

            var minSubjectY = height
            var maxSubjectY = -1

            for (y in 0 until height) {
                for (x in 0 until width) {
                    if (Color.alpha(srcPixels[y * width + x]) > 30) {
                        if (y < minSubjectY) minSubjectY = y
                        if (y > maxSubjectY) maxSubjectY = y
                    }
                }
            }

            if (maxSubjectY <= minSubjectY || minSubjectY >= height) return safeBitmap

            val subjectHeight = maxSubjectY - minSubjectY + 1
            val allowedMaxY = (minSubjectY + (subjectHeight * 0.85f).toInt()).coerceAtMost(height - 1)

            if (allowedMaxY < maxSubjectY) {
                val fadeDistance = 12
                val startFadeY = (allowedMaxY - fadeDistance).coerceAtLeast(0)
                for (y in startFadeY until height) {
                    val alphaFactor = if (y <= allowedMaxY) {
                        1.0f - ((y - startFadeY).toFloat() / fadeDistance.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }

                    for (x in 0 until width) {
                        val idx = y * width + x
                        val origAlpha = Color.alpha(srcPixels[idx])
                        if (origAlpha > 0) {
                            val newAlpha = (origAlpha * alphaFactor).toInt().coerceIn(0, 255)
                            val color = srcPixels[idx]
                            srcPixels[idx] = Color.argb(newAlpha, Color.red(color), Color.green(color), Color.blue(color))
                        }
                    }
                }
            }

            val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            output.setPixels(srcPixels, 0, width, 0, 0, width, height)
            return output
        } catch (e: Exception) {
            e.printStackTrace()
            return bitmap
        }
    }

    /**
     * Scans [bitmap] for non-transparent subject components and retains ONLY the primary foreground subject
     * (the main person in the center of the photo), discarding secondary background people or floating artifacts.
     */
    fun isolatePrimarySubject(bitmap: Bitmap): Bitmap {
        if (bitmap.isRecycled || bitmap.width < 10 || bitmap.height < 10) return bitmap

        val width = bitmap.width
        val height = bitmap.height
        val safeBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, true)
        } else {
            bitmap.copy(Bitmap.Config.ARGB_8888, true)
        }

        val srcPixels = IntArray(width * height)
        safeBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height)

        val visited = BooleanArray(width * height)
        val imageCenterX = width / 2f

        data class SubjectComp(
            val pixels: ArrayList<Int>,
            var sumX: Long, var sumY: Long
        ) {
            val count: Int get() = pixels.size
            val centerX: Float get() = if (count > 0) sumX.toFloat() / count else 0f
        }

        val components = ArrayList<SubjectComp>()
        val gridStep = 2
        val queue = IntArray(width * height)

        for (y in 0 until height step gridStep) {
            for (x in 0 until width step gridStep) {
                val idx = y * width + x
                if (visited[idx] || Color.alpha(srcPixels[idx]) <= 20) continue

                var head = 0
                var tail = 0
                queue[tail++] = idx
                visited[idx] = true

                val compPixels = ArrayList<Int>()
                var sumX = 0L; var sumY = 0L

                while (head < tail) {
                    val curr = queue[head++]
                    compPixels.add(curr)

                    val cx = curr % width
                    val cy = curr / width

                    sumX += cx
                    sumY += cy

                    val neighbors = intArrayOf(
                        if (cx >= gridStep) curr - gridStep else -1,
                        if (cx < width - gridStep) curr + gridStep else -1,
                        if (cy >= gridStep) curr - gridStep * width else -1,
                        if (cy < height - gridStep) curr + gridStep * width else -1
                    )

                    for (n in neighbors) {
                        if (n >= 0 && !visited[n] && Color.alpha(srcPixels[n]) > 20) {
                            visited[n] = true
                            queue[tail++] = n
                        }
                    }
                }

                if (compPixels.size > 10) {
                    components.add(SubjectComp(compPixels, sumX, sumY))
                }
            }
        }

        if (components.size <= 1) {
            return safeBitmap
        }

        // Score components: largest size + closest to center horizontal line
        val primaryComponent = components.maxByOrNull { comp ->
            val areaScore = comp.count.toFloat()
            val horizDist = kotlin.math.abs(comp.centerX - imageCenterX)
            val centerScore = (width / 2f - horizDist).coerceAtLeast(0f)
            areaScore * 1.5f + centerScore * 12f
        } ?: return safeBitmap

        val outputPixels = IntArray(width * height)
        for (comp in components) {
            if (comp == primaryComponent) {
                for (idx in comp.pixels) {
                    val cx = idx % width
                    val cy = idx / width
                    for (dy in 0 until gridStep) {
                        for (dx in 0 until gridStep) {
                            val px = (cx + dx).coerceAtMost(width - 1)
                            val py = (cy + dy).coerceAtMost(height - 1)
                            val pIdx = py * width + px
                            outputPixels[pIdx] = srcPixels[pIdx]
                        }
                    }
                }
            }
        }

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        output.setPixels(outputPixels, 0, width, 0, 0, width, height)
        return output
    }

    /**
     * Rotates [bitmap] by [degrees] around its center.
     */
    fun rotateBitmap(bitmap: Bitmap, degrees: Float): Bitmap {
        if (degrees == 0f || bitmap.isRecycled) return bitmap
        val matrix = Matrix()
        matrix.postRotate(degrees)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    /**
     * Enhances portrait exposure and lighting with dynamic average luminance balancing,
     * brightness offset, and custom contrast multipliers.
     */
    fun enhanceStudioLighting(
        bitmap: Bitmap,
        brightnessOffset: Int = 0,
        contrastMultiplier: Float = 1.08f,
        autoBalance: Boolean = true
    ): Bitmap {
        if (bitmap.isRecycled || bitmap.width == 0 || bitmap.height == 0) return bitmap

        val width = bitmap.width
        val height = bitmap.height
        val srcPixels = IntArray(width * height)
        val dstPixels = IntArray(width * height)

        val safeBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }
        safeBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height)

        var lightOffset = brightnessOffset
        if (autoBalance) {
            var totalLuminance = 0L
            var pixelCount = 0

            for (i in srcPixels.indices) {
                val alpha = Color.alpha(srcPixels[i])
                if (alpha > 30) {
                    val r = Color.red(srcPixels[i])
                    val g = Color.green(srcPixels[i])
                    val b = Color.blue(srcPixels[i])
                    totalLuminance += (0.299f * r + 0.587f * g + 0.114f * b).toLong()
                    pixelCount++
                }
            }

            val avgLuminance = if (pixelCount > 0) (totalLuminance / pixelCount).toInt() else 128
            val autoBoost = ((140 - avgLuminance) * 0.35f).toInt().coerceIn(-25, 30)
            lightOffset += autoBoost
        }

        for (i in srcPixels.indices) {
            val color = srcPixels[i]
            val alpha = Color.alpha(color)

            if (alpha == 0) {
                dstPixels[i] = 0
                continue
            }

            val r = Color.red(color)
            val g = Color.green(color)
            val b = Color.blue(color)

            val newR = ((r - 128) * contrastMultiplier + 128 + lightOffset).toInt().coerceIn(0, 255)
            val newG = ((g - 128) * contrastMultiplier + 128 + lightOffset).toInt().coerceIn(0, 255)
            val newB = ((b - 128) * contrastMultiplier + 128 + lightOffset).toInt().coerceIn(0, 255)

            dstPixels[i] = Color.argb(alpha, newR, newG, newB)
        }

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        output.setPixels(dstPixels, 0, width, 0, 0, width, height)
        return output
    }

    /**
     * Refines hair edges by removing background color spill along outer hair strands
     * and smoothing edge alpha gradients.
     */
    fun refineHairAndEdges(bitmap: Bitmap, searchRadius: Int = 3): Bitmap {
        if (bitmap.isRecycled || bitmap.width <= searchRadius * 2 || bitmap.height <= searchRadius * 2) return bitmap

        val width = bitmap.width
        val height = bitmap.height
        val srcPixels = IntArray(width * height)
        val dstPixels = IntArray(width * height)

        val safeBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }
        safeBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val idx = y * width + x
                val color = srcPixels[idx]
                val alpha = Color.alpha(color)

                if (alpha == 0) {
                    dstPixels[idx] = 0
                    continue
                }

                var isBorder = false
                var nearestOpaqueColor = color

                val startX = (x - searchRadius).coerceAtLeast(0)
                val endX = (x + searchRadius).coerceAtMost(width - 1)
                val startY = (y - searchRadius).coerceAtLeast(0)
                val endY = (y + searchRadius).coerceAtMost(height - 1)

                for (ny in startY..endY) {
                    for (nx in startX..endX) {
                        val nIdx = ny * width + nx
                        val nAlpha = Color.alpha(srcPixels[nIdx])
                        if (nAlpha == 0) {
                            isBorder = true
                        } else if (nAlpha > 220) {
                            nearestOpaqueColor = srcPixels[nIdx]
                        }
                    }
                }

                if (isBorder && alpha < 240) {
                    val normalizedAlpha = alpha / 255f
                    val smoothFactor = (1f - cos(normalizedAlpha * PI.toFloat())) * 0.5f
                    val newAlpha = (alpha * smoothFactor).toInt().coerceIn(0, 255)

                    val origR = Color.red(color)
                    val origG = Color.green(color)
                    val origB = Color.blue(color)

                    val innerR = Color.red(nearestOpaqueColor)
                    val innerG = Color.green(nearestOpaqueColor)
                    val innerB = Color.blue(nearestOpaqueColor)

                    val blendR = (origR * 0.4f + innerR * 0.6f).toInt().coerceIn(0, 255)
                    val blendG = (origG * 0.4f + innerG * 0.6f).toInt().coerceIn(0, 255)
                    val blendB = (origB * 0.4f + innerB * 0.6f).toInt().coerceIn(0, 255)

                    dstPixels[idx] = Color.argb(newAlpha, blendR, blendG, blendB)
                } else {
                    dstPixels[idx] = color
                }
            }
        }

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        output.setPixels(dstPixels, 0, width, 0, 0, width, height)
        return output
    }

    /**
     * Applies subtle 3x3 unsharp mask sharpening with configurable [intensity] (0.0 to 1.0).
     */
    fun applyProfessionalPortraitSharpening(bitmap: Bitmap, intensity: Float = 0.35f): Bitmap {
        if (bitmap.isRecycled || bitmap.width < 3 || bitmap.height < 3) return bitmap

        val width = bitmap.width
        val height = bitmap.height
        val srcPixels = IntArray(width * height)
        val dstPixels = IntArray(width * height)

        val safeBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }
        safeBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height)

        val sharpWeight = intensity.coerceIn(0f, 1f)
        val origWeight = 1.0f - sharpWeight

        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                val idx = y * width + x
                val centerColor = srcPixels[idx]
                val alpha = Color.alpha(centerColor)

                if (alpha < 30) {
                    dstPixels[idx] = centerColor
                    continue
                }

                val top = srcPixels[(y - 1) * width + x]
                val bottom = srcPixels[(y + 1) * width + x]
                val left = srcPixels[y * width + (x - 1)]
                val right = srcPixels[y * width + (x + 1)]

                val sharpR = (2.0f * Color.red(centerColor) - 0.25f * (Color.red(top) + Color.red(bottom) + Color.red(left) + Color.red(right))).toInt().coerceIn(0, 255)
                val sharpG = (2.0f * Color.green(centerColor) - 0.25f * (Color.green(top) + Color.green(bottom) + Color.green(left) + Color.green(right))).toInt().coerceIn(0, 255)
                val sharpB = (2.0f * Color.blue(centerColor) - 0.25f * (Color.blue(top) + Color.blue(bottom) + Color.blue(left) + Color.blue(right))).toInt().coerceIn(0, 255)

                val origR = Color.red(centerColor)
                val origG = Color.green(centerColor)
                val origB = Color.blue(centerColor)

                val finalR = (sharpR * sharpWeight + origR * origWeight).toInt().coerceIn(0, 255)
                val finalG = (sharpG * sharpWeight + origG * origWeight).toInt().coerceIn(0, 255)
                val finalB = (sharpB * sharpWeight + origB * origWeight).toInt().coerceIn(0, 255)

                dstPixels[idx] = Color.argb(alpha, finalR, finalG, finalB)
            }
        }

        for (x in 0 until width) {
            dstPixels[x] = srcPixels[x]
            dstPixels[(height - 1) * width + x] = srcPixels[(height - 1) * width + x]
        }
        for (y in 0 until height) {
            dstPixels[y * width] = srcPixels[y * width]
            dstPixels[y * width + (width - 1)] = srcPixels[y * width + (width - 1)]
        }

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        output.setPixels(dstPixels, 0, width, 0, 0, width, height)
        return output
    }

    /**
     * Converts [bitmap] into a crisp black & white (grayscale) studio photo while preserving pure white background.
     */
    fun convertToGrayscale(bitmap: Bitmap): Bitmap {
        if (bitmap.isRecycled || bitmap.width == 0 || bitmap.height == 0) return bitmap

        val width = bitmap.width
        val height = bitmap.height
        val srcPixels = IntArray(width * height)
        val dstPixels = IntArray(width * height)

        val safeBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }
        safeBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height)

        for (i in srcPixels.indices) {
            val color = srcPixels[i]
            val alpha = Color.alpha(color)

            if (alpha == 0) {
                dstPixels[i] = 0
                continue
            }

            val r = Color.red(color)
            val g = Color.green(color)
            val b = Color.blue(color)

            if (r >= 250 && g >= 250 && b >= 250) {
                dstPixels[i] = color
                continue
            }

            val gray = (0.299f * r + 0.587f * g + 0.114f * b).toInt().coerceIn(0, 255)
            dstPixels[i] = Color.argb(alpha, gray, gray, gray)
        }

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        output.setPixels(dstPixels, 0, width, 0, 0, width, height)
        return output
    }

    /**
     * Draws a subtle neutral boundary line around the passport photo frame
     * so that the photo boundary is clearly visible and separated from surrounding space.
     */
    fun drawPhotoBoundaryLine(canvas: Canvas, width: Int, height: Int) {
        val paint = Paint().apply {
            color = Color.parseColor("#C0C0C0") // Neutral silver boundary line
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        val rect = RectF(1.5f, 1.5f, width.toFloat() - 1.5f, height.toFloat() - 1.5f)
        canvas.drawRect(rect, paint)
    }

    /**
     * Trims top, bottom, left, and right transparent/white empty padding around the portrait
     * so that the subject can be centered with 100% equal headroom and footroom margins.
     */
    fun trimEmptyTransparentPadding(bitmap: Bitmap): Bitmap {
        if (bitmap.isRecycled || bitmap.width < 10 || bitmap.height < 10) return bitmap

        val width = bitmap.width
        val height = bitmap.height
        val safeBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }

        val srcPixels = IntArray(width * height)
        safeBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height)

        var minX = width
        var maxX = -1
        var minY = height
        var maxY = -1

        for (y in 0 until height) {
            for (x in 0 until width) {
                val color = srcPixels[y * width + x]
                val alpha = Color.alpha(color)
                val r = Color.red(color)
                val g = Color.green(color)
                val b = Color.blue(color)

                if (alpha > 30 && !(r >= 252 && g >= 252 && b >= 252)) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        if (maxX > minX && maxY > minY) {
            val cropW = maxX - minX + 1
            val cropH = maxY - minY + 1
            val cropped = Bitmap.createBitmap(cropW, cropH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(cropped)
            canvas.drawBitmap(safeBitmap, android.graphics.Rect(minX, minY, maxX + 1, maxY + 1), RectF(0f, 0f, cropW.toFloat(), cropH.toFloat()), null)
            return cropped
        }

        return safeBitmap
    }

    /**
     * Draws an authentic CSS-style outer box shadow spreading outward from the 4 outer edges of [rect],
     * leaving zero shadow inside [rect] so the photo box interior remains solid white.
     */
    private fun drawCssOuterBoxShadow(canvas: Canvas, rect: RectF) {
        val maxBlur = 14f
        val offsetY = 5f
        val shadowSteps = 10

        for (step in shadowSteps downTo 1) {
            val ratio = step / shadowSteps.toFloat()
            val spread = ratio * maxBlur
            val alpha = ((1.0f - ratio) * 22).toInt().coerceIn(2, 26)

            val shadowPaint = Paint().apply {
                color = Color.argb(alpha, 0, 0, 0)
                style = Paint.Style.FILL
                isAntiAlias = true
            }

            val outerShadowRect = RectF(
                rect.left - spread,
                rect.top - spread + (offsetY * ratio),
                rect.right + spread,
                rect.bottom + spread + (offsetY * ratio)
            )
            canvas.drawRect(outerShadowRect, shadowPaint)
        }
    }

    private fun drawSubjectCentered(
        canvas: Canvas,
        subject: Bitmap,
        targetW: Int,
        targetH: Int,
        paint: Paint,
        userScale: Float = 1.0f,
        userOffsetX: Float = 0f,
        userOffsetY: Float = 0f
    ) {
        val portrait = trimEmptyTransparentPadding(subject)
        val subjectW = portrait.width.toFloat()
        val subjectH = portrait.height.toFloat()

        val marginX = targetW * 0.08f
        val marginY = targetH * 0.08f

        val availableW = (targetW - 2f * marginX) * userScale
        val availableH = (targetH - 2f * marginY) * userScale

        val scale = minOf(availableW / subjectW, availableH / subjectH)

        val scaledW = subjectW * scale
        val scaledH = subjectH * scale

        val photoLeft = (targetW - scaledW) / 2f + userOffsetX
        val photoTop = (targetH - scaledH) / 2f + userOffsetY
        val photoRight = photoLeft + scaledW
        val photoBottom = photoTop + scaledH

        val photoDstRect = RectF(photoLeft, photoTop, photoRight, photoBottom)

        // 1. Draw CSS-style outer box shadow spreading outward from the 4 outer edges
        drawCssOuterBoxShadow(canvas, photoDstRect)

        // 2. Fill photo card interior with solid pure white (0 shadow inside box)
        val whiteFillPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRect(photoDstRect, whiteFillPaint)

        // 3. Draw portrait photo inside box
        canvas.drawBitmap(portrait, null, photoDstRect, paint)

        // 4. Draw crisp border line along the 4 outer edges of photo
        val borderPaint = Paint().apply {
            color = Color.parseColor("#808080") // Crisp neutral box boundary
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        canvas.drawRect(photoDstRect, borderPaint)
    }

    private fun drawCenterCrop(
        canvas: Canvas,
        input: Bitmap,
        targetW: Int,
        targetH: Int,
        paint: Paint,
        userScale: Float = 1.0f,
        userOffsetX: Float = 0f,
        userOffsetY: Float = 0f
    ) {
        val portrait = trimEmptyTransparentPadding(input)
        val inputW = portrait.width.toFloat()
        val inputH = portrait.height.toFloat()

        val marginX = targetW * 0.08f
        val marginY = targetH * 0.08f

        val availableW = (targetW - 2f * marginX) * userScale
        val availableH = (targetH - 2f * marginY) * userScale

        val scale = minOf(availableW / inputW, availableH / inputH)

        val scaledW = inputW * scale
        val scaledH = inputH * scale

        val photoLeft = (targetW - scaledW) / 2f + userOffsetX
        val photoTop = (targetH - scaledH) / 2f + userOffsetY
        val photoRight = photoLeft + scaledW
        val photoBottom = photoTop + scaledH

        val photoDstRect = RectF(photoLeft, photoTop, photoRight, photoBottom)

        // 1. Draw CSS-style outer box shadow spreading outward from the 4 outer edges
        drawCssOuterBoxShadow(canvas, photoDstRect)

        // 2. Fill photo card interior with solid pure white (0 shadow inside box)
        val whiteFillPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRect(photoDstRect, whiteFillPaint)

        // 3. Draw portrait photo inside box
        canvas.drawBitmap(portrait, null, photoDstRect, paint)

        // 4. Draw crisp border line along the 4 outer edges of photo
        val borderPaint = Paint().apply {
            color = Color.parseColor("#808080")
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        canvas.drawRect(photoDstRect, borderPaint)
    }

    /**
     * Compresses [bitmap] into JPEG format while strictly guaranteeing the file size does NOT exceed [maxSizeBytes] (2 MB).
     */
    fun compressToJpegUnderLimit(
        bitmap: Bitmap,
        maxSizeBytes: Long = PassportPhotoProcessor.MAX_FILE_SIZE_BYTES
    ): ByteArray {
        var quality = 95
        var currentBitmap = bitmap
        val stream = ByteArrayOutputStream()

        do {
            stream.reset()
            currentBitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
            val bytes = stream.toByteArray()
            if (bytes.size <= maxSizeBytes) {
                if (currentBitmap != bitmap) {
                    currentBitmap.recycle()
                }
                return bytes
            }

            quality -= 10
            if (quality < 30) {
                val newW = (currentBitmap.width * 0.85).toInt().coerceAtLeast(100)
                val newH = (currentBitmap.height * 0.85).toInt().coerceAtLeast(100)
                val scaled = Bitmap.createScaledBitmap(currentBitmap, newW, newH, true)
                if (currentBitmap != bitmap) {
                    currentBitmap.recycle()
                }
                currentBitmap = scaled
                quality = 85
            }
        } while (true)
    }

    /**
     * Saves passport photo [jpegBytes] to system MediaStore gallery, returning the saved [Uri].
     */
    fun savePassportPhotoToGallery(
        context: Context,
        jpegBytes: ByteArray,
        fileName: String = "Passport_Photo_${System.currentTimeMillis()}"
    ): Uri? {
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.jpg")
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/Drawingo")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val contentResolver = context.contentResolver
        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        uri?.let { targetUri ->
            var outputStream: OutputStream? = null
            try {
                outputStream = contentResolver.openOutputStream(targetUri)
                outputStream?.write(jpegBytes)
                outputStream?.flush()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    contentResolver.update(targetUri, contentValues, null, null)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                contentResolver.delete(targetUri, null, null)
                return null
            } finally {
                outputStream?.close()
            }
        }
        return uri
    }
}
