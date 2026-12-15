package com.example.drawingo.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drawingo.R
import com.example.drawingo.designsystem.components.glossy.GlossyChip
import com.example.drawingo.designsystem.components.glossy.GlossyColorOrb
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.designsystem.components.glossy.porcelainGloss
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawingoPalette
import com.example.drawingo.model.DrawnStroke
import com.example.drawingo.model.SymmetryMode
import com.example.drawingo.theme.DrawingoThemeMode
import com.example.drawingo.theme.StudioAccent
import com.example.drawingo.theme.StudioAccentSoft
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import com.example.drawingo.util.CrayonRenderer
import com.example.drawingo.util.SprayRenderer
import com.example.drawingo.util.WatercolorRenderer
import kotlin.math.abs

/**
 * Minimal 2-cluster glossy top HUD for the Drawing Canvas:
 * Top-Left: Gallery, Undo, Redo (+ compact auto-save status)
 * Top-Right: Layers, Animate, More (grouped Studio overflow menu)
 */
@Composable
internal fun GlossyCanvasTopHud(
    canUndo: Boolean,
    canRedo: Boolean,
    isAnimationDockVisible: Boolean,
    symmetryMode: SymmetryMode,
    soundEffectsEnabled: Boolean,
    reducedMotionEnabled: Boolean = false,
    themeMode: DrawingoThemeMode,
    toolCaddyOnLeft: Boolean,
    viewModel: DrawingViewModel,
    onGalleryClick: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onLayersClick: () -> Unit,
    onToggleAnimationDock: () -> Unit,
    onObjectArClick: () -> Unit,
    onPassportPhotoClick: () -> Unit,
    onPaperStyleClick: () -> Unit,
    onToggleSymmetry: () -> Unit,
    onFocusModeClick: () -> Unit,
    onAppearanceClick: () -> Unit,
    onToggleToolCaddySide: () -> Unit,
    onToggleSoundEffects: () -> Unit,
    onToggleReducedMotion: () -> Unit = {},
    onSaveEditableProject: () -> Unit,
    onExportClick: (String) -> Unit,
    onClearRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    var actionsExpanded by remember { mutableStateOf(false) }
    val currentProjectId by viewModel.currentProjectId.collectAsState()
    val saveStatus by viewModel.projectSaveStatus.collectAsState()

    val symmetryLabel = when (symmetryMode) {
        SymmetryMode.NONE -> "Symmetry: Off"
        SymmetryMode.HORIZONTAL -> "Symmetry: Horizontal"
        SymmetryMode.VERTICAL -> "Symmetry: Vertical"
        SymmetryMode.QUAD -> "Symmetry: 4-way"
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Top-Left Cluster: Gallery + Undo + Redo
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlossyIconButton(
                contentDescription = stringResource(R.string.canvas_action_gallery),
                icon = Icons.Rounded.GridView,
                visualSize = 40.dp,
                onClick = onGalleryClick
            )
            GlossyIconButton(
                contentDescription = stringResource(R.string.canvas_action_undo),
                icon = Icons.AutoMirrored.Rounded.Undo,
                enabled = canUndo,
                visualSize = 38.dp,
                onClick = onUndo
            )
            GlossyIconButton(
                contentDescription = stringResource(R.string.canvas_action_redo),
                icon = Icons.AutoMirrored.Rounded.Redo,
                enabled = canRedo,
                visualSize = 38.dp,
                onClick = onRedo
            )
        }

        // Center Auto-Save Status Pill (generous breathing room from left & right clusters)
        if (currentProjectId != null || saveStatus != DrawingViewModel.ProjectSaveStatus.SAVED) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(StudioSurface.copy(alpha = 0.94f))
                    .border(1.dp, StudioOutline, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (saveStatus) {
                    DrawingViewModel.ProjectSaveStatus.SAVING -> CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        color = StudioAccentUi,
                        strokeWidth = 2.dp
                    )
                    DrawingViewModel.ProjectSaveStatus.SAVED -> Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = StudioAccentUi,
                        modifier = Modifier.size(14.dp)
                    )
                    DrawingViewModel.ProjectSaveStatus.FAILED -> Icon(
                        Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = when (saveStatus) {
                        DrawingViewModel.ProjectSaveStatus.SAVING -> stringResource(R.string.canvas_save_saving)
                        DrawingViewModel.ProjectSaveStatus.SAVED -> stringResource(R.string.canvas_save_saved)
                        DrawingViewModel.ProjectSaveStatus.FAILED -> stringResource(R.string.canvas_save_failed)
                    },
                    color = if (saveStatus == DrawingViewModel.ProjectSaveStatus.FAILED) {
                        MaterialTheme.colorScheme.error
                    } else {
                        StudioMutedText
                    },
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }
        }

        // Top-Right Cluster: Layers + Animate + More
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlossyIconButton(
                contentDescription = stringResource(R.string.canvas_action_layers),
                icon = Icons.Rounded.Layers,
                visualSize = 38.dp,
                onClick = onLayersClick
            )
            GlossyIconButton(
                contentDescription = stringResource(R.string.canvas_action_animate),
                icon = Icons.Rounded.Animation,
                selected = isAnimationDockVisible,
                visualSize = 38.dp,
                onClick = onToggleAnimationDock
            )
            Box {
                GlossyIconButton(
                    contentDescription = stringResource(R.string.canvas_action_more),
                    icon = Icons.Rounded.MoreHoriz,
                    visualSize = 40.dp,
                    onClick = { actionsExpanded = true }
                )
                DropdownMenu(
                    expanded = actionsExpanded,
                    onDismissRequest = { actionsExpanded = false }
                ) {
                    // Studios
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.canvas_action_cutout_ar)) },
                        leadingIcon = { Icon(Icons.Rounded.AutoFixHigh, contentDescription = null) },
                        onClick = { actionsExpanded = false; onObjectArClick() }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.canvas_action_passport)) },
                        leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                        onClick = { actionsExpanded = false; onPassportPhotoClick() }
                    )
                    HorizontalDivider()

                    // Canvas setup
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.canvas_action_paper_style)) },
                        leadingIcon = { Icon(Icons.Rounded.Texture, contentDescription = null) },
                        onClick = { actionsExpanded = false; onPaperStyleClick() }
                    )
                    DropdownMenuItem(
                        text = { Text(symmetryLabel) },
                        leadingIcon = { Icon(Icons.Rounded.Flip, contentDescription = null) },
                        onClick = { actionsExpanded = false; onToggleSymmetry() }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.canvas_action_focus_mode)) },
                        leadingIcon = { Icon(Icons.Rounded.CenterFocusWeak, contentDescription = null) },
                        onClick = { actionsExpanded = false; onFocusModeClick() }
                    )
                    DropdownMenuItem(
                        text = { Text("Appearance: ${themeMode.label}") },
                        leadingIcon = { Icon(Icons.Rounded.Contrast, contentDescription = null) },
                        onClick = { actionsExpanded = false; onAppearanceClick() }
                    )
                    DropdownMenuItem(
                        text = {
                            Text("Quick tools: ${if (toolCaddyOnLeft) "Left side" else "Right side"}")
                        },
                        leadingIcon = { Icon(Icons.Rounded.SwapHoriz, contentDescription = null) },
                        onClick = { actionsExpanded = false; onToggleToolCaddySide() }
                    )
                    DropdownMenuItem(
                        text = {
                            Text("Sound effects: ${if (soundEffectsEnabled) "On" else "Off"}")
                        },
                        leadingIcon = {
                            Icon(
                                if (soundEffectsEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = null
                            )
                        },
                        onClick = { actionsExpanded = false; onToggleSoundEffects() }
                    )
                    DropdownMenuItem(
                        text = {
                            Text("Reduced motion: ${if (reducedMotionEnabled) "On" else "Off"}")
                        },
                        leadingIcon = {
                            Icon(
                                if (reducedMotionEnabled) Icons.Rounded.MotionPhotosOff else Icons.Rounded.Animation,
                                contentDescription = null
                            )
                        },
                        onClick = { actionsExpanded = false; onToggleReducedMotion() }
                    )
                    HorizontalDivider()

                    // Save, Export & Clear
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.canvas_action_save_project)) },
                        leadingIcon = { Icon(Icons.Rounded.Save, contentDescription = null) },
                        onClick = { actionsExpanded = false; onSaveEditableProject() }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.canvas_action_export_png)) },
                        leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null) },
                        onClick = { actionsExpanded = false; onExportClick("PNG") }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.canvas_action_export_jpeg)) },
                        leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null) },
                        onClick = { actionsExpanded = false; onExportClick("JPEG") }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(R.string.canvas_action_clear),
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = { actionsExpanded = false; onClearRequest() }
                    )
                }
            }
        }
    }
}

@Composable
fun LiveStrokePreview(
    tool: DrawingTool,
    strokeWidth: Float,
    color: Color,
    modifier: Modifier = Modifier,
    previewSize: Dp = 48.dp
) {
    Canvas(
        modifier = modifier
            .size(previewSize)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, StudioOutline, RoundedCornerShape(12.dp))
    ) {
        val points = listOf(
            Offset(size.width * 0.12f, size.height * 0.62f),
            Offset(size.width * 0.32f, size.height * 0.34f),
            Offset(size.width * 0.52f, size.height * 0.64f),
            Offset(size.width * 0.72f, size.height * 0.36f),
            Offset(size.width * 0.88f, size.height * 0.52f)
        )
        val sampleWidth = strokeWidth.coerceIn(2.dp.toPx(), 12.dp.toPx())
        val sampleStroke = DrawnStroke(
            id = 7L,
            color = color,
            strokeWidth = sampleWidth,
            alpha = if (tool == DrawingTool.WATERCOLOR) 0.68f else 1f,
            tool = tool,
            points = points
        )

        when (tool) {
            DrawingTool.WATERCOLOR -> WatercolorRenderer.draw(drawContext.canvas.nativeCanvas, sampleStroke)
            DrawingTool.CRAYON -> CrayonRenderer.drawCrayonStroke(drawContext.canvas.nativeCanvas, sampleStroke)
            DrawingTool.SPRAY -> SprayRenderer.draw(drawContext.canvas.nativeCanvas, sampleStroke)
            DrawingTool.FILL -> drawCircle(color.copy(alpha = 0.78f), radius = size.minDimension * 0.27f)
            DrawingTool.ERASER -> {
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(path, Color(0xFFE3E7F0), style = Stroke(sampleWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            DrawingTool.LASSO -> {
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path,
                    StudioAccent,
                    style = Stroke(
                        width = sampleWidth.coerceAtMost(2.dp.toPx()),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                            floatArrayOf(4.dp.toPx(), 3.dp.toPx())
                        )
                    )
                )
            }
            DrawingTool.TEXT -> {
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = color.toArgb()
                    textSize = size.height * 0.48f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                drawContext.canvas.nativeCanvas.drawText("Aa", size.width / 2f, size.height * 0.68f, paint)
            }
            else -> {
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                val width = if (tool == DrawingTool.BRUSH) {
                    (sampleWidth * 1.45f).coerceAtMost(size.minDimension * 0.25f)
                } else {
                    sampleWidth.coerceAtMost(size.minDimension * 0.18f)
                }
                drawPath(
                    path,
                    color.copy(alpha = if (tool == DrawingTool.BRUSH) 0.78f else 1f),
                    style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
internal fun RecentToolCaddy(
    tools: List<DrawingTool>,
    selectedTool: DrawingTool,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onToolSelected: (DrawingTool) -> Unit,
    isOnLeft: Boolean,
    onDrag: (Offset) -> Unit,
    onDragFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragFinished by rememberUpdatedState(onDragFinished)
    val dragModifier = Modifier.pointerInput(Unit) {
        detectDragGestures(
            onDragEnd = { currentOnDragFinished() },
            onDragCancel = { currentOnDragFinished() },
            onDrag = { change, dragAmount ->
                change.consume()
                currentOnDrag(dragAmount)
            }
        )
    }

    Box(modifier = modifier.width(68.dp).height(196.dp), contentAlignment = Alignment.Center) {
        if (isExpanded) {
            GlossyDockSurface(
                modifier = Modifier
                    .then(dragModifier)
                    .semantics { contentDescription = "Recent tools; drag to move" },
                shape = RoundedCornerShape(28.dp),
                elevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    tools.take(3).forEach { tool ->
                        val selected = selectedTool == tool
                        val label = toolLabel(tool)
                        if (tool == DrawingTool.ERASER || tool == DrawingTool.LASSO) {
                            val resId = if (tool == DrawingTool.ERASER) R.drawable.ic_tool_eraser else R.drawable.ic_tool_lasso
                            GlossyIconButton(
                                contentDescription = "$label tool",
                                painter = painterResource(resId),
                                selected = selected,
                                visualSize = 42.dp,
                                restingElevation = 3.dp,
                                onClick = { onToolSelected(tool) }
                            )
                        } else {
                            GlossyIconButton(
                                contentDescription = "$label tool",
                                icon = toolVectorIcon(tool),
                                selected = selected,
                                visualSize = 42.dp,
                                restingElevation = 3.dp,
                                onClick = { onToolSelected(tool) }
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleExpanded)
                            .semantics { contentDescription = "Hide recent tools" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isOnLeft) Icons.Rounded.ChevronLeft else Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = StudioMutedText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        } else {
            // 48dp accessible hit target wrapping sleek 26dp glossy ceramic edge tab
            Box(
                modifier = Modifier
                    .align(if (isOnLeft) Alignment.CenterStart else Alignment.CenterEnd)
                    .size(width = 48.dp, height = 68.dp)
                    .clickable(onClick = onToggleExpanded)
                    .then(dragModifier)
                    .semantics { contentDescription = "Show recent tools; drag to move" },
                contentAlignment = if (isOnLeft) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 26.dp, height = 64.dp)
                        .porcelainGloss(
                            style = GlossyStyle.Porcelain,
                            shape = RoundedCornerShape(16.dp),
                            restingElevation = 6.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isOnLeft) Icons.Rounded.ChevronRight else Icons.Rounded.ChevronLeft,
                        contentDescription = null,
                        tint = StudioMutedText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * 2-State Porcelain Gloss Studio Tool Dock:
 * - Collapsed: Active Tool glossy orb + 6 glossy jewel colors + quick glossy Eraser toggle
 * - Expanded: All 9 tools (including Text + live material previews) + full 32-color palette + Custom color + Size slider & S/M/L presets
 */
@Composable
internal fun StudioToolDock(
    selectedTool: DrawingTool,
    selectedStrokeWidth: Float,
    selectedEraserWidth: Float,
    selectedColor: Color,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onColorSelected: (Color) -> Unit,
    onToolSelected: (DrawingTool) -> Unit,
    onStrokeWidthSelected: (Float) -> Unit,
    onEraserWidthSelected: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var showColorMixer by remember { mutableStateOf(false) }
    var lastDrawingTool by remember { mutableStateOf(DrawingTool.PEN) }

    if (selectedTool != DrawingTool.ERASER) {
        lastDrawingTool = selectedTool
    }

    if (showColorMixer) {
        ColorMixerDialog(
            initialColor = selectedColor,
            onColorMixed = { onColorSelected(it); showColorMixer = false },
            onDismiss = { showColorMixer = false }
        )
    }

    GlossyDockSurface(
        modifier = modifier.animateContentSize(),
        shape = RoundedCornerShape(28.dp),
        elevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DrawerHandle(isExpanded, onExpandedChange)

            // Always-visible collapsed studio bar: Active Tool orb + 6 Core Jewel Colors + Quick Eraser orb
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val activeLabel = toolLabel(selectedTool)
                if (selectedTool == DrawingTool.ERASER || selectedTool == DrawingTool.LASSO) {
                    val resId = if (selectedTool == DrawingTool.ERASER) R.drawable.ic_tool_eraser else R.drawable.ic_tool_lasso
                    GlossyIconButton(
                        contentDescription = "$activeLabel selected. Tap to open tools.",
                        painter = painterResource(resId),
                        selected = true,
                        visualSize = 42.dp,
                        restingElevation = 4.dp,
                        onClick = { onExpandedChange(!isExpanded) }
                    )
                } else {
                    GlossyIconButton(
                        contentDescription = "$activeLabel selected. Tap to open tools.",
                        icon = toolVectorIcon(selectedTool),
                        selected = true,
                        visualSize = 42.dp,
                        restingElevation = 4.dp,
                        onClick = { onExpandedChange(!isExpanded) }
                    )
                }

                // 6 primary colors fit comfortably alongside Tool & Eraser orbs on all phone widths
                BoxWithConstraints(modifier = Modifier.weight(1f)) {
                    val cellSize = (maxWidth / 6).coerceAtLeast(40.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DrawingoPalette.grid.first().take(6).forEachIndexed { index, color ->
                            GlossyColorOrb(
                                color = color,
                                selected = color == selectedColor,
                                colorName = ALL_COLOR_NAMES[index],
                                onClick = { onColorSelected(color) },
                                touchSize = cellSize
                            )
                        }
                    }
                }

                val eraserActive = selectedTool == DrawingTool.ERASER
                GlossyIconButton(
                    contentDescription = if (eraserActive) "Switch back to ${toolLabel(lastDrawingTool)}" else "Eraser tool",
                    painter = painterResource(R.drawable.ic_tool_eraser),
                    selected = eraserActive,
                    visualSize = 42.dp,
                    restingElevation = 4.dp,
                    onClick = {
                        if (eraserActive) onToolSelected(lastDrawingTool) else onToolSelected(DrawingTool.ERASER)
                    }
                )
            }

            if (isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Remaining 26 palette swatches (Purple, Pink + 3 shade rows)
                    val remainingColors = remember {
                        DrawingoPalette.grid.first().drop(6) + DrawingoPalette.grid.drop(1).flatten()
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        remainingColors.forEachIndexed { index, color ->
                            GlossyColorOrb(
                                color = color,
                                selected = color == selectedColor,
                                colorName = ALL_COLOR_NAMES.getOrElse(6 + index) { "Custom" },
                                onClick = { onColorSelected(color) },
                                touchSize = 46.dp
                            )
                        }
                    }

                    // All 9 drawing tools with true-on-white material previews
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            DrawingTool.PEN,
                            DrawingTool.BRUSH,
                            DrawingTool.WATERCOLOR,
                            DrawingTool.CRAYON,
                            DrawingTool.SPRAY,
                            DrawingTool.FILL,
                            DrawingTool.ERASER,
                            DrawingTool.TEXT,
                            DrawingTool.LASSO
                        ).forEach { tool ->
                            val selected = selectedTool == tool
                            val label = toolLabel(tool)
                            val hasMaterialPreview = tool in setOf(
                                DrawingTool.PEN,
                                DrawingTool.BRUSH,
                                DrawingTool.WATERCOLOR,
                                DrawingTool.CRAYON,
                                DrawingTool.SPRAY
                            )
                            Column(
                                modifier = Modifier
                                    .width(76.dp)
                                    .defaultMinSize(minHeight = 64.dp)
                                    .porcelainGloss(
                                        style = if (selected) GlossyStyle.TonalAccent else GlossyStyle.Porcelain,
                                        shape = RoundedCornerShape(16.dp),
                                        restingElevation = if (selected) 5.dp else 3.dp
                                    )
                                    .selectable(
                                        selected = selected,
                                        role = Role.Tab,
                                        onClick = { onToolSelected(tool) }
                                    )
                                    .semantics { contentDescription = "$label tool" }
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (hasMaterialPreview) {
                                    LiveStrokePreview(
                                        tool = tool,
                                        strokeWidth = selectedStrokeWidth,
                                        color = selectedColor,
                                        previewSize = 34.dp
                                    )
                                } else if (tool == DrawingTool.ERASER || tool == DrawingTool.LASSO) {
                                    val resId = if (tool == DrawingTool.ERASER) R.drawable.ic_tool_eraser else R.drawable.ic_tool_lasso
                                    Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(resId),
                                            contentDescription = null,
                                            tint = if (selected) StudioAccentUi else StudioText,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                } else {
                                    Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = toolVectorIcon(tool),
                                            contentDescription = null,
                                            tint = if (selected) StudioAccentUi else StudioText,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) StudioAccentUi else StudioText,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Stroke / Eraser Size Controls + Quick S/M/L Glossy Chips + Custom Color Button
                    if (selectedTool != DrawingTool.LASSO && selectedTool != DrawingTool.FILL) {
                        val eraserSelected = selectedTool == DrawingTool.ERASER
                        val sizeValue = if (eraserSelected) selectedEraserWidth else selectedStrokeWidth
                        val range = if (eraserSelected) 20f..200f else 6f..160f
                        val onSizeChanged: (Float) -> Unit = {
                            if (eraserSelected) onEraserWidthSelected(it) else onStrokeWidthSelected(it)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (eraserSelected) "Eraser size" else "Size",
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioText
                            )
                            Text(
                                text = "${sizeValue.toInt()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioMutedText
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiveStrokePreview(
                                tool = selectedTool,
                                strokeWidth = sizeValue,
                                color = selectedColor,
                                previewSize = 40.dp
                            )
                            Slider(
                                value = sizeValue.coerceIn(range),
                                onValueChange = onSizeChanged,
                                valueRange = range,
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics {
                                        contentDescription = if (eraserSelected) "Eraser size" else "Stroke size"
                                    },
                                colors = SliderDefaults.colors(
                                    thumbColor = StudioAccentUi,
                                    activeTrackColor = StudioAccentUi,
                                    inactiveTrackColor = StudioOutline
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedTool != DrawingTool.LASSO && selectedTool != DrawingTool.FILL) {
                            val eraserSelected = selectedTool == DrawingTool.ERASER
                            val currentSize = if (eraserSelected) selectedEraserWidth else selectedStrokeWidth
                            val presets = if (eraserSelected) {
                                listOf(36f to "S", 96f to "M", 164f to "L")
                            } else {
                                listOf(10f to "S", 28f to "M", 68f to "L")
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                presets.forEach { (value, label) ->
                                    GlossyChip(
                                        label = label,
                                        selected = abs(currentSize - value) < 12f,
                                        onClick = {
                                            if (eraserSelected) onEraserWidthSelected(value) else onStrokeWidthSelected(value)
                                        }
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        GlossyPillButton(
                            text = "Custom color",
                            leadingIcon = Icons.Rounded.Colorize,
                            style = GlossyStyle.Porcelain,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            restingElevation = 4.dp,
                            onClick = { showColorMixer = true }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerHandle(expanded: Boolean, onExpandedChange: (Boolean) -> Unit) {
    var dragDistance by remember { mutableFloatStateOf(0f) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 28.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onExpandedChange(!expanded) }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragDistance += dragAmount
                    },
                    onDragEnd = {
                        if (dragDistance < -24f) onExpandedChange(true)
                        if (dragDistance > 24f) onExpandedChange(false)
                        dragDistance = 0f
                    },
                    onDragCancel = { dragDistance = 0f }
                )
            }
            .semantics {
                contentDescription = if (expanded) "Collapse tools and colors" else "Expand tools and colors"
            }
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(StudioOutline)
        )
    }
}

private fun toolVectorIcon(tool: DrawingTool): ImageVector = when (tool) {
    DrawingTool.PEN -> Icons.Rounded.Edit
    DrawingTool.BRUSH -> Icons.Rounded.Brush
    DrawingTool.WATERCOLOR -> Icons.Rounded.WaterDrop
    DrawingTool.CRAYON -> Icons.Rounded.Draw
    DrawingTool.SPRAY -> Icons.Rounded.Grain
    DrawingTool.FILL -> Icons.Rounded.FormatColorFill
    DrawingTool.ERASER -> Icons.Rounded.AutoFixOff
    DrawingTool.TEXT -> Icons.Rounded.TextFields
    DrawingTool.LASSO -> Icons.Rounded.Gesture
}

private fun toolLabel(tool: DrawingTool): String = when (tool) {
    DrawingTool.PEN -> "Pen"
    DrawingTool.BRUSH -> "Brush"
    DrawingTool.WATERCOLOR -> "Watercolor"
    DrawingTool.CRAYON -> "Crayon"
    DrawingTool.SPRAY -> "Spray"
    DrawingTool.FILL -> "Fill"
    DrawingTool.ERASER -> "Eraser"
    DrawingTool.TEXT -> "Text"
    DrawingTool.LASSO -> "Select"
}

private val ALL_COLOR_NAMES = listOf(
    "Black", "Red", "Orange", "Yellow", "Green", "Blue", "Purple", "Pink",
    "Charcoal", "Deep crimson", "Deep burnt orange", "Amber", "Forest green", "Midnight navy", "Deep purple", "Electric rose",
    "Slate grey", "Coral", "Tangerine", "Sunshine gold", "Lime green", "Sky blue", "Plum", "Fuchsia",
    "White", "Blush pink", "Soft peach", "Lemon pastel", "Mint green", "Periwinkle", "Soft lavender", "Rose pink"
)
