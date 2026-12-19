package com.example.drawingo.designsystem.components.glossy

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.drawingo.theme.CoralGlossBottom
import com.example.drawingo.theme.CoralGlossTop
import com.example.drawingo.theme.IrisDarkBottom
import com.example.drawingo.theme.IrisDarkMid
import com.example.drawingo.theme.IrisDarkTop
import com.example.drawingo.theme.IrisGlossBottom
import com.example.drawingo.theme.IrisGlossMid
import com.example.drawingo.theme.IrisGlossTop
import com.example.drawingo.theme.IrisRim
import com.example.drawingo.theme.IrisSoftBottom
import com.example.drawingo.theme.IrisSoftTop
import com.example.drawingo.theme.JadeGlossBottom
import com.example.drawingo.theme.JadeGlossTop
import com.example.drawingo.theme.LocalDrawingoDarkTheme
import com.example.drawingo.theme.LocalReducedMotion

enum class GlossyStyle {
    PrimaryJewel,
    Porcelain,
    TonalAccent,
    SuccessJewel,
    DestructiveJewel,
    FrostedCamera
}

@Immutable
internal data class GlossyVisualTokens(
    val bodyGradient: List<Color>,
    val rimTop: Color,
    val rimMid: Color,
    val rimBottom: Color,
    val sheenTopAlpha: Float,
    val bottomBounceAlpha: Float,
    val shadowColor: Color,
    val contentColor: Color
)

internal fun glossyTokensFor(style: GlossyStyle, darkTheme: Boolean): GlossyVisualTokens {
    return when (style) {
        GlossyStyle.PrimaryJewel -> if (darkTheme) {
            // Inverted Alabaster Liquid Ceramic on Dark Obsidian canvas
            GlossyVisualTokens(
                bodyGradient = listOf(IrisDarkTop, IrisDarkMid, IrisDarkBottom),
                rimTop = Color.White,
                rimMid = Color(0xFFE2E8F4),
                rimBottom = Color(0xFFB7C3D8),
                sheenTopAlpha = 0.85f,
                bottomBounceAlpha = 0.30f,
                shadowColor = Color.Black,
                contentColor = Color(0xFF11141C)
            )
        } else {
            // Sculpted Piano-Obsidian Ceramic Gloss on Pure Gallery White
            GlossyVisualTokens(
                bodyGradient = listOf(IrisGlossTop, IrisGlossMid, IrisGlossBottom),
                rimTop = Color.White.copy(alpha = 0.44f),
                rimMid = Color.White.copy(alpha = 0.14f),
                rimBottom = Color.Black.copy(alpha = 0.55f),
                sheenTopAlpha = 0.34f,
                bottomBounceAlpha = 0.12f,
                shadowColor = Color(0xFF0E1320),
                contentColor = Color.White
            )
        }

        GlossyStyle.Porcelain -> if (darkTheme) {
            GlossyVisualTokens(
                bodyGradient = listOf(Color(0xFF2E3446), Color(0xFF232836), Color(0xFF191D28)),
                rimTop = Color.White.copy(alpha = 0.28f),
                rimMid = Color(0xFF434B63),
                rimBottom = Color.Black.copy(alpha = 0.50f),
                sheenTopAlpha = 0.18f,
                bottomBounceAlpha = 0.06f,
                shadowColor = Color.Black,
                contentColor = Color.White
            )
        } else {
            GlossyVisualTokens(
                bodyGradient = listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFE), Color(0xFFE9EFF8)),
                rimTop = Color(0xFFE7EDF7),
                rimMid = Color(0xFFCFD8E8),
                rimBottom = Color(0xFFB1BDD3),
                sheenTopAlpha = 0.96f,
                bottomBounceAlpha = 0.52f,
                shadowColor = Color(0xFF182238),
                contentColor = Color(0xFF12151E)
            )
        }

        GlossyStyle.TonalAccent -> if (darkTheme) {
            GlossyVisualTokens(
                bodyGradient = listOf(Color(0xFF3A4259), Color(0xFF2E3548), Color(0xFF242A3A)),
                rimTop = Color.White.copy(alpha = 0.34f),
                rimMid = Color(0xFF56607B),
                rimBottom = Color.Black.copy(alpha = 0.40f),
                sheenTopAlpha = 0.24f,
                bottomBounceAlpha = 0.08f,
                shadowColor = Color.Black,
                contentColor = Color.White
            )
        } else {
            GlossyVisualTokens(
                bodyGradient = listOf(Color(0xFFF3F6FC), Color(0xFFE8EEF8), Color(0xFFDCE4F2)),
                rimTop = Color.White,
                rimMid = Color(0xFFC2CEE2),
                rimBottom = Color(0xFFA6B4CC),
                sheenTopAlpha = 0.85f,
                bottomBounceAlpha = 0.36f,
                shadowColor = Color(0xFF182238),
                contentColor = Color(0xFF12151E)
            )
        }

        GlossyStyle.SuccessJewel -> GlossyVisualTokens(
            bodyGradient = listOf(JadeGlossTop, Color(0xFF199F64), JadeGlossBottom),
            rimTop = Color.White.copy(alpha = 0.52f),
            rimMid = Color.White.copy(alpha = 0.14f),
            rimBottom = Color.Black.copy(alpha = 0.16f),
            sheenTopAlpha = 0.40f,
            bottomBounceAlpha = 0.10f,
            shadowColor = JadeGlossBottom,
            contentColor = Color.White
        )

        GlossyStyle.DestructiveJewel -> GlossyVisualTokens(
            bodyGradient = listOf(CoralGlossTop, Color(0xFFD6383D), CoralGlossBottom),
            rimTop = Color.White.copy(alpha = 0.52f),
            rimMid = Color.White.copy(alpha = 0.14f),
            rimBottom = Color.Black.copy(alpha = 0.18f),
            sheenTopAlpha = 0.40f,
            bottomBounceAlpha = 0.10f,
            shadowColor = CoralGlossBottom,
            contentColor = Color.White
        )

        GlossyStyle.FrostedCamera -> GlossyVisualTokens(
            bodyGradient = listOf(
                Color(0xFF1C202E).copy(alpha = 0.78f),
                Color(0xFF121520).copy(alpha = 0.84f)
            ),
            rimTop = Color.White.copy(alpha = 0.34f),
            rimMid = Color.White.copy(alpha = 0.16f),
            rimBottom = Color.Black.copy(alpha = 0.40f),
            sheenTopAlpha = 0.20f,
            bottomBounceAlpha = 0.06f,
            shadowColor = Color.Black,
            contentColor = Color.White
        )
    }
}

/**
 * Applies Drawingo's 4-layer "Porcelain Gloss" surface treatment:
 * 1. Tinted diffused ambient/contact shadow
 * 2. Smooth vertical ceramic/jewel luminance gradient
 * 3. Upper-half specular gloss sheen + subtle lower bounce light
 * 4. Luminous top-to-bottom 1dp inner rim with spring press compression
 */
fun Modifier.porcelainGloss(
    style: GlossyStyle,
    shape: Shape = CircleShape,
    pressed: Boolean = false,
    enabled: Boolean = true,
    restingElevation: Dp = 7.dp
): Modifier = composed {
    val darkTheme = LocalDrawingoDarkTheme.current
    val reducedMotion = LocalReducedMotion.current
    val tokens = remember(style, darkTheme) { glossyTokensFor(style, darkTheme) }

    val targetElevation = when {
        !enabled -> 1.dp
        pressed -> 2.dp
        else -> restingElevation
    }
    val targetScale = if (pressed && enabled && !reducedMotion) 0.96f else 1f

    val elevation by animateDpAsState(
        targetValue = targetElevation,
        animationSpec = spring(stiffness = 700f),
        label = "glossElevation"
    )
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 700f),
        label = "glossScale"
    )

    val rimBrush = remember(tokens) {
        Brush.verticalGradient(listOf(tokens.rimTop, tokens.rimMid, tokens.rimBottom))
    }

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            alpha = if (enabled) 1f else 0.52f
        }
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = tokens.shadowColor.copy(alpha = if (darkTheme) 0.36f else 0.18f),
            spotColor = tokens.shadowColor.copy(alpha = if (darkTheme) 0.48f else 0.26f)
        )
        .clip(shape)
        .drawWithCache {
            val baseBrush = Brush.verticalGradient(tokens.bodyGradient)
            val sheenAlpha = if (pressed) tokens.sheenTopAlpha * 0.72f else tokens.sheenTopAlpha
            val sheenHeight = size.height * 0.48f
            val sheenInset = 1.5.dp.toPx()
            val sheenBrush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = sheenAlpha),
                    0.75f to Color.White.copy(alpha = sheenAlpha * 0.16f),
                    1.0f to Color.Transparent
                ),
                startY = sheenInset,
                endY = sheenInset + sheenHeight
            )
            val bounceHeight = size.height * 0.20f
            val bounceBrush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    1.0f to Color.White.copy(alpha = tokens.bottomBounceAlpha)
                ),
                startY = size.height - bounceHeight,
                endY = size.height
            )
            onDrawBehind {
                drawRect(brush = baseBrush)
                val w = (size.width - sheenInset * 2f).coerceAtLeast(0f)
                if (w > 0f && sheenHeight > 0f) {
                    val corner = (sheenHeight * 0.5f).coerceAtMost(w * 0.5f)
                    drawRoundRect(
                        brush = sheenBrush,
                        topLeft = Offset(sheenInset, sheenInset),
                        size = Size(w, sheenHeight),
                        cornerRadius = CornerRadius(corner, corner)
                    )
                }
                if (tokens.bottomBounceAlpha > 0f) {
                    drawRect(
                        brush = bounceBrush,
                        topLeft = Offset(0f, size.height - bounceHeight),
                        size = Size(size.width, bounceHeight)
                    )
                }
            }
        }
        .border(width = 1.dp, brush = rimBrush, shape = shape)
}
