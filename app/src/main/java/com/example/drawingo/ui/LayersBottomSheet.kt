package com.example.drawingo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.model.DrawingLayer
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawnStroke
import com.example.drawingo.theme.StudioAccentSoft
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayersBottomSheet(
    layers: List<DrawingLayer>,
    selectedLayerId: Long?,
    currentFrameIndex: Int = 0,
    onDismiss: () -> Unit,
    onAddLayer: () -> Unit,
    onSelectLayer: (Long) -> Unit,
    onToggleVisibility: (Long) -> Unit,
    onDeleteLayer: (Long) -> Unit,
    onOpacityChange: (Long, Float) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioSurface,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(StudioOutline)
            )
        }
    ) {
        LayersPanelContent(
            layers = layers,
            selectedLayerId = selectedLayerId,
            currentFrameIndex = currentFrameIndex,
            onAddLayer = onAddLayer,
            onSelectLayer = onSelectLayer,
            onToggleVisibility = onToggleVisibility,
            onDeleteLayer = onDeleteLayer,
            onOpacityChange = onOpacityChange,
            modifier = Modifier.padding(bottom = 28.dp, start = 20.dp, end = 20.dp)
        )
    }
}

@Composable
internal fun LayersPanelContent(
    layers: List<DrawingLayer>,
    selectedLayerId: Long?,
    currentFrameIndex: Int = 0,
    onAddLayer: () -> Unit,
    onSelectLayer: (Long) -> Unit,
    onToggleVisibility: (Long) -> Unit,
    onDeleteLayer: (Long) -> Unit,
    onOpacityChange: (Long, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Layers",
                    style = MaterialTheme.typography.titleLarge,
                    color = StudioText
                )
                Text(
                    text = "${layers.size} ${if (layers.size == 1) "layer" else "layers"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioMutedText
                )
            }
            GlossyPillButton(
                text = "Add layer",
                leadingIcon = Icons.Rounded.Add,
                style = GlossyStyle.PrimaryJewel,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                onClick = onAddLayer
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(layers, key = { it.id }) { layer ->
                val isSelected = layer.id == selectedLayerId
                val frameStrokes = layer.frames.getOrNull(currentFrameIndex)?.strokes.orEmpty()
                val strokeCount = frameStrokes.size

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isSelected) StudioAccentSoft else StudioControl)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) StudioAccentUi else StudioOutline,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onSelectLayer(layer.id) }
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LayerThumbnailPreview(
                                strokes = frameStrokes,
                                layerAlpha = if (layer.isVisible) layer.opacity else 0.25f
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = layer.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (layer.isVisible) StudioText else StudioMutedText
                                )
                                Text(
                                    text = when (strokeCount) {
                                        0 -> "Empty"
                                        1 -> "1 stroke · ${(layer.opacity * 100).roundToInt()}%"
                                        else -> "$strokeCount strokes · ${(layer.opacity * 100).roundToInt()}%"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioMutedText
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlossyIconButton(
                                contentDescription = if (layer.isVisible) "Hide ${layer.name}" else "Show ${layer.name}",
                                icon = if (layer.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                selected = layer.isVisible && isSelected,
                                visualSize = 38.dp,
                                iconSize = 18.dp,
                                restingElevation = 3.dp,
                                onClick = { onToggleVisibility(layer.id) }
                            )
                            if (layers.size > 1) {
                                GlossyIconButton(
                                    contentDescription = "Delete ${layer.name}",
                                    icon = Icons.Rounded.DeleteOutline,
                                    visualSize = 38.dp,
                                    iconSize = 18.dp,
                                    restingElevation = 3.dp,
                                    onClick = { onDeleteLayer(layer.id) }
                                )
                            }
                        }
                    }

                    if (isSelected) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = "Opacity",
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioText
                            )
                            Slider(
                                value = layer.opacity,
                                onValueChange = { onOpacityChange(layer.id, it) },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = StudioAccentUi,
                                    activeTrackColor = StudioAccentUi,
                                    inactiveTrackColor = StudioOutline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics {
                                        contentDescription = "${layer.name} opacity, ${(layer.opacity * 100).roundToInt()} percent"
                                    }
                            )
                            Text(
                                text = "${(layer.opacity * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioMutedText
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Lightweight miniature vector preview of a layer's strokes rendered on a crisp pure-white mat.
 */
@Composable
private fun LayerThumbnailPreview(
    strokes: List<DrawnStroke>,
    layerAlpha: Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, StudioOutline, RoundedCornerShape(12.dp))
    ) {
        val visible = strokes.filter { it.tool != DrawingTool.ERASER && it.points.isNotEmpty() }
        if (visible.isEmpty()) return@Canvas

        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        for (stroke in visible) {
            for (pt in stroke.points) {
                if (pt == Offset.Unspecified || pt.x.isNaN() || pt.y.isNaN()) continue
                if (pt.x < minX) minX = pt.x
                if (pt.x > maxX) maxX = pt.x
                if (pt.y < minY) minY = pt.y
                if (pt.y > maxY) maxY = pt.y
            }
        }
        if (minX == Float.MAX_VALUE) return@Canvas

        val pad = 6.dp.toPx()
        val contentW = (maxX - minX).coerceAtLeast(1f)
        val contentH = (maxY - minY).coerceAtLeast(1f)
        val scale = minOf((size.width - pad * 2f) / contentW, (size.height - pad * 2f) / contentH)
        val offsetX = pad + ((size.width - pad * 2f) - contentW * scale) / 2f - minX * scale
        val offsetY = pad + ((size.height - pad * 2f) - contentH * scale) / 2f - minY * scale

        for (stroke in visible) {
            val path = Path()
            var isNew = true
            for (pt in stroke.points) {
                if (pt == Offset.Unspecified || pt.x.isNaN() || pt.y.isNaN()) {
                    if (!isNew && stroke.tool == DrawingTool.FILL) path.close()
                    isNew = true
                } else {
                    val x = pt.x * scale + offsetX
                    val y = pt.y * scale + offsetY
                    if (isNew) {
                        path.moveTo(x, y)
                        isNew = false
                    } else {
                        path.lineTo(x, y)
                    }
                }
            }
            val color = stroke.color.copy(alpha = (stroke.alpha * layerAlpha).coerceIn(0.15f, 1f))
            if (stroke.tool == DrawingTool.FILL) {
                path.close()
                drawPath(path, color = color)
            } else {
                val width = (stroke.strokeWidth * scale).coerceIn(1.5.dp.toPx(), 4.5.dp.toPx())
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}
