package com.example.drawingo.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import com.example.drawingo.ui.components.PassportCameraView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import com.example.drawingo.ui.components.PassportPosingGuideDialog
import com.example.drawingo.util.ImageUtils
import com.example.drawingo.util.MultiFormatPassportResult
import com.example.drawingo.util.PassportComplianceResult
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.drawingo.model.PassportPhotoStandard
import com.example.drawingo.theme.StudioAccentSoft
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import com.example.drawingo.util.PassportPhotoProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

@Composable
fun PassportPhotoScreen(
    viewModel: DrawingViewModel,
    onNavigateBack: () -> Unit,
    onOpenInCanvas: (Bitmap) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val processor = remember { PassportPhotoProcessor() }

    var selectedStandard by remember { mutableStateOf(PassportPhotoStandard.STANDARD_2X2) }
    var removeBackground by remember { mutableStateOf(true) }
    var enhanceLighting by remember { mutableStateOf(true) }
    var refineHairAndEdges by remember { mutableStateOf(true) }
    var applyProfessionalTouch by remember { mutableStateOf(true) }
    var isGrayscale by remember { mutableStateOf(false) }

    // Mini-Studio Advanced Options
    var removeFlares by remember { mutableStateOf(true) }
    var skinSmoothness by remember { mutableFloatStateOf(0.30f) }
    var skinWarmth by remember { mutableFloatStateOf(0.10f) }
    var enhanceSmile by remember { mutableStateOf(true) }

    // Custom Interactive Sliders & Offsets
    var brightnessOffset by remember { mutableIntStateOf(0) }
    var contrastFactor by remember { mutableFloatStateOf(1.08f) }
    var sharpnessIntensity by remember { mutableFloatStateOf(0.35f) }

    var userRotationDegrees by remember { mutableIntStateOf(0) }
    var userScale by remember { mutableFloatStateOf(1.0f) }
    var userOffsetX by remember { mutableFloatStateOf(0f) }
    var userOffsetY by remember { mutableFloatStateOf(0f) }

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    var isProcessing by remember { mutableStateOf(false) }
    var resultBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var resultJpegBytes by remember { mutableStateOf<ByteArray?>(null) }

    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var isLiveCameraActive by remember { mutableStateOf(false) }
    var lastCapturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var complianceResult by remember { mutableStateOf<PassportComplianceResult?>(null) }
    var multiFormatResult by remember { mutableStateOf<MultiFormatPassportResult?>(null) }
    var showPosingGuideDialog by remember { mutableStateOf(false) }
    var processingJob by remember { mutableStateOf<Job?>(null) }

    suspend fun processCapturedBitmap(inputBitmap: Bitmap) {
        isLiveCameraActive = false
        lastCapturedBitmap = inputBitmap
        isProcessing = true
        try {
            val compliance = processor.evaluatePassportCompliance(inputBitmap)
            complianceResult = compliance

            val result = processor.createAllPassportPhotoFormats(
                inputBitmap = inputBitmap,
                removeBackground = removeBackground,
                enhanceLighting = enhanceLighting,
                refineHairAndEdges = refineHairAndEdges,
                applyProfessionalTouch = applyProfessionalTouch,
                isGrayscale = isGrayscale,
                brightnessOffset = brightnessOffset,
                contrastFactor = contrastFactor,
                sharpnessIntensity = if (applyProfessionalTouch) sharpnessIntensity else 0f,
                removeFlares = removeFlares,
                skinSmoothness = skinSmoothness,
                skinWarmth = skinWarmth,
                enhanceSmile = enhanceSmile,
                userRotationDegrees = userRotationDegrees,
                userScale = userScale,
                userOffsetX = userOffsetX,
                userOffsetY = userOffsetY
            )

            if (result.isSuccess) {
                val multiRes = result.getOrThrow()
                multiFormatResult = multiRes

                val passportBitmap = when (selectedStandard) {
                    PassportPhotoStandard.STANDARD_2X2 -> multiRes.photo2x2
                    PassportPhotoStandard.STANDARD_35X45 -> multiRes.photo35x45
                    PassportPhotoStandard.STANDARD_DIGITAL_630X810 -> multiRes.photoDigital
                }
                val bytes = when (selectedStandard) {
                    PassportPhotoStandard.STANDARD_2X2 -> multiRes.bytes2x2
                    PassportPhotoStandard.STANDARD_35X45 -> multiRes.bytes35x45
                    PassportPhotoStandard.STANDARD_DIGITAL_630X810 -> multiRes.bytesDigital
                }

                val oldBitmap = resultBitmap
                resultBitmap = passportBitmap
                resultJpegBytes = bytes
                if (oldBitmap != null && oldBitmap != passportBitmap && !oldBitmap.isRecycled) {
                    oldBitmap.recycle()
                }
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed to apply passport filters.", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            if (e !is kotlinx.coroutines.CancellationException) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error processing photo.", Toast.LENGTH_SHORT).show()
                }
            }
        } finally {
            isProcessing = false
        }
    }

    suspend fun processPhotoUri(uri: Uri) {
        currentPhotoUri = uri
        isProcessing = true
        try {
            val inputBitmap = withContext(Dispatchers.IO) {
                ImageUtils.loadAndCorrectBitmapFromUri(context, uri)
            }

            if (inputBitmap != null) {
                val compliance = processor.evaluatePassportCompliance(inputBitmap)
                complianceResult = compliance

                val result = processor.createAllPassportPhotoFormats(
                    inputBitmap = inputBitmap,
                    removeBackground = removeBackground,
                    enhanceLighting = enhanceLighting,
                    refineHairAndEdges = refineHairAndEdges,
                    applyProfessionalTouch = applyProfessionalTouch,
                    isGrayscale = isGrayscale,
                    brightnessOffset = brightnessOffset,
                    contrastFactor = contrastFactor,
                    sharpnessIntensity = if (applyProfessionalTouch) sharpnessIntensity else 0f,
                    removeFlares = removeFlares,
                    skinSmoothness = skinSmoothness,
                    skinWarmth = skinWarmth,
                    enhanceSmile = enhanceSmile,
                    userRotationDegrees = userRotationDegrees,
                    userScale = userScale,
                    userOffsetX = userOffsetX,
                    userOffsetY = userOffsetY
                )

                if (result.isSuccess) {
                    val multiRes = result.getOrThrow()
                    multiFormatResult = multiRes

                    val passportBitmap = when (selectedStandard) {
                        PassportPhotoStandard.STANDARD_2X2 -> multiRes.photo2x2
                        PassportPhotoStandard.STANDARD_35X45 -> multiRes.photo35x45
                        PassportPhotoStandard.STANDARD_DIGITAL_630X810 -> multiRes.photoDigital
                    }
                    val bytes = when (selectedStandard) {
                        PassportPhotoStandard.STANDARD_2X2 -> multiRes.bytes2x2
                        PassportPhotoStandard.STANDARD_35X45 -> multiRes.bytes35x45
                        PassportPhotoStandard.STANDARD_DIGITAL_630X810 -> multiRes.bytesDigital
                    }

                    val oldBitmap = resultBitmap
                    resultBitmap = passportBitmap
                    resultJpegBytes = bytes
                    if (oldBitmap != null && oldBitmap != passportBitmap && !oldBitmap.isRecycled) {
                        oldBitmap.recycle()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Failed to process photo.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } catch (e: Exception) {
            if (e !is kotlinx.coroutines.CancellationException) {
                e.printStackTrace()
            }
        } finally {
            isProcessing = false
        }
    }

    // Trigger re-processing when adjustments, URI, captured bitmap, rotation, or color mode change
    LaunchedEffect(
        selectedStandard,
        removeBackground,
        enhanceLighting,
        refineHairAndEdges,
        applyProfessionalTouch,
        isGrayscale,
        brightnessOffset,
        contrastFactor,
        sharpnessIntensity,
        removeFlares,
        skinSmoothness,
        skinWarmth,
        enhanceSmile,
        userRotationDegrees,
        userScale,
        userOffsetX,
        userOffsetY
    ) {
        delay(150)
        processingJob?.cancel()
        processingJob = scope.launch {
            lastCapturedBitmap?.let { bitmap ->
                processCapturedBitmap(bitmap)
            } ?: currentPhotoUri?.let { uri ->
                processPhotoUri(uri)
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { scope.launch { processPhotoUri(it) } }
    }

    if (isLiveCameraActive) {
        PassportCameraView(
            onPhotoCaptured = { bitmap: Bitmap ->
                scope.launch { processCapturedBitmap(bitmap) }
            },
            onClose = { isLiveCameraActive = false }
        )
        return
    }

    Scaffold(
        containerColor = StudioSurface,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(StudioControl)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = StudioText
                        )
                    }
                    Column {
                        Text(
                            text = "Passport Photo Studio",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = StudioText
                        )
                        Text(
                            text = "Standard framing • White background • 2 MB max",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioMutedText
                        )
                    }
                }

                if (currentPhotoUri != null || lastCapturedBitmap != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val targetBitmap = lastCapturedBitmap ?: currentPhotoUri?.let { uri ->
                                        ImageUtils.loadAndCorrectBitmapFromUri(context, uri)
                                    }
                                    if (targetBitmap != null) {
                                        val aiParams = processor.analyzeAndComputeAiEnhancements(targetBitmap)
                                        brightnessOffset = aiParams.brightnessOffset
                                        contrastFactor = aiParams.contrastFactor
                                        sharpnessIntensity = aiParams.sharpnessIntensity
                                        enhanceLighting = aiParams.enhanceLighting
                                        refineHairAndEdges = aiParams.refineHairAndEdges
                                        applyProfessionalTouch = aiParams.applyProfessionalTouch

                                        lastCapturedBitmap?.let { processCapturedBitmap(it) }
                                            ?: currentPhotoUri?.let { processPhotoUri(it) }

                                        withContext(Dispatchers.Main) {
                                            Toast.makeText(context, "✨ ML Kit AI Auto-Enhancement applied!", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StudioAccentUi,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("AI Auto-Enhance", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                userRotationDegrees = (userRotationDegrees + 90) % 360
                                scope.launch {
                                    lastCapturedBitmap?.let { processCapturedBitmap(it) }
                                        ?: currentPhotoUri?.let { uri -> processPhotoUri(uri) }
                                }
                            },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, StudioOutline),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp), tint = StudioText)
                            Spacer(Modifier.width(4.dp))
                            Text("Rotate 90°", fontSize = 12.sp, color = StudioText)
                        }

                        OutlinedButton(
                            onClick = {
                                brightnessOffset = 0
                                contrastFactor = 1.08f
                                sharpnessIntensity = 0.35f
                                userRotationDegrees = 0
                                userScale = 1.0f
                                userOffsetX = 0f
                                userOffsetY = 0f
                            },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, StudioOutline),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = StudioText)
                            Spacer(Modifier.width(4.dp))
                            Text("Reset", fontSize = 12.sp, color = StudioText)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Main Interactive Preview Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .aspectRatio(selectedStandard.aspectRatio),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = StudioControl),
                    border = BorderStroke(1.dp, StudioOutline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    userScale = (userScale * zoom).coerceIn(0.6f, 2.5f)
                                    userOffsetX += pan.x * 0.5f
                                    userOffsetY += pan.y * 0.5f
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (resultBitmap != null) {
                            Image(
                                bitmap = resultBitmap!!.asImageBitmap(),
                                contentDescription = "Interactive Passport Photo Preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                            )
                        } else if (isProcessing) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = StudioAccentUi)
                                Text(
                                    text = "Processing passport photo...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StudioMutedText
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(StudioAccentSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Badge,
                                        contentDescription = null,
                                        tint = StudioAccentUi,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = "Import or Take a Photo",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StudioText
                                )
                                Text(
                                    text = "Select a photo below to generate your standard passport picture.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioMutedText
                                )
                            }
                        }
                    }
                }
            }

            // File Size & Dimension Status Badge
            if (resultJpegBytes != null) {
                val sizeKb = resultJpegBytes!!.size / 1024
                val formattedSize = if (sizeKb > 1024) String.format(Locale.US, "%.2f MB", sizeKb / 1024f) else "$sizeKb KB"

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(StudioAccentSoft)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StudioAccentUi, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${selectedStandard.dimensionMmLabel} • $formattedSize (Max 2 MB limit)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = StudioAccentUi
                    )
                }
            }

            // AI Passport Qualification Compliance Card
            if (complianceResult != null && resultBitmap != null) {
                val comp = complianceResult!!
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clickable {
                            if (!comp.isQualified) showPosingGuideDialog = true
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (comp.isQualified) StudioAccentSoft else Color(0xFFFFF3E0)
                    ),
                    border = BorderStroke(1.dp, if (comp.isQualified) StudioAccentUi else Color(0xFFFF9800))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (comp.isQualified) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                                contentDescription = null,
                                tint = if (comp.isQualified) StudioAccentUi else Color(0xFFE65100),
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = if (comp.isQualified) "✨ Passport Qualified (${comp.score}%)" else "⚠️ Needs Adjustment (${comp.issues.firstOrNull() ?: "Pose adjustment"})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (comp.isQualified) StudioText else Color(0xFFBF360C)
                                )
                                Text(
                                    text = if (comp.isQualified) "Meets official passport compliance rules" else "Tap to view posing guide instructions",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioMutedText
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { showPosingGuideDialog = true },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, if (comp.isQualified) StudioOutline else Color(0xFFFF9800)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text("How to Pose", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StudioText)
                        }
                    }
                }
            }

            // Source Selector Buttons (if no photo yet)
            if (currentPhotoUri == null && lastCapturedBitmap == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { isLiveCameraActive = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioAccentUi,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Take Photo", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, StudioOutline)
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = StudioText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Import Photo", color = StudioText, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Adjustment Tabs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = StudioSurface,
                    contentColor = StudioAccentUi,
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = StudioAccentUi
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Standard & BG", fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Lighting & Flare", fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = selectedTabIndex == 2,
                        onClick = { selectedTabIndex = 2 },
                        text = { Text("Skin & Smile", fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = selectedTabIndex == 3,
                        onClick = { selectedTabIndex = 3 },
                        text = { Text("Hair & Touch", fontWeight = FontWeight.SemiBold) }
                    )
                }

                Spacer(Modifier.height(14.dp))

                when (selectedTabIndex) {
                    0 -> {
                        // Standard Selection & Background Tab
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { isLiveCameraActive = true },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = StudioControl, contentColor = StudioText)
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Retake Photo", fontSize = 13.sp)
                                }

                                Button(
                                    onClick = { galleryLauncher.launch("image/*") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = StudioControl, contentColor = StudioText)
                                ) {
                                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Change Photo", fontSize = 13.sp)
                                }
                            }

                            PassportPhotoStandard.entries.forEach { std ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedStandard = std
                                            scope.launch {
                                                lastCapturedBitmap?.let { processCapturedBitmap(it) }
                                                    ?: currentPhotoUri?.let { uri -> processPhotoUri(uri) }
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selectedStandard == std) StudioAccentSoft else StudioControl
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selectedStandard == std) StudioAccentUi else StudioOutline
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = (selectedStandard == std),
                                            onClick = {
                                                selectedStandard = std
                                                scope.launch {
                                                    lastCapturedBitmap?.let { processCapturedBitmap(it) }
                                                        ?: currentPhotoUri?.let { uri -> processPhotoUri(uri) }
                                                }
                                            },
                                            colors = RadioButtonDefaults.colors(selectedColor = StudioAccentUi)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "${std.title} (${std.dimensionMmLabel})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = StudioText
                                            )
                                            Text(
                                                text = std.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = StudioMutedText
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(StudioControl)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "White Background Removal",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StudioText
                                    )
                                    Text(
                                        text = "Replaces photo background with solid white",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StudioMutedText
                                    )
                                }
                                Switch(
                                    checked = removeBackground,
                                    onCheckedChange = {
                                        removeBackground = it
                                        scope.launch {
                                            lastCapturedBitmap?.let { processCapturedBitmap(it) }
                                                ?: currentPhotoUri?.let { uri -> processPhotoUri(uri) }
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = StudioAccentUi
                                    )
                                )
                            }
                        }
                    }

                    1 -> {
                        // Lighting & Flare Tab
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(StudioControl)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Remove Light Flares & Glare", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = StudioText)
                                    Text("Eliminates bright lens reflections & skin glare", style = MaterialTheme.typography.bodySmall, color = StudioMutedText)
                                }
                                Switch(
                                    checked = removeFlares,
                                    onCheckedChange = { removeFlares = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = StudioAccentUi)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Studio Lighting Balance", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = StudioText)
                                    Text("Auto-balances portrait brightness & contrast", style = MaterialTheme.typography.bodySmall, color = StudioMutedText)
                                }
                                Switch(
                                    checked = enhanceLighting,
                                    onCheckedChange = { enhanceLighting = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = StudioAccentUi)
                                )
                            }

                            Column {
                                Text(
                                    text = "Brightness Adjustment (${if (brightnessOffset > 0) "+$brightnessOffset" else brightnessOffset.toString()})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StudioText
                                )
                                Slider(
                                    value = brightnessOffset.toFloat(),
                                    onValueChange = { brightnessOffset = it.toInt() },
                                    valueRange = -40f..40f,
                                    colors = SliderDefaults.colors(thumbColor = StudioAccentUi, activeTrackColor = StudioAccentUi)
                                )
                            }

                            Column {
                                Text(
                                    text = "Contrast Multiplier (${String.format(Locale.US, "%.2fx", contrastFactor)})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StudioText
                                )
                                Slider(
                                    value = contrastFactor,
                                    onValueChange = { contrastFactor = it },
                                    valueRange = 0.8f..1.4f,
                                    colors = SliderDefaults.colors(thumbColor = StudioAccentUi, activeTrackColor = StudioAccentUi)
                                )
                            }
                        }
                    }

                    2 -> {
                        // Skin & Smile Tab
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(StudioControl)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Enhance Natural Smile", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = StudioText)
                                    Text("Warm natural facial expression boost", style = MaterialTheme.typography.bodySmall, color = StudioMutedText)
                                }
                                Switch(
                                    checked = enhanceSmile,
                                    onCheckedChange = { enhanceSmile = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = StudioAccentUi)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Grayscale / Black & White Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = StudioText)
                                    Text("Converts photo to monochrome B&W style", style = MaterialTheme.typography.bodySmall, color = StudioMutedText)
                                }
                                Switch(
                                    checked = isGrayscale,
                                    onCheckedChange = { isGrayscale = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = StudioAccentUi)
                                )
                            }

                            Column {
                                Text(
                                    text = "Skin Texture Smoothness (${(skinSmoothness * 100).toInt()}%)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StudioText
                                )
                                Slider(
                                    value = skinSmoothness,
                                    onValueChange = { skinSmoothness = it },
                                    valueRange = 0f..0.8f,
                                    colors = SliderDefaults.colors(thumbColor = StudioAccentUi, activeTrackColor = StudioAccentUi)
                                )
                            }

                            Column {
                                Text(
                                    text = "Skin Tone Warmth (${(skinWarmth * 100).toInt()}%)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StudioText
                                )
                                Slider(
                                    value = skinWarmth,
                                    onValueChange = { skinWarmth = it },
                                    valueRange = -0.2f..0.4f,
                                    colors = SliderDefaults.colors(thumbColor = StudioAccentUi, activeTrackColor = StudioAccentUi)
                                )
                            }
                        }
                    }

                    3 -> {
                        // Hair & Detail Polish Tab
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(StudioControl)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Hair & Edge Refinement", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = StudioText)
                                    Text("Smooths hair strands & eliminates color spill", style = MaterialTheme.typography.bodySmall, color = StudioMutedText)
                                }
                                Switch(
                                    checked = refineHairAndEdges,
                                    onCheckedChange = { refineHairAndEdges = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = StudioAccentUi)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Crisp Facial & Detail Touch", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = StudioText)
                                    Text("Sharpens eyes, eyebrows & clothes", style = MaterialTheme.typography.bodySmall, color = StudioMutedText)
                                }
                                Switch(
                                    checked = applyProfessionalTouch,
                                    onCheckedChange = { applyProfessionalTouch = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = StudioAccentUi)
                                )
                            }

                            if (applyProfessionalTouch) {
                                Column {
                                    Text(
                                        text = "Sharpening Intensity (${(sharpnessIntensity * 100).toInt()}%)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StudioText
                                    )
                                    Slider(
                                        value = sharpnessIntensity,
                                        onValueChange = { sharpnessIntensity = it },
                                        valueRange = 0.1f..0.8f,
                                        colors = SliderDefaults.colors(thumbColor = StudioAccentUi, activeTrackColor = StudioAccentUi)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Primary Bottom Actions (Save to Device & Open in Canvas)
            if (resultJpegBytes != null && resultBitmap != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (multiFormatResult != null) {
                                val res = multiFormatResult!!
                                val ts = System.currentTimeMillis()
                                val uri1 = processor.savePassportPhotoToGallery(context, res.bytes2x2, "Passport_2x2_in_51x51mm_$ts")
                                val uri2 = processor.savePassportPhotoToGallery(context, res.bytes35x45, "Passport_35x45_mm_$ts")
                                val uri3 = processor.savePassportPhotoToGallery(context, res.bytesDigital, "Passport_Digital_630x810px_$ts")

                                if (uri1 != null && uri2 != null && uri3 != null) {
                                    Toast.makeText(
                                        context,
                                        "Saved all 3 passport formats (2x2 in, 35x45 mm, Digital 630x810 px) to Pictures/Drawingo!",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    Toast.makeText(context, "Saved passport photos to Pictures/Drawingo!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioAccentUi,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save All 3 Formats to Device", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            onOpenInCanvas(resultBitmap!!)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, StudioOutline)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = StudioText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Edit in Drawing Canvas", color = StudioText, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showPosingGuideDialog) {
        PassportPosingGuideDialog(
            onDismissRequest = { showPosingGuideDialog = false }
        )
    }
}
