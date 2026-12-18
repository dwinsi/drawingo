package com.example.drawingo.ui

import android.net.Uri
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.drawingo.R
import com.example.drawingo.animation.QuickMagicRenderer.processMagicStroke
import com.example.drawingo.designsystem.components.glossy.GlossyDialog
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.designsystem.components.glossy.porcelainGloss
import com.example.drawingo.model.CanvasPaperStyle
import com.example.drawingo.model.CanvasSticker
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawingoPalette
import com.example.drawingo.model.DrawnStroke
import com.example.drawingo.model.SymmetryMode
import com.example.drawingo.theme.DrawingoThemeMode
import com.example.drawingo.theme.LocalReducedMotion
import com.example.drawingo.theme.StudioAccent
import com.example.drawingo.theme.StudioAccentSoft
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import com.example.drawingo.util.CanvasBitmapUtils
import com.example.drawingo.util.CrayonRenderer
import com.example.drawingo.util.ExportUtils
import com.example.drawingo.util.SprayRenderer
import com.example.drawingo.util.WatercolorRenderer
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@get:Composable
val ToolDockBackgroundColor: Color get() = StudioSurface
@get:Composable
val DockIconBackground: Color get() = StudioControl
@get:Composable
val ActiveToolHighlight: Color get() = StudioAccentSoft
val DockShadow = Color(0x33000000)

@Composable
fun DrawingCanvas(
    viewModel: DrawingViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToCutoutStudio: () -> Unit = {},
    onNavigateToPassportScreen: () -> Unit = {},
    modifier: Modifier = Modifier,
    themeMode: DrawingoThemeMode = DrawingoThemeMode.SYSTEM,
    onThemeModeChange: (DrawingoThemeMode) -> Unit = {},
    onToggleReducedMotion: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val caddyPreferences = remember {
        context.getSharedPreferences("drawingo_preferences", android.content.Context.MODE_PRIVATE).also { preferences ->
            if (preferences.getInt("tool_caddy_layout_version", 0) < 4) {
                preferences.edit()
                    .putInt("tool_caddy_layout_version", 4)
                    .putFloat("tool_caddy_offset_y_dp", 0f)
                    .apply()
            }
        }
    }
    val selectedTool by viewModel.selectedTool.collectAsState()
    val recentTools by viewModel.recentTools.collectAsState()
    val selectedColor by viewModel.selectedColor.collectAsState()
    val selectedStrokeWidth by viewModel.selectedStrokeWidth.collectAsState()
    val selectedPaperStyle by viewModel.selectedPaperStyle.collectAsState()
    val symmetryMode by viewModel.symmetryMode.collectAsState()
    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()
    val selectedEraserWidth by viewModel.selectedEraserWidth.collectAsState()
    val canvasReady by viewModel.canvasReady.collectAsState()

    val canvasScale by viewModel.canvasScale.collectAsState()
    val canvasOffsetX by viewModel.canvasOffsetX.collectAsState()
    val canvasOffsetY by viewModel.canvasOffsetY.collectAsState()

    var isToolDrawerExpanded by remember { mutableStateOf(false) }
    val activeStrokesState = viewModel.activeStrokes.collectAsState()
    val isDrawingActive by viewModel.isDrawing.collectAsState()
    val isDrawing = isDrawingActive && !isToolDrawerExpanded
    val reducedMotion = LocalReducedMotion.current
    val controlsAlpha by animateFloatAsState(
        targetValue = if (isDrawing) 0.15f else 1.0f,
        animationSpec = tween(if (reducedMotion) 0 else 180),
        label = "controlsAlpha"
    )
    val mainScope = rememberCoroutineScope()

    var toolDockHeightPx by remember { mutableIntStateOf(0) }
    var canvasBoundsPx by remember { mutableStateOf(IntSize.Zero) }
    var toolCaddyOffsetYDp by remember {
        mutableFloatStateOf(caddyPreferences.getFloat("tool_caddy_offset_y_dp", 0f))
    }
    var toolCaddyOnLeft by remember {
        mutableStateOf(
            caddyPreferences.getBoolean("tool_caddy_on_left", false)
        )
    }
    var isToolCaddyExpanded by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var showAppearanceDialog by remember { mutableStateOf(false) }

    val showTextPrompt by viewModel.showTextPrompt.collectAsState()
    val textPromptInitialValue by viewModel.textPromptInitialValue.collectAsState()

    LaunchedEffect(isDrawing) {
        if (isDrawing) {
            isToolDrawerExpanded = false
        }
    }
    
    val layers by viewModel.layers.collectAsState()
    val selectedLayerId by viewModel.selectedLayerId.collectAsState()
    
    val selectedStrokes by viewModel.selectedStrokes.collectAsState()
    val lassoTransform by viewModel.lassoTransform.collectAsState()

    var showPaperStyleMenu by remember { mutableStateOf(false) }
    var showLayersMenu by remember { mutableStateOf(false) }
    var showAnimationDock by remember { mutableStateOf(false) }
    var isZenMode by remember { mutableStateOf(false) }

    
    // Animation States
    val currentFrameIndex by viewModel.currentFrameIndex.collectAsState()
    val isPlayingLocalAnimation by viewModel.isPlayingLocalAnimation.collectAsState()
    val playbackFps by viewModel.playbackFps.collectAsState()
    val onionSkinEnabled by viewModel.onionSkinEnabled.collectAsState()
    val activePresets by viewModel.activePresets.collectAsState()
    val backgroundImagePath by viewModel.backgroundImagePath.collectAsState()
    val stickers by viewModel.stickers.collectAsState()
    val selectedStickerId by viewModel.selectedStickerId.collectAsState()

    // Async decode of background reference image off the UI thread (prevents per-frame disk I/O in Canvas)
    val backgroundImageBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = backgroundImagePath) {
        value = if (backgroundImagePath.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching { BitmapFactory.decodeFile(backgroundImagePath)?.asImageBitmap() }.getOrNull()
            }
        }
    }

    // Async decode unique sticker images off Main; keyed only on distinct paths so dragging stays 60fps
    val uniqueStickerPaths = remember(stickers) { stickers.map { it.imagePath }.distinct() }
    val stickerBitmaps by produceState<Map<String, ImageBitmap>>(initialValue = emptyMap(), key1 = uniqueStickerPaths) {
        val current = value
        val missingPaths = uniqueStickerPaths.filterNot { it in current }
        if (missingPaths.isEmpty()) {
            value = current.filterKeys { it in uniqueStickerPaths }
        } else {
            val decoded = withContext(Dispatchers.IO) {
                buildMap<String, ImageBitmap> {
                    for (path in missingPaths) {
                        val bmp = runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
                        if (bmp != null) put(path, bmp)
                    }
                }
            }
            value = (current + decoded).filterKeys { it in uniqueStickerPaths }
        }
    }

    val replayTimeline = remember(layers, currentFrameIndex) {
        buildStrokeReplayTimeline(layers, currentFrameIndex)
    }
    val replayDurationMs = replayTimeline.durationMs
    var isDrawingReplayMode by remember { mutableStateOf(false) }
    var isDrawingReplayPlaying by remember { mutableStateOf(false) }
    var drawingReplayProgress by remember { mutableFloatStateOf(0f) }
    var drawingReplayStartedAtMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(layers, currentFrameIndex) {
        isDrawingReplayMode = false
        isDrawingReplayPlaying = false
        drawingReplayProgress = 0f
    }

    val needsContinuousAnimation = (activePresets.isNotEmpty() && !reducedMotion) || isDrawingReplayPlaying
    var frameTimeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(needsContinuousAnimation) {
        if (needsContinuousAnimation) {
            while (true) {
                withInfiniteAnimationFrameMillis {
                    frameTimeMs = System.currentTimeMillis()
                }
            }
        }
    }

    LaunchedEffect(frameTimeMs, isDrawingReplayPlaying, drawingReplayStartedAtMs, replayDurationMs) {
        if (isDrawingReplayPlaying) {
            val elapsedMs = frameTimeMs - drawingReplayStartedAtMs
            drawingReplayProgress = (elapsedMs.toFloat() / replayDurationMs).coerceIn(0f, 1f)
            if (drawingReplayProgress >= 1f) isDrawingReplayPlaying = false
        }
    }

    val strokeRevealFractions = remember(replayTimeline, drawingReplayProgress, isDrawingReplayMode) {
        if (isDrawingReplayMode && drawingReplayProgress < 1f) {
            replayTimeline.fractionsAt(drawingReplayProgress)
        } else null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { canvasBoundsPx = it }
        .background(Color.White)
    ) {
        // Main Interactive Canvas & Animation Scene
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { size ->
                    viewModel.screenWidth = size.width.toFloat()
                    viewModel.screenHeight = size.height.toFloat()
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        if (zoom != 1f || pan != Offset.Zero) {
                            viewModel.onPanAndZoom(zoom, pan)
                        }
                    }
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            if (event.changes.size == 1) {
                                for (change in event.changes) {
                                    val pointerId = change.id.value
                                    val position = change.position
                                    val pressure = change.pressure

                                    if (change.changedToDown()) {
                                        viewModel.onPointerDown(pointerId, position, pressure)
                                        change.consume()
                                    } else if (change.pressed && change.positionChanged()) {
                                        change.historical.forEach { historicalChange ->
                                            val hPos = historicalChange.position
                                            viewModel.onPointerMove(pointerId, hPos, change.pressure)
                                        }
                                        viewModel.onPointerMove(pointerId, position, pressure)
                                        change.consume()
                                    } else if (change.changedToUp()) {
                                        viewModel.onPointerUp(pointerId, position)
                                        change.consume()
                                    } else if (!change.pressed) {
                                        viewModel.onPointerCancel(pointerId)
                                    }
                                }
                            } else if (event.changes.size >= 2) {
                                for (change in event.changes) {
                                    viewModel.onPointerCancel(change.id.value)
                                }
                            }
                            // Clean up any stranded pointers when no finger is pressed
                            val anyPressed = event.changes.any { it.pressed }
                            val activePointerKeys = activeStrokesState.value.keys
                            if (!anyPressed && activePointerKeys.isNotEmpty()) {
                                for (pointerId in activePointerKeys) {
                                    viewModel.onPointerCancel(pointerId)
                                }
                            }
                        }
                    }
                }
        ) {
            // Render Paper Background Layer First (NOT offscreen composited)
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawPaperStyle(selectedPaperStyle)
            }

            // Render Background Photo & Movable Stickers below user strokes (protected from Eraser BlendMode.Clear)
            Canvas(modifier = Modifier.fillMaxSize()) {
                withTransform({
                    translate(canvasOffsetX, canvasOffsetY)
                    scale(canvasScale, canvasScale, pivot = Offset.Zero)
                }) {
                    val bgBitmap = backgroundImageBitmap
                    if (bgBitmap != null) {
                        val imgScale = minOf(size.width / bgBitmap.width, size.height / bgBitmap.height)
                        val drawWidth = bgBitmap.width * imgScale
                        val drawHeight = bgBitmap.height * imgScale
                        val left = (size.width - drawWidth) / 2f
                        val top = (size.height - drawHeight) / 2f

                        withTransform({
                            translate(left, top)
                            scale(imgScale, imgScale, pivot = Offset.Zero)
                        }) {
                            drawImage(image = bgBitmap)
                        }
                    }

                    for (sticker in stickers) {
                        val stickerImg = stickerBitmaps[sticker.imagePath] ?: continue
                        val targetW = sticker.width.toInt().coerceAtLeast(1)
                        val targetH = sticker.height.toInt().coerceAtLeast(1)
                        withTransform({
                            translate(sticker.centerX, sticker.centerY)
                            rotate(sticker.rotationDegrees, pivot = Offset.Zero)
                            scale(sticker.scale, sticker.scale, pivot = Offset.Zero)
                        }) {
                            drawImage(
                                image = stickerImg,
                                dstOffset = IntOffset(-targetW / 2, -targetH / 2),
                                dstSize = IntSize(targetW, targetH),
                                alpha = sticker.alpha.coerceIn(0f, 1f)
                            )
                        }
                    }
                }
            }
            
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Needed for BlendMode.Clear to work properly without clearing the window background or stickers
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
            ) {
                // Render Standard Static Canvas on top
                withTransform({
                    translate(canvasOffsetX, canvasOffsetY)
                    scale(canvasScale, canvasScale, pivot = Offset.Zero)
                }) {
                        if (symmetryMode != com.example.drawingo.model.SymmetryMode.NONE) {
                            val midX = size.width / 2f
                            val midY = size.height / 2f
                            val dashPathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                            val lineColor = Color.Gray.copy(alpha = 0.5f)
                            
                            if (symmetryMode == com.example.drawingo.model.SymmetryMode.VERTICAL || symmetryMode == com.example.drawingo.model.SymmetryMode.QUAD) {
                                drawLine(color = lineColor, start = Offset(midX, 0f), end = Offset(midX, size.height), strokeWidth = 2f, pathEffect = dashPathEffect)
                            }
                            if (symmetryMode == com.example.drawingo.model.SymmetryMode.HORIZONTAL || symmetryMode == com.example.drawingo.model.SymmetryMode.QUAD) {
                                drawLine(color = lineColor, start = Offset(0f, midY), end = Offset(size.width, midY), strokeWidth = 2f, pathEffect = dashPathEffect)
                            }
                        }
                        
                        // Render Text Input bounds if needed, for now just render strokes
                        drawAllCanvasContent(
                            layers = layers,
                            activeStrokes = activeStrokesState.value.values.toList(),
                            activeLayerId = selectedLayerId,
                            currentFrameIndex = currentFrameIndex,
                            onionSkinEnabled = onionSkinEnabled && !isPlayingLocalAnimation,
                            activePresets = if (isDrawingReplayMode || reducedMotion) emptySet() else activePresets,
                            strokeRevealFractions = strokeRevealFractions,
                            selectedStrokeIds = selectedStrokes,
                            lassoTransform = lassoTransform,
                            timeMs = frameTimeMs
                        )
                }
            }

            // Active Sticker Selection Frame & Resize/Rotate Handle (rendered above doodles for clarity)
            val activeSelectedSticker = selectedStickerId?.let { id ->
                stickers.firstOrNull { it.id == id }
            }
            if (activeSelectedSticker != null && !isZenMode) {
                val selectionAccent = StudioAccentUi
                Canvas(modifier = Modifier.fillMaxSize()) {
                    withTransform({
                        translate(canvasOffsetX, canvasOffsetY)
                        scale(canvasScale, canvasScale, pivot = Offset.Zero)
                    }) {
                        drawStickerSelectionOverlay(
                            sticker = activeSelectedSticker,
                            accentColor = selectionAccent,
                            canvasScale = canvasScale
                        )
                    }
                }
            }
        }

        // Minimal 2-Cluster Glossy Top HUD (always reachable, gently fades while drawing)
        if (!isZenMode) {
            GlossyCanvasTopHud(
                canUndo = canUndo,
                canRedo = canRedo,
                isAnimationDockVisible = showAnimationDock,
                symmetryMode = symmetryMode,
                reducedMotionEnabled = reducedMotion,
                themeMode = themeMode,
                toolCaddyOnLeft = toolCaddyOnLeft,
                viewModel = viewModel,
                onGalleryClick = onNavigateBack,
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onLayersClick = { showLayersMenu = true },
                onToggleAnimationDock = {
                    showAnimationDock = !showAnimationDock
                    if (showAnimationDock) isToolDrawerExpanded = false
                },
                onObjectArClick = onNavigateToCutoutStudio,
                onPassportPhotoClick = onNavigateToPassportScreen,
                onPaperStyleClick = { showPaperStyleMenu = true },
                onToggleSymmetry = { viewModel.toggleSymmetryMode() },
                onFocusModeClick = { isZenMode = true },
                onAppearanceClick = { showAppearanceDialog = true },
                onToggleToolCaddySide = {
                    toolCaddyOnLeft = !toolCaddyOnLeft
                    toolCaddyOffsetYDp = 0f
                    caddyPreferences.edit()
                        .putBoolean("tool_caddy_on_left", toolCaddyOnLeft)
                        .putFloat("tool_caddy_offset_y_dp", 0f)
                        .apply()
                },
                onToggleReducedMotion = { onToggleReducedMotion(reducedMotion) },
                onSaveEditableProject = {
                    viewModel.saveCurrentProject(viewModel.defaultProjectName(), context) {
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.canvas_project_saved_toast),
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onExportClick = { format ->
                    val visibleStrokes = layers
                        .filter { it.isVisible && it.opacity > 0f }
                        .flatMap { layer ->
                            layer.frames.getOrNull(currentFrameIndex)?.strokes.orEmpty().map { stroke ->
                                stroke.copy(alpha = stroke.alpha * layer.opacity.coerceIn(0f, 1f))
                            }
                        }
                    val targetWidth = viewModel.screenWidth.toInt().coerceAtLeast(100)
                    val targetHeight = viewModel.screenHeight.toInt().coerceAtLeast(100)
                    val bgPathSnapshot = backgroundImagePath
                    val stickersSnapshot = stickers
                    mainScope.launch {
                        val savedUri = withContext(Dispatchers.Default) {
                            val bitmap = CanvasBitmapUtils.createBitmapFromStrokes(
                                strokes = visibleStrokes,
                                screenWidth = targetWidth,
                                screenHeight = targetHeight,
                                backgroundImagePath = bgPathSnapshot,
                                stickers = stickersSnapshot
                            )
                            try {
                                withContext(Dispatchers.IO) {
                                    ExportUtils.saveBitmapToGallery(
                                        context,
                                        bitmap,
                                        "Drawingo_${System.currentTimeMillis()}",
                                        format == "PNG"
                                    )
                                }
                            } finally {
                                if (!bitmap.isRecycled) bitmap.recycle()
                            }
                        }
                        val message = if (savedUri != null) {
                            context.getString(R.string.canvas_export_success_toast, format)
                        } else {
                            context.getString(R.string.canvas_export_failed_toast)
                        }
                        android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                onClearRequest = { showClearConfirmDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .align(Alignment.TopCenter)
                    .graphicsLayer { alpha = controlsAlpha }
            )
        }

        // Floating Porcelain Gloss Sticker Action Bar above the bottom dock
        val stickerDockOffsetDp = with(LocalDensity.current) {
            if (toolDockHeightPx > 0) toolDockHeightPx.toDp() + 12.dp else 108.dp
        }
        val canBringStickerToFront = selectedStickerId != null && stickers.size > 1 && stickers.lastOrNull()?.id != selectedStickerId
        AnimatedVisibility(
            visible = !isZenMode && !showAnimationDock && selectedStickerId != null,
            enter = fadeIn(tween(if (reducedMotion) 0 else 160)) + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut(tween(if (reducedMotion) 0 else 160)) + slideOutVertically(targetOffsetY = { it / 2 }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = stickerDockOffsetDp)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            event.changes.forEach { it.consume() }
                        }
                    }
                }
        ) {
            GlossyStickerActionBar(
                canBringToFront = canBringStickerToFront,
                onDuplicate = { viewModel.duplicateSelectedSticker() },
                onBringToFront = { viewModel.bringSelectedStickerToFront() },
                onDelete = { viewModel.deleteSelectedSticker() },
                onDone = { viewModel.selectSticker(null) }
            )
        }

        // Mutually exclusive bottom dock: Drawing Tool Dock OR Animation Dock
        if (!isZenMode && !showAnimationDock) {
            StudioToolDock(
                selectedTool = selectedTool,
                selectedStrokeWidth = selectedStrokeWidth,
                selectedEraserWidth = selectedEraserWidth,
                selectedColor = selectedColor,
                isExpanded = isToolDrawerExpanded,
                onExpandedChange = { isToolDrawerExpanded = it },
                onColorSelected = { viewModel.setColor(it) },
                onToolSelected = { viewModel.setTool(it) },
                onStrokeWidthSelected = { viewModel.setStrokeWidth(it) },
                onEraserWidthSelected = { viewModel.setEraserWidth(it) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .onSizeChanged { toolDockHeightPx = it.height }
                    .graphicsLayer { alpha = if (isToolDrawerExpanded) 1f else controlsAlpha }
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Main)
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
            )
        }

        if ((isZenMode || !showAnimationDock) && toolDockHeightPx > 0 && recentTools.isNotEmpty()) {
            val density = LocalDensity.current.density
            val toolDockHeight = toolDockHeightPx / density
            val canvasHeight = canvasBoundsPx.height / density
            val caddyHeight = 196f
            val baseY = canvasHeight - toolDockHeight - caddyHeight - 12f
            val minY = 48f
            val maxY = (canvasHeight - toolDockHeight - caddyHeight - 12f).coerceAtLeast(minY)
            val caddyY = (baseY + toolCaddyOffsetYDp).coerceIn(minY, maxY)
            val effectiveOffsetY = caddyY - baseY
            RecentToolCaddy(
                tools = recentTools,
                selectedTool = selectedTool,
                isExpanded = isToolCaddyExpanded,
                onToggleExpanded = { isToolCaddyExpanded = !isToolCaddyExpanded },
                onToolSelected = {
                    viewModel.setTool(it)
                    isToolCaddyExpanded = false
                },
                isOnLeft = toolCaddyOnLeft,
                onDrag = { dragAmount ->
                    val nextY = (caddyY + dragAmount.y / density).coerceIn(minY, maxY)
                    toolCaddyOffsetYDp = nextY - baseY
                },
                onDragFinished = {
                    caddyPreferences.edit()
                        .putFloat("tool_caddy_offset_y_dp", toolCaddyOffsetYDp)
                        .apply()
                },
                modifier = Modifier
                    .align(if (toolCaddyOnLeft) Alignment.BottomStart else Alignment.BottomEnd)
                    .offset(
                        y = -(toolDockHeight.dp + 12.dp) + effectiveOffsetY.dp
                    )
                    .graphicsLayer { alpha = controlsAlpha }
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Main)
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
            )
        }

        // Exit Focus Mode Floating Glossy Pill Button
        AnimatedVisibility(
            visible = isZenMode,
            enter = fadeIn(tween(if (reducedMotion) 0 else 180)),
            exit = fadeOut(tween(if (reducedMotion) 0 else 180)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp)
        ) {
            GlossyPillButton(
                text = stringResource(R.string.canvas_action_exit_focus),
                leadingIcon = Icons.Rounded.CenterFocusWeak,
                style = GlossyStyle.Porcelain,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                onClick = { isZenMode = false }
            )
        }

        if (showClearConfirmDialog) {
            GlossyDialog(
                title = stringResource(R.string.canvas_clear_title),
                body = stringResource(R.string.canvas_clear_body),
                onDismissRequest = { showClearConfirmDialog = false },
                dismissLabel = stringResource(R.string.common_cancel),
                confirmLabel = stringResource(R.string.canvas_clear_confirm),
                confirmStyle = GlossyStyle.DestructiveJewel,
                onConfirm = {
                    viewModel.clearCanvas()
                    showClearConfirmDialog = false
                }
            )
        }

        if (showAppearanceDialog) {
            GlossyDialog(
                title = stringResource(R.string.canvas_action_appearance),
                onDismissRequest = { showAppearanceDialog = false },
                dismissLabel = stringResource(R.string.common_close),
                content = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        DrawingoThemeMode.entries.forEach { mode ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (themeMode == mode) StudioAccentSoft else Color.Transparent)
                                    .selectable(
                                        selected = themeMode == mode,
                                        role = Role.RadioButton,
                                        onClick = {
                                            onThemeModeChange(mode)
                                            showAppearanceDialog = false
                                        }
                                    )
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = themeMode == mode, onClick = null)
                                Spacer(Modifier.width(8.dp))
                                Text(mode.label, color = StudioText, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            )
        }

        if (showTextPrompt) {
            var draftText by remember(textPromptInitialValue) { mutableStateOf(textPromptInitialValue) }
            GlossyDialog(
                title = if (textPromptInitialValue.isEmpty()) {
                    stringResource(R.string.text_dialog_title)
                } else {
                    stringResource(R.string.text_dialog_edit_title)
                },
                onDismissRequest = { viewModel.cancelTextPrompt() },
                dismissLabel = stringResource(R.string.common_cancel),
                confirmLabel = stringResource(R.string.common_apply),
                confirmEnabled = draftText.isNotBlank(),
                onConfirm = { viewModel.addTextStroke(draftText.trim()) },
                content = {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { if (it.length <= 80) draftText = it },
                        placeholder = { Text(stringResource(R.string.text_dialog_placeholder)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            )
        }

        AnimatedVisibility(
            visible = !isZenMode && showAnimationDock,
            enter = fadeIn(tween(if (reducedMotion) 0 else 180)) + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut(tween(if (reducedMotion) 0 else 180)) + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .align(Alignment.BottomCenter)
        ) {
            AnimationBottomDock(
                currentFrameIndex = currentFrameIndex,
                frameCount = layers.maxOfOrNull { it.frames.size } ?: 1,
                isPlaying = isPlayingLocalAnimation,
                playbackFps = playbackFps,
                onionSkinEnabled = onionSkinEnabled,
                activePresets = activePresets,
                canReplay = replayTimeline.entries.isNotEmpty(),
                isReplayPlaying = isDrawingReplayPlaying,
                replayProgress = drawingReplayProgress,
                onFrameSelect = { viewModel.selectFrame(it) },
                onAddFrame = { viewModel.addFrame() },
                onDuplicateFrame = { viewModel.duplicateFrame() },
                onDeleteFrame = { viewModel.deleteFrame(it) },
                onTogglePlayback = { viewModel.toggleLocalPlayback() },
                onPlaybackFpsChange = { viewModel.setPlaybackFps(it) },
                onToggleOnionSkin = { viewModel.toggleOnionSkin() },
                onTogglePreset = { viewModel.toggleQuickMagicPreset(it) },
                onClearPresets = { viewModel.clearQuickMagicPresets() },
                onToggleReplay = {
                    if (isDrawingReplayPlaying) {
                        isDrawingReplayPlaying = false
                    } else {
                        isDrawingReplayMode = true
                        if (drawingReplayProgress >= 1f) drawingReplayProgress = 0f
                        if (isPlayingLocalAnimation) viewModel.toggleLocalPlayback()
                        drawingReplayStartedAtMs = System.currentTimeMillis() -
                            (drawingReplayProgress * replayDurationMs).toLong()
                        isDrawingReplayPlaying = true
                    }
                },
                onReplaySeek = { progress ->
                    isDrawingReplayMode = true
                    drawingReplayProgress = progress
                    if (isDrawingReplayPlaying) {
                        drawingReplayStartedAtMs = System.currentTimeMillis() -
                            (progress * replayDurationMs).toLong()
                    }
                },
                onResetReplay = {
                    isDrawingReplayPlaying = false
                    isDrawingReplayMode = false
                    drawingReplayProgress = 0f
                },
                onClose = { showAnimationDock = false },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showPaperStyleMenu) {
            GlossyDialog(
                title = stringResource(R.string.canvas_action_paper_style),
                onDismissRequest = { showPaperStyleMenu = false },
                dismissLabel = stringResource(R.string.common_close),
                content = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CanvasPaperStyle.entries.forEach { style ->
                            val labelRes = when (style) {
                                CanvasPaperStyle.PURE_WHITE -> R.string.paper_pure_white
                                CanvasPaperStyle.GRID -> R.string.paper_grid
                                CanvasPaperStyle.RULED -> R.string.paper_ruled
                                CanvasPaperStyle.KRAFT -> R.string.paper_kraft
                            }
                            val isSelected = style == selectedPaperStyle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) StudioAccentSoft else StudioControl)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) StudioAccentUi else StudioOutline,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .selectable(
                                        selected = isSelected,
                                        role = Role.RadioButton,
                                        onClick = {
                                            viewModel.setPaperStyle(style)
                                            showPaperStyleMenu = false
                                        }
                                    )
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(labelRes),
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) StudioAccentUi else StudioText
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = StudioAccentUi,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }

        if (showLayersMenu) {
            LayersBottomSheet(
                layers = layers,
                selectedLayerId = selectedLayerId,
                currentFrameIndex = currentFrameIndex,
                onDismiss = { showLayersMenu = false },
                onAddLayer = { viewModel.addLayer() },
                onSelectLayer = { viewModel.selectLayer(it) },
                onToggleVisibility = { viewModel.toggleLayerVisibility(it) },
                onDeleteLayer = { viewModel.deleteLayer(it) },
                onOpacityChange = { id, opacity -> viewModel.setLayerOpacity(id, opacity) }
            )
        }

        if (!canvasReady) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = StudioAccent)
            }
        }

    }
}

private fun DrawScope.drawPaperStyle(style: CanvasPaperStyle) {
    when (style) {
        CanvasPaperStyle.PURE_WHITE -> {
            drawRect(color = Color.White)
        }
        CanvasPaperStyle.GRID -> {
            drawRect(color = Color(0xFFFBFCFE))
            val gridSize = 40.dp.toPx().toInt().coerceAtLeast(16)
            for (x in 0..size.width.toInt() step gridSize) {
                drawLine(
                    color = Color(0xFFE5EAF2),
                    start = Offset(x.toFloat(), 0f),
                    end = Offset(x.toFloat(), size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
            for (y in 0..size.height.toInt() step gridSize) {
                drawLine(
                    color = Color(0xFFE5EAF2),
                    start = Offset(0f, y.toFloat()),
                    end = Offset(size.width, y.toFloat()),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
        CanvasPaperStyle.RULED -> {
            drawRect(color = Color(0xFFFFFFFF))
            val spacing = 48.dp.toPx().toInt().coerceAtLeast(24)

            // Margin line
            drawLine(
                color = Color(0xFFFFCDD2).copy(alpha = 0.65f),
                start = Offset(64.dp.toPx(), 0f),
                end = Offset(64.dp.toPx(), size.height),
                strokeWidth = 1.5.dp.toPx()
            )

            for (y in spacing..size.height.toInt() step spacing) {
                drawLine(
                    color = Color(0xFF90CAF9).copy(alpha = 0.45f),
                    start = Offset(0f, y.toFloat()),
                    end = Offset(size.width, y.toFloat()),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
        CanvasPaperStyle.KRAFT -> {
            drawRect(color = Color(0xFFD9BE9E))
            val stride = 36.dp.toPx().toInt().coerceAtLeast(24)
            for (x in 0..size.width.toInt() step stride) {
                for (y in 0..size.height.toInt() step stride) {
                    val noise = ((x * 17 + y * 31) % 100) / 100f
                    if (noise > 0.55f) {
                        drawCircle(
                            color = Color(0xFF8B5A2B).copy(alpha = 0.08f + noise * 0.06f),
                            radius = 1.8f,
                            center = Offset(x.toFloat() + noise * 12f, y.toFloat() + noise * 12f)
                        )
                    }
                }
            }
        }
    }
}

private data class StrokeReplayEntry(
    val stroke: DrawnStroke,
    val startDistance: Float,
    val durationDistance: Float
)

private data class StrokeReplayTimeline(
    val entries: List<StrokeReplayEntry>,
    val totalDistance: Float
) {
    val durationMs: Long = ((totalDistance / 700f) * 1000f).toLong().coerceIn(1_200L, 24_000L)

    fun fractionsAt(progress: Float): Map<Long, Float> {
        val distance = totalDistance * progress.coerceIn(0f, 1f)
        return entries.mapNotNull { entry ->
            val revealed = ((distance - entry.startDistance) / entry.durationDistance).coerceIn(0f, 1f)
            if (revealed > 0f) entry.stroke.id to revealed else null
        }.toMap()
    }
}

private fun buildStrokeReplayTimeline(
    layers: List<com.example.drawingo.model.DrawingLayer>,
    frameIndex: Int
): StrokeReplayTimeline {
    var distance = 0f
    val entries = buildList {
        layers.filter { it.isVisible && it.opacity > 0f }.forEach { layer ->
            layer.frames.getOrNull(frameIndex)?.strokes.orEmpty().filter { it.tool != DrawingTool.FILL }.forEach { stroke ->
                val pathDistance = stroke.points.zipWithNext { a, b ->
                    kotlin.math.hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()).toFloat()
                }.sum()
                val durationDistance = pathDistance.coerceAtLeast((stroke.strokeWidth * 2f).coerceAtLeast(16f))
                add(StrokeReplayEntry(stroke, distance, durationDistance))
                distance += durationDistance
            }
        }
    }
    return StrokeReplayTimeline(entries, distance)
}

private fun DrawnStroke.revealedTo(fraction: Float): DrawnStroke {
    if (fraction >= 1f) return this
    if (points.size < 2 || tool == DrawingTool.TEXT) return copy(points = emptyList(), pressures = emptyList())

    val totalLength = points.zipWithNext { a, b ->
        kotlin.math.hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()).toFloat()
    }.sum()
    val targetLength = totalLength * fraction.coerceIn(0f, 1f)
    if (targetLength <= 0f) return copy(points = emptyList(), pressures = emptyList())

    val revealedPoints = mutableListOf(points.first())
    val revealedPressures = if (pressures.size == points.size) mutableListOf(pressures.first()) else null
    var coveredLength = 0f
    for (index in 1 until points.size) {
        val start = points[index - 1]
        val end = points[index]
        val segmentLength = kotlin.math.hypot((end.x - start.x).toDouble(), (end.y - start.y).toDouble()).toFloat()
        if (coveredLength + segmentLength >= targetLength && segmentLength > 0f) {
            val segmentFraction = ((targetLength - coveredLength) / segmentLength).coerceIn(0f, 1f)
            revealedPoints += Offset(
                start.x + (end.x - start.x) * segmentFraction,
                start.y + (end.y - start.y) * segmentFraction
            )
            if (revealedPressures != null) {
                val startPressure = pressures[index - 1]
                val endPressure = pressures[index]
                revealedPressures += startPressure + (endPressure - startPressure) * segmentFraction
            }
            break
        }
        revealedPoints += end
        if (revealedPressures != null) revealedPressures += pressures[index]
        coveredLength += segmentLength
    }
    return copy(
        points = revealedPoints,
        pressures = revealedPressures ?: pressures,
        boundingBox = DrawnStroke.calculateBounds(revealedPoints)
    )
}

private fun DrawScope.drawAllCanvasContent(
    layers: List<com.example.drawingo.model.DrawingLayer>,
    activeStrokes: List<DrawnStroke>,
    activeLayerId: Long?,
    currentFrameIndex: Int,
    onionSkinEnabled: Boolean,
    activePresets: Set<DrawingViewModel.QuickMagicPreset>,
    strokeRevealFractions: Map<Long, Float>? = null,
    selectedStrokeIds: Set<Long> = emptySet(),
    lassoTransform: Offset = Offset.Zero,
    timeMs: Long
) {
    // Determine the global target group for animation across all layers
    val globalTargetStrokes = mutableListOf<DrawnStroke>()
    if (selectedStrokeIds.isNotEmpty()) {
        layers.forEach { layer ->
            val currentFrame = layer.frames.getOrNull(currentFrameIndex)
            currentFrame?.strokes?.forEach { if (it.id in selectedStrokeIds) globalTargetStrokes.add(it) }
        }
    } else {
        layers.forEach { layer ->
            if (layer.isVisible && layer.opacity > 0f) {
                val currentFrame = layer.frames.getOrNull(currentFrameIndex)
                currentFrame?.strokes?.let { globalTargetStrokes.addAll(it) }
            }
        }
    }
    
    // Calculate the unified global center and bounds of the target group
    var groupCenter: Offset? = null
    var groupBounds: androidx.compose.ui.geometry.Rect? = null
    if (globalTargetStrokes.isNotEmpty()) {
        var minX = Float.POSITIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY
        
        globalTargetStrokes.forEach { stroke ->
            val points = if (stroke.id in selectedStrokeIds) {
                stroke.points.map { 
                    if (it == Offset.Unspecified) Offset.Unspecified 
                    else Offset(it.x + lassoTransform.x, it.y + lassoTransform.y) 
                }
            } else stroke.points
            
            points.forEach { p ->
                if (p == Offset.Unspecified || p.x.isNaN() || p.y.isNaN()) return@forEach
                if (p.x < minX) minX = p.x
                if (p.x > maxX) maxX = p.x
                if (p.y < minY) minY = p.y
                if (p.y > maxY) maxY = p.y
            }
        }
        if (minX != Float.POSITIVE_INFINITY) {
            groupCenter = Offset((minX + maxX) / 2f, (minY + maxY) / 2f)
            groupBounds = androidx.compose.ui.geometry.Rect(minX, minY, maxX, maxY)
        }
    }

    for (layer in layers) {
        if (!layer.isVisible) continue
        
        val layerAlpha = layer.opacity
        if (layerAlpha <= 0f) continue
        
        // Draw onion skin (previous frame)
        if (onionSkinEnabled && currentFrameIndex > 0) {
            val prevFrame = layer.frames.getOrNull(currentFrameIndex - 1)
            if (prevFrame != null && prevFrame.strokes.isNotEmpty()) {
                var prevFrameCache = prevFrame.renderCache as? android.graphics.Picture
                if (prevFrameCache == null) {
                    prevFrameCache = android.graphics.Picture()
                    val picCanvas = prevFrameCache.beginRecording(size.width.toInt(), size.height.toInt())
                    val composeCanvas = androidx.compose.ui.graphics.Canvas(picCanvas)
                    val drawScope = androidx.compose.ui.graphics.drawscope.CanvasDrawScope()
                    drawScope.draw(
                        androidx.compose.ui.unit.Density(1f),
                        androidx.compose.ui.unit.LayoutDirection.Ltr,
                        composeCanvas,
                        size
                    ) {
                        val sortedStrokes = prevFrame.strokes.sortedBy { if (it.tool == DrawingTool.FILL) 0 else 1 }
                        for (stroke in sortedStrokes) {
                            drawSingleStroke(stroke, 1.0f)
                        }
                    }
                    prevFrameCache.endRecording()
                    prevFrame.renderCache = prevFrameCache
                }
                
                val paint = android.graphics.Paint().apply { alpha = (layerAlpha * 0.3f * 255).toInt() }
                drawContext.canvas.nativeCanvas.saveLayer(null, paint)
                drawContext.canvas.nativeCanvas.drawPicture(prevFrameCache)
                drawContext.canvas.nativeCanvas.restore()
            }
        }
        
        // Draw current frame
        val currentFrame = layer.frames.getOrNull(currentFrameIndex)
        if (currentFrame == null) continue
        val frameStrokes = currentFrame.strokes

        val canUseCache = activePresets.isEmpty() && strokeRevealFractions == null && selectedStrokeIds.isEmpty()
        if (canUseCache) {
            var frameCache = currentFrame.renderCache as? android.graphics.Picture
            if (frameCache == null) {
                frameCache = android.graphics.Picture()
                val picCanvas = frameCache.beginRecording(size.width.toInt(), size.height.toInt())
                val composeCanvas = androidx.compose.ui.graphics.Canvas(picCanvas)
                val drawScope = androidx.compose.ui.graphics.drawscope.CanvasDrawScope()
                drawScope.draw(
                    androidx.compose.ui.unit.Density(1f), // Assuming density is ok for pixel coordinates here
                    androidx.compose.ui.unit.LayoutDirection.Ltr,
                    composeCanvas,
                    size
                ) {
                    val sortedStrokes = frameStrokes.sortedBy { if (it.tool == DrawingTool.FILL) 0 else 1 }
                    for (stroke in sortedStrokes) {
                        drawSingleStroke(stroke, 1.0f)
                    }
                }
                frameCache.endRecording()
                currentFrame.renderCache = frameCache
            }

            if (layerAlpha < 1f) {
                val paint = android.graphics.Paint().apply { alpha = (layerAlpha * 255).toInt() }
                drawContext.canvas.nativeCanvas.saveLayer(null, paint)
                drawContext.canvas.nativeCanvas.drawPicture(frameCache)
                drawContext.canvas.nativeCanvas.restore()
            } else {
                drawContext.canvas.nativeCanvas.drawPicture(frameCache)
            }
        } else {
            val sortedStrokes = frameStrokes.sortedBy { if (it.tool == DrawingTool.FILL) 0 else 1 }
            for (stroke in sortedStrokes) {
                val revealFraction = strokeRevealFractions?.get(stroke.id)
                if (strokeRevealFractions != null && revealFraction == null) continue
                var finalStroke = stroke
                
                // Apply visual transform if this stroke is currently selected by the lasso
                if (stroke.id in selectedStrokeIds && lassoTransform != Offset.Zero) {
                    val shiftedPoints = stroke.points.map { Offset(it.x + lassoTransform.x, it.y + lassoTransform.y) }
                    finalStroke = stroke.copy(points = shiftedPoints)
                }
                
                val replayStroke = if (strokeRevealFractions != null) {
                    finalStroke.revealedTo(revealFraction ?: 0f)
                } else finalStroke
                
                if (activePresets.isNotEmpty()) {
                    // Animate only if no strokes are selected, OR if this specific stroke is selected
                    if (selectedStrokeIds.isEmpty() || stroke.id in selectedStrokeIds) {
                        val magicStroke = processMagicStroke(replayStroke, activePresets, timeMs, groupCenter, groupBounds, size)
                        if (magicStroke != null) drawSingleStroke(magicStroke, alphaMultiplier = layerAlpha)
                    } else {
                        drawSingleStroke(replayStroke, alphaMultiplier = layerAlpha)
                    }
                } else {
                    drawSingleStroke(replayStroke, alphaMultiplier = layerAlpha)
                }
                
                // Draw selection highlight bounding box for strokes when selected and not animating
                if (stroke.tool != DrawingTool.FILL && stroke.id in selectedStrokeIds && activePresets.isEmpty()) {
                    val bounds = finalStroke.boundingBox
                    drawRect(
                        color = StudioAccent.copy(alpha = 0.3f),
                        topLeft = Offset(bounds.left, bounds.top),
                        size = androidx.compose.ui.geometry.Size(bounds.width, bounds.height),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                    )

                    if (stroke.tool == DrawingTool.TEXT && finalStroke.points.size >= 2) {
                        val p0 = finalStroke.points[0]
                        val p1 = finalStroke.points[1]
                        drawLine(
                            color = StudioAccent,
                            start = p0,
                            end = p1,
                            strokeWidth = 2f,
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )
                        drawCircle(
                            color = StudioAccent,
                            radius = 8.dp.toPx(),
                            center = p1
                        )
                        drawCircle(
                            color = androidx.compose.ui.graphics.Color.White,
                            radius = 5.dp.toPx(),
                            center = p1
                        )
                    }
                }
            }
        }
        
        // Draw the active in-flight strokes if this is the active layer
        if (layer.id == activeLayerId) {
            for (stroke in activeStrokes) {
                // If it's a lasso drag stroke (-1L), we don't draw it here, we already transformed the selected strokes visually
                if (stroke.id == -1L && stroke.tool == DrawingTool.LASSO) continue
                drawSingleStroke(stroke, alphaMultiplier = layerAlpha)
            }
        }
    }
}

private class PressureSegment(val path: Path, val width: Float)
private class PressureCache(val segments: MutableList<PressureSegment>, var pointCount: Int, var lastDrawX: Float, var lastDrawY: Float, var previousX: Float, var previousY: Float, var previousPressure: Float)
private class UniformPathCache(val path: Path, var pointCount: Int, var previousX: Float, var previousY: Float)

private fun DrawScope.drawSingleStroke(stroke: DrawnStroke, alphaMultiplier: Float = 1.0f) {
    if (stroke.points.isEmpty()) return

    val effectiveAlpha = (stroke.alpha * alphaMultiplier).coerceIn(0f, 1f)

    if (stroke.tool == DrawingTool.FILL) {
        var fillPath = stroke.renderCache as? Path
        if (fillPath == null) {
            fillPath = Path().apply {
                fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
                var isNewSubpath = true
                for (pt in stroke.points) {
                    if (pt == Offset.Unspecified || pt.x.isNaN() || pt.y.isNaN()) {
                        close()
                        isNewSubpath = true
                    } else {
                        if (isNewSubpath) {
                            moveTo(pt.x, pt.y)
                            isNewSubpath = false
                        } else {
                            lineTo(pt.x, pt.y)
                        }
                    }
                }
                if (!isNewSubpath) close()
            }
            stroke.renderCache = fillPath
        }
        drawPath(fillPath, stroke.color.copy(alpha = effectiveAlpha))
        return
    }
    
    // Normalize single point strokes into a tiny segment so cap=Round draws a perfect circle
    val s = if (stroke.points.size == 1) {
        val p = stroke.points[0]
        stroke.copy(
            points = listOf(p, Offset(p.x + 0.1f, p.y)),
            pressures = if (stroke.pressures.size == 1) listOf(stroke.pressures[0], stroke.pressures[0]) else stroke.pressures
        )
    } else {
        stroke
    }
    
    // If the stroke supports pressure and we have pressure data, draw variable width
    if ((s.tool == DrawingTool.PEN || s.tool == DrawingTool.BRUSH) && s.pressures.size == s.points.size) {
        var cache = s.renderCache as? PressureCache
        if (cache == null) {
            cache = PressureCache(
                segments = mutableListOf(),
                pointCount = 1,
                lastDrawX = s.points[0].x,
                lastDrawY = s.points[0].y,
                previousX = s.points[0].x,
                previousY = s.points[0].y,
                previousPressure = s.pressures[0]
            )
            s.renderCache = cache
            if (s !== stroke) stroke.renderCache = cache
        }
        
        for (i in cache.pointCount until s.points.size) {
            val currentX = s.points[i].x
            val currentY = s.points[i].y
            val currentPressure = s.pressures[i]
            
            val midX = (cache.previousX + currentX) / 2f
            val midY = (cache.previousY + currentY) / 2f
            
            val avgWidth = s.strokeWidth * (0.2f + ((cache.previousPressure + currentPressure) / 2f) * 1.5f)
            
            val segmentPath = Path()
            segmentPath.moveTo(cache.lastDrawX, cache.lastDrawY)
            segmentPath.quadraticTo(cache.previousX, cache.previousY, midX, midY)
            
            cache.segments.add(PressureSegment(segmentPath, avgWidth))
            
            cache.lastDrawX = midX
            cache.lastDrawY = midY
            cache.previousX = currentX
            cache.previousY = currentY
            cache.previousPressure = currentPressure
        }
        cache.pointCount = s.points.size
        
        val strokeColor = s.color.copy(alpha = effectiveAlpha)
        for (segment in cache.segments) {
            drawPath(
                path = segment.path,
                color = strokeColor,
                style = Stroke(width = segment.width, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        
        val finalPath = Path()
        finalPath.moveTo(cache.lastDrawX, cache.lastDrawY)
        finalPath.lineTo(cache.previousX, cache.previousY)
        val finalWidth = s.strokeWidth * (0.2f + cache.previousPressure * 1.5f)
        drawPath(
            path = finalPath,
            color = strokeColor,
            style = Stroke(width = finalWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        return
    }

    // Standard uniform path drawing (fallback or for non-pressure tools)
    val strokeColor = s.color.copy(alpha = effectiveAlpha)
    
    if (s.tool != DrawingTool.WATERCOLOR && s.tool != DrawingTool.CRAYON && s.tool != DrawingTool.SPRAY && s.tool != DrawingTool.TEXT) {
        var cache = s.renderCache as? UniformPathCache
        if (cache == null) {
            val p0 = s.points[0]
            val path = Path().apply { moveTo(p0.x, p0.y) }
            cache = UniformPathCache(path, 1, p0.x, p0.y)
            s.renderCache = cache
            if (s !== stroke) stroke.renderCache = cache
        }
        
        for (i in cache.pointCount until s.points.size) {
            val currentX = s.points[i].x
            val currentY = s.points[i].y
            val midX = (cache.previousX + currentX) / 2f
            val midY = (cache.previousY + currentY) / 2f
            cache.path.quadraticTo(cache.previousX, cache.previousY, midX, midY)
            cache.previousX = currentX
            cache.previousY = currentY
        }
        cache.pointCount = s.points.size
        
        if (s.tool == DrawingTool.ERASER) {
            val drawPath = Path().apply {
                addPath(cache.path)
                lineTo(cache.previousX, cache.previousY)
            }
            drawPath(
                path = drawPath,
                color = Color.White,
                style = Stroke(width = s.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
                blendMode = BlendMode.Clear
            )
        } else {
            // Other uniform path tool (if any)
            val drawPath = Path().apply {
                addPath(cache.path)
                lineTo(cache.previousX, cache.previousY)
            }
            drawPath(
                path = drawPath,
                color = strokeColor,
                style = Stroke(width = s.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        return
    }

    when (s.tool) {
        DrawingTool.WATERCOLOR -> {
            WatercolorRenderer.draw(drawContext.canvas.nativeCanvas, s, alphaMultiplier = alphaMultiplier)
        }
        DrawingTool.CRAYON -> {
            CrayonRenderer.drawCrayonStroke(drawContext.canvas.nativeCanvas, s, alphaMultiplier = alphaMultiplier)
        }
        DrawingTool.SPRAY -> {
            SprayRenderer.draw(drawContext.canvas.nativeCanvas, s, alphaMultiplier = alphaMultiplier)
        }
        DrawingTool.TEXT -> {
            val text = s.text
            if (text != null && s.points.isNotEmpty()) {
                val p0 = s.points[0]
                val cx = p0.x
                val cy = p0.y

                var rotationAngle = 0f
                var scaleFactor = 1f

                if (s.points.size >= 2) {
                    val p1 = s.points[1]
                    val dx = p1.x - p0.x
                    val dy = p1.y - p0.y
                    val currentRadius = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                    val defaultRadius = (s.strokeWidth * text.length * 0.32f).coerceAtLeast(24f)
                    if (defaultRadius > 0f && currentRadius > 0f) {
                        scaleFactor = currentRadius / defaultRadius
                        rotationAngle = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat()
                    }
                }

                val finalScale = (scaleFactor * (s.pressures.getOrNull(0) ?: 1f)).coerceIn(0.1f, 10f)
                val effectiveTextSize = s.strokeWidth * finalScale

                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = s.color.toArgb()
                    textSize = effectiveTextSize
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    textAlign = android.graphics.Paint.Align.CENTER
                    alpha = (effectiveAlpha * 255).toInt().coerceIn(0, 255)
                }

                val nativeCanvas = drawContext.canvas.nativeCanvas
                nativeCanvas.save()
                nativeCanvas.translate(cx, cy)
                if (rotationAngle != 0f) {
                    nativeCanvas.rotate(rotationAngle)
                }
                nativeCanvas.drawText(text, 0f, (effectiveTextSize / 3f), paint)
                nativeCanvas.restore()
            }
        }
        else -> Unit
    }
}
