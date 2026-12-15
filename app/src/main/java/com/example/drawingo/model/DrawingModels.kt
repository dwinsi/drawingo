package com.example.drawingo.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color

enum class DrawingTool {
    LASSO,
    ERASER,
    PEN,
    BRUSH,
    WATERCOLOR,
    CRAYON,
    SPRAY,
    FILL,
    TEXT
}

enum class CanvasPaperStyle {
    PURE_WHITE,
    GRID,
    RULED,
    KRAFT
}

enum class SymmetryMode {
    NONE,
    HORIZONTAL,
    VERTICAL,
    QUAD
}

data class DrawingFrame(
    val strokes: List<DrawnStroke> = emptyList()
) {
    @Transient
    var renderCache: Any? = null
}

data class DrawingLayer(
    val id: Long = 0,
    val name: String = "Layer",
    val isVisible: Boolean = true,
    val opacity: Float = 1.0f,
    val frames: List<DrawingFrame> = listOf(DrawingFrame())
)

/**
 * A movable, resizable, rotatable transparent image sticker placed on the drawing canvas.
 */
data class CanvasSticker(
    val id: Long,
    val imagePath: String,
    val centerX: Float,
    val centerY: Float,
    val width: Float,
    val height: Float,
    val rotationDegrees: Float = 0f,
    val scale: Float = 1.0f,
    val alpha: Float = 1.0f
) {
    fun hitTest(point: Offset): Boolean {
        val dx = point.x - centerX
        val dy = point.y - centerY
        val rad = Math.toRadians(-rotationDegrees.toDouble())
        val cosA = kotlin.math.cos(rad).toFloat()
        val sinA = kotlin.math.sin(rad).toFloat()
        val localX = (dx * cosA - dy * sinA) / scale.coerceAtLeast(0.05f)
        val localY = (dx * sinA + dy * cosA) / scale.coerceAtLeast(0.05f)
        val halfW = width / 2f + 12f
        val halfH = height / 2f + 12f
        return localX in -halfW..halfW && localY in -halfH..halfH
    }

    fun transformHandlePosition(): Offset {
        val halfW = (width * scale) / 2f
        val halfH = (height * scale) / 2f
        val rad = Math.toRadians(rotationDegrees.toDouble())
        val cosA = kotlin.math.cos(rad).toFloat()
        val sinA = kotlin.math.sin(rad).toFloat()
        val rx = halfW * cosA - halfH * sinA
        val ry = halfW * sinA + halfH * cosA
        return Offset(centerX + rx, centerY + ry)
    }
}

/**
 * Drawingo's four-row palette, arranged in hue families down each column.
 */
object DrawingoPalette {
    val grid = listOf(
        // Row 1: Main colors, always visible in the dock
        listOf(
            Color(0xFF000000), // Black
            Color(0xFFFF2A2A), // Red
            Color(0xFFFF8000), // Orange
            Color(0xFFFFD600), // Yellow
            Color(0xFF10B981), // Green
            Color(0xFF0066FF), // Blue
            Color(0xFF9333EA), // Purple
            Color(0xFFFF007F)  // Pink
        ),
        // Row 2: Deep shades, aligned by hue with row 1
        listOf(
            Color(0xFF334155), // Charcoal
            Color(0xFF990000), // Deep Crimson
            Color(0xFFC2410C), // Deep Burnt Orange
            Color(0xFFF59E0B), // Amber
            Color(0xFF047857), // Forest Green
            Color(0xFF1E3A8A), // Midnight Navy
            Color(0xFF581C87), // Deep Purple
            Color(0xFFF43F5E)  // Electric Rose
        ),
        // Row 3: Bright accents, aligned by hue
        listOf(
            Color(0xFF64748B), // Slate Grey
            Color(0xFFFB7185), // Coral
            Color(0xFFF97316), // Tangerine
            Color(0xFFFFD166), // Sunshine Gold
            Color(0xFF65A30D), // Lime Green
            Color(0xFF38BDF8), // Sky Blue
            Color(0xFF7E22CE), // Plum
            Color(0xFFD946EF)  // Fuchsia
        ),
        // Row 4: Soft shades, aligned by hue
        listOf(
            Color(0xFFFFFFFF), // White
            Color(0xFFFFB3BA), // Blush Pink
            Color(0xFFFFDFBA), // Soft Peach
            Color(0xFFFFFFBA), // Lemon Pastel
            Color(0xFFBAFFC9), // Mint Green
            Color(0xFFBAE1FF), // Periwinkle
            Color(0xFFE8DFF5), // Soft Lavender
            Color(0xFFFBCFE8)  // Rose Pink
        )
    )

    // Stroke width presets for the drawing tools.
    val strokeSizes = listOf(6f, 12f, 20f, 32f, 48f, 68f, 92f, 112f, 136f, 160f)
}

/**
 * Represents a single continuous stroke drawn on the canvas.
 */
data class DrawnStroke(
    val id: Long,
    val color: Color,
    val strokeWidth: Float = 20f,
    val alpha: Float = 1.0f,
    val tool: DrawingTool = DrawingTool.PEN,
    val points: List<Offset> = emptyList(),
    val pressures: List<Float> = emptyList(),
    val text: String? = null,
    val boundingBox: Rect = if (tool == DrawingTool.TEXT) calculateTextBoundsForStroke(points, text, strokeWidth) else calculateBounds(points)
) {
    // Cached render data for high-performance rendering (not serialized, ignored in equality/hashCode)
    @Transient
    var renderCache: Any? = null

    companion object {
        fun calculateBounds(points: List<Offset>): Rect {
            if (points.isEmpty()) return Rect.Zero
            var minX = Float.MAX_VALUE
            var minY = Float.MAX_VALUE
            var maxX = Float.MIN_VALUE
            var maxY = Float.MIN_VALUE

            for (p in points) {
                if (p == Offset.Unspecified || p.x.isNaN() || p.y.isNaN()) continue
                if (p.x < minX) minX = p.x
                if (p.x > maxX) maxX = p.x
                if (p.y < minY) minY = p.y
                if (p.y > maxY) maxY = p.y
            }
            if (minX == Float.MAX_VALUE) return Rect.Zero
            return Rect(minX, minY, maxX, maxY)
        }
        
        fun calculateTextBoundsForStroke(points: List<Offset>, text: String?, strokeWidth: Float): Rect {
            if (points.isEmpty()) return Rect.Zero
            val center = points[0]
            var scaleFactor = 1f
            if (points.size >= 2) {
                val dx = points[1].x - points[0].x
                val dy = points[1].y - points[0].y
                val currentRadius = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                val defaultRadius = (strokeWidth * (text?.length ?: 1) * 0.32f).coerceAtLeast(24f)
                if (defaultRadius > 0f) {
                    scaleFactor = currentRadius / defaultRadius
                }
            }
            return calculateTextBounds(text ?: "", strokeWidth, center, scaleFactor)
        }

        fun calculateTextBounds(
            text: String,
            textSize: Float,
            center: Offset,
            scaleFactor: Float = 1f
        ): Rect {
            val effSize = textSize * scaleFactor
            val halfWidth = (text.length * effSize * 0.32f).coerceAtLeast(24f)
            val halfHeight = (effSize * 0.65f).coerceAtLeast(18f)
            val pad = 16f
            return Rect(
                left = center.x - halfWidth - pad,
                top = center.y - halfHeight - pad,
                right = center.x + halfWidth + pad,
                bottom = center.y + halfHeight + pad
            )
        }
    }
}
