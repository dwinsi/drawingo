package com.example.drawingo.ar.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.drawingo.R
import com.example.drawingo.ar.util.ArSceneCompositor
import com.example.drawingo.data.DefaultDrawingoObjectRepository
import com.example.drawingo.data.DrawingDatabase
import com.example.drawingo.data.DrawingoObjectEntity
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.designsystem.components.glossy.porcelainGloss
import com.example.drawingo.theme.LocalReducedMotion
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import com.example.drawingo.util.ExportUtils
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * First-class Photo Cutout & AR Sticker Camera Studio route.
 * Captures or imports a photo, isolates subjects on-device with ML Kit or manual lasso,
 * places one or more movable/zoomable/rotatable/styled AR stickers directly on the live camera feed,
 * captures composite AR photos (to save or paint over in Canvas), and drops cutouts into Canvas.
 */
@Composable
fun PhotoCutoutStudioScreen(
    currentProjectId: Long?,
    onNavigateBack: () -> Unit,
    onOpenCutoutInCanvas: (Bitmap) -> Unit,
    onOpenCapturedPhotoInCanvas: (Bitmap) -> Unit = onOpenCutoutInCanvas,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val reducedMotion = LocalReducedMotion.current
    val arViewModel: DrawingoObjectViewModel = viewModel()
    val uiState by arViewModel.uiState.collectAsState()

    val repository = remember {
        DefaultDrawingoObjectRepository(DrawingDatabase.getDatabase(context).drawingoObjectDao())
    }
    val savedObjects by repository.getAllObjects().collectAsState(initial = emptyList())

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var useAutoDetect by remember { mutableStateOf(true) }
    var isHarmonized by remember { mutableStateOf(true) }
    var showStickerTray by remember { mutableStateOf(false) }

    // Live AR camera capture states
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    var latestAnimTime by remember { mutableFloatStateOf(0f) }
    var countdownRemaining by remember { mutableIntStateOf(0) }
    var isCapturing by remember { mutableStateOf(false) }
    var showShutterFlash by remember { mutableStateOf(false) }
    var capturedArPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var isSavingPhoto by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && pendingCameraUri != null) {
            selectedImageUri = pendingCameraUri
            useAutoDetect = true
            arViewModel.setLoading()
        }
    }

    val startCameraCapture = {
        val file = File(context.cacheDir, "drawingo_cutout_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pendingCameraUri = uri
        cameraLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            startCameraCapture()
        } else {
            Toast.makeText(context, "Allow camera access in Settings to take a photo.", Toast.LENGTH_SHORT).show()
        }
    }

    val launchCameraFlow = {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startCameraCapture()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            useAutoDetect = true
            arViewModel.setLoading()
        }
    }

    val decodedBitmap by produceState<Bitmap?>(initialValue = null, key1 = selectedImageUri) {
        val uri = selectedImageUri
        value = if (uri == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = ImageDecoder.createSource(context.contentResolver, uri)
                        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                            decoder.isMutableRequired = true
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    fun saveAndLoadCutout(cutout: Bitmap) {
        coroutineScope.launch {
            val fileName = "cutout_${System.currentTimeMillis()}.png"
            val savedPath = withContext(Dispatchers.IO) {
                repository.saveCutoutBitmap(context, cutout, fileName)
            }
            val entity = DrawingoObjectEntity(
                projectId = currentProjectId ?: 0L,
                originalImagePath = selectedImageUri?.toString().orEmpty(),
                cutoutImagePath = savedPath
            )
            repository.saveObject(entity)
            arViewModel.loadCutout(cutout)
        }
    }

    fun triggerArPhotoCapture(readyState: DrawingoObjectUiState.Ready) {
        if (isCapturing) return
        coroutineScope.launch {
            isCapturing = true
            try {
                if (readyState.timerSeconds > 0) {
                    for (sec in readyState.timerSeconds downTo 1) {
                        countdownRemaining = sec
                        delay(1000L)
                    }
                    countdownRemaining = 0
                }

                // Capture live WYSIWYG camera frame on Main thread (fallback to crisp white if camera isn't ready)
                val vpW = viewportSize.width.coerceAtLeast(720)
                val vpH = viewportSize.height.coerceAtLeast(1280)
                val cameraFrame = previewViewRef?.bitmap ?: Bitmap.createBitmap(vpW, vpH, Bitmap.Config.ARGB_8888).apply {
                    AndroidCanvas(this).drawColor(AndroidColor.WHITE)
                }

                if (!reducedMotion) {
                    showShutterFlash = true
                }

                val latestState = (arViewModel.uiState.value as? DrawingoObjectUiState.Ready) ?: readyState
                val composite = withContext(Dispatchers.Default) {
                    ArSceneCompositor.compositeScene(
                        cameraBitmap = cameraFrame,
                        viewportWidth = viewportSize.width.toFloat().coerceAtLeast(cameraFrame.width.toFloat()),
                        viewportHeight = viewportSize.height.toFloat().coerceAtLeast(cameraFrame.height.toFloat()),
                        stickers = latestState.stickers,
                        strokes = latestState.strokes,
                        isHarmonized = isHarmonized,
                        animTimeSeconds = latestAnimTime,
                        reducedMotion = reducedMotion
                    )
                }
                if (!cameraFrame.isRecycled) cameraFrame.recycle()

                if (!reducedMotion) {
                    delay(120L)
                    showShutterFlash = false
                }
                capturedArPhoto = composite
            } finally {
                countdownRemaining = 0
                showShutterFlash = false
                isCapturing = false
            }
        }
    }

    // Mode 1: AR Sticker Live Camera Stage (Multi-Sticker Move/Zoom/Rotate/Flip/Style + Shutter Capture)
    if (uiState is DrawingoObjectUiState.Ready) {
        val readyState = uiState as DrawingoObjectUiState.Ready
        Box(modifier = modifier.fillMaxSize()) {
            DrawingoObjectCanvasOverlay(
                uiState = readyState,
                onStrokeDrawn = { arViewModel.addStroke(it) },
                onStickerSelected = { arViewModel.selectSticker(it) },
                onTransformSelectedSticker = { panX, panY, zoom, rotation ->
                    arViewModel.transformSelectedSticker(panX, panY, zoom, rotation)
                },
                onPreviewViewReady = { previewViewRef = it },
                onViewportSizeChanged = { viewportSize = it },
                onAnimTimeChanged = { latestAnimTime = it },
                isHarmonized = isHarmonized,
                hideSelectionChrome = isCapturing || countdownRemaining > 0,
                modifier = Modifier.fillMaxSize()
            )

            // Top Frosted Camera Bar: Back, Cutouts (+ add multi-sticker), Timer, Flip Camera, Add Sticker to Canvas
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlossyIconButton(
                        contentDescription = "Back",
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        style = GlossyStyle.FrostedCamera,
                        visualSize = 42.dp,
                        onClick = onNavigateBack
                    )

                    GlossyPillButton(
                        text = if (readyState.stickers.size > 1) "Stickers (${readyState.stickers.size})" else "Stickers",
                        leadingIcon = Icons.Rounded.Collections,
                        style = if (showStickerTray) GlossyStyle.TonalAccent else GlossyStyle.FrostedCamera,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        onClick = { showStickerTray = !showStickerTray }
                    )

                    GlossyPillButton(
                        text = if (readyState.timerSeconds > 0) "${readyState.timerSeconds}s" else "0s",
                        leadingIcon = Icons.Rounded.Timer,
                        style = if (readyState.timerSeconds > 0) GlossyStyle.TonalAccent else GlossyStyle.FrostedCamera,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        onClick = { arViewModel.cycleTimer() }
                    )

                    GlossyIconButton(
                        contentDescription = if (readyState.useFrontCamera) "Switch to back camera" else "Switch to selfie camera",
                        icon = Icons.Rounded.Cameraswitch,
                        style = if (readyState.useFrontCamera) GlossyStyle.TonalAccent else GlossyStyle.FrostedCamera,
                        visualSize = 40.dp,
                        onClick = { arViewModel.toggleCameraFacing() }
                    )

                    GlossyPillButton(
                        text = "Canvas",
                        leadingIcon = Icons.Rounded.AddPhotoAlternate,
                        style = GlossyStyle.PrimaryJewel,
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
                        onClick = { onOpenCutoutInCanvas(readyState.cutoutBitmap) }
                    )
                }

                // Subtle gesture hint pill when arranging stickers
                if (readyState.stageMode == ArStageMode.ARRANGE && !showStickerTray && countdownRemaining == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Drag to move · Pinch to zoom & rotate",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x8812151E))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = showStickerTray) {
                    StickerLibraryTray(
                        savedObjects = savedObjects,
                        onStickerSelected = { bitmap ->
                            // Drops additional cutout into the active live AR scene!
                            arViewModel.addStickerToScene(bitmap)
                            showStickerTray = false
                        },
                        onAddNewStickerClick = launchCameraFlow,
                        onDeleteStickerClick = { entity ->
                            coroutineScope.launch { repository.deleteObject(entity) }
                        }
                    )
                }
            }

            // Bottom Atelier AR Studio Dock (Shutter + Transform / Look / Motion / Doodle)
            ArCameraStudioDock(
                activeSticker = readyState.activeSticker,
                stickerCount = readyState.stickers.size,
                stageMode = readyState.stageMode,
                doodleColor = readyState.doodleColor,
                hasDoodles = readyState.strokes.isNotEmpty(),
                isHarmonized = isHarmonized,
                isCapturing = isCapturing,
                onCaptureClick = { triggerArPhotoCapture(readyState) },
                onStageModeChange = { arViewModel.setStageMode(it) },
                onToggleHarmonize = { isHarmonized = !isHarmonized },
                onScaleChange = { arViewModel.setSelectedStickerScale(it) },
                onRotationChange = { arViewModel.setSelectedStickerRotation(it) },
                onToggleFlip = { arViewModel.toggleSelectedStickerFlip() },
                onResetTransform = { arViewModel.resetSelectedStickerTransform() },
                onDuplicateSticker = { arViewModel.duplicateSelectedSticker() },
                onDeleteSticker = { arViewModel.deleteSelectedSticker() },
                onStyleSelected = { arViewModel.setSelectedStickerStyle(it) },
                onToggleShadow = { arViewModel.toggleSelectedStickerShadow() },
                onAlphaChange = { arViewModel.setSelectedStickerAlpha(it) },
                onMotionSelected = { arViewModel.applyMagicMotion(it) },
                onDoodleColorSelected = { arViewModel.setDoodleColor(it) },
                onUndoDoodle = { arViewModel.undoLastStroke() },
                onClearDoodles = { arViewModel.clearStrokes() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )

            // Crisp Self-Timer Countdown Overlay
            if (countdownRemaining > 0) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA12151E))
                            .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$countdownRemaining",
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Brief camera shutter flash overlay
            AnimatedVisibility(
                visible = showShutterFlash,
                enter = fadeIn(tween(40)),
                exit = fadeOut(tween(140)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.72f))
                )
            }

            // Post-Capture Atelier Review Dialog (Save to Photos or Paint in Canvas)
            val captured = capturedArPhoto
            if (captured != null) {
                ArCapturedPhotoReviewDialog(
                    capturedBitmap = captured,
                    isSaving = isSavingPhoto,
                    onSaveToPhotos = {
                        if (isSavingPhoto) return@ArCapturedPhotoReviewDialog
                        isSavingPhoto = true
                        coroutineScope.launch {
                            val uri = withContext(Dispatchers.IO) {
                                ExportUtils.saveBitmapToGallery(
                                    context = context,
                                    bitmap = captured,
                                    fileName = "Drawingo_AR_${System.currentTimeMillis()}",
                                    isTransparent = true
                                )
                            }
                            isSavingPhoto = false
                            val msg = if (uri != null) "Saved AR photo to Photos" else "Couldn't save AR photo"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onOpenInCanvas = {
                        capturedArPhoto = null
                        onOpenCapturedPhotoInCanvas(captured)
                    },
                    onDismiss = {
                        capturedArPhoto = null
                        if (!captured.isRecycled) captured.recycle()
                    }
                )
            }
        }
        return
    }

    // Mode 2: Photo chosen -> Auto Cutout or Manual Lasso selection
    val sourceBitmap = decodedBitmap
    if (selectedImageUri != null) {
        if (sourceBitmap == null) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(StudioSurface),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = StudioAccentUi)
                    Text("Loading photo…", style = MaterialTheme.typography.bodyMedium, color = StudioMutedText)
                }
            }
        } else if (useAutoDetect) {
            MultiSubjectPickerOverlay(
                capturedBitmap = sourceBitmap,
                onCutoutReady = { saveAndLoadCutout(it) },
                onLassoRequested = { useAutoDetect = false },
                onCancel = { selectedImageUri = null },
                modifier = modifier
            )
        } else {
            LassoSelectionOverlay(
                capturedBitmap = sourceBitmap,
                onObjectSelected = { saveAndLoadCutout(it) },
                onAutoAiRequested = { useAutoDetect = true },
                onCancel = { selectedImageUri = null },
                modifier = modifier
            )
        }
        return
    }

    // Mode 0: Pure White Atelier Cutout Studio Landing Hub
    Scaffold(
        containerColor = StudioSurface,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlossyIconButton(
                    contentDescription = "Back",
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    visualSize = 42.dp,
                    onClick = onNavigateBack
                )
                Column {
                    Text(
                        text = "AR Sticker & Cutout Studio",
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioText
                    )
                    Text(
                        text = "Cut out real objects, snap AR photos, or drop onto Canvas",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioMutedText
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(StudioSurface)
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = Color(0xFF1E2942).copy(alpha = 0.12f),
                        spotColor = Color(0xFF1E2942).copy(alpha = 0.18f)
                    ),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                border = BorderStroke(1.dp, StudioOutline),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .porcelainGloss(
                                style = GlossyStyle.TonalAccent,
                                shape = CircleShape,
                                restingElevation = 6.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = StudioAccentUi,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text(
                        text = "Create an AR sticker cutout",
                        style = MaterialTheme.typography.titleLarge,
                        color = StudioText
                    )
                    Text(
                        text = "Snap a toy, pet, or craft — resize, rotate, style, and capture live AR photos privately on your device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioMutedText
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlossyPillButton(
                            text = "Take photo",
                            leadingIcon = Icons.Rounded.CameraAlt,
                            style = GlossyStyle.PrimaryJewel,
                            modifier = Modifier.weight(1f),
                            onClick = launchCameraFlow
                        )
                        GlossyPillButton(
                            text = "Choose photo",
                            leadingIcon = Icons.Rounded.Image,
                            style = GlossyStyle.Porcelain,
                            modifier = Modifier.weight(1f),
                            onClick = { photoPickerLauncher.launch("image/*") }
                        )
                    }
                }
            }

            if (savedObjects.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Saved cutouts (${savedObjects.size}) — tap to launch AR camera",
                        style = MaterialTheme.typography.titleSmall,
                        color = StudioText
                    )
                    StickerLibraryTray(
                        savedObjects = savedObjects,
                        onStickerSelected = { bitmap -> arViewModel.loadCutout(bitmap) },
                        onAddNewStickerClick = launchCameraFlow,
                        onDeleteStickerClick = { entity ->
                            coroutineScope.launch { repository.deleteObject(entity) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ArCapturedPhotoReviewDialog(
    capturedBitmap: Bitmap,
    isSaving: Boolean,
    onSaveToPhotos: () -> Unit,
    onOpenInCanvas: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlossyDockSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 380.dp),
            shape = RoundedCornerShape(30.dp),
            elevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AR PHOTO CAPTURED",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioMutedText
                        )
                        Text(
                            text = "Ready to save or paint",
                            style = MaterialTheme.typography.titleMedium,
                            color = StudioText
                        )
                    }
                    GlossyIconButton(
                        contentDescription = "Retake AR photo",
                        icon = Icons.Rounded.Close,
                        visualSize = 38.dp,
                        onClick = onDismiss
                    )
                }

                val aspect = (capturedBitmap.width.toFloat() / capturedBitmap.height.toFloat().coerceAtLeast(1f))
                    .coerceIn(0.6f, 1.4f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspect)
                        .clip(RoundedCornerShape(20.dp))
                        .background(StudioControl)
                        .border(1.dp, StudioOutline, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = capturedBitmap.asImageBitmap(),
                        contentDescription = "Captured AR sticker photo preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlossyPillButton(
                        text = if (isSaving) "Saving…" else "Save photo",
                        leadingIcon = Icons.Rounded.Download,
                        style = GlossyStyle.Porcelain,
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f),
                        onClick = onSaveToPhotos
                    )
                    GlossyPillButton(
                        text = "Paint in canvas",
                        leadingIcon = Icons.Rounded.Brush,
                        style = GlossyStyle.PrimaryJewel,
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenInCanvas
                    )
                }
            }
        }
    }
}
