package com.example.drawingo.ar

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sqrt

/**
 * Domain service that handles extracting transparent object cutouts from images
 * (via automatic ML Kit segmentation or manual lasso polygon selection)
 * and trimming excess transparent padding around the subject bounding box.
 */
class DrawingoObjectProcessor(
    private val segmenterWrapper: SubjectSegmenterWrapper = DefaultSubjectSegmenterWrapper()
) {

    /**
     * Extracts the subject from [inputBitmap] using AI segmentation, trims transparent outer margins,
     * and returns the tightly cropped cutout bitmap with feathered anti-aliased edges.
     */
    suspend fun processAndCrop(inputBitmap: Bitmap): Result<Bitmap> {
        if (inputBitmap.isRecycled || inputBitmap.width == 0 || inputBitmap.height == 0) {
            return Result.failure(IllegalArgumentException("Invalid or recycled input bitmap."))
        }

        val safeBitmap = if (inputBitmap.config == Bitmap.Config.HARDWARE) {
            inputBitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            inputBitmap
        }

        return segmenterWrapper.processImage(safeBitmap).map { cutout ->
            val trimmed = trimTransparentMargins(cutout)
            featherCutoutEdges(trimmed)
        }
    }

    /**
     * Detects all distinct subjects within [inputBitmap] using ML Kit AI.
     */
    suspend fun detectMultipleSubjects(inputBitmap: Bitmap): Result<List<DetectedSubject>> {
        if (inputBitmap.isRecycled || inputBitmap.width == 0 || inputBitmap.height == 0) {
            return Result.failure(IllegalArgumentException("Invalid or recycled input bitmap."))
        }

        val safeBitmap = if (inputBitmap.config == Bitmap.Config.HARDWARE) {
            inputBitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            inputBitmap
        }

        return segmenterWrapper.detectMultipleSubjects(safeBitmap)
    }

    /**
     * Composites multiple selected subjects into a single transparent bitmap
     * at their exact relative positions, trimming outer transparent margins.
     */
    fun combineSubjects(selectedSubjects: List<DetectedSubject>, totalWidth: Int, totalHeight: Int): Bitmap {
        if (selectedSubjects.isEmpty() || totalWidth <= 0 || totalHeight <= 0) {
            return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        }

        val output = Bitmap.createBitmap(totalWidth, totalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        for (subject in selectedSubjects) {
            canvas.drawBitmap(subject.bitmap, subject.bounds.left, subject.bounds.top, paint)
        }

        val trimmed = trimTransparentMargins(output)
        return featherCutoutEdges(trimmed)
    }

    /**
     * Hybrid Smart Cutout: First crops the bounding box of the user's lasso selection from [imageBitmap],
     * then passes that natural photo snippet to ML Kit AI Subject Segmentation for finer AI edge detection.
     * If AI succeeds, returns the AI-refined cutout; otherwise falls back to exact polygon selection.
     */
    suspend fun processSmartLassoCutout(
        imageBitmap: Bitmap,
        polygonPoints: List<Offset>
    ): Bitmap = withContext(Dispatchers.Default) {
        if (polygonPoints.size < 3 || imageBitmap.isRecycled) {
            return@withContext imageBitmap
        }

        // Downsample bitmap if dimensions exceed 1280px to optimize memory and speed
        val maxDimension = 1280
        val origW = imageBitmap.width
        val origH = imageBitmap.height

        val scaledBitmap = if (origW > maxDimension || origH > maxDimension) {
            val scale = maxDimension.toFloat() / maxOf(origW, origH)
            val targetW = (origW * scale).toInt().coerceAtLeast(1)
            val targetH = (origH * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(imageBitmap, targetW, targetH, true)
        } else {
            imageBitmap
        }

        val safeBitmap = if (scaledBitmap.config == Bitmap.Config.HARDWARE) {
            scaledBitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            scaledBitmap
        }

        val w = safeBitmap.width
        val h = safeBitmap.height

        // Scale polygon points to match safeBitmap's dimensions
        val scaleX = w.toFloat() / origW.toFloat()
        val scaleY = h.toFloat() / origH.toFloat()
        val scaledPoints = polygonPoints.map { Offset(it.x * scaleX, it.y * scaleY) }

        // Bounding box of user's lasso selection
        val minX = scaledPoints.minOf { it.x }.toInt().coerceIn(0, w - 1)
        val maxX = scaledPoints.maxOf { it.x }.toInt().coerceIn(0, w - 1)
        val minY = scaledPoints.minOf { it.y }.toInt().coerceIn(0, h - 1)
        val maxY = scaledPoints.maxOf { it.y }.toInt().coerceIn(0, h - 1)

        val cropW = (maxX - minX + 1).coerceAtLeast(1)
        val cropH = (maxY - minY + 1).coerceAtLeast(1)

        // Step 1: Extract natural photo rectangle around the user's selection
        val naturalBoundingBoxCrop = Bitmap.createBitmap(safeBitmap, minX, minY, cropW, cropH)

        // Step 2: Pass natural photo snippet through ML Kit AI Subject Segmenter for finer AI edge detection
        val aiResult = processAndCrop(naturalBoundingBoxCrop)

        if (aiResult.isSuccess) {
            val aiRefined = aiResult.getOrNull()
            if (aiRefined != null && aiRefined.width > 0 && aiRefined.height > 0) {
                return@withContext aiRefined
            }
        }

        // Step 3: Fallback to exact polygon lasso selection if AI is offline/downloading
        cropPolygonSelection(imageBitmap, polygonPoints)
    }

    /**
     * Extracts pixels from [imageBitmap] that fall inside the closed polygon defined by [polygonPoints],
     * turning all pixels outside the selection 100% transparent, and trimming outer padding.
     * Runs asynchronously on [Dispatchers.Default] with bitmap downsampling to prevent UI thread ANRs.
     */
    suspend fun cropPolygonSelection(
        imageBitmap: Bitmap,
        polygonPoints: List<Offset>
    ): Bitmap = withContext(Dispatchers.Default) {
        if (polygonPoints.size < 3 || imageBitmap.isRecycled) {
            return@withContext imageBitmap
        }

        // Downsample bitmap if dimensions exceed 1280px to optimize memory and speed
        val maxDimension = 1280
        val origW = imageBitmap.width
        val origH = imageBitmap.height

        val scaledBitmap = if (origW > maxDimension || origH > maxDimension) {
            val scale = maxDimension.toFloat() / maxOf(origW, origH)
            val targetW = (origW * scale).toInt().coerceAtLeast(1)
            val targetH = (origH * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(imageBitmap, targetW, targetH, true)
        } else {
            imageBitmap
        }

        val safeBitmap = if (scaledBitmap.config == Bitmap.Config.HARDWARE) {
            scaledBitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            scaledBitmap
        }

        val w = safeBitmap.width
        val h = safeBitmap.height

        // Scale polygon points to match safeBitmap's dimensions
        val scaleX = w.toFloat() / origW.toFloat()
        val scaleY = h.toFloat() / origH.toFloat()
        val scaledPoints = polygonPoints.map { Offset(it.x * scaleX, it.y * scaleY) }

        val minX = scaledPoints.minOf { it.x }.toInt().coerceIn(0, w - 1)
        val maxX = scaledPoints.maxOf { it.x }.toInt().coerceIn(0, w - 1)
        val minY = scaledPoints.minOf { it.y }.toInt().coerceIn(0, h - 1)
        val maxY = scaledPoints.maxOf { it.y }.toInt().coerceIn(0, h - 1)

        val cropW = (maxX - minX + 1).coerceAtLeast(1)
        val cropH = (maxY - minY + 1).coerceAtLeast(1)

        val output = Bitmap.createBitmap(cropW, cropH, Bitmap.Config.ARGB_8888)

        for (y in minY..maxY) {
            for (x in minX..maxX) {
                if (isPointInPolygon(x.toFloat(), y.toFloat(), scaledPoints)) {
                    output.setPixel(x - minX, y - minY, safeBitmap.getPixel(x, y))
                }
            }
        }

        val trimmed = trimTransparentMargins(output)
        featherCutoutEdges(trimmed)
    }

    /**
     * Applies smooth cosine alpha gradient feathering along the outer perimeter of [bitmap],
     * removing harsh "pasted sticker" edges and white/dark halos so the subject merges
     * immersively into any environment.
     */
    fun featherCutoutEdges(bitmap: Bitmap, featherRadius: Int = 4): Bitmap {
        val safeBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }

        val width = safeBitmap.width
        val height = safeBitmap.height
        if (width <= featherRadius * 2 || height <= featherRadius * 2) return safeBitmap

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val srcPixels = IntArray(width * height)
        val dstPixels = IntArray(width * height)
        safeBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height)

        val alphaMap = IntArray(width * height) { i -> Color.alpha(srcPixels[i]) }

        for (y in 0 until height) {
            for (x in 0 until width) {
                val idx = y * width + x
                val origAlpha = alphaMap[idx]

                if (origAlpha == 0) {
                    dstPixels[idx] = 0
                    continue
                }

                // Check distance to closest transparent pixel (Alpha == 0) within featherRadius
                var minDistanceSq = (featherRadius * featherRadius).toFloat()
                var isBorderPixel = false

                val startX = (x - featherRadius).coerceAtLeast(0)
                val endX = (x + featherRadius).coerceAtMost(width - 1)
                val startY = (y - featherRadius).coerceAtLeast(0)
                val endY = (y + featherRadius).coerceAtMost(height - 1)

                for (ny in startY..endY) {
                    for (nx in startX..endX) {
                        if (alphaMap[ny * width + nx] == 0) {
                            isBorderPixel = true
                            val dx = (x - nx).toFloat()
                            val dy = (y - ny).toFloat()
                            val distSq = dx * dx + dy * dy
                            if (distSq < minDistanceSq) {
                                minDistanceSq = distSq
                            }
                        }
                    }
                }

                if (isBorderPixel) {
                    val dist = sqrt(minDistanceSq)
                    val factor = (dist / featherRadius.toFloat()).coerceIn(0f, 1f)
                    // Cosine smooth-step curve for organic edge transition
                    val smoothFactor = (1f - cos(factor * PI.toFloat())) * 0.5f
                    val newAlpha = (origAlpha * smoothFactor).toInt().coerceIn(0, 255)

                    val color = srcPixels[idx]
                    dstPixels[idx] = (newAlpha shl 24) or (color and 0x00FFFFFF)
                } else {
                    dstPixels[idx] = srcPixels[idx]
                }
            }
        }

        output.setPixels(dstPixels, 0, width, 0, 0, width, height)
        return output
    }

    private fun isPointInPolygon(x: Float, y: Float, polygon: List<Offset>): Boolean {
        var inside = false
        var j = polygon.size - 1
        for (i in polygon.indices) {
            val xi = polygon[i].x
            val yi = polygon[i].y
            val xj = polygon[j].x
            val yj = polygon[j].y

            val intersect = ((yi > y) != (yj > y)) &&
                    (x < (xj - xi) * (y - yi) / (yj - yi) + xi)
            if (intersect) inside = !inside
            j = i
        }
        return inside
    }

    /**
     * Scans [bitmap] for non-transparent pixels (alpha > 0) and crops to the tightly
     * bounded rectangle enclosing the visible subject.
     */
    fun trimTransparentMargins(bitmap: Bitmap): Bitmap {
        val safeBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }

        val width = safeBitmap.width
        val height = safeBitmap.height

        var minX = width
        var minY = height
        var maxX = -1
        var maxY = -1

        for (y in 0 until height) {
            for (x in 0 until width) {
                val alpha = Color.alpha(safeBitmap.getPixel(x, y))
                if (alpha > 0) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        // If no non-transparent pixels were found, return the original bitmap
        if (maxX < minX || maxY < minY) {
            return safeBitmap
        }

        val cropWidth = (maxX - minX + 1).coerceAtLeast(1)
        val cropHeight = (maxY - minY + 1).coerceAtLeast(1)

        return Bitmap.createBitmap(safeBitmap, minX, minY, cropWidth, cropHeight)
    }
}
