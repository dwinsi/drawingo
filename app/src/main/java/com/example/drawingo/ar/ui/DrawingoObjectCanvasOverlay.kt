package com.example.drawingo.ar.ui

import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.drawingo.ar.SpatialMotionEngine
import com.example.drawingo.ar.util.EnvironmentHarmonizer
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawnStroke
import kotlinx.coroutines.isActive

@Composable
fun DrawingoObjectCanvasOverlay(
    uiState: DrawingoObjectUiState.Ready,
    onStrokeDrawn: (DrawnStroke) -> Unit,
    isHarmonized: Boolean = true,
    modifier: Modifier = Modifier
) {
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    val imageBitmap: ImageBitmap = remember(uiState.cutoutBitmap) { uiState.cutoutBitmap.asImageBitmap() }
    val motionEngine = remember { SpatialMotionEngine() }

    var animTime by remember { mutableFloatStateOf(0f) }

    val harmonizationMatrix = remember(uiState.cutoutBitmap) {
        EnvironmentHarmonizer.calculateHarmonizationMatrix(uiState.cutoutBitmap)
    }

    LaunchedEffect(Unit) {
        val startTime = System.currentTimeMillis()
        while (isActive) {
            withInfiniteAnimationFrameMillis { frameTime ->
                animTime = (frameTime - startTime) / 1000f
            }
        }
    }

    val currentTransform = remember(uiState.selectedMotion, animTime) {
        motionEngine.calculateTransform(uiState.selectedMotion, animTime)
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Live Camera Feed as background
        CameraXPreview(modifier = Modifier.fillMaxSize())

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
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
                                    color = Color.Cyan,
                                    tool = DrawingTool.PEN,
                                    points = currentPoints,
                                    boundingBox = DrawnStroke.calculateBounds(currentPoints)
                                )
                                onStrokeDrawn(newStroke)
                            }
                            currentPoints = emptyList()
                        }
                    )
                }
        ) {
            // Draw cutout image with real-time 3D spatial motion transforms
            val imgWidth = imageBitmap.width.toFloat()
            val imgHeight = imageBitmap.height.toFloat()

            if (imgWidth > 0 && imgHeight > 0 && size.width > 0 && size.height > 0) {
                val maxDrawW = size.width * 0.70f
                val maxDrawH = size.height * 0.50f

                val scale = minOf(maxDrawW / imgWidth, maxDrawH / imgHeight, 2.0f)
                val drawWidth = (imgWidth * scale).toInt().coerceAtLeast(1)
                val drawHeight = (imgHeight * scale).toInt().coerceAtLeast(1)

                val baseXOffset = (size.width - drawWidth) / 2f
                val baseYOffset = (size.height - drawHeight) / 2f

                // Apply real-time animated spatial motion offsets
                val animX = currentTransform.translateX * (size.width * 0.30f)
                val animY = -currentTransform.translateY * (size.height * 0.30f)

                val finalX = baseXOffset + animX
                val finalY = baseYOffset + animY

                // Soft environmental contact shadow beneath the object
                if (isHarmonized) {
                    drawOval(
                        color = Color(0x66000000),
                        topLeft = Offset(finalX + (drawWidth * 0.15f), finalY + drawHeight - 10f),
                        size = Size(drawWidth * 0.70f, 24f)
                    )
                }

                withTransform({
                    rotate(
                        degrees = currentTransform.rotationY,
                        pivot = Offset(finalX + drawWidth / 2f, finalY + drawHeight / 2f)
                    )
                }) {
                    drawImage(
                        image = imageBitmap,
                        dstOffset = IntOffset(finalX.toInt(), finalY.toInt()),
                        dstSize = IntSize(drawWidth, drawHeight),
                        colorFilter = if (isHarmonized) ColorFilter.colorMatrix(harmonizationMatrix) else null
                    )
                }
            }

            // Draw finalized strokes
            for (stroke in uiState.strokes) {
                if (stroke.points.size > 1) {
                    val path = androidx.compose.ui.graphics.Path().apply {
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

            // Draw active stroke
            if (currentPoints.size > 1) {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(currentPoints.first().x, currentPoints.first().y)
                    for (i in 1 until currentPoints.size) {
                        lineTo(currentPoints[i].x, currentPoints[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = Color.Cyan,
                    style = Stroke(
                        width = 8f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}
