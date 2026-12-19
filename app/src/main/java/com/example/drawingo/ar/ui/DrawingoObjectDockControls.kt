package com.example.drawingo.ar.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.drawingo.designsystem.components.glossy.GlossyChip
import com.example.drawingo.designsystem.components.glossy.GlossyColorOrb
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossySegmentItem
import com.example.drawingo.designsystem.components.glossy.GlossySegmentedControl
import com.example.drawingo.designsystem.components.glossy.GlossySlider
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.designsystem.components.glossy.porcelainGloss
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioText
import kotlin.math.roundToInt

private data class CutoutMotionOption(
    val id: String,
    val label: String,
    val icon: ImageVector
)

private val AR_DOODLE_COLORS = listOf(
    Color(0xFFFFFFFF) to "White",
    Color(0xFFFFD600) to "Yellow",
    Color(0xFF38BDF8) to "Sky blue",
    Color(0xFFFF2A7A) to "Pink",
    Color(0xFF22C55E) to "Green",
    Color(0xFF11141C) to "Black"
)

/**
 * Legacy simple motion-only dock preserved for preview kit showcase.
 */
@Composable
fun DrawingoObjectDockControls(
    selectedMotion: String,
    onMotionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val motionOptions = listOf(
        CutoutMotionOption("NONE", "Off", Icons.Rounded.Block),
        CutoutMotionOption("BOUNCE", "Bounce", Icons.Rounded.SportsBasketball),
        CutoutMotionOption("SWIM", "Swim", Icons.Rounded.Waves),
        CutoutMotionOption("TWIRL", "Twirl", Icons.Rounded.Sync),
        CutoutMotionOption("FLOAT", "Float", Icons.Rounded.Air)
    )

    GlossyDockSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        shape = RoundedCornerShape(28.dp),
        elevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            motionOptions.forEach { option ->
                val isSelected = option.id == selectedMotion
                GlossyChip(
                    label = option.label,
                    leadingIcon = option.icon,
                    selected = isSelected,
                    selectedStyle = GlossyStyle.PrimaryJewel,
                    unselectedStyle = GlossyStyle.Porcelain,
                    onClick = { onMotionSelected(option.id) }
                )
            }
        }
    }
}

/**
 * Full Atelier Liquid Ceramic AR Camera Studio Dock:
 * - Floating shutter bar (Arrange/Doodle mode toggle + sculpted porcelain Shutter + Blend Light / Expand controls)
 * - Expandable 3-tab control card: Transform (Zoom, Rotate, Flip, Duplicate, Reset, Delete),
 *   Look (Natural / Vinyl Die-Cut / Glow / Ghost + 3D Ground Shadow + Opacity),
 *   and Motion (Off / Bounce / Swim / Twirl / Float) or AR Doodle palette.
 */
@Composable
fun ArCameraStudioDock(
    activeSticker: ArPlacedSticker?,
    stickerCount: Int,
    stageMode: ArStageMode,
    doodleColor: Color,
    hasDoodles: Boolean,
    isHarmonized: Boolean,
    isCapturing: Boolean,
    initialExpanded: Boolean = true,
    onCaptureClick: () -> Unit,
    onStageModeChange: (ArStageMode) -> Unit,
    onToggleHarmonize: () -> Unit,
    onScaleChange: (Float) -> Unit,
    onRotationChange: (Float) -> Unit,
    onToggleFlip: () -> Unit,
    onResetTransform: () -> Unit,
    onDuplicateSticker: () -> Unit,
    onDeleteSticker: () -> Unit,
    onStyleSelected: (ArStickerStyle) -> Unit,
    onToggleShadow: () -> Unit,
    onAlphaChange: (Float) -> Unit,
    onMotionSelected: (String) -> Unit,
    onDoodleColorSelected: (Color) -> Unit,
    onUndoDoodle: () -> Unit,
    onClearDoodles: () -> Unit,
    modifier: Modifier = Modifier
) {
    var controlsExpanded by remember { mutableStateOf(initialExpanded) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Transform, 1 = Look, 2 = Motion

    val motionOptions = remember {
        listOf(
            CutoutMotionOption("NONE", "Off", Icons.Rounded.Block),
            CutoutMotionOption("BOUNCE", "Bounce", Icons.Rounded.SportsBasketball),
            CutoutMotionOption("SWIM", "Swim", Icons.Rounded.Waves),
            CutoutMotionOption("TWIRL", "Twirl", Icons.Rounded.Sync),
            CutoutMotionOption("FLOAT", "Float", Icons.Rounded.Air)
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .animateContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Floating Camera Shutter & Primary Mode Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Arrange <-> Doodle toggle
            GlossyPillButton(
                text = if (stageMode == ArStageMode.ARRANGE) "Doodle" else "Move",
                leadingIcon = if (stageMode == ArStageMode.ARRANGE) Icons.Rounded.Brush else Icons.Rounded.OpenWith,
                style = if (stageMode == ArStageMode.DOODLE) GlossyStyle.PrimaryJewel else GlossyStyle.FrostedCamera,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                onClick = {
                    val next = if (stageMode == ArStageMode.ARRANGE) ArStageMode.DOODLE else ArStageMode.ARRANGE
                    onStageModeChange(next)
                    if (next == ArStageMode.DOODLE) controlsExpanded = true
                }
            )

            // Center: Sculpted Liquid Ceramic Camera Shutter Button
            ArShutterButton(
                enabled = !isCapturing,
                onClick = onCaptureClick
            )

            // Right: Blend Light + Expand/Collapse Inspector
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlossyIconButton(
                    contentDescription = if (isHarmonized) "Disable ambient light match" else "Match ambient light",
                    icon = Icons.Rounded.WbSunny,
                    style = if (isHarmonized) GlossyStyle.TonalAccent else GlossyStyle.FrostedCamera,
                    visualSize = 42.dp,
                    onClick = onToggleHarmonize
                )
                GlossyIconButton(
                    contentDescription = if (controlsExpanded) "Hide sticker controls" else "Show sticker controls",
                    icon = if (controlsExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                    style = GlossyStyle.FrostedCamera,
                    visualSize = 42.dp,
                    onClick = { controlsExpanded = !controlsExpanded }
                )
            }
        }

        // 2. Collapsible Atelier Liquid Ceramic Inspector Dock
        AnimatedVisibility(visible = controlsExpanded) {
            GlossyDockSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                elevation = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (stageMode == ArStageMode.DOODLE) {
                        // AR Doodle Palette Mode
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AR Doodle Ink",
                                style = MaterialTheme.typography.titleSmall,
                                color = StudioText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GlossyChip(
                                    label = "Undo",
                                    leadingIcon = Icons.AutoMirrored.Rounded.Undo,
                                    selected = false,
                                    enabled = hasDoodles,
                                    onClick = onUndoDoodle
                                )
                                GlossyChip(
                                    label = "Clear",
                                    leadingIcon = Icons.Rounded.DeleteOutline,
                                    selected = false,
                                    enabled = hasDoodles,
                                    onClick = onClearDoodles
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AR_DOODLE_COLORS.forEach { (color, name) ->
                                GlossyColorOrb(
                                    color = color,
                                    selected = color == doodleColor,
                                    colorName = name,
                                    onClick = { onDoodleColorSelected(color) },
                                    touchSize = 46.dp
                                )
                            }
                        }
                    } else {
                        // AR Sticker Controls (Transform | Look | Motion)
                        GlossySegmentedControl(
                            items = listOf(
                                GlossySegmentItem("Transform", Icons.Rounded.Tune),
                                GlossySegmentItem("Look", Icons.Rounded.AutoAwesome),
                                GlossySegmentItem("Motion", Icons.Rounded.Waves)
                            ),
                            selectedIndex = selectedTab,
                            onSelected = { selectedTab = it },
                            modifier = Modifier.fillMaxWidth()
                        )

                        val sticker = activeSticker
                        when (selectedTab) {
                            0 -> if (sticker != null) {
                                // Quick Transform Actions Strip (Flip, -15°, +15°, Duplicate, Reset, Delete)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlossyChip(
                                        label = "Flip",
                                        leadingIcon = Icons.Rounded.Flip,
                                        selected = sticker.flipHorizontal,
                                        onClick = onToggleFlip
                                    )
                                    GlossyChip(
                                        label = "-15°",
                                        leadingIcon = Icons.AutoMirrored.Rounded.RotateLeft,
                                        selected = false,
                                        onClick = { onRotationChange(sticker.rotationDegrees - 15f) }
                                    )
                                    GlossyChip(
                                        label = "+15°",
                                        leadingIcon = Icons.AutoMirrored.Rounded.RotateRight,
                                        selected = false,
                                        onClick = { onRotationChange(sticker.rotationDegrees + 15f) }
                                    )
                                    GlossyChip(
                                        label = "Duplicate",
                                        leadingIcon = Icons.Rounded.ContentCopy,
                                        selected = false,
                                        onClick = onDuplicateSticker
                                    )
                                    GlossyChip(
                                        label = "Reset",
                                        leadingIcon = Icons.Rounded.RestartAlt,
                                        selected = false,
                                        onClick = onResetTransform
                                    )
                                    if (stickerCount > 1) {
                                        GlossyChip(
                                            label = "Remove",
                                            leadingIcon = Icons.Rounded.DeleteOutline,
                                            selected = false,
                                            onClick = onDeleteSticker
                                        )
                                    }
                                }

                                // Precision Zoom Slider
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Zoom",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StudioText,
                                        modifier = Modifier.width(46.dp)
                                    )
                                    GlossySlider(
                                        value = sticker.scale,
                                        onValueChange = onScaleChange,
                                        valueRange = 0.25f..3.5f,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${(sticker.scale * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StudioMutedText,
                                        modifier = Modifier.width(40.dp)
                                    )
                                }

                                // Precision Rotation Slider
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Rotate",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StudioText,
                                        modifier = Modifier.width(46.dp)
                                    )
                                    GlossySlider(
                                        value = sticker.rotationDegrees,
                                        onValueChange = onRotationChange,
                                        valueRange = -180f..180f,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${sticker.rotationDegrees.roundToInt()}°",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StudioMutedText,
                                        modifier = Modifier.width(40.dp)
                                    )
                                }
                            }

                            1 -> if (sticker != null) {
                                // Die-Cut Vinyl, Glow, Ghost, Natural Styles + 3D Shadow + Opacity
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ArStickerStyle.entries.forEach { style ->
                                        GlossyChip(
                                            label = style.label,
                                            selected = sticker.style == style,
                                            selectedStyle = GlossyStyle.PrimaryJewel,
                                            unselectedStyle = GlossyStyle.Porcelain,
                                            onClick = { onStyleSelected(style) }
                                        )
                                    }
                                    GlossyChip(
                                        label = if (sticker.shadowEnabled) "Shadow: On" else "Shadow: Off",
                                        selected = sticker.shadowEnabled,
                                        onClick = onToggleShadow
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Blend",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StudioText,
                                        modifier = Modifier.width(46.dp)
                                    )
                                    GlossySlider(
                                        value = sticker.alpha,
                                        onValueChange = onAlphaChange,
                                        valueRange = 0.25f..1.0f,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${(sticker.alpha * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StudioMutedText,
                                        modifier = Modifier.width(40.dp)
                                    )
                                }
                            }

                            2 -> if (sticker != null) {
                                // Per-Sticker Spatial Motion Chips
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    motionOptions.forEach { option ->
                                        val isSelected = option.id == sticker.motion
                                        GlossyChip(
                                            label = option.label,
                                            leadingIcon = option.icon,
                                            selected = isSelected,
                                            selectedStyle = GlossyStyle.PrimaryJewel,
                                            unselectedStyle = GlossyStyle.Porcelain,
                                            onClick = { onMotionSelected(option.id) }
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
}

/**
 * Tactile Liquid Ceramic camera shutter button with translucent halo ring and spring compression.
 */
@Composable
fun ArShutterButton(
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .size(68.dp)
            .shadow(
                elevation = if (pressed) 4.dp else 10.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = 0.45f)
            )
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.28f))
            .border(2.5.dp, Color.White, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .semantics { contentDescription = "Capture AR sticker photo" }
            .padding(5.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (pressed) 50.dp else 54.dp)
                .porcelainGloss(
                    style = GlossyStyle.Porcelain,
                    shape = CircleShape,
                    pressed = pressed,
                    enabled = enabled,
                    restingElevation = 4.dp
                )
        )
    }
}
