package com.example.drawingo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.theme.AtelierSelectionBlue
import com.example.drawingo.theme.LocalDrawingoDarkTheme

/**
 * Bespoke vector-illustrated physical art tools (dipped dynamically in [activeColor]).
 * Designed to be instantly recognizable to every age group without needing text labels.
 */
@Composable
fun PhysicalToolIllustration(
    tool: DrawingTool,
    activeColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    val darkTheme = LocalDrawingoDarkTheme.current
    val bodyDark = if (darkTheme) Color(0xFFE6ECF7) else Color(0xFF1D2230)
    val bodyMid = if (darkTheme) Color(0xFFBAC4D8) else Color(0xFF3E4659)
    val metalLight = Color(0xFFF0F4FA)
    val metalDark = Color(0xFF94A3B8)

    // Keep white/near-white paint tips visible against a Pure White ceramic dock
    val pigmentLuminance = remember(activeColor) { ColorUtils.calculateLuminance(activeColor.toArgb()) }
    val needsPigmentOutline = !darkTheme && pigmentLuminance > 0.78
    val pigmentStroke = if (needsPigmentOutline) Color(0xFFB4C0D4) else Color.Black.copy(alpha = 0.14f)
    val pigmentHighlight = Color(ColorUtils.blendARGB(activeColor.toArgb(), android.graphics.Color.WHITE, 0.38f))
    val pigmentShade = Color(ColorUtils.blendARGB(activeColor.toArgb(), android.graphics.Color.BLACK, 0.22f))

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f

        when (tool) {
            DrawingTool.PEN -> {
                // Classic angled atelier fountain pen with metallic collar & colored ink nib
                withTransform({
                    rotate(-18f, pivot = Offset(cx, h * 0.5f))
                }) {
                    // Ink-dipped fine point
                    val nibPath = Path().apply {
                        moveTo(cx, h * 0.08f)
                        lineTo(cx + w * 0.13f, h * 0.36f)
                        lineTo(cx - w * 0.13f, h * 0.36f)
                        close()
                    }
                    drawPath(nibPath, brush = Brush.horizontalGradient(listOf(pigmentHighlight, activeColor, pigmentShade)))
                    drawPath(nibPath, color = pigmentStroke, style = Stroke(width = 1.dp.toPx()))
                    // Nib slit + breather hole
                    drawLine(
                        color = Color.White.copy(alpha = 0.75f),
                        start = Offset(cx, h * 0.13f),
                        end = Offset(cx, h * 0.28f),
                        strokeWidth = 1.dp.toPx()
                    )
                    // Brushed silver collar
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(metalDark, metalLight, metalDark)),
                        topLeft = Offset(cx - w * 0.15f, h * 0.35f),
                        size = Size(w * 0.30f, h * 0.12f),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                    // Obsidian ceramic barrel with active color accent band
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(bodyDark, bodyMid, bodyDark)),
                        topLeft = Offset(cx - w * 0.16f, h * 0.46f),
                        size = Size(w * 0.32f, h * 0.48f),
                        cornerRadius = CornerRadius(5.dp.toPx())
                    )
                    drawRect(
                        color = activeColor,
                        topLeft = Offset(cx - w * 0.16f, h * 0.56f),
                        size = Size(w * 0.32f, h * 0.09f)
                    )
                }
            }

            DrawingTool.BRUSH -> {
                // Sculpted artist sable brush with lush curved paint bristles
                withTransform({
                    rotate(-16f, pivot = Offset(cx, h * 0.5f))
                }) {
                    val bristlePath = Path().apply {
                        moveTo(cx + w * 0.04f, h * 0.06f)
                        cubicTo(cx + w * 0.24f, h * 0.18f, cx + w * 0.20f, h * 0.38f, cx + w * 0.13f, h * 0.44f)
                        lineTo(cx - w * 0.13f, h * 0.44f)
                        cubicTo(cx - w * 0.22f, h * 0.34f, cx - w * 0.12f, h * 0.14f, cx + w * 0.04f, h * 0.06f)
                        close()
                    }
                    drawPath(bristlePath, brush = Brush.linearGradient(listOf(pigmentHighlight, activeColor, pigmentShade)))
                    drawPath(bristlePath, color = pigmentStroke, style = Stroke(width = 1.dp.toPx()))
                    // Gloss highlight stroke on bristles
                    drawCircle(
                        color = Color.White.copy(alpha = 0.45f),
                        radius = w * 0.045f,
                        center = Offset(cx - w * 0.03f, h * 0.24f)
                    )
                    // Metallic ferrule
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(metalDark, metalLight, metalDark)),
                        topLeft = Offset(cx - w * 0.14f, h * 0.43f),
                        size = Size(w * 0.28f, h * 0.16f),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                    // Tapered wood/obsidian handle
                    val handlePath = Path().apply {
                        moveTo(cx - w * 0.12f, h * 0.58f)
                        lineTo(cx + w * 0.12f, h * 0.58f)
                        lineTo(cx + w * 0.08f, h * 0.94f)
                        lineTo(cx - w * 0.08f, h * 0.94f)
                        close()
                    }
                    drawPath(handlePath, brush = Brush.horizontalGradient(listOf(bodyDark, bodyMid, bodyDark)))
                }
            }

            DrawingTool.WATERCOLOR -> {
                // Soft translucent wet wash tip + glowing droplet bloom
                drawCircle(
                    color = activeColor.copy(alpha = 0.18f),
                    radius = w * 0.34f,
                    center = Offset(cx, h * 0.34f)
                )
                val dropPath = Path().apply {
                    moveTo(cx, h * 0.10f)
                    cubicTo(cx + w * 0.28f, h * 0.36f, cx + w * 0.28f, h * 0.64f, cx, h * 0.68f)
                    cubicTo(cx - w * 0.28f, h * 0.64f, cx - w * 0.28f, h * 0.36f, cx, h * 0.10f)
                    close()
                }
                drawPath(
                    dropPath,
                    brush = Brush.verticalGradient(
                        listOf(pigmentHighlight.copy(alpha = 0.72f), activeColor.copy(alpha = 0.88f), pigmentShade)
                    )
                )
                drawPath(dropPath, color = pigmentStroke, style = Stroke(width = 1.dp.toPx()))
                // Wet specular crescent
                drawOval(
                    color = Color.White.copy(alpha = 0.70f),
                    topLeft = Offset(cx - w * 0.11f, h * 0.32f),
                    size = Size(w * 0.09f, h * 0.16f)
                )
                // Fine brush collar & stem underneath
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(metalDark, metalLight, metalDark)),
                    topLeft = Offset(cx - w * 0.11f, h * 0.66f),
                    size = Size(w * 0.22f, h * 0.10f),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
                drawRoundRect(
                    color = bodyDark,
                    topLeft = Offset(cx - w * 0.08f, h * 0.75f),
                    size = Size(w * 0.16f, h * 0.18f),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
            }

            DrawingTool.CRAYON -> {
                // Classic wax crayon with tapered waxy tip + dual-band studio wrapper
                withTransform({
                    rotate(-16f, pivot = Offset(cx, h * 0.5f))
                }) {
                    // Tapered wax tip
                    val waxTip = Path().apply {
                        moveTo(cx - w * 0.07f, h * 0.10f)
                        lineTo(cx + w * 0.07f, h * 0.10f)
                        lineTo(cx + w * 0.17f, h * 0.34f)
                        lineTo(cx - w * 0.17f, h * 0.34f)
                        close()
                    }
                    drawPath(waxTip, brush = Brush.horizontalGradient(listOf(pigmentHighlight, activeColor, pigmentShade)))
                    drawPath(waxTip, color = pigmentStroke, style = Stroke(width = 1.dp.toPx()))
                    // Paper wrapper body
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(pigmentHighlight, activeColor, pigmentShade)),
                        topLeft = Offset(cx - w * 0.18f, h * 0.33f),
                        size = Size(w * 0.36f, h * 0.58f),
                        cornerRadius = CornerRadius(3.dp.toPx())
                    )
                    drawRoundRect(
                        color = pigmentStroke,
                        topLeft = Offset(cx - w * 0.18f, h * 0.33f),
                        size = Size(w * 0.36f, h * 0.58f),
                        cornerRadius = CornerRadius(3.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    // Crisp paper sleeve & classic twin ink stripes
                    drawRect(
                        color = Color.White.copy(alpha = 0.76f),
                        topLeft = Offset(cx - w * 0.175f, h * 0.42f),
                        size = Size(w * 0.35f, h * 0.36f)
                    )
                    drawRect(
                        color = bodyDark.copy(alpha = 0.85f),
                        topLeft = Offset(cx - w * 0.175f, h * 0.47f),
                        size = Size(w * 0.35f, h * 0.055f)
                    )
                    drawRect(
                        color = bodyDark.copy(alpha = 0.85f),
                        topLeft = Offset(cx - w * 0.175f, h * 0.67f),
                        size = Size(w * 0.35f, h * 0.055f)
                    )
                }
            }

            DrawingTool.SPRAY -> {
                // Miniature studio aerosol cap + lively spray pigment mist dots
                val mistDots = listOf(
                    Triple(0.32f, 0.14f, 0.036f),
                    Triple(0.50f, 0.10f, 0.044f),
                    Triple(0.68f, 0.14f, 0.036f),
                    Triple(0.24f, 0.25f, 0.030f),
                    Triple(0.41f, 0.22f, 0.042f),
                    Triple(0.59f, 0.22f, 0.042f),
                    Triple(0.76f, 0.25f, 0.030f),
                    Triple(0.50f, 0.30f, 0.038f)
                )
                mistDots.forEach { (dx, dy, r) ->
                    drawCircle(
                        color = activeColor,
                        radius = w * r,
                        center = Offset(w * dx, h * dy)
                    )
                    if (needsPigmentOutline) {
                        drawCircle(
                            color = pigmentStroke,
                            radius = w * r,
                            center = Offset(w * dx, h * dy),
                            style = Stroke(width = 0.8.dp.toPx())
                        )
                    }
                }
                // Nozzle cap
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(metalDark, metalLight, metalDark)),
                    topLeft = Offset(cx - w * 0.12f, h * 0.38f),
                    size = Size(w * 0.24f, h * 0.12f),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
                // Metallic can shoulder
                val shoulder = Path().apply {
                    moveTo(cx - w * 0.14f, h * 0.49f)
                    lineTo(cx + w * 0.14f, h * 0.49f)
                    lineTo(cx + w * 0.22f, h * 0.60f)
                    lineTo(cx - w * 0.22f, h * 0.60f)
                    close()
                }
                drawPath(shoulder, brush = Brush.horizontalGradient(listOf(metalDark, metalLight, metalDark)))
                // Can body with colored pigment swatch band
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(bodyDark, bodyMid, bodyDark)),
                    topLeft = Offset(cx - w * 0.22f, h * 0.59f),
                    size = Size(w * 0.44f, h * 0.34f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(cx - w * 0.15f, h * 0.67f),
                    size = Size(w * 0.30f, h * 0.18f),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
            }

            DrawingTool.FILL -> {
                // Glossy 3D liquid paint orb/droplet with bright ceramic sheen
                val drop = Path().apply {
                    moveTo(cx, h * 0.12f)
                    cubicTo(cx + w * 0.34f, h * 0.44f, cx + w * 0.34f, h * 0.86f, cx, h * 0.88f)
                    cubicTo(cx - w * 0.34f, h * 0.86f, cx - w * 0.34f, h * 0.44f, cx, h * 0.12f)
                    close()
                }
                drawPath(drop, brush = Brush.verticalGradient(listOf(pigmentHighlight, activeColor, pigmentShade)))
                drawPath(drop, color = pigmentStroke, style = Stroke(width = 1.dp.toPx()))
                // Glossy highlight
                drawOval(
                    color = Color.White.copy(alpha = 0.65f),
                    topLeft = Offset(cx - w * 0.15f, h * 0.45f),
                    size = Size(w * 0.11f, h * 0.22f)
                )
            }

            DrawingTool.ERASER -> {
                // Sculpted two-tone pink & porcelain studio rubber eraser block
                withTransform({
                    rotate(-24f, pivot = Offset(cx, h * 0.52f))
                }) {
                    // Soft pink rubber top half
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFB5C5), Color(0xFFF47D99))),
                        topLeft = Offset(cx - w * 0.22f, h * 0.18f),
                        size = Size(w * 0.44f, h * 0.38f),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                    // Ceramic white/slate sleeve bottom half
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE3E9F4))),
                        topLeft = Offset(cx - w * 0.22f, h * 0.46f),
                        size = Size(w * 0.44f, h * 0.36f),
                        cornerRadius = CornerRadius(5.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFFB5C0D4),
                        topLeft = Offset(cx - w * 0.22f, h * 0.18f),
                        size = Size(w * 0.44f, h * 0.64f),
                        cornerRadius = CornerRadius(6.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    // Subtle top edge highlight
                    drawLine(
                        color = Color.White.copy(alpha = 0.75f),
                        start = Offset(cx - w * 0.16f, h * 0.23f),
                        end = Offset(cx + w * 0.16f, h * 0.23f),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            DrawingTool.TEXT -> {
                // Crisp geometric "A" calligraphy glyph + active color underline
                val letterStroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val letterA = Path().apply {
                    moveTo(w * 0.24f, h * 0.72f)
                    lineTo(cx, h * 0.18f)
                    lineTo(w * 0.76f, h * 0.72f)
                }
                drawPath(letterA, color = bodyDark, style = letterStroke)
                drawLine(
                    color = bodyDark,
                    start = Offset(w * 0.35f, h * 0.54f),
                    end = Offset(w * 0.65f, h * 0.54f),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Active ink underline bar
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(w * 0.20f, h * 0.80f),
                    size = Size(w * 0.60f, h * 0.11f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                if (needsPigmentOutline) {
                    drawRoundRect(
                        color = pigmentStroke,
                        topLeft = Offset(w * 0.20f, h * 0.80f),
                        size = Size(w * 0.60f, h * 0.11f),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                }
            }

            DrawingTool.LASSO -> {
                // Crisp technical dashed selection loop with glossy corner handle
                val loop = Path().apply {
                    moveTo(w * 0.24f, h * 0.30f)
                    cubicTo(w * 0.34f, h * 0.12f, w * 0.76f, h * 0.14f, w * 0.78f, h * 0.42f)
                    cubicTo(w * 0.80f, h * 0.68f, w * 0.56f, h * 0.82f, w * 0.34f, h * 0.74f)
                    cubicTo(w * 0.16f, h * 0.66f, w * 0.14f, h * 0.44f, w * 0.24f, h * 0.30f)
                    close()
                }
                drawPath(loop, color = AtelierSelectionBlue.copy(alpha = 0.10f))
                drawPath(
                    path = loop,
                    color = AtelierSelectionBlue,
                    style = Stroke(
                        width = 2.2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
                    )
                )
                // Glossy selection corner orb
                val knob = Offset(w * 0.73f, h * 0.70f)
                drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = knob)
                drawCircle(color = AtelierSelectionBlue, radius = 3.5.dp.toPx(), center = knob)
            }
        }
    }
}

/**
 * Luminous glossy rainbow wheel orb used in the palette to open the Visual HSV Color Picker.
 */
@Composable
fun RainbowColorPickerOrb(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    orbSize: Dp = 32.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(orbSize)
                .shadow(
                    elevation = if (pressed) 2.dp else 5.dp,
                    shape = CircleShape,
                    ambientColor = Color(0xFF151E33).copy(alpha = 0.22f),
                    spotColor = Color(0xFF151E33).copy(alpha = 0.32f)
                )
                .clip(CircleShape)
                .border(1.5.dp, Color.White, CircleShape)
        ) {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFFFF3B30),
                        Color(0xFFFF9500),
                        Color(0xFFFFCC00),
                        Color(0xFF34C759),
                        Color(0xFF007AFF),
                        Color(0xFF5856D6),
                        Color(0xFFFF2D55),
                        Color(0xFFFF3B30)
                    )
                )
            )
            // Upper specular glass sheen
            drawOval(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.65f), Color.Transparent),
                    startY = size.height * 0.06f,
                    endY = size.height * 0.52f
                ),
                topLeft = Offset(size.width * 0.16f, size.height * 0.06f),
                size = Size(size.width * 0.68f, size.height * 0.44f)
            )
            // Crisp center white ceramic ring + plus mark
            drawCircle(
                color = Color.White.copy(alpha = 0.92f),
                radius = size.minDimension * 0.24f
            )
            val arm = size.minDimension * 0.13f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawLine(
                color = Color(0xFF12151E),
                start = Offset(c.x - arm, c.y),
                end = Offset(c.x + arm, c.y),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF12151E),
                start = Offset(c.x, c.y - arm),
                end = Offset(c.x, c.y + arm),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
