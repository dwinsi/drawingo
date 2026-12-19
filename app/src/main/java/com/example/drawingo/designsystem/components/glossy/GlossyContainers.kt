package com.example.drawingo.designsystem.components.glossy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.drawingo.theme.LocalDrawingoDarkTheme
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText

data class GlossySegmentItem(
    val label: String,
    val icon: ImageVector? = null
)

/**
 * Pure white ceramic floating dock surface with cool ambient shadow and luminous rim.
 */
@Composable
fun GlossyDockSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    elevation: Dp = 10.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val darkTheme = LocalDrawingoDarkTheme.current
    val surfaceGradient = remember(darkTheme) {
        if (darkTheme) {
            listOf(Color(0xFF202534), Color(0xFF171B26))
        } else {
            listOf(Color(0xFFFFFFFF), Color(0xFFF9FBFF), Color(0xFFF1F5FC))
        }
    }
    val rimBrush = remember(darkTheme) {
        if (darkTheme) {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.24f), Color(0xFF333A4F)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFE6ECF6), Color(0xFFD0D9E9), Color(0xFFB9C5D9)))
        }
    }
    val shadowColor = if (darkTheme) Color.Black else Color(0xFF151E33)

    Column(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowColor.copy(alpha = if (darkTheme) 0.48f else 0.16f),
                spotColor = shadowColor.copy(alpha = if (darkTheme) 0.58f else 0.24f)
            )
            .clip(shape)
            .drawWithCache {
                val bg = Brush.verticalGradient(surfaceGradient)
                val sheenHeight = (size.height * 0.30f).coerceAtMost(28.dp.toPx())
                val topSheen = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = if (darkTheme) 0.10f else 0.88f),
                        1.0f to Color.Transparent
                    ),
                    startY = 0f,
                    endY = sheenHeight
                )
                onDrawBehind {
                    drawRect(brush = bg)
                    drawRect(
                        brush = topSheen,
                        topLeft = Offset.Zero,
                        size = androidx.compose.ui.geometry.Size(size.width, sheenHeight)
                    )
                    drawLine(
                        color = Color.White.copy(alpha = if (darkTheme) 0.18f else 0.96f),
                        start = Offset(20f, 1.dp.toPx()),
                        end = Offset(size.width - 20f, 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            .border(1.dp, rimBrush, shape),
        content = content
    )
}

/**
 * Recessed well segmented control with glossy porcelain active pill (zero emojis).
 */
@Composable
fun GlossySegmentedControl(
    items: List<GlossySegmentItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(StudioControl)
            .border(1.dp, StudioOutline, CircleShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 40.dp)
                    .then(
                        if (selected) {
                            Modifier.porcelainGloss(
                                style = GlossyStyle.Porcelain,
                                shape = CircleShape,
                                pressed = pressed,
                                restingElevation = 4.dp
                            )
                        } else {
                            Modifier.clip(CircleShape)
                        }
                    )
                    .selectable(
                        selected = selected,
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelected(index) }
                    )
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.icon != null) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (selected) StudioText else StudioMutedText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) StudioText else StudioMutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Unified Porcelain Gloss confirmation / input dialog.
 */
@Composable
fun GlossyDialog(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    body: String? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
    dismissLabel: String = "Cancel",
    confirmLabel: String? = null,
    confirmStyle: GlossyStyle = GlossyStyle.PrimaryJewel,
    confirmEnabled: Boolean = true,
    onConfirm: (() -> Unit)? = null
) {
    Dialog(onDismissRequest = onDismissRequest) {
        GlossyDockSurface(
            modifier = modifier.widthIn(min = 290.dp, max = 360.dp),
            shape = RoundedCornerShape(28.dp),
            elevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface)
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = StudioText
                )
                if (body != null) {
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioMutedText
                    )
                }
                if (content != null) {
                    content()
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlossyPillButton(
                        text = dismissLabel,
                        onClick = onDismissRequest,
                        style = GlossyStyle.Porcelain,
                        restingElevation = 3.dp
                    )
                    if (confirmLabel != null && onConfirm != null) {
                        GlossyPillButton(
                            text = confirmLabel,
                            onClick = onConfirm,
                            style = confirmStyle,
                            enabled = confirmEnabled
                        )
                    }
                }
            }
        }
    }
}
