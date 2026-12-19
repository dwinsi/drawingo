package com.example.drawingo.ar.ui

import android.graphics.Bitmap
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.drawingo.ar.SpatialMotionEngine
import com.example.drawingo.ar.util.ArStickerEffects
import com.example.drawingo.ar.util.EnvironmentHarmonizer
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawnStroke
import com.example.drawingo.theme.AtelierSelectionBlue
import com.example.drawingo.theme.LocalReducedMotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

private data class StyledStickerKey(
    val id: Long,
    val bitmap: Bitmap,
    val style: ArStickerStyle
)

@Composable
fun DrawingoObjectCanvasOverlay(
    uiState: DrawingoObjectUiState.Ready,
    onStrokeDrawn: (DrawnStroke) -> Unit,
    onStickerSelected: (Long?) -> Unit = {},
    onTransformSelectedSticker: (panX: Float, panY: Float, zoom: Float, rotationDeg: Float) -> Unit = { _, _, _, _ -> },
    onPreviewViewReady: (PreviewView) -> Unit = {},
    onViewportSizeChanged: (IntSize) -> Unit = {},
    onAnimTimeChanged: (Float) -> Unit = {},
    isHarmonized: Boolean = true,
    hideSelectionChrome: Boolean = false,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    val motionEngine = remember { SpatialMotionEngine() }

    val latestState by rememberUpdatedState(uiState)
    val latestOnStrokeDrawn by rememberUpdatedState(onStrokeDrawn)
    val latestOnStickerSelected by rememberUpdatedState(onStickerSelected)
    val latestOnTransform by rememberUpdatedState(onTransformSelectedSticker)

    // Cache styled ImageBitmaps off-Main keyed on (id, bitmap, style) so gestures stay 60fps
    val stickerKeys = remember(uiState.stickers) {
        uiState.stickers.map { StyledStickerKey(it.id, it.bitmap, it.style) }
    }
    val styledBitmaps by produceState<Map<StyledStickerKey, ImageBitmap>>(
        initialValue = emptyMap(),
        key1 = stickerKeys
    ) {
        val existing = value
        val missing = stickerKeys.filterNot { it in existing }
        if (missing.isEmpty()) {
            value = existing.filterKeys { it in stickerKeys }
        } else {
            val computed = withContext(Dispatchers.Default) {
                buildMap<StyledStickerKey, ImageBitmap> {
                    for (key in missing) {
                        val styled = ArStickerEffects.createStyledStickerBitmap(key.bitmap, key.style)
                        put(key, styled.asImageBitmap())
                    }
                }
            }
            value = (existing + computed).filterKeys { it in stickerKeys }
        }
    }

    val harmonizationMatrix = remember(uiState.stickers.firstOrNull()?.bitmap) {
        EnvironmentHarmonizer.calculateHarmonizationMatrix(uiState.stickers.firstOrNull()?.bitmap)
    }

    val needsMotionLoop = !reducedMotion && uiState.stickers.any { it.motion != "NONE" }
    var animTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(needsMotionLoop) {
        if (needsMotionLoop) {
            val startTime = System.currentTimeMillis()
            while (isActive) {
                withInfiniteAnimationFrameMillis { frameTime ->
                    animTime = (frameTime - startTime) / 1000f
                    onAnimTimeChanged(animTime)
                }
            }
        } else {
            animTime = 0f
            onAnimTimeChanged(0f)
        }
    }

    fun computeStickerMetrics(sticker: ArPlacedSticker, img: ImageBitmap, vp: IntSize): Pair<Offset, Size> {
        val vpW = vp.width.toFloat().coerceAtLeast(1f)
        val vpH = vp.height.toFloat().coerceAtLeast(1f)
        val imgW = img.width.toFloat().coerceAtLeast(1f)
        val imgH = img.height.toFloat().coerceAtLeast(1f)
        val fitScale = minOf((vpW * 0.62f) / imgW, (vpH * 0.48f) / imgH, 2.0f)
        val drawW = imgW * fitScale * sticker.scale
        val drawH = imgH * fitScale * sticker.scale
        val center = Offset(vpW / 2f + sticker.offsetX, vpH / 2f + sticker.offsetY)
        return center to Size(drawW, drawH)
    }

    fun hitTestSticker(tapPos: Offset): ArPlacedSticker? {
        val vp = viewportSize
        if (vp.width <= 0 || vp.height <= 0) return null
        return latestState.stickers.reversed().firstOrNull { sticker ->
            val key = StyledStickerKey(sticker.id, sticker.bitmap, sticker.style)
            val img = styledBitmaps[key] ?: sticker.bitmap.asImageBitmap()
            val (center, boxSize) = computeStickerMetrics(sticker, img, vp)
            val dx = tapPos.x - center.x
            val dy = tapPos.y - center.y
            val rad = Math.toRadians(-sticker.rotationDegrees.toDouble())
            val cosA = cos(rad).toFloat()
            val sinA = sin(rad).toFloat()
            val localX = dx * cosA - dy * sinA
            val localY = dx * sinA + dy * cosA
            val halfW = boxSize.width / 2f + 20f
            val halfH = boxSize.height / 2f + 20f
            localX in -halfW..halfW && localY in -halfH..halfH
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged {
                viewportSize = it
                onViewportSizeChanged(it)
            }
    ) {
        // Live CameraX Feed (supports Back World Camera & Front Selfie Camera)
        CameraXPreview(
            useFrontCamera = uiState.useFrontCamera,
            onPreviewViewReady = onPreviewViewReady,
            modifier = Modifier.fillMaxSize()
        )

        val gestureModifier = if (uiState.stageMode == ArStageMode.ARRANGE) {
            Modifier
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        val hit = hitTestSticker(tapOffset)
                        latestOnStickerSelected(hit?.id)
                    }
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, rotation ->
                        if (latestState.selectedStickerId == null && latestState.stickers.isNotEmpty()) {
                            latestOnStickerSelected(latestState.stickers.last().id)
                        }
                        if (pan != Offset.Zero || zoom != 1f || rotation != 0f) {
                            latestOnTransform(pan.x, pan.y, zoom, rotation)
                        }
                    }
                }
        } else {
            Modifier.pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentPoints = listOf(offset)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        currentPoints = currentPoints + change.position
                    },
                    onDragEnd = {
                        if (currentPoints.size > 1) {
                            val newStroke = DrawnStroke(
                                id = System.currentTimeMillis(),
                                color = latestState.doodleColor,
                                strokeWidth = 10f,
                                tool = DrawingTool.PEN,
                                points = currentPoints,
                                boundingBox = DrawnStroke.calculateBounds(currentPoints)
                            )
                            latestOnStrokeDrawn(newStroke)
                        }
                        currentPoints = emptyList()
                    },
                    onDragCancel = {
                        currentPoints = emptyList()
                    }
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(gestureModifier)
        ) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val vp = IntSize(size.width.toInt(), size.height.toInt())

            // 1. Render all placed AR stickers with live transforms, style, shadows, and per-sticker motion
            for (sticker in uiState.stickers) {
                val key = StyledStickerKey(sticker.id, sticker.bitmap, sticker.style)
                val img = styledBitmaps[key] ?: sticker.bitmap.asImageBitmap()
                val (baseCenter, drawSize) = computeStickerMetrics(sticker, img, vp)

                val motionTransform = if (reducedMotion) {
                    motionEngine.calculateTransform("NONE", 0f)
                } else {
                    motionEngine.calculateTransform(sticker.motion, animTime)
                }

                val animX = motionTransform.translateX * (size.width * 0.25f)
                val animY = -motionTransform.translateY * (size.height * 0.25f)

                val center = Offset(baseCenter.x + animX, baseCenter.y + animY)
                val drawW = drawSize.width.toInt().coerceAtLeast(1)
                val drawH = drawSize.height.toInt().coerceAtLeast(1)

                // Soft grounded radial shadow underneath sticker
                if (sticker.shadowEnabled) {
                    val shadowW = drawSize.width * 0.72f
                    val shadowH = (drawSize.height * 0.14f).coerceIn(14.dp.toPx(), 42.dp.toPx())
                    val shadowCenter = Offset(center.x, center.y + drawSize.height * 0.46f)
                    val radius = (shadowW / 2f).coerceAtLeast(1f)
                    withTransform({
                        scale(1f, (shadowH / shadowW).coerceIn(0.14f, 0.36f), pivot = shadowCenter)
                    }) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.44f * sticker.alpha),
                                    Color.Transparent
                                ),
                                center = shadowCenter,
                                radius = radius
                            ),
                            radius = radius,
                            center = shadowCenter
                        )
                    }
                }

                val effectiveAlpha = when (sticker.style) {
                    ArStickerStyle.GHOST -> (sticker.alpha * 0.62f)
                    else -> sticker.alpha
                }.coerceIn(0.05f, 1f)

                withTransform({
                    translate(center.x, center.y)
                    rotate(degrees = sticker.rotationDegrees + motionTransform.rotationY, pivot = Offset.Zero)
                    if (sticker.flipHorizontal) {
                        scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
                    }
                }) {
                    drawImage(
                        image = img,
                        dstOffset = IntOffset(-drawW / 2, -drawH / 2),
                        dstSize = IntSize(drawW, drawH),
                        alpha = effectiveAlpha,
                        colorFilter = if (isHarmonized) ColorFilter.colorMatrix(harmonizationMatrix) else null
                    )
                }

                // Crisp Atelier selection frame on the active sticker when in Arrange mode
                val isSelected = !hideSelectionChrome &&
                    uiState.stageMode == ArStageMode.ARRANGE &&
                    sticker.id == uiState.selectedStickerId
                if (isSelected) {
                    val pad = 8.dp.toPx()
                    val frameW = drawSize.width + pad * 2f
                    val frameH = drawSize.height + pad * 2f
                    withTransform({
                        translate(center.x, center.y)
                        rotate(degrees = sticker.rotationDegrees + motionTransform.rotationY, pivot = Offset.Zero)
                    }) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.85f),
                            topLeft = Offset(-frameW / 2f, -frameH / 2f),
                            size = Size(frameW, frameH),
                            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawRoundRect(
                            color = AtelierSelectionBlue,
                            topLeft = Offset(-frameW / 2f, -frameH / 2f),
                            size = Size(frameW, frameH),
                            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                            style = Stroke(
                                width = 1.8.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )
                        )
                        val dotR = 4.dp.toPx()
                        listOf(
                            Offset(-frameW / 2f, -frameH / 2f),
                            Offset(frameW / 2f, -frameH / 2f),
                            Offset(-frameW / 2f, frameH / 2f),
                            Offset(frameW / 2f, frameH / 2f)
                        ).forEach { corner ->
                            drawCircle(Color.White, radius = dotR + 1.5.dp.toPx(), center = corner)
                            drawCircle(AtelierSelectionBlue, radius = dotR, center = corner)
                        }
                    }
                }
            }

            // 2. Render finalized AR scene doodles on top of stickers
            for (stroke in uiState.strokes) {
                if (stroke.points.size > 1) {
                    val path = Path().apply {
                        moveTo(stroke.points.first().x, stroke.points.first().y)
                        for (i in 1 until stroke.points.size) {
                            lineTo(stroke.points[i].x, stroke.points[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = stroke.color,
                        style = Stroke(
                            width = stroke.strokeWidth,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            // 3. Render active in-flight doodle stroke
            if (currentPoints.size > 1) {
                val path = Path().apply {
                    moveTo(currentPoints.first().x, currentPoints.first().y)
                    for (i in 1 until currentPoints.size) {
                        lineTo(currentPoints[i].x, currentPoints[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = uiState.doodleColor,
                    style = Stroke(
                        width = 10f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}
