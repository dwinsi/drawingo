package com.example.drawingo.ui

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossySegmentItem
import com.example.drawingo.designsystem.components.glossy.GlossySegmentedControl
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.designsystem.components.glossy.porcelainGloss
import com.example.drawingo.model.PassportPhotoStandard
import com.example.drawingo.theme.AmberInk
import com.example.drawingo.theme.AmberSoft
import com.example.drawingo.theme.StudioAccentSoft
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import com.example.drawingo.ui.components.PassportCameraView
import com.example.drawingo.ui.components.PassportPosingGuideDialog
import com.example.drawingo.util.ImageUtils
import com.example.drawingo.util.MultiFormatPassportResult
import com.example.drawingo.util.PassportComplianceResult
import com.example.drawingo.util.PassportPhotoProcessor
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    var removeFlares by remember { mutableStateOf(true) }
    var skinSmoothness by remember { mutableFloatStateOf(0.30f) }
    var skinWarmth by remember { mutableFloatStateOf(0.10f) }
    var enhanceSmile by remember { mutableStateOf(false) }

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

    fun applySelectedStandardFrom(multiRes: MultiFormatPassportResult) {
        resultBitmap = when (selectedStandard) {
            PassportPhotoStandard.STANDARD_2X2 -> multiRes.photo2x2
            PassportPhotoStandard.STANDARD_35X45 -> multiRes.photo35x45
            PassportPhotoStandard.STANDARD_DIGITAL_630X810 -> multiRes.photoDigital
        }
        resultJpegBytes = when (selectedStandard) {
            PassportPhotoStandard.STANDARD_2X2 -> multiRes.bytes2x2
            PassportPhotoStandard.STANDARD_35X45 -> multiRes.bytes35x45
            PassportPhotoStandard.STANDARD_DIGITAL_630X810 -> multiRes.bytesDigital
        }
    }

    suspend fun processSourceBitmap(inputBitmap: Bitmap) {
        isProcessing = true
        try {
            complianceResult = processor.evaluatePassportCompliance(inputBitmap)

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
                applySelectedStandardFrom(multiRes)
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Couldn’t update photo. Try again.", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            if (e !is kotlinx.coroutines.CancellationException) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Couldn’t update photo. Try again.", Toast.LENGTH_SHORT).show()
                }
            }
        } finally {
            isProcessing = false
        }
    }

    // Switching format standard is instant from already-computed 3-format result
    LaunchedEffect(selectedStandard, multiFormatResult) {
        multiFormatResult?.let { applySelectedStandardFrom(it) }
    }

    // Single debounced processing pipeline whenever photo or edit controls change
    LaunchedEffect(
        lastCapturedBitmap,
        currentPhotoUri,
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
        val captured = lastCapturedBitmap
        val uri = currentPhotoUri
        if (captured == null && uri == null) return@LaunchedEffect

        delay(150)
        processingJob?.cancel()
        processingJob = scope.launch {
            val source = captured ?: withContext(Dispatchers.IO) {
                uri?.let { ImageUtils.loadAndCorrectBitmapFromUri(context, it) }
            }
            if (source != null) {
                if (captured == null) {
                    lastCapturedBitmap = source
                }
                processSourceBitmap(source)
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            lastCapturedBitmap = null
            currentPhotoUri = it
        }
    }

    if (isLiveCameraActive) {
        PassportCameraView(
            onPhotoCaptured = { bitmap: Bitmap ->
                isLiveCameraActive = false
                currentPhotoUri = null
                lastCapturedBitmap = bitmap
            },
            onClose = { isLiveCameraActive = false }
        )
        return
    }

    val hasPhoto = currentPhotoUri != null || lastCapturedBitmap != null
    val segments = listOf(
        GlossySegmentItem("Size & BG", Icons.Rounded.Crop),
        GlossySegmentItem("Lighting", Icons.Rounded.WbSunny),
        GlossySegmentItem("Details", Icons.Rounded.Tune)
    )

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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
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
                            text = "Passport Photo Studio",
                            style = MaterialTheme.typography.titleMedium,
                            color = StudioText
                        )
                        Text(
                            text = "Official sizes · White background · Under 2 MB",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioMutedText
                        )
                    }
                }
                GlossyIconButton(
                    contentDescription = "Posing guide",
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    visualSize = 42.dp,
                    onClick = { showPosingGuideDialog = true }
                )
            }
        },
        bottomBar = {
            if (resultJpegBytes != null && resultBitmap != null) {
                GlossyDockSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(24.dp),
                    elevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlossyPillButton(
                            text = "Open in canvas",
                            leadingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                            style = GlossyStyle.Porcelain,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            onClick = { onOpenInCanvas(resultBitmap!!) }
                        )
                        GlossyPillButton(
                            text = "Save all 3 sizes",
                            leadingIcon = Icons.Rounded.Download,
                            style = GlossyStyle.PrimaryJewel,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val res = multiFormatResult ?: return@GlossyPillButton
                                scope.launch {
                                    val ts = System.currentTimeMillis()
                                    val savedAll = withContext(Dispatchers.IO) {
                                        val uri1 = processor.savePassportPhotoToGallery(context, res.bytes2x2, "Passport_2x2_in_51x51mm_$ts")
                                        val uri2 = processor.savePassportPhotoToGallery(context, res.bytes35x45, "Passport_35x45_mm_$ts")
                                        val uri3 = processor.savePassportPhotoToGallery(context, res.bytesDigital, "Passport_Digital_630x810px_$ts")
                                        uri1 != null && uri2 != null && uri3 != null
                                    }
                                    Toast.makeText(
                                        context,
                                        if (savedAll) "Saved 3 passport photos to Pictures/Drawingo" else "Saved available passport photos to Pictures/Drawingo",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(StudioSurface)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Portrait Preview Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .aspectRatio(selectedStandard.aspectRatio)
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(22.dp),
                            ambientColor = Color(0xFF1E2942).copy(alpha = 0.14f),
                            spotColor = Color(0xFF1E2942).copy(alpha = 0.20f)
                        ),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, StudioOutline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(22.dp))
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
                                contentDescription = "Passport photo preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White)
                            )
                            if (isProcessing) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(StudioSurface.copy(alpha = 0.88f))
                                        .padding(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = StudioAccentUi,
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.5.dp
                                    )
                                }
                            }
                        } else if (isProcessing) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = StudioAccentUi)
                                Text(
                                    text = "Preparing your photo…",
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
                                        .size(60.dp)
                                        .porcelainGloss(
                                            style = GlossyStyle.TonalAccent,
                                            shape = CircleShape,
                                            restingElevation = 5.dp
                                        ),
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
                                    text = "Add a photo to begin",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StudioText
                                )
                                Text(
                                    text = "Take a new photo or choose one from your device.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioMutedText
                                )
                            }
                        }
                    }
                }
            }

            // Compact Floating Glossy Action Bar below preview (no top bar overflow!)
            if (hasPhoto) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlossyPillButton(
                        text = "Auto-enhance",
                        leadingIcon = Icons.Rounded.AutoAwesome,
                        style = GlossyStyle.PrimaryJewel,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        onClick = {
                            scope.launch {
                                val targetBitmap = lastCapturedBitmap ?: currentPhotoUri?.let { uri ->
                                    withContext(Dispatchers.IO) {
                                        ImageUtils.loadAndCorrectBitmapFromUri(context, uri)
                                    }
                                }
                                if (targetBitmap != null) {
                                    val aiParams = processor.analyzeAndComputeAiEnhancements(targetBitmap)
                                    brightnessOffset = aiParams.brightnessOffset
                                    contrastFactor = aiParams.contrastFactor
                                    sharpnessIntensity = aiParams.sharpnessIntensity
                                    enhanceLighting = aiParams.enhanceLighting
                                    refineHairAndEdges = aiParams.refineHairAndEdges
                                    applyProfessionalTouch = aiParams.applyProfessionalTouch
                                    Toast.makeText(context, "Auto-enhance applied", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )

                    GlossyIconButton(
                        contentDescription = "Rotate 90 degrees",
                        icon = Icons.AutoMirrored.Rounded.RotateRight,
                        visualSize = 42.dp,
                        onClick = { userRotationDegrees = (userRotationDegrees + 90) % 360 }
                    )

                    GlossyIconButton(
                        contentDescription = "Reset adjustments",
                        icon = Icons.Rounded.Refresh,
                        visualSize = 42.dp,
                        onClick = {
                            brightnessOffset = 0
                            contrastFactor = 1.08f
                            sharpnessIntensity = 0.35f
                            userRotationDegrees = 0
                            userScale = 1.0f
                            userOffsetX = 0f
                            userOffsetY = 0f
                        }
                    )

                    GlossyIconButton(
                        contentDescription = "Retake photo",
                        icon = Icons.Rounded.CameraAlt,
                        visualSize = 42.dp,
                        onClick = { isLiveCameraActive = true }
                    )

                    GlossyIconButton(
                        contentDescription = "Choose another photo",
                        icon = Icons.Rounded.Image,
                        visualSize = 42.dp,
                        onClick = { galleryLauncher.launch("image/*") }
                    )
                }
            } else {
                // Initial photo source buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlossyPillButton(
                        text = "Take photo",
                        leadingIcon = Icons.Rounded.CameraAlt,
                        style = GlossyStyle.PrimaryJewel,
                        modifier = Modifier.weight(1f),
                        onClick = { isLiveCameraActive = true }
                    )
                    GlossyPillButton(
                        text = "Choose photo",
                        leadingIcon = Icons.Rounded.Image,
                        style = GlossyStyle.Porcelain,
                        modifier = Modifier.weight(1f),
                        onClick = { galleryLauncher.launch("image/*") }
                    )
                }
            }

            // Spec & Size Status Pill
            if (resultJpegBytes != null) {
                val sizeKb = resultJpegBytes!!.size / 1024
                val formattedSize = if (sizeKb > 1024) {
                    String.format(Locale.US, "%.2f MB", sizeKb / 1024f)
                } else {
                    "$sizeKb KB"
                }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(StudioAccentSoft)
                        .border(1.dp, StudioAccentUi.copy(alpha = 0.25f), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StudioAccentUi, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${selectedStandard.dimensionMmLabel} · $formattedSize (under 2 MB)",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioAccentUi
                    )
                }
            }

            // Framing & Lighting Guidance Card (zero emojis, honest wording, single clickable target)
            if (complianceResult != null && resultBitmap != null) {
                val comp = complianceResult!!
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (comp.isQualified) StudioAccentSoft else AmberSoft
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (comp.isQualified) StudioAccentUi.copy(alpha = 0.35f) else AmberInk.copy(alpha = 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (comp.isQualified) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (comp.isQualified) StudioAccentUi else AmberInk,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = if (comp.isQualified) {
                                        "Looks ready (${comp.score}%)"
                                    } else {
                                        comp.issues.firstOrNull() ?: "Needs adjustment"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (comp.isQualified) StudioText else AmberInk
                                )
                                Text(
                                    text = if (comp.isQualified) {
                                        "Framing and lighting look good — always check your agency’s rules"
                                    } else {
                                        comp.suggestions.firstOrNull() ?: "Check the posing guide for tips"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioMutedText
                                )
                            }
                        }

                        GlossyPillButton(
                            text = "Guide",
                            style = GlossyStyle.Porcelain,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            restingElevation = 3.dp,
                            onClick = { showPosingGuideDialog = true }
                        )
                    }
                }
            }

            // 3 Clean Glossy Segments replacing 4 dense tabs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlossySegmentedControl(
                    items = segments,
                    selectedIndex = selectedTabIndex,
                    onSelected = { selectedTabIndex = it },
                    modifier = Modifier.fillMaxWidth()
                )

                when (selectedTabIndex) {
                    0 -> {
                        // Size & Background
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PassportPhotoStandard.entries.forEach { std ->
                                val selected = selectedStandard == std
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (selected) StudioAccentSoft else StudioControl)
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) StudioAccentUi else StudioOutline,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .selectable(
                                            selected = selected,
                                            role = Role.RadioButton,
                                            onClick = { selectedStandard = std }
                                        )
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = null,
                                        colors = RadioButtonDefaults.colors(selectedColor = StudioAccentUi)
                                    )
                                    Spacer(Modifier.size(10.dp))
                                    Column {
                                        Text(
                                            text = "${std.title} (${std.dimensionMmLabel})",
                                            style = MaterialTheme.typography.titleSmall,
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

                            PassportSwitchRow(
                                title = "White background",
                                subtitle = "Replaces background with solid white on-device",
                                checked = removeBackground,
                                onCheckedChange = { removeBackground = it }
                            )

                            PassportSwitchRow(
                                title = "Black & white",
                                subtitle = "Convert portrait to monochrome",
                                checked = isGrayscale,
                                onCheckedChange = { isGrayscale = it }
                            )
                        }
                    }

                    1 -> {
                        // Lighting & Tone
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(StudioControl)
                                .border(1.dp, StudioOutline, RoundedCornerShape(18.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PassportSwitchRow(
                                title = "Studio lighting",
                                subtitle = "Auto-balances portrait exposure and contrast",
                                checked = enhanceLighting,
                                onCheckedChange = { enhanceLighting = it },
                                elevated = false
                            )
                            PassportSwitchRow(
                                title = "Reduce glare",
                                subtitle = "Softens bright lens reflections and skin glare",
                                checked = removeFlares,
                                onCheckedChange = { removeFlares = it },
                                elevated = false
                            )

                            PassportSliderRow(
                                label = "Brightness (${if (brightnessOffset > 0) "+$brightnessOffset" else brightnessOffset})",
                                value = brightnessOffset.toFloat(),
                                valueRange = -40f..40f,
                                onValueChange = { brightnessOffset = it.toInt() }
                            )

                            PassportSliderRow(
                                label = "Contrast (${String.format(Locale.US, "%.2f×", contrastFactor)})",
                                value = contrastFactor,
                                valueRange = 0.8f..1.4f,
                                onValueChange = { contrastFactor = it }
                            )

                            PassportSliderRow(
                                label = "Tone warmth (${(skinWarmth * 100).toInt()}%)",
                                value = skinWarmth,
                                valueRange = -0.2f..0.4f,
                                onValueChange = { skinWarmth = it }
                            )
                        }
                    }

                    2 -> {
                        // Details & Polish
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(StudioControl)
                                .border(1.dp, StudioOutline, RoundedCornerShape(18.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PassportSwitchRow(
                                title = "Smooth hair edges",
                                subtitle = "Refines hair outline and edge transitions",
                                checked = refineHairAndEdges,
                                onCheckedChange = { refineHairAndEdges = it },
                                elevated = false
                            )
                            PassportSwitchRow(
                                title = "Detail sharpness",
                                subtitle = "Crisp focus on eyes and facial details",
                                checked = applyProfessionalTouch,
                                onCheckedChange = { applyProfessionalTouch = it },
                                elevated = false
                            )

                            if (applyProfessionalTouch) {
                                PassportSliderRow(
                                    label = "Sharpness (${(sharpnessIntensity * 100).toInt()}%)",
                                    value = sharpnessIntensity,
                                    valueRange = 0.1f..0.8f,
                                    onValueChange = { sharpnessIntensity = it }
                                )
                            }

                            PassportSliderRow(
                                label = "Skin smoothness (${(skinSmoothness * 100).toInt()}%)",
                                value = skinSmoothness,
                                valueRange = 0f..0.8f,
                                onValueChange = { skinSmoothness = it }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }

    if (showPosingGuideDialog) {
        PassportPosingGuideDialog(
            onDismissRequest = { showPosingGuideDialog = false }
        )
    }
}

@Composable
private fun PassportSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    elevated: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (elevated) StudioControl else StudioSurface)
            .border(1.dp, StudioOutline, RoundedCornerShape(16.dp))
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = StudioText)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = StudioMutedText)
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = StudioAccentUi
            )
        )
    }
}

@Composable
private fun PassportSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = StudioText
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = StudioAccentUi,
                activeTrackColor = StudioAccentUi,
                inactiveTrackColor = StudioOutline
            ),
            modifier = Modifier.semantics { contentDescription = label }
        )
    }
}
