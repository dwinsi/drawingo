package com.example.drawingo.ar.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.drawingo.R
import com.example.drawingo.data.DefaultDrawingoObjectRepository
import com.example.drawingo.data.DrawingDatabase
import com.example.drawingo.data.DrawingoObjectEntity
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.designsystem.components.glossy.porcelainGloss
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * First-class Photo Cutout & Sticker Studio route.
 * Captures or imports a photo, isolates subjects on-device with ML Kit or manual lasso,
 * lets users doodle over the cutout with live motion preview, and saves cutouts locally.
 */
@Composable
fun PhotoCutoutStudioScreen(
    currentProjectId: Long?,
    onNavigateBack: () -> Unit,
    onOpenCutoutInCanvas: (Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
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

    // Mode 1: Cutout is ready -> Interactive Stage + Motion Dock + Saved Cutouts
    if (uiState is DrawingoObjectUiState.Ready) {
        val readyState = uiState as DrawingoObjectUiState.Ready
        Box(modifier = modifier.fillMaxSize()) {
            DrawingoObjectCanvasOverlay(
                uiState = readyState,
                onStrokeDrawn = { arViewModel.addStroke(it) },
                isHarmonized = isHarmonized,
                modifier = Modifier.fillMaxSize()
            )

            DrawingoObjectDockControls(
                selectedMotion = readyState.selectedMotion,
                onMotionSelected = { arViewModel.applyMagicMotion(it) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )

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
                        onClick = onNavigateBack
                    )

                    GlossyIconButton(
                        contentDescription = "Reselect cutout",
                        icon = Icons.Rounded.Refresh,
                        style = GlossyStyle.FrostedCamera,
                        onClick = {
                            if (selectedImageUri != null) {
                                useAutoDetect = false
                                arViewModel.setLoading()
                            } else {
                                launchCameraFlow()
                            }
                        }
                    )

                    GlossyPillButton(
                        text = "Blend light",
                        leadingIcon = Icons.Rounded.WbSunny,
                        style = if (isHarmonized) GlossyStyle.TonalAccent else GlossyStyle.FrostedCamera,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        onClick = { isHarmonized = !isHarmonized }
                    )

                    GlossyPillButton(
                        text = "Cutouts",
                        leadingIcon = Icons.Rounded.Collections,
                        style = if (showStickerTray) GlossyStyle.TonalAccent else GlossyStyle.FrostedCamera,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        onClick = { showStickerTray = !showStickerTray }
                    )

                    GlossyPillButton(
                        text = stringResource(R.string.cutout_add_to_canvas),
                        leadingIcon = Icons.Rounded.AddPhotoAlternate,
                        style = GlossyStyle.PrimaryJewel,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        onClick = { onOpenCutoutInCanvas(readyState.cutoutBitmap) }
                    )
                }

                AnimatedVisibility(visible = showStickerTray) {
                    StickerLibraryTray(
                        savedObjects = savedObjects,
                        onStickerSelected = { bitmap ->
                            arViewModel.loadCutout(bitmap)
                            showStickerTray = false
                        },
                        onAddNewStickerClick = launchCameraFlow,
                        onDeleteStickerClick = { entity ->
                            coroutineScope.launch { repository.deleteObject(entity) }
                        }
                    )
                }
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

    // Mode 0: Pure White Porcelain Gloss Studio Landing Hub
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
                        text = "Photo Cutout Studio",
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioText
                    )
                    Text(
                        text = "Cut out real objects on-device to doodle and animate",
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
                        text = "Create a sticker cutout",
                        style = MaterialTheme.typography.titleLarge,
                        color = StudioText
                    )
                    Text(
                        text = "Snap a toy, pet, or craft — Drawingo removes the background privately on your device.",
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
                        text = "Saved cutouts (${savedObjects.size})",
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
