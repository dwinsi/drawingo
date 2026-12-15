package com.example.drawingo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioText

@Composable
fun ColorMixerDialog(
    initialColor: Color,
    onColorMixed: (Color) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        ColorMixerCardContent(
            initialColor = initialColor,
            onColorMixed = onColorMixed,
            onDismiss = onDismiss
        )
    }
}

@Composable
internal fun ColorMixerCardContent(
    initialColor: Color,
    onColorMixed: (Color) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initialHsv = remember(initialColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialColor.toArgb(), it) }
    }
    var hue by remember(initialColor) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(initialColor) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(initialColor) { mutableFloatStateOf(initialHsv[2]) }
    var hexInput by remember(initialColor) { mutableStateOf(initialColor.toHexString()) }

    val normalizedHex = hexInput.trim().removePrefix("#")
    val hexColor = normalizedHex.takeIf { it.matches(Regex("[0-9A-Fa-f]{6}")) }
        ?.let { runCatching { Color(android.graphics.Color.parseColor("#$it")) }.getOrNull() }
    val previewColor = hexColor ?: hsvToComposeColor(hue, saturation, value)

    fun syncHexFromHsv(h: Float, s: Float, v: Float) {
        hexInput = hsvToComposeColor(h, s, v).toHexString()
    }

    GlossyDockSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        elevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Custom color",
                    style = MaterialTheme.typography.titleLarge,
                    color = StudioText
                )
                Text(
                    text = "Touch anywhere on the color square or enter a code.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioMutedText
                )
            }

            // Visual Saturation / Brightness Color Field
            SaturationValueSquare(
                hue = hue,
                saturation = saturation,
                value = value,
                onChanged = { newSat, newVal ->
                    saturation = newSat
                    value = newVal
                    syncHexFromHsv(hue, newSat, newVal)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            )

            // Visual Rainbow Hue Strip
            HueRainbowSlider(
                hue = hue,
                onHueChanged = { newHue ->
                    hue = newHue
                    syncHexFromHsv(newHue, saturation, value)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
            )

            // Current vs Preview Glossy Swatches + Compact HEX Field
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ColorComparisonPill("Current", initialColor, Modifier.weight(1f))
                ColorComparisonPill("New", previewColor, Modifier.weight(1f))
            }

            OutlinedTextField(
                value = hexInput,
                onValueChange = { input ->
                    val validCharacters = input.all { it == '#' || it.isDigit() || it.uppercaseChar() in 'A'..'F' }
                    val hasSingleLeadingPrefix = input.count { it == '#' } <= 1 && (!input.contains('#') || input.startsWith('#'))
                    if (validCharacters && hasSingleLeadingPrefix && input.length <= 7) {
                        hexInput = input.uppercase()
                        val parsed = input.trim().removePrefix("#")
                            .takeIf { it.matches(Regex("[0-9A-Fa-f]{6}")) }
                            ?.let { runCatching { Color(android.graphics.Color.parseColor("#$it")) }.getOrNull() }
                        if (parsed != null) {
                            val hsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(parsed.toArgb(), hsv)
                            hue = hsv[0]
                            saturation = hsv[1]
                            value = hsv[2]
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Color code (HEX)") },
                placeholder = { Text("#6342AD") },
                singleLine = true,
                isError = hexInput.isNotBlank() && hexColor == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                supportingText = {
                    if (hexInput.isNotBlank() && hexColor == null) {
                        Text("Use 6 characters, like #6342AD")
                    }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {
                GlossyPillButton(
                    text = "Cancel",
                    style = GlossyStyle.Porcelain,
                    restingElevation = 3.dp,
                    onClick = onDismiss
                )
                GlossyPillButton(
                    text = "Apply",
                    style = GlossyStyle.PrimaryJewel,
                    enabled = hexInput.isBlank() || hexColor != null,
                    onClick = { onColorMixed(previewColor) }
                )
            }
        }
    }
}

@Composable
private fun SaturationValueSquare(
    hue: Float,
    saturation: Float,
    value: Float,
    onChanged: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val huePureColor = remember(hue) { hsvToComposeColor(hue, 1f, 1f) }
    val selectedColor = remember(hue, saturation, value) { hsvToComposeColor(hue, saturation, value) }

    Canvas(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = Color(0xFF1E2942).copy(alpha = 0.14f))
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, StudioOutline, RoundedCornerShape(18.dp))
            .pointerInput(hue) {
                detectTapGestures { offset ->
                    val s = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    val v = (1f - offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onChanged(s, v)
                }
            }
            .pointerInput(hue) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val s = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    val v = (1f - change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onChanged(s, v)
                }
            }
            .semantics { contentDescription = "Color shade and brightness selector" }
    ) {
        // Horizontal white -> pure hue gradient
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color.White, huePureColor))
        )
        // Vertical transparent -> black brightness gradient
        drawRect(
            brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black))
        )

        val thumbX = (saturation * size.width).coerceIn(10.dp.toPx(), size.width - 10.dp.toPx())
        val thumbY = ((1f - value) * size.height).coerceIn(10.dp.toPx(), size.height - 10.dp.toPx())
        val center = Offset(thumbX, thumbY)

        // Tactile glossy selector ring
        drawCircle(
            color = Color.Black.copy(alpha = 0.25f),
            radius = 13.dp.toPx(),
            center = center + Offset(0f, 1.5.dp.toPx())
        )
        drawCircle(
            color = selectedColor,
            radius = 10.dp.toPx(),
            center = center
        )
        drawCircle(
            color = Color.White,
            radius = 11.dp.toPx(),
            center = center,
            style = Stroke(width = 3.dp.toPx())
        )
    }
}

@Composable
private fun HueRainbowSlider(
    hue: Float,
    onHueChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val rainbowColors = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000)
        )
    }
    val pureHueColor = remember(hue) { hsvToComposeColor(hue, 1f, 1f) }

    Canvas(
        modifier = modifier
            .shadow(3.dp, CircleShape, ambientColor = Color(0xFF1E2942).copy(alpha = 0.14f))
            .clip(CircleShape)
            .border(1.dp, StudioOutline, CircleShape)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val newHue = ((offset.x / size.width.toFloat()).coerceIn(0f, 1f) * 360f)
                    onHueChanged(newHue)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val newHue = ((change.position.x / size.width.toFloat()).coerceIn(0f, 1f) * 360f)
                    onHueChanged(newHue)
                }
            }
            .semantics { contentDescription = "Hue slider, ${hue.toInt()} degrees" }
    ) {
        drawRect(brush = Brush.horizontalGradient(rainbowColors))
        val thumbRadius = (size.height * 0.44f).coerceAtLeast(10.dp.toPx())
        val thumbX = ((hue / 360f) * size.width).coerceIn(thumbRadius + 2f, size.width - thumbRadius - 2f)
        val center = Offset(thumbX, size.height / 2f)

        drawCircle(color = Color.Black.copy(alpha = 0.22f), radius = thumbRadius + 1.5.dp.toPx(), center = center)
        drawCircle(color = pureHueColor, radius = thumbRadius - 1.5.dp.toPx(), center = center)
        drawCircle(color = Color.White, radius = thumbRadius, center = center, style = Stroke(width = 3.dp.toPx()))
    }
}

@Composable
private fun ColorComparisonPill(label: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = StudioMutedText)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .shadow(3.dp, RoundedCornerShape(14.dp), ambientColor = Color(0xFF1E2942).copy(alpha = 0.14f))
                .clip(RoundedCornerShape(14.dp))
                .background(color)
                .border(1.dp, StudioOutline, RoundedCornerShape(14.dp))
        )
    }
}

private fun hsvToComposeColor(hue: Float, saturation: Float, value: Float): Color {
    return Color(android.graphics.Color.HSVToColor(floatArrayOf(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), value.coerceIn(0f, 1f))))
}

private fun Color.toHexString(): String = "#%06X".format(0xFFFFFF and toArgb())
