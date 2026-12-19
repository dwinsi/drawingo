package com.example.drawingo.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.drawingo.R
import com.example.drawingo.data.DrawingoObjectEntity
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossySegmentItem
import com.example.drawingo.designsystem.components.glossy.GlossySegmentedControl
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.designsystem.components.glossy.GlossySwitch
import com.example.drawingo.designsystem.components.glossy.porcelainGloss
import com.example.drawingo.model.CanvasPaperStyle
import com.example.drawingo.model.SymmetryMode
import com.example.drawingo.theme.DrawingoThemeMode
import com.example.drawingo.theme.StudioAccentSoft
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Atelier Liquid Ceramic Studio Sheet (replaces the 14-item overflow DropdownMenu):
 * Organizes Studios, Live Paper Swatches, 4-Way Symmetry, 1-Tap Saved Cutout Stickers,
 * Export, Preferences (Appearance + Reduced Motion), and Clear Frame into a calm, scannable sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioMenuSheet(
    paperStyle: CanvasPaperStyle,
    symmetryMode: SymmetryMode,
    themeMode: DrawingoThemeMode,
    reducedMotionEnabled: Boolean,
    savedCutouts: List<DrawingoObjectEntity>,
    onDismiss: () -> Unit,
    onSelectPaperStyle: (CanvasPaperStyle) -> Unit,
    onSelectSymmetryMode: (SymmetryMode) -> Unit,
    onSelectThemeMode: (DrawingoThemeMode) -> Unit,
    onToggleReducedMotion: () -> Unit,
    onOpenCutoutStudio: () -> Unit,
    onDropSavedCutout: (Bitmap) -> Unit,
    onOpenPassportStudio: () -> Unit,
    onFocusModeClick: () -> Unit,
    onSaveProject: () -> Unit,
    onExportClick: (String) -> Unit,
    onClearRequest: () -> Unit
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
        StudioMenuSheetContent(
            paperStyle = paperStyle,
            symmetryMode = symmetryMode,
            themeMode = themeMode,
            reducedMotionEnabled = reducedMotionEnabled,
            savedCutouts = savedCutouts,
            onSelectPaperStyle = onSelectPaperStyle,
            onSelectSymmetryMode = onSelectSymmetryMode,
            onSelectThemeMode = onSelectThemeMode,
            onToggleReducedMotion = onToggleReducedMotion,
            onOpenCutoutStudio = { onDismiss(); onOpenCutoutStudio() },
            onDropSavedCutout = { bitmap -> onDismiss(); onDropSavedCutout(bitmap) },
            onOpenPassportStudio = { onDismiss(); onOpenPassportStudio() },
            onFocusModeClick = { onDismiss(); onFocusModeClick() },
            onSaveProject = { onDismiss(); onSaveProject() },
            onExportClick = { fmt -> onDismiss(); onExportClick(fmt) },
            onClearRequest = { onDismiss(); onClearRequest() },
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp)
        )
    }
}

@Composable
internal fun StudioMenuSheetContent(
    paperStyle: CanvasPaperStyle,
    symmetryMode: SymmetryMode,
    themeMode: DrawingoThemeMode,
    reducedMotionEnabled: Boolean,
    savedCutouts: List<DrawingoObjectEntity>,
    onSelectPaperStyle: (CanvasPaperStyle) -> Unit,
    onSelectSymmetryMode: (SymmetryMode) -> Unit,
    onSelectThemeMode: (DrawingoThemeMode) -> Unit,
    onToggleReducedMotion: () -> Unit,
    onOpenCutoutStudio: () -> Unit,
    onDropSavedCutout: (Bitmap) -> Unit,
    onOpenPassportStudio: () -> Unit,
    onFocusModeClick: () -> Unit,
    onSaveProject: () -> Unit,
    onExportClick: (String) -> Unit,
    onClearRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header + Quick Save / Focus pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ATELIER STUDIO",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioMutedText
                )
                Text(
                    text = "Canvas & Tools",
                    style = MaterialTheme.typography.titleLarge,
                    color = StudioText
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlossyPillButton(
                    text = "Focus",
                    leadingIcon = Icons.Rounded.CenterFocusWeak,
                    style = GlossyStyle.Porcelain,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    restingElevation = 4.dp,
                    onClick = onFocusModeClick
                )
                GlossyPillButton(
                    text = "Save",
                    leadingIcon = Icons.Rounded.Save,
                    style = GlossyStyle.PrimaryJewel,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    restingElevation = 5.dp,
                    onClick = onSaveProject
                )
            }
        }

        // Section 1: Creative Studios (2 sculptural ceramic cards)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StudioActionCard(
                title = "Cutout Stickers",
                subtitle = "Isolate & place",
                icon = Icons.Rounded.AutoFixHigh,
                onClick = onOpenCutoutStudio,
                modifier = Modifier.weight(1f)
            )
            StudioActionCard(
                title = "Passport Photo",
                subtitle = "3 official sizes",
                icon = Icons.Rounded.Badge,
                onClick = onOpenPassportStudio,
                modifier = Modifier.weight(1f)
            )
        }

        // Optional Section: 1-Tap Saved Cutout Stickers directly onto the active canvas
        if (savedCutouts.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Drop a saved sticker",
                        style = MaterialTheme.typography.labelLarge,
                        color = StudioText
                    )
                    Text(
                        text = "${savedCutouts.size} ready",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioMutedText
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    savedCutouts.take(10).forEach { cutout ->
                        SavedCutoutQuickTile(
                            imagePath = cutout.cutoutImagePath,
                            onDrop = onDropSavedCutout
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .porcelainGloss(
                                style = GlossyStyle.Porcelain,
                                shape = RoundedCornerShape(16.dp),
                                restingElevation = 3.dp
                            )
                            .clickable(onClick = onOpenCutoutStudio),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Create new sticker cutout",
                            tint = StudioText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Section 2: Live Visual Paper Style Cards
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Paper surface",
                style = MaterialTheme.typography.labelLarge,
                color = StudioText
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CanvasPaperStyle.entries.forEach { style ->
                    val isSelected = style == paperStyle
                    val label = when (style) {
                        CanvasPaperStyle.PURE_WHITE -> "White"
                        CanvasPaperStyle.GRID -> "Grid"
                        CanvasPaperStyle.RULED -> "Lined"
                        CanvasPaperStyle.KRAFT -> "Kraft"
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .porcelainGloss(
                                style = if (isSelected) GlossyStyle.TonalAccent else GlossyStyle.Porcelain,
                                shape = RoundedCornerShape(16.dp),
                                restingElevation = if (isSelected) 5.dp else 2.dp
                            )
                            .then(
                                if (isSelected) {
                                    Modifier.border(1.5.dp, StudioAccentUi, RoundedCornerShape(16.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .selectable(
                                selected = isSelected,
                                role = Role.RadioButton,
                                onClick = { onSelectPaperStyle(style) }
                            )
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MiniPaperSwatch(style = style)
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = StudioText,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Section 3: Instant 4-Way Symmetry Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Symmetry",
                style = MaterialTheme.typography.labelLarge,
                color = StudioText
            )
            val symmetryModes = listOf(
                SymmetryMode.NONE to "Off",
                SymmetryMode.HORIZONTAL to "Horiz",
                SymmetryMode.VERTICAL to "Vert",
                SymmetryMode.QUAD to "4-Way"
            )
            GlossySegmentedControl(
                items = symmetryModes.map { GlossySegmentItem(it.second) },
                selectedIndex = symmetryModes.indexOfFirst { it.first == symmetryMode }.coerceAtLeast(0),
                onSelected = { idx -> onSelectSymmetryMode(symmetryModes[idx].first) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Section 4: Export Artwork (PNG & JPEG)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Export to Photos",
                style = MaterialTheme.typography.labelLarge,
                color = StudioText
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossyPillButton(
                    text = "Export PNG",
                    leadingIcon = Icons.Rounded.Download,
                    style = GlossyStyle.Porcelain,
                    modifier = Modifier.weight(1f),
                    restingElevation = 4.dp,
                    onClick = { onExportClick("PNG") }
                )
                GlossyPillButton(
                    text = "Export JPEG",
                    leadingIcon = Icons.Rounded.Download,
                    style = GlossyStyle.Porcelain,
                    modifier = Modifier.weight(1f),
                    restingElevation = 4.dp,
                    onClick = { onExportClick("JPEG") }
                )
            }
        }

        // Section 5: Preferences (Appearance + Calm Reduced Motion Switch)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.labelLarge,
                color = StudioText
            )
            GlossySegmentedControl(
                items = DrawingoThemeMode.entries.map { GlossySegmentItem(it.label) },
                selectedIndex = DrawingoThemeMode.entries.indexOf(themeMode).coerceAtLeast(0),
                onSelected = { idx -> onSelectThemeMode(DrawingoThemeMode.entries[idx]) },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(StudioControl)
                    .border(1.dp, StudioOutline, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Reduced motion",
                        style = MaterialTheme.typography.titleSmall,
                        color = StudioText
                    )
                    Text(
                        text = "Pause button bounce & looping stroke motion",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioMutedText
                    )
                }
                GlossySwitch(
                    checked = reducedMotionEnabled,
                    onCheckedChange = { onToggleReducedMotion() }
                )
            }
        }

        // Footer: Destructive Clear Frame
        GlossyPillButton(
            text = stringResource(R.string.canvas_action_clear),
            leadingIcon = Icons.Rounded.DeleteSweep,
            style = GlossyStyle.DestructiveJewel,
            modifier = Modifier.fillMaxWidth(),
            restingElevation = 5.dp,
            onClick = onClearRequest
        )
    }
}

@Composable
private fun StudioActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .porcelainGloss(
                style = GlossyStyle.Porcelain,
                shape = RoundedCornerShape(20.dp),
                restingElevation = 5.dp
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(StudioAccentSoft)
                .border(1.dp, StudioOutline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = StudioText,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = StudioText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = StudioMutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SavedCutoutQuickTile(
    imagePath: String,
    onDrop: (Bitmap) -> Unit
) {
    val decoded by produceState<Bitmap?>(initialValue = null, key1 = imagePath) {
        value = withContext(Dispatchers.IO) {
            runCatching { BitmapFactory.decodeFile(imagePath) }.getOrNull()
        }
    }
    val bmp = decoded
    Box(
        modifier = Modifier
            .size(56.dp)
            .porcelainGloss(
                style = GlossyStyle.Porcelain,
                shape = RoundedCornerShape(16.dp),
                restingElevation = 4.dp
            )
            .clickable(enabled = bmp != null) {
                if (bmp != null) onDrop(bmp)
            }
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "Drop saved cutout onto canvas",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun MiniPaperSwatch(style: CanvasPaperStyle) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, StudioOutline, RoundedCornerShape(10.dp))
    ) {
        when (style) {
            CanvasPaperStyle.PURE_WHITE -> {
                drawRect(Color.White)
            }
            CanvasPaperStyle.GRID -> {
                drawRect(Color(0xFFFBFCFE))
                val step = 9.dp.toPx().toInt().coerceAtLeast(8)
                for (x in step until size.width.toInt() step step) {
                    drawLine(Color(0xFFDDE5F0), Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), 1f)
                }
                for (y in step until size.height.toInt() step step) {
                    drawLine(Color(0xFFDDE5F0), Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), 1f)
                }
            }
            CanvasPaperStyle.RULED -> {
                drawRect(Color.White)
                drawLine(Color(0xFFFFB4BC), Offset(10.dp.toPx(), 0f), Offset(10.dp.toPx(), size.height), 1.2f)
                val step = 9.dp.toPx().toInt().coerceAtLeast(8)
                for (y in step until size.height.toInt() step step) {
                    drawLine(Color(0xFF90CAF9).copy(alpha = 0.65f), Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), 1f)
                }
            }
            CanvasPaperStyle.KRAFT -> {
                drawRect(Color(0xFFD9BE9E))
                drawCircle(Color(0xFF8B5A2B).copy(alpha = 0.14f), radius = 2f, center = Offset(size.width * 0.3f, size.height * 0.4f))
                drawCircle(Color(0xFF8B5A2B).copy(alpha = 0.14f), radius = 2f, center = Offset(size.width * 0.72f, size.height * 0.65f))
            }
        }
    }
}
