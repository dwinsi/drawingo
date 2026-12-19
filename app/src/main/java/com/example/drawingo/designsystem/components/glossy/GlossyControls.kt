package com.example.drawingo.designsystem.components.glossy

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.example.drawingo.theme.LocalDrawingoDarkTheme
import com.example.drawingo.theme.LocalReducedMotion
import com.example.drawingo.theme.StudioAccentUi
import kotlin.math.roundToInt

/**
 * Custom Atelier Liquid Ceramic slider:
 * Recessed alabaster glass capsule track, glossy active fill with specular top sheen,
 * and a floating 3D Porcelain ceramic orb thumb (replaces stock M3 vertical-stick sliders).
 */
@Composable
fun GlossySlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    enabled: Boolean = true,
    activeColor: Color = StudioAccentUi,
    onDragActiveChange: (Boolean) -> Unit = {}
) {
    val darkTheme = LocalDrawingoDarkTheme.current
    val reducedMotion = LocalReducedMotion.current
    var trackWidthPx by remember { mutableStateOf(0) }
    var isDragging by remember { mutableStateOf(false) }

    val currentValueRange by rememberUpdatedState(valueRange)
    val currentSteps by rememberUpdatedState(steps)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnDragActive by rememberUpdatedState(onDragActiveChange)

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    // Ensure ultra-light active colors (like pure white paint) stay legible on the white slider track
    val effectiveFillColor = remember(activeColor, darkTheme) {
        val luminance = ColorUtils.calculateLuminance(activeColor.toArgb())
        if (!darkTheme && luminance > 0.85) {
            Color(0xFF1A1E2A)
        } else if (darkTheme && luminance < 0.08) {
            Color(0xFFE6ECF7)
        } else {
            activeColor
        }
    }

    val thumbScale by animateFloatAsState(
        targetValue = if (isDragging && !reducedMotion) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 700f),
        label = "glossySliderThumbScale"
    )

    fun mapOffsetToValue(x: Float): Float {
        val w = trackWidthPx.toFloat().coerceAtLeast(1f)
        val rawFraction = (x / w).coerceIn(0f, 1f)
        val snappedFraction = if (currentSteps > 0) {
            val intervals = currentSteps + 1
            (rawFraction * intervals).roundToInt().toFloat() / intervals.toFloat()
        } else {
            rawFraction
        }
        return currentValueRange.start + snappedFraction * (currentValueRange.endInclusive - currentValueRange.start)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value.coerceIn(valueRange.start, valueRange.endInclusive),
                    range = valueRange,
                    steps = steps
                )
            }
            .onSizeChanged { trackWidthPx = it.width }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    currentOnValueChange(mapOffsetToValue(offset.x))
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { startOffset ->
                        isDragging = true
                        currentOnDragActive(true)
                        currentOnValueChange(mapOffsetToValue(startOffset.x))
                    },
                    onDragEnd = {
                        isDragging = false
                        currentOnDragActive(false)
                    },
                    onDragCancel = {
                        isDragging = false
                        currentOnDragActive(false)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        currentOnValueChange(mapOffsetToValue(change.position.x))
                    }
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
        ) {
            val thumbRadius = 12.dp.toPx() * thumbScale
            val trackHeight = 10.dp.toPx()
            val trackY = (size.height - trackHeight) / 2f
            val padX = 13.dp.toPx()
            val usableWidth = (size.width - padX * 2f).coerceAtLeast(1f)
            val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

            val wellTop = if (darkTheme) Color(0xFF1A1E2A) else Color(0xFFE6ECF6)
            val wellBottom = if (darkTheme) Color(0xFF282E40) else Color(0xFFF3F6FC)
            val wellRim = if (darkTheme) Color(0xFF394159) else Color(0xFFD2DCEB)

            // 1. Recessed glass capsule track
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(wellTop, wellBottom), startY = trackY, endY = trackY + trackHeight),
                topLeft = Offset(padX, trackY),
                size = Size(usableWidth, trackHeight),
                cornerRadius = corner
            )
            drawRoundRect(
                color = wellRim,
                topLeft = Offset(padX, trackY),
                size = Size(usableWidth, trackHeight),
                cornerRadius = corner,
                style = Stroke(width = 1.dp.toPx())
            )

            // 2. Glossy active fill with upper specular sheen
            val fillWidth = (usableWidth * fraction).coerceAtLeast(trackHeight)
            val fillTop = Color(ColorUtils.blendARGB(effectiveFillColor.toArgb(), android.graphics.Color.WHITE, 0.24f))
            val fillBottom = Color(ColorUtils.blendARGB(effectiveFillColor.toArgb(), android.graphics.Color.BLACK, 0.16f))
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(fillTop, effectiveFillColor, fillBottom),
                    startY = trackY,
                    endY = trackY + trackHeight
                ),
                topLeft = Offset(padX, trackY),
                size = Size(fillWidth.coerceAtMost(usableWidth), trackHeight),
                cornerRadius = corner
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.42f),
                topLeft = Offset(padX + 2.dp.toPx(), trackY + 1.5.dp.toPx()),
                size = Size((fillWidth - 4.dp.toPx()).coerceAtLeast(0f).coerceAtMost(usableWidth - 4.dp.toPx()), trackHeight * 0.34f),
                cornerRadius = CornerRadius(trackHeight * 0.2f, trackHeight * 0.2f)
            )

            // 3. Sculpted Porcelain ceramic thumb orb
            val thumbCenter = Offset(padX + usableWidth * fraction, size.height / 2f)
            // Soft contact shadow
            drawCircle(
                color = Color(0xFF121A2B).copy(alpha = if (darkTheme) 0.50f else 0.22f),
                radius = thumbRadius + 1.5.dp.toPx(),
                center = Offset(thumbCenter.x, thumbCenter.y + 2.5.dp.toPx())
            )
            // Ceramic body gradient
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = if (darkTheme) {
                        listOf(Color(0xFFFFFFFF), Color(0xFFE8EEF8), Color(0xFFCFD8E8))
                    } else {
                        listOf(Color(0xFFFFFFFF), Color(0xFFF7F9FE), Color(0xFFE4ECF7))
                    },
                    startY = thumbCenter.y - thumbRadius,
                    endY = thumbCenter.y + thumbRadius
                ),
                radius = thumbRadius,
                center = thumbCenter
            )
            // Specular top dome highlight
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.92f), Color.Transparent),
                    startY = thumbCenter.y - thumbRadius * 0.85f,
                    endY = thumbCenter.y + thumbRadius * 0.05f
                ),
                topLeft = Offset(thumbCenter.x - thumbRadius * 0.62f, thumbCenter.y - thumbRadius * 0.82f),
                size = Size(thumbRadius * 1.24f, thumbRadius * 0.78f)
            )
            // Crisp ceramic rim + subtle center ink dot
            drawCircle(
                color = if (darkTheme) Color.White.copy(alpha = 0.75f) else Color(0xFFC2CDE0),
                radius = thumbRadius,
                center = thumbCenter,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = effectiveFillColor.copy(alpha = 0.88f),
                radius = 3.dp.toPx(),
                center = thumbCenter
            )
        }
    }
}

/**
 * Custom Atelier Liquid Ceramic toggle switch with gliding porcelain orb thumb.
 */
@Composable
fun GlossySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val darkTheme = LocalDrawingoDarkTheme.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current

    val thumbOffsetX by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = if (reducedMotion) spring(stiffness = 10000f) else spring(dampingRatio = 0.72f, stiffness = 620f),
        label = "glossySwitchThumb"
    )

    val trackStyle = when {
        checked -> GlossyStyle.PrimaryJewel
        else -> GlossyStyle.Porcelain
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(it)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 50.dp, height = 30.dp)
                .porcelainGloss(
                    style = trackStyle,
                    shape = CircleShape,
                    enabled = enabled,
                    restingElevation = if (checked) 5.dp else 2.dp
                )
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(thumbOffsetX.roundToPx(), 0) }
                    .size(24.dp)
                    .porcelainGloss(
                        style = if (checked && darkTheme) GlossyStyle.Porcelain else GlossyStyle.Porcelain,
                        shape = CircleShape,
                        enabled = enabled,
                        restingElevation = 4.dp
                    )
            )
        }
    }
}
