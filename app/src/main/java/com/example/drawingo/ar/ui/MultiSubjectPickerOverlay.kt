package com.example.drawingo.ar.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.drawingo.ar.DetectedSubject
import com.example.drawingo.ar.DrawingoObjectProcessor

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
                // Default select the first detected subject
                selectedSubjectIds = setOf(subjects.first().id)
            } else {
                errorMessage = "No subjects detected automatically. Please try Lasso Selection."
            }
        } else {
            errorMessage = result.exceptionOrNull()?.message ?: "Multi-subject detection unavailable."
        }
        isLoading = false
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color.Black
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (isLoading) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color.Cyan)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "🤖 AI Detecting Subjects in Photo...",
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
                        text = errorMessage ?: "No subjects found.",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onLassoRequested) {
                            Text("Use Lasso Selection")
                        }
                        OutlinedButton(onClick = onCancel) {
                            Text("Cancel", color = Color.White)
                        }
                    }
                }
            } else {
                // Interactive Photo + Subject Bounding Boxes Canvas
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

                                    // Check which subject bounding box was tapped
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

                        // Draw base photo
                        drawImage(
                            image = imageBitmap,
                            dstOffset = IntOffset(offsetX, offsetY),
                            dstSize = IntSize(drawW, drawH)
                        )

                        // Draw dotted glowing outlines around every detected subject
                        detectedSubjects.forEach { subject ->
                            val isSelected = selectedSubjectIds.contains(subject.id)
                            val left = offsetX + (subject.bounds.left * scale)
                            val top = offsetY + (subject.bounds.top * scale)
                            val width = subject.bounds.width * scale
                            val height = subject.bounds.height * scale

                            drawRect(
                                color = if (isSelected) Color.Cyan else Color.Yellow,
                                topLeft = Offset(left, top),
                                size = Size(width, height),
                                style = Stroke(
                                    width = if (isSelected) 8f else 4f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
                                )
                            )
                        }
                    }
                }

                // Header instructions
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xCC000000)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🤖 Tap subjects to select or combine them",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "${selectedSubjectIds.size} of ${detectedSubjects.size} Subjects Selected",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Cyan
                        )
                    }
                }

                // Bottom Controls
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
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
                        },
                        enabled = selectedSubjectIds.isNotEmpty()
                    ) {
                        Text("Confirm Selection ✨")
                    }

                    OutlinedButton(onClick = onLassoRequested) {
                        Text("✏️ Lasso", color = Color.White)
                    }
                }
            }
        }
    }
}
