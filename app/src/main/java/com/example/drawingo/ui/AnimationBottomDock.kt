package com.example.drawingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Looks
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drawingo.R
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossySegmentItem
import com.example.drawingo.designsystem.components.glossy.GlossySegmentedControl
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.designsystem.components.glossy.porcelainGloss
import com.example.drawingo.theme.LocalReducedMotion
import com.example.drawingo.theme.StudioAccentSoft
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import com.example.drawingo.ui.DrawingViewModel.QuickMagicPreset
import kotlin.math.roundToInt

@Composable
fun AnimationBottomDock(
    selectedTab: Int = 0,
    onTabSelected: (Int) -> Unit = {},
    currentFrameIndex: Int,
    frameCount: Int,
    isPlaying: Boolean,
    playbackFps: Int,
    onionSkinEnabled: Boolean,
    activePresets: Set<QuickMagicPreset>,
    canReplay: Boolean,
    isReplayPlaying: Boolean,
    replayProgress: Float,
    onFrameSelect: (Int) -> Unit,
    onAddFrame: () -> Unit,
    onDuplicateFrame: () -> Unit,
    onDeleteFrame: (Int) -> Unit,
    onTogglePlayback: () -> Unit,
    onPlaybackFpsChange: (Int) -> Unit,
    onToggleOnionSkin: () -> Unit,
    onTogglePreset: (QuickMagicPreset) -> Unit,
    onClearPresets: () -> Unit,
    onToggleReplay: () -> Unit,
    onReplaySeek: (Float) -> Unit,
    onResetReplay: () -> Unit,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var currentTab by remember(selectedTab) { mutableIntStateOf(selectedTab) }
    val segments = listOf(
        GlossySegmentItem(stringResource(R.string.anim_tab_flipbook), Icons.Rounded.Slideshow),
        GlossySegmentItem(stringResource(R.string.anim_tab_replay), Icons.Rounded.SlowMotionVideo),
        GlossySegmentItem(stringResource(R.string.anim_tab_motion), Icons.Rounded.AutoAwesome)
    )

    GlossyDockSurface(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlossySegmentedControl(
                    items = segments,
                    selectedIndex = currentTab,
                    onSelected = {
                        currentTab = it
                        onTabSelected(it)
                    },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                GlossyIconButton(
                    contentDescription = "Close animation dock",
                    icon = Icons.Rounded.Close,
                    visualSize = 40.dp,
                    iconSize = 20.dp,
                    restingElevation = 4.dp,
                    onClick = onClose
                )
            }

            when (currentTab) {
                0 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlossyIconButton(
                            contentDescription = if (isPlaying) "Pause flipbook" else "Play flipbook",
                            icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            style = GlossyStyle.PrimaryJewel,
                            visualSize = 46.dp,
                            iconSize = 24.dp,
                            onClick = onTogglePlayback
                        )

                        GlossyIconButton(
                            contentDescription = if (onionSkinEnabled) "Turn onion skin off" else "Turn onion skin on",
                            icon = Icons.Rounded.FilterNone,
                            selected = onionSkinEnabled,
                            visualSize = 42.dp,
                            iconSize = 20.dp,
                            restingElevation = 4.dp,
                            onClick = onToggleOnionSkin
                        )

                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(frameCount) { index ->
                                val isSelected = index == currentFrameIndex
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isSelected) StudioAccentSoft else StudioSurface)
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) StudioAccentUi else StudioOutline,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .selectable(
                                            selected = isSelected,
                                            role = Role.Tab,
                                            onClick = { onFrameSelect(index) }
                                        )
                                        .semantics { contentDescription = "Frame ${index + 1} of $frameCount" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) StudioAccentUi else StudioText
                                    )
                                }
                            }

                            item {
                                GlossyIconButton(
                                    contentDescription = "Add frame",
                                    icon = Icons.Rounded.Add,
                                    visualSize = 42.dp,
                                    restingElevation = 3.dp,
                                    onClick = onAddFrame
                                )
                            }

                            item {
                                GlossyIconButton(
                                    contentDescription = "Duplicate current frame",
                                    icon = Icons.Rounded.ContentCopy,
                                    visualSize = 42.dp,
                                    iconSize = 18.dp,
                                    restingElevation = 3.dp,
                                    onClick = onDuplicateFrame
                                )
                            }

                            item {
                                GlossyIconButton(
                                    contentDescription = "Delete current frame",
                                    icon = Icons.Rounded.DeleteOutline,
                                    enabled = frameCount > 1,
                                    visualSize = 42.dp,
                                    iconSize = 20.dp,
                                    restingElevation = 3.dp,
                                    onClick = { onDeleteFrame(currentFrameIndex) }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.anim_speed_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioText
                        )
                        Slider(
                            value = playbackFps.toFloat(),
                            onValueChange = { onPlaybackFpsChange(it.roundToInt()) },
                            valueRange = 1f..24f,
                            steps = 22,
                            enabled = frameCount > 1,
                            colors = SliderDefaults.colors(
                                thumbColor = StudioAccentUi,
                                activeTrackColor = StudioAccentUi,
                                inactiveTrackColor = StudioOutline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .semantics { contentDescription = "Flipbook speed, $playbackFps frames per second" }
                        )
                        Text(
                            text = stringResource(R.string.anim_speed_fps, playbackFps),
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioMutedText
                        )
                    }
                }

                1 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlossyIconButton(
                            contentDescription = when {
                                !canReplay -> "Draw a few strokes to replay"
                                isReplayPlaying -> "Pause stroke replay"
                                else -> "Play stroke replay"
                            },
                            icon = if (isReplayPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            enabled = canReplay,
                            style = GlossyStyle.PrimaryJewel,
                            visualSize = 46.dp,
                            iconSize = 24.dp,
                            onClick = onToggleReplay
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (canReplay) {
                                    stringResource(R.string.anim_replay_title)
                                } else {
                                    stringResource(R.string.anim_replay_empty)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioText
                            )
                            Slider(
                                value = replayProgress,
                                onValueChange = onReplaySeek,
                                valueRange = 0f..1f,
                                enabled = canReplay,
                                colors = SliderDefaults.colors(
                                    thumbColor = StudioAccentUi,
                                    activeTrackColor = StudioAccentUi,
                                    inactiveTrackColor = StudioOutline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { contentDescription = "Stroke replay progress" }
                            )
                        }
                        GlossyIconButton(
                            contentDescription = "Restart stroke replay",
                            icon = Icons.Rounded.Replay,
                            visualSize = 42.dp,
                            restingElevation = 3.dp,
                            onClick = onResetReplay
                        )
                    }
                }

                2 -> {
                    val reducedMotion = LocalReducedMotion.current
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (reducedMotion) {
                            Text(
                                text = "Reduced motion is on — continuous effects are paused.",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioMutedText
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PresetButton(
                                label = stringResource(R.string.anim_motion_off),
                                icon = Icons.Rounded.Block,
                                selected = activePresets.isEmpty(),
                                onClick = onClearPresets
                            )
                            QuickMagicPreset.entries.forEach { preset ->
                                PresetButton(
                                    label = preset.shortLabel,
                                    icon = preset.icon,
                                    selected = activePresets.contains(preset),
                                    onClick = { onTogglePreset(preset) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .selectable(
                selected = selected,
                role = Role.Checkbox,
                onClick = onClick
            )
            .semantics { contentDescription = "$label motion" }
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .porcelainGloss(
                    style = if (selected) GlossyStyle.PrimaryJewel else GlossyStyle.Porcelain,
                    shape = CircleShape,
                    restingElevation = if (selected) 7.dp else 4.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) androidx.compose.ui.graphics.Color.White else StudioText,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) StudioAccentUi else StudioText,
            fontSize = 11.sp
        )
    }
}

private val QuickMagicPreset.shortLabel: String
    get() = when (this) {
        QuickMagicPreset.DANCING -> "Dance"
        QuickMagicPreset.SWIMMING -> "Swim"
        QuickMagicPreset.SPARKLE -> "Sparkle"
        QuickMagicPreset.TWIRL -> "Twirl"
        QuickMagicPreset.BOUNCE -> "Bounce"
        QuickMagicPreset.RAINBOW -> "Rainbow"
    }

private val QuickMagicPreset.icon: ImageVector
    get() = when (this) {
        QuickMagicPreset.DANCING -> Icons.Rounded.MusicNote
        QuickMagicPreset.SWIMMING -> Icons.Rounded.Waves
        QuickMagicPreset.SPARKLE -> Icons.Rounded.AutoAwesome
        QuickMagicPreset.TWIRL -> Icons.Rounded.Sync
        QuickMagicPreset.BOUNCE -> Icons.Rounded.SportsBasketball
        QuickMagicPreset.RAINBOW -> Icons.Rounded.Looks
    }
