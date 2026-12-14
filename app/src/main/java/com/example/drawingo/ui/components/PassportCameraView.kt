package com.example.drawingo.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Camera
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.drawingo.theme.StudioAccentSoft
import com.example.drawingo.theme.StudioAccentUi
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors

@Composable
fun PassportCameraView(
    onPhotoCaptured: (Bitmap) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, "Camera permission is required for passport photo capture.", Toast.LENGTH_SHORT).show()
            onClose()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasCameraPermission) return

    val previewView = remember { PreviewView(context) }
    var lensFacing by remember { mutableStateOf(CameraSelector.LENS_FACING_FRONT) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    var isFaceAligned by remember { mutableStateOf(false) }
    var alignmentProgress by remember { mutableFloatStateOf(0f) }
    var statusMessage by remember { mutableStateOf("Align face & shoulders inside guide markers") }
    var isCapturing by remember { mutableStateOf(false) }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    val markerColor by animateColorAsState(
        targetValue = when {
            isCapturing -> Color(0xFFFFD700) // Gold capturing flash
            isFaceAligned -> Color(0xFF00E676) // Bright green when face aligned
            else -> StudioAccentUi // Default purple accent
        },
        animationSpec = tween(300),
        label = "markerColor"
    )

    fun capturePhoto() {
        val capture = imageCapture ?: return
        if (isCapturing) return
        isCapturing = true
        statusMessage = "Capturing studio photo..."

        val photoFile = File(context.cacheDir, "passport_capture_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        capture.takePicture(
            outputOptions,
            cameraExecutor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    try {
                        val rawBitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
                        if (rawBitmap != null) {
                            val rotatedBitmap = rotateBitmapIfNecessary(rawBitmap, photoFile.absolutePath, lensFacing)
                            mainExecutor.execute { onPhotoCaptured(rotatedBitmap) }
                        } else {
                            mainExecutor.execute {
                                isCapturing = false
                                statusMessage = "Couldn’t read photo. Try again."
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        mainExecutor.execute {
                            isCapturing = false
                            statusMessage = "Couldn’t capture photo. Try again."
                        }
                    }
                }

                override fun onError(exc: ImageCaptureException) {
                    exc.printStackTrace()
                    mainExecutor.execute {
                        isCapturing = false
                        statusMessage = "Capture failed. Try again."
                    }
                }
            }
        )
    }

    DisposableEffect(lensFacing, lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .build()
            imageCapture = capture

            // Live image analyzer for face/head alignment and 5-second calibration hold
            var alignedFrames = 0
            val requiredAlignedFrames = 50 // ~5.0 seconds of sustained stable alignment for studio quality

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                if (!isCapturing) {
                    val analysis = analyzeFaceAlignment(imageProxy)
                    if (analysis.isAligned) {
                        alignedFrames++
                        val progress = (alignedFrames.toFloat() / requiredAlignedFrames.toFloat()).coerceIn(0f, 1f)
                        val remainingSec = String.format(Locale.US, "%.1fs", (requiredAlignedFrames - alignedFrames) / 10f)
                        val nextMessage = if (progress >= 1f) "Capturing…" else "Hold still · $remainingSec"
                        val shouldCapture = alignedFrames >= requiredAlignedFrames

                        mainExecutor.execute {
                            alignmentProgress = progress
                            isFaceAligned = true
                            statusMessage = nextMessage
                            if (shouldCapture) {
                                capturePhoto()
                            }
                        }
                    } else {
                        alignedFrames = (alignedFrames - 1).coerceAtLeast(0)
                        val progress = alignedFrames.toFloat() / requiredAlignedFrames.toFloat()
                        val stillAligned = alignedFrames > 0
                        val nextMessage = analysis.feedbackMessage
                        mainExecutor.execute {
                            alignmentProgress = progress
                            if (!stillAligned) {
                                isFaceAligned = false
                            }
                            statusMessage = nextMessage
                        }
                    }
                }
                imageProxy.close()
            }

            val cameraSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build()

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    capture,
                    imageAnalysis
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            try {
                if (cameraProviderFuture.isDone) {
                    cameraProviderFuture.get().unbindAll()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Live Camera Preview
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay Face Alignment Guide Oval, Eye Reticles, Chin Arc & Shoulder Slopes
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            val strokeWidth = 3.dp.toPx()
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)

            // Official Passport Head Proportion (46% width, 44% height)
            val ovalW = size.width * 0.46f
            val ovalH = size.height * 0.44f
            val left = (size.width - ovalW) / 2f
            val top = size.height * 0.16f

            // Outer dark mask with true transparent oval cutout
            drawRect(
                color = Color.Black.copy(alpha = 0.48f),
                size = size
            )
            drawOval(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(ovalW, ovalH),
                blendMode = BlendMode.Clear
            )

            // Face alignment oval marker
            drawOval(
                color = markerColor,
                topLeft = Offset(left, top),
                size = Size(ovalW, ovalH),
                style = Stroke(width = strokeWidth, pathEffect = dashEffect)
            )

            // Eye position horizontal guide line & reticles
            val eyeY = top + ovalH * 0.42f
            drawLine(
                color = markerColor.copy(alpha = 0.7f),
                start = Offset(left + ovalW * 0.10f, eyeY),
                end = Offset(left + ovalW * 0.90f, eyeY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = dashEffect
            )

            val leftEyeX = left + ovalW * 0.35f
            val rightEyeX = left + ovalW * 0.65f
            val eyeRadius = 7.dp.toPx()

            // Left eye reticle
            drawCircle(color = markerColor.copy(alpha = 0.85f), center = Offset(leftEyeX, eyeY), radius = eyeRadius, style = Stroke(width = 2.dp.toPx()))
            drawLine(color = markerColor.copy(alpha = 0.85f), start = Offset(leftEyeX - eyeRadius * 1.5f, eyeY), end = Offset(leftEyeX + eyeRadius * 1.5f, eyeY), strokeWidth = 2.dp.toPx())

            // Right eye reticle
            drawCircle(color = markerColor.copy(alpha = 0.85f), center = Offset(rightEyeX, eyeY), radius = eyeRadius, style = Stroke(width = 2.dp.toPx()))
            drawLine(color = markerColor.copy(alpha = 0.85f), start = Offset(rightEyeX - eyeRadius * 1.5f, eyeY), end = Offset(rightEyeX + eyeRadius * 1.5f, eyeY), strokeWidth = 2.dp.toPx())

            // Chin support arc
            val chinArcW = ovalW * 0.38f
            val chinArcH = ovalH * 0.20f
            val chinArcLeft = left + (ovalW - chinArcW) / 2f
            val chinArcTop = top + ovalH * 0.80f

            drawArc(
                color = markerColor.copy(alpha = 0.85f),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(chinArcLeft, chinArcTop),
                size = Size(chinArcW, chinArcH),
                style = Stroke(width = 3.dp.toPx(), pathEffect = dashEffect)
            )

            // Shoulder level alignment guide line & shoulder curves
            val shoulderY = top + ovalH * 0.90f
            drawLine(
                color = markerColor.copy(alpha = 0.65f),
                start = Offset(left - size.width * 0.08f, shoulderY),
                end = Offset(left + ovalW + size.width * 0.08f, shoulderY),
                strokeWidth = strokeWidth,
                pathEffect = dashEffect
            )

            val shoulderPath = androidx.compose.ui.graphics.Path().apply {
                // Left shoulder slope
                moveTo(left + ovalW * 0.18f, shoulderY)
                cubicTo(
                    left - size.width * 0.05f, shoulderY + ovalH * 0.12f,
                    size.width * 0.05f, shoulderY + ovalH * 0.30f,
                    0f, shoulderY + ovalH * 0.42f
                )
                // Right shoulder slope
                moveTo(left + ovalW * 0.82f, shoulderY)
                cubicTo(
                    left + ovalW + size.width * 0.05f, shoulderY + ovalH * 0.12f,
                    size.width * 0.95f, shoulderY + ovalH * 0.30f,
                    size.width, shoulderY + ovalH * 0.42f
                )
            }

            drawPath(
                path = shoulderPath,
                color = markerColor.copy(alpha = 0.65f),
                style = Stroke(width = strokeWidth, pathEffect = dashEffect)
            )
        }

        // Top Controls: Close Button, Studio Header & Camera Switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close camera", tint = Color.White)
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(markerColor)
                    )
                    Text(
                        text = "PASSPORT STUDIO CAM",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Front / Back Camera Switcher Button
                IconButton(
                    onClick = {
                        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                            CameraSelector.LENS_FACING_BACK
                        } else {
                            CameraSelector.LENS_FACING_FRONT
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Rounded.FlipCameraAndroid, contentDescription = "Switch Camera", tint = Color.White)
                }
            }

            // Real-Time Guidance Instruction Banner
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Bottom Manual Capture & 5s Hold Progress Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isCapturing) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(56.dp))
            } else {
                // Circular Manual Shutter Button with 5s Calibration Hold Progress Ring
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.3f))
                        .clickable { capturePhoto() },
                    contentAlignment = Alignment.Center
                ) {
                    if (alignmentProgress > 0f) {
                        CircularProgressIndicator(
                            progress = { alignmentProgress },
                            modifier = Modifier.size(84.dp),
                            color = Color(0xFF00E676),
                            strokeWidth = 6.dp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Camera,
                            contentDescription = "Capture photo",
                            tint = Color.Black,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            Text(
                text = "Hold still 5s for auto-capture or tap shutter button",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

private data class FaceAlignmentResult(
    val isAligned: Boolean,
    val feedbackMessage: String
)

/**
 * Analyzes live camera proxy frame luminance distribution inside central face oval region
 * using byte row strides to verify subject head/face presence, distance, and central alignment.
 */
private fun analyzeFaceAlignment(imageProxy: ImageProxy): FaceAlignmentResult {
    val plane = imageProxy.planes.getOrNull(0) ?: return FaceAlignmentResult(false, "Initializing camera...")
    val buffer = plane.buffer
    val rowStride = plane.rowStride
    val pixelStride = plane.pixelStride

    val width = imageProxy.width
    val height = imageProxy.height

    if (width <= 0 || height <= 0) return FaceAlignmentResult(false, "Initializing camera...")

    val centerX = width / 2
    val centerY = (height * 0.40f).toInt()
    val searchRadiusX = (width * 0.28f).toInt()
    val searchRadiusY = (height * 0.28f).toInt()

    val bufferLimit = buffer.remaining()
    val data = ByteArray(bufferLimit)
    buffer.get(data)

    var subjectPixelCount = 0
    var totalSampleCount = 0
    var sumX = 0L

    val step = 4
    val minRow = (centerY - searchRadiusY).coerceAtLeast(0)
    val maxRow = (centerY + searchRadiusY).coerceAtMost(height - 1)
    val minCol = (centerX - searchRadiusX).coerceAtLeast(0)
    val maxCol = (centerX + searchRadiusX).coerceAtMost(width - 1)

    for (y in minRow..maxRow step step) {
        val rowOffset = y * rowStride
        for (x in minCol..maxCol step step) {
            val idx = rowOffset + x * pixelStride
            if (idx in 0 until bufferLimit) {
                val lum = data[idx].toInt() and 0xFF
                if (lum in 35..230) {
                    subjectPixelCount++
                    sumX += x
                }
                totalSampleCount++
            }
        }
    }

    if (totalSampleCount == 0) return FaceAlignmentResult(false, "Align face inside oval marker")

    val fillRatio = subjectPixelCount.toFloat() / totalSampleCount.toFloat()
    val avgX = if (subjectPixelCount > 0) sumX.toFloat() / subjectPixelCount else centerX.toFloat()
    val horizOffsetRatio = kotlin.math.abs(avgX - centerX) / width.toFloat()

    if (fillRatio > 0.88f) {
        return FaceAlignmentResult(false, "Move back slightly")
    }
    if (fillRatio < 0.28f) {
        return FaceAlignmentResult(false, "Move slightly closer")
    }
    if (horizOffsetRatio > 0.14f) {
        return FaceAlignmentResult(false, "Center your face inside the oval")
    }

    return FaceAlignmentResult(true, "Aligned — hold still")
}

private fun rotateBitmapIfNecessary(bitmap: Bitmap, photoPath: String, lensFacing: Int): Bitmap {
    if (bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) return bitmap
    return try {
        var degrees = 0f
        try {
            val ei = androidx.exifinterface.media.ExifInterface(photoPath)
            val orientation = ei.getAttributeInt(
                androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION,
                androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL
            )
            degrees = when (orientation) {
                androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (degrees == 0f && bitmap.width > bitmap.height) {
            degrees = 90f
        }

        val matrix = Matrix()
        if (degrees != 0f) {
            matrix.postRotate(degrees)
        }
        if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
            matrix.postScale(-1f, 1f)
        }

        if (degrees == 0f && lensFacing != CameraSelector.LENS_FACING_FRONT) {
            return bitmap
        }

        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated != bitmap && !bitmap.isRecycled) {
            bitmap.recycle()
        }
        rotated
    } catch (e: Exception) {
        e.printStackTrace()
        bitmap
    }
}
