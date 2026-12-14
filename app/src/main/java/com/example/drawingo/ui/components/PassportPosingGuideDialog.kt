package com.example.drawingo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.SentimentNeutral
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.drawingo.theme.StudioAccentSoft
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText

@Composable
fun PassportPosingGuideDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(onDismissRequest = onDismissRequest) {
        GlossyDockSurface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            elevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Header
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
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(StudioAccentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Face,
                                contentDescription = null,
                                tint = StudioAccentUi,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Posing guide",
                                style = MaterialTheme.typography.titleLarge,
                                color = StudioText
                            )
                            Text(
                                text = "Tips for clear passport photos",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioMutedText
                            )
                        }
                    }

                    GlossyIconButton(
                        contentDescription = "Close",
                        icon = Icons.Rounded.Close,
                        visualSize = 38.dp,
                        restingElevation = 3.dp,
                        onClick = onDismissRequest
                    )
                }

                // Checklist Items
                PosingGuideItem(
                    icon = Icons.Rounded.Face,
                    title = "Head straight & level",
                    description = "Look directly into the camera lens. Keep your head upright without tilting."
                )

                PosingGuideItem(
                    icon = Icons.Rounded.Visibility,
                    title = "Eyes open & visible",
                    description = "Keep both eyes open and clearly visible. Remove tinted glasses or sunglasses."
                )

                PosingGuideItem(
                    icon = Icons.Rounded.SentimentNeutral,
                    title = "Neutral expression",
                    description = "Keep a relaxed, neutral expression with your mouth closed."
                )

                PosingGuideItem(
                    icon = Icons.Rounded.LightMode,
                    title = "Even lighting",
                    description = "Face a soft light source so there are no harsh shadows under your eyes or chin."
                )

                PosingGuideItem(
                    icon = Icons.Rounded.CheckCircle,
                    title = "Centered head & shoulders",
                    description = "Align your face inside the oval guide and keep both shoulders level."
                )

                Spacer(Modifier.height(4.dp))

                GlossyPillButton(
                    text = "Got it",
                    style = GlossyStyle.PrimaryJewel,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onDismissRequest
                )
            }
        }
    }
}

@Composable
private fun PosingGuideItem(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(StudioControl)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(StudioAccentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = StudioAccentUi, modifier = Modifier.size(20.dp))
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = StudioText
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = StudioMutedText,
                lineHeight = 16.sp
            )
        }
    }
}
