package com.example.drawingo.ar.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.drawingo.designsystem.components.glossy.GlossyChip
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyStyle

private data class CutoutMotionOption(
    val id: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun DrawingoObjectDockControls(
    selectedMotion: String,
    onMotionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val motionOptions = listOf(
        CutoutMotionOption("NONE", "Off", Icons.Rounded.Block),
        CutoutMotionOption("BOUNCE", "Bounce", Icons.Rounded.SportsBasketball),
        CutoutMotionOption("SWIM", "Swim", Icons.Rounded.Waves),
        CutoutMotionOption("TWIRL", "Twirl", Icons.Rounded.Sync),
        CutoutMotionOption("FLOAT", "Float", Icons.Rounded.Air)
    )

    GlossyDockSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        shape = RoundedCornerShape(28.dp),
        elevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            motionOptions.forEach { option ->
                val isSelected = option.id == selectedMotion
                GlossyChip(
                    label = option.label,
                    leadingIcon = option.icon,
                    selected = isSelected,
                    selectedStyle = GlossyStyle.PrimaryJewel,
                    unselectedStyle = GlossyStyle.Porcelain,
                    onClick = { onMotionSelected(option.id) }
                )
            }
        }
    }
}
