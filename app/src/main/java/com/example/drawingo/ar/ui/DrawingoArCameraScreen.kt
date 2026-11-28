package com.example.drawingo.ar.ui

import android.graphics.Bitmap
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.drawingo.ar.ArAvailabilityChecker
import com.example.drawingo.ar.SpatialMotionEngine
import com.example.drawingo.ar.SpatialTransform
import kotlinx.coroutines.isActive

@Composable
fun DrawingoArCameraScreen(
    cutoutBitmap: Bitmap,
    selectedMotion: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val availabilityChecker = remember { ArAvailabilityChecker() }
    val motionEngine = remember { SpatialMotionEngine() }
    val imageBitmap = remember(cutoutBitmap) { cutoutBitmap.asImageBitmap() }

    var isArSupported by remember { mutableStateOf(true) }
    var objectPlaced by remember { mutableStateOf(false) }
    var placedPosition by remember { mutableStateOf(Offset.Unspecified) }
    var animTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        isArSupported = availabilityChecker.isSupported(context)
        val startTime = System.currentTimeMillis()
        while (isActive) {
            withInfiniteAnimationFrameMillis { frameTime ->
                animTime = (frameTime - startTime) / 1000f
            }
        }
    }

    val currentTransform: SpatialTransform = remember(selectedMotion, animTime) {
        motionEngine.calculateTransform(selectedMotion, animTime)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color.Black
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Simulated / Camera World Viewport Surface
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF111111)) // Camera Feed background
                    .pointerInput(Unit) {
                        detectTapGestures { tapOffset ->
                            placedPosition = tapOffset
                            objectPlaced = true
                        }
                    }
            ) {
                // Render placed AR object with 3D Spatial Motion applied
                if (objectPlaced && placedPosition != Offset.Unspecified) {
                    val baseScale = 0.8f
                    val scaleX = baseScale
                    val scaleY = baseScale

                    val imgW = (imageBitmap.width * scaleX).toInt().coerceAtLeast(1)
                    val imgH = (imageBitmap.height * scaleY).toInt().coerceAtLeast(1)

                    // Compute animated spatial offset
                    val offsetX = placedPosition.x + (currentTransform.translateX * 200f) - (imgW / 2f)
                    val offsetY = placedPosition.y - (currentTransform.translateY * 200f) - (imgH / 2f)

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawImage(
                            image = imageBitmap,
                            dstOffset = IntOffset(offsetX.toInt(), offsetY.toInt()),
                            dstSize = IntSize(imgW, imgH)
                        )
                    }
                }

                // Surface indicator if not yet placed
                if (!objectPlaced) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .border(2.dp, Color.Cyan, RoundedCornerShape(16.dp)),
                        color = Color(0x66000000),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "📍 Tap anywhere on the floor or table to drop your object!",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                        )
                    }
                }
            }

            // Top Header Bar
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xCC000000)
                ) {
                    Text(
                        text = "🌐 AR Motion Mode: $selectedMotion",
                        color = Color.Cyan,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .background(Color(0xCC000000), RoundedCornerShape(50))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close AR",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
