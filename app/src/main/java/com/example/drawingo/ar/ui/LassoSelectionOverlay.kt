package com.example.drawingo.ar.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.drawingo.ar.DrawingoObjectProcessor
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.theme.IrisGlossTop
import kotlinx.coroutines.launch

@Composable
fun LassoSelectionOverlay(
    capturedBitmap: Bitmap,
    onObjectSelected: (Bitmap) -> Unit,
    onAutoAiRequested: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var lassoPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var displayedSize by remember { mutableStateOf(IntSize.Zero) }
    var isProcessing by remember { mutableStateOf(false) }
    val imageBitmap = remember(capturedBitmap) { capturedBitmap.asImageBitmap() }
    val processor = remember { DrawingoObjectProcessor() }
    val coroutineScope = rememberCoroutineScope()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color(0xFF0E1017)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { displayedSize = it }
                    .pointerInput(capturedBitmap) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (!isProcessing) {
                                    lassoPoints = listOf(offset)
                                }
                            },
                            onDrag = { change, _ ->
                                if (!isProcessing) {
                                    change.consume()
                                    lassoPoints = lassoPoints + change.position
                                }
                            },
                            onDragEnd = {
                                if (!isProcessing && lassoPoints.size > 3 && displayedSize.width > 0 && displayedSize.height > 0) {
                                    isProcessing = true
                                    val pointsSnapshot = lassoPoints
                                    val canvasW = displayedSize.width.toFloat()
                                    val canvasH = displayedSize.height.toFloat()
                                    val bmpW = capturedBitmap.width.toFloat()
                                    val bmpH = capturedBitmap.height.toFloat()

                                    val scale = minOf(canvasW / bmpW, canvasH / bmpH)
                                    val drawW = bmpW * scale
                                    val drawH = bmpH * scale
                                    val offsetX = (canvasW - drawW) / 2f
                                    val offsetY = (canvasH - drawH) / 2f

                                    val bitmapPoints = pointsSnapshot.map { touch ->
                                        val bx = ((touch.x - offsetX) / scale).coerceIn(0f, bmpW - 1f)
                                        val by = ((touch.y - offsetY) / scale).coerceIn(0f, bmpH - 1f)
                                        Offset(bx, by)
                                    }

                                    coroutineScope.launch {
                                        val cropped = processor.processSmartLassoCutout(capturedBitmap, bitmapPoints)
                                        isProcessing = false
                                        onObjectSelected(cropped)
                                    }
                                }
                            }
                        )
                    }
            ) {
                if (displayedSize.width > 0 && displayedSize.height > 0) {
                    val canvasW = size.width
                    val canvasH = size.height
                    val bmpW = imageBitmap.width.toFloat()
                    val bmpH = imageBitmap.height.toFloat()

                    val scale = minOf(canvasW / bmpW, canvasH / bmpH)
                    val drawW = (bmpW * scale).toInt().coerceAtLeast(1)
                    val drawH = (bmpH * scale).toInt().coerceAtLeast(1)
                    val offsetX = ((canvasW - drawW) / 2f).toInt()
                    val offsetY = ((canvasH - drawH) / 2f).toInt()

                    drawImage(
                        image = imageBitmap,
                        dstOffset = IntOffset(offsetX, offsetY),
                        dstSize = IntSize(drawW, drawH)
                    )
                }

                if (lassoPoints.size > 1) {
                    val path = Path().apply {
                        moveTo(lassoPoints.first().x, lassoPoints.first().y)
                        for (i in 1 until lassoPoints.size) {
                            lineTo(lassoPoints[i].x, lassoPoints[i].y)
                        }
                        close()
                    }
                    drawPath(
                        path = path,
                        color = Color.White,
                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = path,
                        color = IrisGlossTop,
                        style = Stroke(
                            width = 5f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f)
                        )
                    )
                }
            }

            // Frosted Top Instruction Pill (zero emojis)
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                shape = RoundedCornerShape(22.dp),
                color = Color(0xCC121520)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Creating cutout…",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Gesture,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Trace around an object",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Draw a loop around what you want to keep",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC7CEE0)
                        )
                    }
                }
            }

            // Bottom Glossy Controls (properly spaced horizontally)
            if (!isProcessing) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlossyPillButton(
                        text = "Auto cutout",
                        leadingIcon = Icons.Rounded.AutoAwesome,
                        style = GlossyStyle.FrostedCamera,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        onClick = onAutoAiRequested
                    )
                    GlossyPillButton(
                        text = "Cancel",
                        style = GlossyStyle.Porcelain,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        onClick = onCancel
                    )
                }
            }
        }
    }
}
