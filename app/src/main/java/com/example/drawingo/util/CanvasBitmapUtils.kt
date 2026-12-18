package com.example.drawingo.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toArgb
import com.example.drawingo.model.CanvasSticker
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawnStroke

/**
 * Renders Compose DrawnStrokes onto an in-memory Android Bitmap for local exports and previews.
 */
object CanvasBitmapUtils {

    fun createBitmapFromStrokes(
        strokes: List<DrawnStroke>,
        screenWidth: Int,
        screenHeight: Int,
        backgroundImagePath: String? = null,
        stickers: List<CanvasSticker> = emptyList()
    ): Bitmap {
        // We render the export exactly at the device screen dimensions so 1:1 mapping works.
        // We can scale it down at the very end if we want, but doing it 1:1 ensures coordinates perfectly match.
        val width = screenWidth
        val height = screenHeight
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background paper color
        val bgColor = 0xFFFFFFFF.toInt()

        // If a background image is present and no strokes or stickers exist, export the exact background image itself
        if (backgroundImagePath != null && strokes.isEmpty() && stickers.isEmpty()) {
            val bgBitmap = android.graphics.BitmapFactory.decodeFile(backgroundImagePath)
            if (bgBitmap != null) {
                return bgBitmap
            }
        }

        canvas.drawColor(bgColor)
        
        // Draw background image if present
        if (backgroundImagePath != null) {
            val bgBitmap = decodeSampledBitmapFromFile(backgroundImagePath, width, height)
            if (bgBitmap != null) {
                // Exact same scaling logic as DrawingCanvas to ensure perfect visual match
                val scale = minOf(width.toFloat() / bgBitmap.width, height.toFloat() / bgBitmap.height)
                val drawWidth = bgBitmap.width * scale
                val drawHeight = bgBitmap.height * scale
                val left = (width - drawWidth) / 2f
                val top = (height - drawHeight) / 2f
                
                val srcRect = android.graphics.Rect(0, 0, bgBitmap.width, bgBitmap.height)
                val dstRect = android.graphics.Rect(left.toInt(), top.toInt(), (left + drawWidth).toInt(), (top + drawHeight).toInt())
                val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(bgBitmap, srcRect, dstRect, paint)
                bgBitmap.recycle()
            }
        }

        // Draw movable photo cutout stickers behind user strokes so doodles appear on top
        if (stickers.isNotEmpty()) {
            val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            for (sticker in stickers) {
                val reqW = (sticker.width * sticker.scale).toInt().coerceIn(64, width * 2)
                val reqH = (sticker.height * sticker.scale).toInt().coerceIn(64, height * 2)
                val stickerBitmap = decodeSampledBitmapFromFile(sticker.imagePath, reqW, reqH) ?: continue
                try {
                    stickerPaint.alpha = (sticker.alpha * 255).toInt().coerceIn(0, 255)
                    canvas.save()
                    canvas.translate(sticker.centerX, sticker.centerY)
                    if (sticker.rotationDegrees != 0f) {
                        canvas.rotate(sticker.rotationDegrees)
                    }
                    if (sticker.scale != 1f) {
                        canvas.scale(sticker.scale, sticker.scale)
                    }
                    val dstRect = RectF(
                        -sticker.width / 2f,
                        -sticker.height / 2f,
                        sticker.width / 2f,
                        sticker.height / 2f
                    )
                    canvas.drawBitmap(stickerBitmap, null, dstRect, stickerPaint)
                    canvas.restore()
                } finally {
                    if (!stickerBitmap.isRecycled) stickerBitmap.recycle()
                }
            }
        }

        if (strokes.isEmpty()) {
            return bitmap
        }

        // We DO NOT auto-crop if we want strokes and background to match 1:1. 
        // We just draw the strokes exactly where they are on the screen.
        val scale = 1f
        val offsetX = 0f
        val offsetY = 0f

        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        for (stroke in strokes.filter { it.tool == DrawingTool.FILL } + strokes.filter { it.tool != DrawingTool.FILL }) {
            if (stroke.points.size < 2) continue

            val color = stroke.color.toArgb()
            val baseWidth = (stroke.strokeWidth * scale).coerceIn(4f, 200f)
            paint.color = color
            paint.alpha = (stroke.alpha * 255).toInt().coerceIn(0, 255)

            if (stroke.tool == DrawingTool.ERASER) {
                paint.color = bgColor
            }

            val tool = stroke.tool

            if (tool == DrawingTool.FILL) {
                val fillPath = Path().apply {
                    fillType = Path.FillType.EVEN_ODD
                    var isNewSubpath = true
                    for (pt in stroke.points) {
                        if (pt == Offset.Unspecified || pt.x.isNaN() || pt.y.isNaN()) {
                            if (!isNewSubpath) close()
                            isNewSubpath = true
                        } else {
                            if (isNewSubpath) {
                                moveTo(pt.x * scale + offsetX, pt.y * scale + offsetY)
                                isNewSubpath = false
                            } else {
                                lineTo(pt.x * scale + offsetX, pt.y * scale + offsetY)
                            }
                        }
                    }
                    if (!isNewSubpath) close()
                }
                paint.style = Paint.Style.FILL
                canvas.drawPath(fillPath, paint)
                paint.style = Paint.Style.STROKE
                continue
            }

            // Variable width logic for stylus pressure
            if ((tool == DrawingTool.PEN || tool == DrawingTool.BRUSH) && stroke.pressures.size == stroke.points.size) {
                var previousX = stroke.points[0].x * scale + offsetX
                var previousY = stroke.points[0].y * scale + offsetY
                var previousPressure = stroke.pressures[0]
                
                var lastDrawX = previousX
                var lastDrawY = previousY
                
                for (i in 1 until stroke.points.size) {
                    val currentX = stroke.points[i].x * scale + offsetX
                    val currentY = stroke.points[i].y * scale + offsetY
                    val currentPressure = stroke.pressures[i]
                    
                    val midX = (previousX + currentX) / 2f
                    val midY = (previousY + currentY) / 2f
                    
                    val avgWidth = baseWidth * (0.2f + ((previousPressure + currentPressure) / 2f) * 1.5f)
                    paint.strokeWidth = avgWidth
                    
                    val segmentPath = Path()
                    segmentPath.moveTo(lastDrawX, lastDrawY)
                    segmentPath.quadTo(previousX, previousY, midX, midY)
                    canvas.drawPath(segmentPath, paint)
                    
                    lastDrawX = midX
                    lastDrawY = midY
                    previousX = currentX
                    previousY = currentY
                    previousPressure = currentPressure
                }
                
                val finalPath = Path()
                finalPath.moveTo(lastDrawX, lastDrawY)
                finalPath.lineTo(previousX, previousY)
                paint.strokeWidth = baseWidth * (0.2f + previousPressure * 1.5f)
                canvas.drawPath(finalPath, paint)
                continue
            }

            paint.strokeWidth = baseWidth

            if (stroke.tool == DrawingTool.TEXT) {
                val text = stroke.text
                if (text != null && stroke.points.isNotEmpty()) {
                    val p0 = stroke.points[0]
                    val cx = p0.x * scale + offsetX
                    val cy = p0.y * scale + offsetY

                    var rotationAngle = 0f
                    var scaleFactor = 1f

                    if (stroke.points.size >= 2) {
                        val p1 = stroke.points[1]
                        val dx = (p1.x - p0.x) * scale
                        val dy = (p1.y - p0.y) * scale
                        val currentRadius = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                        val defaultRadius = (stroke.strokeWidth * scale * text.length * 0.32f).coerceAtLeast(24f * scale)
                        if (defaultRadius > 0f && currentRadius > 0f) {
                            scaleFactor = currentRadius / defaultRadius
                            rotationAngle = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat()
                        }
                    }

                    val effectiveTextSize = stroke.strokeWidth * scale * scaleFactor
                    paint.style = Paint.Style.FILL
                    paint.textSize = effectiveTextSize
                    paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
                    paint.textAlign = Paint.Align.CENTER
                    paint.color = stroke.color.toArgb()
                    paint.alpha = (stroke.alpha * 255).toInt().coerceIn(0, 255)

                    canvas.save()
                    canvas.translate(cx, cy)
                    if (rotationAngle != 0f) {
                        canvas.rotate(rotationAngle)
                    }
                    canvas.drawText(text, 0f, (effectiveTextSize / 3f), paint)
                    canvas.restore()
                }
                continue
            }

            val path = Path()
            val first = stroke.points[0]
            val firstX = first.x * scale + offsetX
            val firstY = first.y * scale + offsetY
            path.moveTo(firstX, firstY)

            var previousX = firstX
            var previousY = firstY

            for (i in 1 until stroke.points.size) {
                val pt = stroke.points[i]
                val px = pt.x * scale + offsetX
                val py = pt.y * scale + offsetY
                
                val midX = (previousX + px) / 2f
                val midY = (previousY + py) / 2f
                path.quadTo(previousX, previousY, midX, midY)
                
                previousX = px
                previousY = py
            }
            path.lineTo(previousX, previousY)

            when (stroke.tool) {
                DrawingTool.WATERCOLOR -> {
                    WatercolorRenderer.draw(canvas, stroke, scale, offsetX, offsetY)
                }
                DrawingTool.CRAYON -> {
                    CrayonRenderer.drawCrayonStroke(canvas, stroke, scale, offsetX, offsetY)
                }
                DrawingTool.SPRAY -> {
                    SprayRenderer.draw(canvas, stroke, scale, offsetX, offsetY)
                }
                else -> canvas.drawPath(path, paint)
            }
        }

        return bitmap
    }

    private fun decodeSampledBitmapFromFile(path: String, reqWidth: Int, reqHeight: Int): Bitmap? {
        return try {
            val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeFile(path, options)
            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
            options.inJustDecodeBounds = false
            android.graphics.BitmapFactory.decodeFile(path, options)
        } catch (_: Exception) {
            null
        }
    }

    private fun calculateInSampleSize(options: android.graphics.BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
