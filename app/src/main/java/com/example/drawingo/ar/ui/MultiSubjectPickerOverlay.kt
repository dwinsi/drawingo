package com.example.drawingo.ar.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
import com.example.drawingo.ar.DetectedSubject
import com.example.drawingo.ar.DrawingoObjectProcessor
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.theme.IrisGlossTop

@Composable
fun MultiSubjectPickerOverlay(
    capturedBitmap: Bitmap,
    onCutoutReady: (Bitmap) -> Unit,
    onLassoRequested: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val processor = remember { DrawingoObjectProcessor() }
    val imageBitmap = remember(capturedBitmap) { capturedBitmap.asImageBitmap() }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var detectedSubjects by remember { mutableStateOf<List<DetectedSubject>>(emptyList()) }
    var selectedSubjectIds by remember { mutableStateOf(setOf<Int>()) }
    var displayedSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(capturedBitmap) {
        isLoading = true
        errorMessage = null
        val result = processor.detectMultipleSubjects(capturedBitmap)
        if (result.isSuccess) {
            val subjects = result.getOrNull().orEmpty()
            if (subjects.isNotEmpty()) {
                detectedSubjects = subjects
                selectedSubjectIds = setOf(subjects.first().id)
            } else {
                errorMessage = "Couldn’t detect an object automatically. Try tracing it instead."
            }
        } else {
            errorMessage = "Auto cutout isn’t available right now. You can trace the object manually."
        }
        isLoading = false
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color(0xFF0E1017)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (isLoading) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Finding objects…",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            } else if (errorMessage != null || detectedSubjects.isEmpty()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorMessage ?: "No objects found.",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlossyPillButton(
                            text = "Trace manually",
                            leadingIcon = Icons.Rounded.Gesture,
                            style = GlossyStyle.PrimaryJewel,
                            onClick = onLassoRequested
                        )
                        GlossyPillButton(
                            text = "Cancel",
                            style = GlossyStyle.FrostedCamera,
                            onClick = onCancel
                        )
                    }
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { displayedSize = it }
                        .pointerInput(detectedSubjects, displayedSize) {
                            detectTapGestures { tapOffset ->
                                if (displayedSize.width > 0 && displayedSize.height > 0) {
                                    val canvasW = displayedSize.width.toFloat()
                                    val canvasH = displayedSize.height.toFloat()
                                    val bmpW = capturedBitmap.width.toFloat()
                                    val bmpH = capturedBitmap.height.toFloat()

                                    val scale = minOf(canvasW / bmpW, canvasH / bmpH)
                                    val drawW = bmpW * scale
                                    val drawH = bmpH * scale
                                    val offsetX = (canvasW - drawW) / 2f
                                    val offsetY = (canvasH - drawH) / 2f

                                    val tappedSubject = detectedSubjects.find { subject ->
                                        val left = offsetX + (subject.bounds.left * scale)
                                        val top = offsetY + (subject.bounds.top * scale)
                                        val right = offsetX + (subject.bounds.right * scale)
                                        val bottom = offsetY + (subject.bounds.bottom * scale)
                                        tapOffset.x in left..right && tapOffset.y in top..bottom
                                    }

                                    if (tappedSubject != null) {
                                        val newSelection = selectedSubjectIds.toMutableSet()
                                        if (newSelection.contains(tappedSubject.id)) {
                                            newSelection.remove(tappedSubject.id)
                                        } else {
                                            newSelection.add(tappedSubject.id)
                                        }
                                        selectedSubjectIds = newSelection
                                    }
                                }
                            }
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

                        detectedSubjects.forEach { subject ->
                            val isSelected = selectedSubjectIds.contains(subject.id)
                            val left = offsetX + (subject.bounds.left * scale)
                            val top = offsetY + (subject.bounds.top * scale)
                            val width = subject.bounds.width * scale
                            val height = subject.bounds.height * scale

                            if (isSelected) {
                                drawRect(
                                    color = IrisGlossTop.copy(alpha = 0.16f),
                                    topLeft = Offset(left, top),
                                    size = Size(width, height)
                                )
                            }
                            drawRect(
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.65f),
                                topLeft = Offset(left, top),
                                size = Size(width, height),
                                style = Stroke(
                                    width = if (isSelected) 6f else 3f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f)
                                )
                            )
                        }
                    }
                }

                // Header Instruction Pill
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
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Tap objects to select",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "${selectedSubjectIds.size} of ${detectedSubjects.size} selected",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD8CCF2)
                        )
                    }
                }

                // Bottom Glossy Controls
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlossyPillButton(
                        text = "Use selection",
                        leadingIcon = Icons.Rounded.Check,
                        style = GlossyStyle.PrimaryJewel,
                        enabled = selectedSubjectIds.isNotEmpty(),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        onClick = {
                            val chosen = detectedSubjects.filter { selectedSubjectIds.contains(it.id) }
                            if (chosen.isNotEmpty()) {
                                val combined = processor.combineSubjects(
                                    selectedSubjects = chosen,
                                    totalWidth = capturedBitmap.width,
                                    totalHeight = capturedBitmap.height
                                )
                                onCutoutReady(combined)
                            }
                        }
                    )

                    GlossyPillButton(
                        text = "Trace manually",
                        leadingIcon = Icons.Rounded.Gesture,
                        style = GlossyStyle.FrostedCamera,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        onClick = onLassoRequested
                    )
                }
            }
        }
    }
}
