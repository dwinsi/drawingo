package com.example.drawingo.designsystem.components.glossy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.example.drawingo.theme.LocalDrawingoDarkTheme
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioOutline

@Composable
fun GlossyPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GlossyStyle = GlossyStyle.PrimaryJewel,
    leadingIcon: ImageVector? = null,
    leadingPainter: Painter? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    restingElevation: Dp = 7.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val darkTheme = LocalDrawingoDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val tokens = remember(style, darkTheme) { glossyTokensFor(style, darkTheme) }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .porcelainGloss(
                style = style,
                shape = CircleShape,
                pressed = pressed,
                enabled = enabled,
                restingElevation = restingElevation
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
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = tokens.contentColor,
                    modifier = Modifier.size(18.dp)
                )
            } else if (leadingPainter != null) {
                Icon(
                    painter = leadingPainter,
                    contentDescription = null,
                    tint = tokens.contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = tokens.contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GlossyIconButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    painter: Painter? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    style: GlossyStyle? = null,
    visualSize: Dp = 42.dp,
    iconSize: Dp = 20.dp,
    restingElevation: Dp = 6.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val darkTheme = LocalDrawingoDarkTheme.current
    val haptic = LocalHapticFeedback.current
    val effectiveStyle = style ?: if (selected) GlossyStyle.TonalAccent else GlossyStyle.Porcelain
    val tokens = remember(effectiveStyle, darkTheme) { glossyTokensFor(effectiveStyle, darkTheme) }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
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
        Box(
            modifier = Modifier
                .size(visualSize)
                .porcelainGloss(
                    style = effectiveStyle,
                    shape = CircleShape,
                    pressed = pressed,
                    enabled = enabled,
                    restingElevation = restingElevation
                ),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tokens.contentColor,
                    modifier = Modifier.size(iconSize)
                )
            } else if (painter != null) {
                Icon(
                    painter = painter,
                    contentDescription = null,
                    tint = tokens.contentColor,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

@Composable
fun GlossyChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    selectedStyle: GlossyStyle = GlossyStyle.TonalAccent,
    unselectedStyle: GlossyStyle = GlossyStyle.Porcelain
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val darkTheme = LocalDrawingoDarkTheme.current
    val style = if (selected) selectedStyle else unselectedStyle
    val tokens = remember(style, darkTheme) { glossyTokensFor(style, darkTheme) }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .selectable(
                selected = selected,
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .porcelainGloss(
                    style = style,
                    shape = CircleShape,
                    pressed = pressed,
                    enabled = enabled,
                    restingElevation = if (selected) 5.dp else 3.dp
                )
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = tokens.contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = tokens.contentColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Tactile jewel-gloss color swatch with luminance-adaptive checkmark for WCAG AA contrast.
 */
@Composable
fun GlossyColorOrb(
    color: Color,
    selected: Boolean,
    colorName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    touchSize: Dp = 48.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val isLightColor = remember(color) { ColorUtils.calculateLuminance(color.toArgb()) > 0.45 }
    val checkTint = if (isLightColor) Color(0xFF161924) else Color.White

    Box(
        modifier = modifier
            .size(touchSize)
            .defaultMinSize(minWidth = 44.dp, minHeight = 48.dp)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .semantics { contentDescription = "$colorName color" },
        contentAlignment = Alignment.Center
    ) {
        val orbSize = if (selected) {
            (touchSize * 0.80f).coerceIn(30.dp, 38.dp)
        } else {
            (touchSize * 0.68f).coerceIn(26.dp, 32.dp)
        }
        Box(
            modifier = Modifier
                .size(orbSize)
                .shadow(
                    elevation = if (pressed) 1.dp else if (selected) 5.dp else 2.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.22f),
                    spotColor = Color.Black.copy(alpha = 0.28f)
                )
                .clip(CircleShape)
                .background(color)
                .drawWithCache {
                    val glossBrush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isLightColor) 0.55f else 0.44f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.34f, size.height * 0.28f),
                        radius = size.minDimension * 0.52f
                    )
                    onDrawWithContent {
                        drawContent()
                        drawCircle(brush = glossBrush)
                    }
                }
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) StudioAccentUi else StudioOutline,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = checkTint,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
