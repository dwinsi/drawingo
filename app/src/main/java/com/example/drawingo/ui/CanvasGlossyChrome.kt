package com.example.drawingo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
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
import androidx.core.graphics.ColorUtils
import com.example.drawingo.R
import com.example.drawingo.designsystem.components.glossy.GlossyChip
import com.example.drawingo.designsystem.components.glossy.GlossyColorOrb
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossySlider
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.designsystem.components.glossy.porcelainGloss
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawingoPalette
import com.example.drawingo.model.DrawnStroke
import com.example.drawingo.model.SymmetryMode
import com.example.drawingo.theme.AtelierSelectionBlue
import com.example.drawingo.theme.LocalReducedMotion
import com.example.drawingo.theme.StudioAccent
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import com.example.drawingo.ui.components.PhysicalToolIllustration
import com.example.drawingo.ui.components.RainbowColorPickerOrb
import com.example.drawingo.util.CrayonRenderer
import com.example.drawingo.util.SprayRenderer
import com.example.drawingo.util.WatercolorRenderer
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/**
 * Atelier Liquid Ceramic Top HUD:
 * Two sculpted floating ceramic capsules ([Gallery | Undo | Redo] and [Layers | Animate | Studio])
 * plus a smart center micro-pill that shows Zoom % · Reset when zoomed/panned,
 * or briefly whispers "Saving…" / "Saved" before fading into gallery calm.
 */
@Composable
internal fun GlossyCanvasTopHud(
    canUndo: Boolean,
    canRedo: Boolean,
    isAnimationDockVisible: Boolean,
    symmetryMode: SymmetryMode,
    canvasScale: Float,
    canvasOffsetX: Float,
    canvasOffsetY: Float,
    saveStatus: DrawingViewModel.ProjectSaveStatus,
    hasActiveProject: Boolean,
    onGalleryClick: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onResetZoom: () -> Unit,
    onLayersClick: () -> Unit,
    onToggleAnimationDock: () -> Unit,
    onOpenStudioMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val isZoomedOrPanned = abs(canvasScale - 1f) > 0.02f || abs(canvasOffsetX) > 4f || abs(canvasOffsetY) > 4f

    // Auto-fade "Saved" after 2 seconds so pure white stillness stays uninterrupted
    var showTransientSaved by remember { mutableStateOf(false) }
    LaunchedEffect(saveStatus, hasActiveProject) {
        if (saveStatus == DrawingViewModel.ProjectSaveStatus.SAVED && hasActiveProject) {
            showTransientSaved = true
            delay(2000L)
            showTransientSaved = false
        } else {
            showTransientSaved = false
        }
    }

    val showSavePill = !isZoomedOrPanned && (
        saveStatus == DrawingViewModel.ProjectSaveStatus.SAVING ||
            saveStatus == DrawingViewModel.ProjectSaveStatus.FAILED ||
            showTransientSaved
        )

    Box(modifier = modifier.fillMaxWidth()) {
        // Left Sculpted Ceramic Capsule: Gallery | Undo | Redo
        GlossyDockSurface(
            modifier = Modifier.align(Alignment.CenterStart),
            shape = CircleShape,
            elevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CapsuleHudIconButton(
                    icon = Icons.Rounded.GridView,
                    contentDescription = stringResource(R.string.canvas_action_gallery),
                    onClick = onGalleryClick
                )
                CapsuleDivider()
                CapsuleHudIconButton(
                    icon = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = stringResource(R.string.canvas_action_undo),
                    enabled = canUndo,
                    onClick = onUndo
                )
                CapsuleHudIconButton(
                    icon = Icons.AutoMirrored.Rounded.Redo,
                    contentDescription = stringResource(R.string.canvas_action_redo),
                    enabled = canRedo,
                    onClick = onRedo
                )
            }
        }

        // Center Smart Micro-Pill: Zoom Reset (when panned/zoomed) OR Transient Save Status
        AnimatedVisibility(
            visible = isZoomedOrPanned,
            enter = fadeIn(tween(if (reducedMotion) 0 else 150)),
            exit = fadeOut(tween(if (reducedMotion) 0 else 150)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 36.dp)
                    .porcelainGloss(
                        style = GlossyStyle.Porcelain,
                        shape = CircleShape,
                        restingElevation = 6.dp
                    )
                    .clickable(onClick = onResetZoom)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .semantics { contentDescription = "Reset zoom from ${(canvasScale * 100f).roundToInt()} percent" },
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    tint = StudioText,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${(canvasScale * 100f).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = StudioText,
                    maxLines = 1
                )
            }
        }

        AnimatedVisibility(
            visible = showSavePill,
            enter = fadeIn(tween(if (reducedMotion) 0 else 160)),
            exit = fadeOut(tween(if (reducedMotion) 0 else 280)),
            modifier = Modifier.align(Alignment.Center)
        ) {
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
                        modifier = Modifier.size(13.dp)
                    )
                    DrawingViewModel.ProjectSaveStatus.FAILED -> Icon(
                        Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(13.dp)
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

        // Right Sculpted Ceramic Capsule: Layers | Animate | Studio Sheet
        GlossyDockSurface(
            modifier = Modifier.align(Alignment.CenterEnd),
            shape = CircleShape,
            elevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CapsuleHudIconButton(
                    icon = Icons.Rounded.Layers,
                    contentDescription = stringResource(R.string.canvas_action_layers),
                    onClick = onLayersClick
                )
                CapsuleHudIconButton(
                    icon = Icons.Rounded.Animation,
                    contentDescription = stringResource(R.string.canvas_action_animate),
                    selected = isAnimationDockVisible,
                    onClick = onToggleAnimationDock
                )
                CapsuleDivider()
                CapsuleHudIconButton(
                    icon = Icons.Rounded.MoreHoriz,
                    contentDescription = stringResource(R.string.canvas_action_more),
                    badgeVisible = symmetryMode != SymmetryMode.NONE,
                    onClick = onOpenStudioMenu
                )
            }
        }
    }
}

@Composable
private fun CapsuleDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 1.dp)
            .width(1.dp)
            .height(20.dp)
            .background(StudioOutline.copy(alpha = 0.7f))
    )
}

@Composable
private fun CapsuleHudIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    selected: Boolean = false,
    badgeVisible: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .then(
                if (selected) {
                    Modifier.porcelainGloss(
                        style = GlossyStyle.PrimaryJewel,
                        shape = CircleShape,
                        restingElevation = 3.dp
                    )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = when {
                selected -> MaterialTheme.colorScheme.onPrimary
                enabled -> StudioText
                else -> StudioMutedText.copy(alpha = 0.38f)
            },
            modifier = Modifier.size(20.dp)
        )
        if (badgeVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 9.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(AtelierSelectionBlue)
            )
        }
    }
}

/**
 * Floating live brush-size diameter preview hovered cleanly above the dock while scrubbing size.
 */
@Composable
internal fun LiveBrushSizeBubble(
    tool: DrawingTool,
    strokeWidth: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val isEraser = tool == DrawingTool.ERASER
    val displayDiameter = (strokeWidth * 0.55f).coerceIn(10f, 64f)
    val luminance = remember(color) { ColorUtils.calculateLuminance(color.toArgb()) }

    GlossyDockSurface(
        modifier = modifier,
        shape = CircleShape,
        elevation = 10.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(48.dp)) {
                    val radius = (displayDiameter.dp.toPx() / 2f).coerceAtMost(size.minDimension * 0.48f)
                    if (isEraser) {
                        drawCircle(color = Color(0xFFFFB5C5).copy(alpha = 0.35f), radius = radius)
                        drawCircle(color = Color(0xFFF47D99), radius = radius, style = Stroke(width = 1.5.dp.toPx()))
                    } else {
                        drawCircle(color = color.copy(alpha = if (tool == DrawingTool.WATERCOLOR) 0.7f else 1f), radius = radius)
                        if (luminance > 0.82) {
                            drawCircle(color = Color(0xFFB5C0D4), radius = radius, style = Stroke(width = 1.2.dp.toPx()))
                        }
                    }
                }
            }
            Column {
                Text(
                    text = if (isEraser) "Eraser" else toolLabel(tool),
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioText
                )
                Text(
                    text = "${strokeWidth.toInt()} px",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioMutedText
                )
            }
        }
    }
}

/**
 * Atelier Liquid Ceramic 2-State Floating Tool Island:
 * - Collapsed: Physical Active Tool well + 6 Luminous 3D Color Orbs + Physical Eraser toggle
 * - Expanded: 9 Lifting Physical Art Tools + Hue-Organized Swatches with Rainbow HSV Orb + GlossySlider & S/M/L presets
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
    onSizeScrubbingChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showColorMixer by remember { mutableStateOf(false) }
    var lastDrawingTool by remember { mutableStateOf(DrawingTool.PEN) }
    val reducedMotion = LocalReducedMotion.current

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
        shape = RoundedCornerShape(30.dp),
        elevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DrawerHandle(isExpanded, onExpandedChange)

            // Always-visible sleek Atelier bar: Active Physical Tool + 6 Core Marble Colors + Physical Eraser
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val activeLabel = toolLabel(selectedTool)
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .porcelainGloss(
                            style = if (isExpanded) GlossyStyle.TonalAccent else GlossyStyle.Porcelain,
                            shape = CircleShape,
                            restingElevation = 5.dp
                        )
                        .clickable { onExpandedChange(!isExpanded) }
                        .semantics { contentDescription = "$activeLabel selected. Tap to open tools." },
                    contentAlignment = Alignment.Center
                ) {
                    PhysicalToolIllustration(
                        tool = selectedTool,
                        activeColor = selectedColor,
                        size = 30.dp
                    )
                }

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
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .porcelainGloss(
                            style = if (eraserActive) GlossyStyle.TonalAccent else GlossyStyle.Porcelain,
                            shape = CircleShape,
                            restingElevation = 5.dp
                        )
                        .clickable {
                            if (eraserActive) onToolSelected(lastDrawingTool) else onToolSelected(DrawingTool.ERASER)
                        }
                        .semantics {
                            contentDescription = if (eraserActive) {
                                "Switch back to ${toolLabel(lastDrawingTool)}"
                            } else {
                                "Eraser tool"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    PhysicalToolIllustration(
                        tool = DrawingTool.ERASER,
                        activeColor = selectedColor,
                        size = 28.dp
                    )
                }
            }

            if (isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Rainbow HSV Picker Orb + Remaining curated hue swatches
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
                        RainbowColorPickerOrb(
                            contentDescription = "Open custom color picker",
                            onClick = { showColorMixer = true },
                            orbSize = 32.dp
                        )
                        remainingColors.forEachIndexed { index, color ->
                            GlossyColorOrb(
                                color = color,
                                selected = color == selectedColor,
                                colorName = ALL_COLOR_NAMES.getOrElse(6 + index) { "Custom" },
                                onClick = { onColorSelected(color) },
                                touchSize = 44.dp
                            )
                        }
                    }

                    // 9 Sculpted Physical Art Tools — selected tool physically lifts upward out of the tray
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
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
                            val liftOffset by animateDpAsState(
                                targetValue = if (selected && !reducedMotion) (-5).dp else 0.dp,
                                animationSpec = spring(dampingRatio = 0.68f, stiffness = 620f),
                                label = "toolLift"
                            )

                            Column(
                                modifier = Modifier
                                    .offset(y = liftOffset)
                                    .width(74.dp)
                                    .defaultMinSize(minHeight = 68.dp)
                                    .porcelainGloss(
                                        style = if (selected) GlossyStyle.TonalAccent else GlossyStyle.Porcelain,
                                        shape = RoundedCornerShape(18.dp),
                                        restingElevation = if (selected) 7.dp else 3.dp
                                    )
                                    .then(
                                        if (selected) {
                                            Modifier.border(
                                                width = 1.5.dp,
                                                color = StudioAccentUi.copy(alpha = 0.65f),
                                                shape = RoundedCornerShape(18.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .selectable(
                                        selected = selected,
                                        role = Role.Tab,
                                        onClick = { onToolSelected(tool) }
                                    )
                                    .semantics { contentDescription = "$label tool" }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PhysicalToolIllustration(
                                    tool = tool,
                                    activeColor = selectedColor,
                                    size = 34.dp
                                )
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) StudioText else StudioMutedText,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Bespoke GlossySlider for Stroke / Eraser Size + compact S/M/L ceramic presets
                    if (selectedTool != DrawingTool.LASSO && selectedTool != DrawingTool.FILL) {
                        val eraserSelected = selectedTool == DrawingTool.ERASER
                        val sizeValue = if (eraserSelected) selectedEraserWidth else selectedStrokeWidth
                        val range = if (eraserSelected) 20f..200f else 6f..160f
                        val presets = if (eraserSelected) {
                            listOf(36f to "S", 96f to "M", 164f to "L")
                        } else {
                            listOf(10f to "S", 28f to "M", 68f to "L")
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiveStrokePreview(
                                tool = selectedTool,
                                strokeWidth = sizeValue,
                                color = selectedColor,
                                previewSize = 36.dp
                            )
                            GlossySlider(
                                value = sizeValue.coerceIn(range),
                                onValueChange = {
                                    if (eraserSelected) onEraserWidthSelected(it) else onStrokeWidthSelected(it)
                                },
                                valueRange = range,
                                activeColor = if (eraserSelected) StudioAccentUi else selectedColor,
                                onDragActiveChange = onSizeScrubbingChange,
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics {
                                        contentDescription = if (eraserSelected) "Eraser size" else "Stroke size"
                                    }
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                presets.forEach { (value, label) ->
                                    GlossyChip(
                                        label = label,
                                        selected = abs(sizeValue - value) < 12f,
                                        onClick = {
                                            if (eraserSelected) onEraserWidthSelected(value) else onStrokeWidthSelected(value)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Miniature true-on-white material preview thumbnail showing real stroke texture beside the size slider.
 */
@Composable
internal fun LiveStrokePreview(
    tool: DrawingTool,
    strokeWidth: Float,
    color: Color,
    modifier: Modifier = Modifier,
    previewSize: Dp = 44.dp
) {
    Canvas(
        modifier = modifier
            .size(previewSize)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, StudioOutline, RoundedCornerShape(12.dp))
    ) {
        val points = listOf(
            Offset(size.width * 0.14f, size.height * 0.62f),
            Offset(size.width * 0.34f, size.height * 0.34f),
            Offset(size.width * 0.54f, size.height * 0.64f),
            Offset(size.width * 0.74f, size.height * 0.36f),
            Offset(size.width * 0.88f, size.height * 0.52f)
        )
        val sampleWidth = strokeWidth.coerceIn(2.dp.toPx(), 10.dp.toPx())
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
            DrawingTool.ERASER -> {
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(path, Color(0xFFF47D99).copy(alpha = 0.65f), style = Stroke(sampleWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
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
                    (sampleWidth * 1.4f).coerceAtMost(size.minDimension * 0.24f)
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
private fun DrawerHandle(expanded: Boolean, onExpandedChange: (Boolean) -> Unit) {
    var dragDistance by remember { mutableFloatStateOf(0f) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 24.dp)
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
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(StudioOutline)
        )
    }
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
