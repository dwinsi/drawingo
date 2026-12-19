package com.example.drawingo.ar.util

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.drawingo.ar.ui.ArStickerStyle
import kotlin.math.cos
import kotlin.math.sin

/**
 * On-device visual sticker treatments (die-cut vinyl outline, luminous halo glow)
 * generated purely from the cutout bitmap's alpha channel with zero cloud dependencies.
 */
object ArStickerEffects {

    /**
     * Generates a cached styled bitmap for [ArStickerStyle.VINYL] (crisp white die-cut border)
     * or [ArStickerStyle.GLOW] (soft luminous aura around the subject).
     * Returns [source] directly for [ArStickerStyle.NATURAL] and [ArStickerStyle.GHOST].
     */
    fun createStyledStickerBitmap(
        source: Bitmap,
        style: ArStickerStyle
    ): Bitmap {
        if (source.isRecycled || source.width <= 0 || source.height <= 0) return source
        if (style == ArStickerStyle.NATURAL || style == ArStickerStyle.GHOST) return source

        val pad = ((maxOf(source.width, source.height) * 0.045f).toInt()).coerceIn(12, 36)
        val outWidth = source.width + pad * 2
        val outHeight = source.height + pad * 2
        val result = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        val alphaBitmap = try {
            source.extractAlpha()
        } catch (_: Exception) {
            null
        }

        if (alphaBitmap != null) {
            try {
                when (style) {
                    ArStickerStyle.VINYL -> {
                        // Crisp white die-cut vinyl sticker outline via multi-angle alpha dilation
                        val outlineRadius = (pad * 0.68f).coerceAtLeast(6f)
                        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                            color = Color.WHITE
                        }
                        val steps = 16
                        for (i in 0 until steps) {
                            val angle = (2.0 * Math.PI * i) / steps
                            val dx = (cos(angle) * outlineRadius).toFloat()
                            val dy = (sin(angle) * outlineRadius).toFloat()
                            canvas.drawBitmap(alphaBitmap, pad + dx, pad + dy, outlinePaint)
                        }
                        canvas.drawBitmap(alphaBitmap, pad.toFloat(), pad.toFloat(), outlinePaint)
                    }

                    ArStickerStyle.GLOW -> {
                        // Soft studio luminous aura around the cutout silhouette
                        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.argb(230, 173, 216, 255)
                            maskFilter = BlurMaskFilter((pad * 0.85f).coerceAtLeast(8f), BlurMaskFilter.Blur.NORMAL)
                        }
                        canvas.drawBitmap(alphaBitmap, pad.toFloat(), pad.toFloat(), glowPaint)
                        val innerGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.argb(220, 255, 255, 255)
                            maskFilter = BlurMaskFilter((pad * 0.42f).coerceAtLeast(4f), BlurMaskFilter.Blur.NORMAL)
                        }
                        canvas.drawBitmap(alphaBitmap, pad.toFloat(), pad.toFloat(), innerGlow)
                    }

                    ArStickerStyle.NATURAL,
                    ArStickerStyle.GHOST -> Unit
                }
            } finally {
                if (!alphaBitmap.isRecycled) alphaBitmap.recycle()
            }
        }

        // Draw crisp original cutout centered over the die-cut / glow backing
        val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, pad.toFloat(), pad.toFloat(), fgPaint)
        return result
    }
}
