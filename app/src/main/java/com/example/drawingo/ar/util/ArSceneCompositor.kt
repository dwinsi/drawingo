package com.example.drawingo.ar.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.toArgb
import com.example.drawingo.ar.SpatialMotionEngine
import com.example.drawingo.ar.ui.ArPlacedSticker
import com.example.drawingo.ar.ui.ArStickerStyle
import com.example.drawingo.model.DrawnStroke

/**
 * Composites a live camera frame together with all positioned, scaled, rotated, flipped,
 * styled, and shadowed AR stickers plus AR scene doodles into a single crisp export Bitmap.
 */
object ArSceneCompositor {

    fun compositeScene(
        cameraBitmap: Bitmap,
        viewportWidth: Float,
        viewportHeight: Float,
        stickers: List<ArPlacedSticker>,
        strokes: List<DrawnStroke>,
        isHarmonized: Boolean,
        animTimeSeconds: Float = 0f,
        reducedMotion: Boolean = false
    ): Bitmap {
        val outWidth = cameraBitmap.width.coerceAtLeast(1)
        val outHeight = cameraBitmap.height.coerceAtLeast(1)
        val result = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        // 1. Draw live camera frame base
        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(cameraBitmap, 0f, 0f, basePaint)

        val vpW = viewportWidth.coerceAtLeast(1f)
        val vpH = viewportHeight.coerceAtLeast(1f)
        val scaleX = outWidth / vpW
        val scaleY = outHeight / vpH
        val avgScale = (scaleX + scaleY) / 2f

        val motionEngine = SpatialMotionEngine()
        val envColorFilter = if (isHarmonized) {
            val composeMatrix = EnvironmentHarmonizer.calculateHarmonizationMatrix(cameraBitmap)
            ColorMatrixColorFilter(ColorMatrix(composeMatrix.values))
        } else {
            null
        }

        // 2. Render each AR sticker with exact viewport-to-output coordinate mapping
        for (sticker in stickers) {
            val styled = ArStickerEffects.createStyledStickerBitmap(sticker.bitmap, sticker.style)
            val createdCopy = styled !== sticker.bitmap
            try {
                val imgW = styled.width.toFloat().coerceAtLeast(1f)
                val imgH = styled.height.toFloat().coerceAtLeast(1f)

                val maxDrawW = vpW * 0.62f
                val maxDrawH = vpH * 0.48f
                val fitScale = minOf(maxDrawW / imgW, maxDrawH / imgH, 2.0f)

                val baseW = imgW * fitScale * sticker.scale * scaleX
                val baseH = imgH * fitScale * sticker.scale * scaleY

                val motionTransform = if (reducedMotion) {
                    motionEngine.calculateTransform("NONE", 0f)
                } else {
                    motionEngine.calculateTransform(sticker.motion, animTimeSeconds)
                }

                val animDx = motionTransform.translateX * (vpW * 0.25f) * scaleX
                val animDy = -motionTransform.translateY * (vpH * 0.25f) * scaleY

                val centerX = (vpW / 2f + sticker.offsetX) * scaleX + animDx
                val centerY = (vpH / 2f + sticker.offsetY) * scaleY + animDy

                // Grounded elliptical contact shadow beneath sticker
                if (sticker.shadowEnabled) {
                    val shadowWidth = baseW * 0.72f
                    val shadowHeight = (baseH * 0.14f).coerceIn(14f * avgScale, 44f * avgScale)
                    val shadowCy = centerY + baseH * 0.46f
                    val shadowRadius = (shadowWidth / 2f).coerceAtLeast(1f)
                    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(
                            centerX,
                            shadowCy,
                            shadowRadius,
                            intArrayOf(
                                Color.argb((115 * sticker.alpha).toInt().coerceIn(0, 255), 0, 0, 0),
                                Color.TRANSPARENT
                            ),
                            floatArrayOf(0f, 1f),
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.save()
                    canvas.scale(1f, (shadowHeight / shadowWidth).coerceIn(0.12f, 0.4f), centerX, shadowCy)
                    canvas.drawCircle(centerX, shadowCy, shadowRadius, shadowPaint)
                    canvas.restore()
                }

                val effectiveAlpha = when (sticker.style) {
                    ArStickerStyle.GHOST -> (sticker.alpha * 0.62f)
                    else -> sticker.alpha
                }.coerceIn(0.05f, 1f)

                val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    alpha = (effectiveAlpha * 255).toInt().coerceIn(0, 255)
                    colorFilter = envColorFilter
                }

                canvas.save()
                canvas.translate(centerX, centerY)
                canvas.rotate(sticker.rotationDegrees + motionTransform.rotationY)
                if (sticker.flipHorizontal) {
                    canvas.scale(-1f, 1f)
                }
                val dstRect = RectF(-baseW / 2f, -baseH / 2f, baseW / 2f, baseH / 2f)
                canvas.drawBitmap(styled, null, dstRect, stickerPaint)
                canvas.restore()
            } finally {
                if (createdCopy && !styled.isRecycled) {
                    styled.recycle()
                }
            }
        }

        // 3. Render AR scene doodles on top of stickers
        if (strokes.isNotEmpty()) {
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            for (stroke in strokes) {
                if (stroke.points.size < 2) continue
                strokePaint.color = stroke.color.toArgb()
                strokePaint.alpha = (stroke.alpha * 255).toInt().coerceIn(0, 255)
                strokePaint.strokeWidth = (stroke.strokeWidth * avgScale).coerceAtLeast(3f)

                val path = Path().apply {
                    moveTo(stroke.points.first().x * scaleX, stroke.points.first().y * scaleY)
                    for (i in 1 until stroke.points.size) {
                        lineTo(stroke.points[i].x * scaleX, stroke.points[i].y * scaleY)
                    }
                }
                canvas.drawPath(path, strokePaint)
            }
        }

        return result
    }
}
