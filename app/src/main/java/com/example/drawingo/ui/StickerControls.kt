package com.example.drawingo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FlipToFront
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.drawingo.R
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.model.CanvasSticker

/**
 * Draws the dashed Iris selection frame and bottom-right resize/rotate handle
 * around an active [CanvasSticker].
 */
fun DrawScope.drawStickerSelectionOverlay(
    sticker: CanvasSticker,
    accentColor: Color,
    canvasScale: Float = 1f
) {
    val invScale = 1f / canvasScale.coerceAtLeast(0.5f)
    val scaledW = sticker.width * sticker.scale
    val scaledH = sticker.height * sticker.scale
    val pad = 8f * invScale

    withTransform({
        translate(sticker.centerX, sticker.centerY)
        rotate(sticker.rotationDegrees, pivot = Offset.Zero)
    }) {
        val frameWidth = scaledW + pad * 2f
        val frameHeight = scaledH + pad * 2f
        val topLeft = Offset(-frameWidth / 2f, -frameHeight / 2f)

        // Subtle crisp white halo under the dashed Iris line so selection stays legible on dark stickers
        drawRoundRect(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = topLeft,
            size = Size(frameWidth, frameHeight),
            cornerRadius = CornerRadius(14f * invScale, 14f * invScale),
            style = Stroke(width = 4.5f * invScale)
        )
        drawRoundRect(
            color = accentColor,
            topLeft = topLeft,
            size = Size(frameWidth, frameHeight),
            cornerRadius = CornerRadius(14f * invScale, 14f * invScale),
            style = Stroke(
                width = 2.4f * invScale,
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(12f * invScale, 8f * invScale),
                    0f
                )
            )
        )

        // Corner anchor dots on top-left, top-right, bottom-left for clear geometric feedback
        val cornerDotRadius = 4.5f * invScale
        val cornerOffsets = listOf(
            Offset(-scaledW / 2f, -scaledH / 2f),
            Offset(scaledW / 2f, -scaledH / 2f),
            Offset(-scaledW / 2f, scaledH / 2f)
        )
        cornerOffsets.forEach { corner ->
            drawCircle(color = Color.White, radius = cornerDotRadius + 1.5f * invScale, center = corner)
            drawCircle(color = accentColor, radius = cornerDotRadius, center = corner)
        }
    }

    // Bottom-right interactive resize & rotate knob
    val handleCenter = sticker.transformHandlePosition()
    val outerRadius = 15.dp.toPx() * invScale
    val innerRadius = 10.dp.toPx() * invScale
    val dotRadius = 3.5.dp.toPx() * invScale

    drawCircle(
        color = Color(0xFF1E2942).copy(alpha = 0.18f),
        radius = outerRadius + 2.dp.toPx() * invScale,
        center = Offset(handleCenter.x, handleCenter.y + 2.dp.toPx() * invScale)
    )
    drawCircle(
        color = Color.White,
        radius = outerRadius,
        center = handleCenter
    )
    drawCircle(
        color = accentColor,
        radius = innerRadius,
        center = handleCenter
    )
    drawCircle(
        color = Color.White,
        radius = dotRadius,
        center = handleCenter
    )
}

/**
 * Floating Porcelain Gloss action bar displayed above the bottom dock when a sticker is selected.
 */
@Composable
fun GlossyStickerActionBar(
    canBringToFront: Boolean,
    onDuplicate: () -> Unit,
    onBringToFront: () -> Unit,
    onDelete: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlossyDockSurface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlossyIconButton(
                contentDescription = stringResource(R.string.sticker_duplicate),
                icon = Icons.Rounded.ContentCopy,
                visualSize = 40.dp,
                onClick = onDuplicate
            )
            GlossyIconButton(
                contentDescription = stringResource(R.string.sticker_bring_to_front),
                icon = Icons.Rounded.FlipToFront,
                visualSize = 40.dp,
                enabled = canBringToFront,
                onClick = onBringToFront
            )
            GlossyIconButton(
                contentDescription = stringResource(R.string.sticker_delete),
                icon = Icons.Rounded.DeleteOutline,
                visualSize = 40.dp,
                style = GlossyStyle.DestructiveJewel,
                onClick = onDelete
            )
            GlossyPillButton(
                text = stringResource(R.string.common_done),
                leadingIcon = Icons.Rounded.Check,
                style = GlossyStyle.PrimaryJewel,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                onClick = onDone
            )
        }
    }
}
