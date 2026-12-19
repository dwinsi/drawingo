package com.example.drawingo.ui.previews

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.drawingo.ar.ui.ArCameraStudioDock
import com.example.drawingo.ar.ui.ArPlacedSticker
import com.example.drawingo.ar.ui.ArStageMode
import com.example.drawingo.ar.ui.ArStickerStyle
import com.example.drawingo.ar.ui.DrawingoObjectDockControls
import com.example.drawingo.designsystem.components.glossy.GlossyChip
import com.example.drawingo.designsystem.components.glossy.GlossyColorOrb
import com.example.drawingo.designsystem.components.glossy.GlossyDockSurface
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossySegmentItem
import com.example.drawingo.designsystem.components.glossy.GlossySegmentedControl
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.model.CanvasPaperStyle
import com.example.drawingo.model.CanvasSticker
import com.example.drawingo.model.DrawingFrame
import com.example.drawingo.model.DrawingLayer
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawingoPalette
import com.example.drawingo.model.DrawnStroke
import com.example.drawingo.model.SymmetryMode
import com.example.drawingo.theme.AtelierSelectionBlue
import com.example.drawingo.theme.DrawingoTheme
import com.example.drawingo.theme.DrawingoThemeMode
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import com.example.drawingo.ui.AnimationBottomDock
import com.example.drawingo.ui.ColorMixerCardContent
import com.example.drawingo.ui.DrawingViewModel
import com.example.drawingo.ui.DrawingViewModel.QuickMagicPreset
import com.example.drawingo.ui.GalleryStudioTile
import com.example.drawingo.ui.GlossyCanvasTopHud
import com.example.drawingo.ui.GlossyStickerActionBar
import com.example.drawingo.ui.LayersPanelContent
import com.example.drawingo.ui.LiveBrushSizeBubble
import com.example.drawingo.ui.StudioMenuSheetContent
import com.example.drawingo.ui.StudioToolDock
import com.example.drawingo.ui.drawStickerSelectionOverlay

/**
 * 1. Porcelain Gloss Design System Kit (Pure White Light & Obsidian Glass Dark)
 */
@Preview(name = "Porcelain Gloss - Light", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
fun GlossyDesignSystemLightPreview() {
    DrawingoTheme(themeMode = DrawingoThemeMode.LIGHT) {
        GlossyKitShowcase()
    }
}

@Preview(name = "Obsidian Glass - Dark", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
fun GlossyDesignSystemDarkPreview() {
    DrawingoTheme(themeMode = DrawingoThemeMode.DARK) {
        GlossyKitShowcase()
    }
}

@Composable
private fun GlossyKitShowcase() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioSurface)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Atelier Liquid Ceramic", style = MaterialTheme.typography.headlineMedium, color = StudioText)

        // Pill Buttons
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlossyPillButton(
                text = "New canvas",
                leadingIcon = Icons.Rounded.Brush,
                style = GlossyStyle.PrimaryJewel,
                onClick = {}
            )
            GlossyPillButton(
                text = "From photo",
                leadingIcon = Icons.Rounded.PhotoLibrary,
                style = GlossyStyle.Porcelain,
                onClick = {}
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlossyPillButton(
                text = "Selected",
                leadingIcon = Icons.Rounded.AutoAwesome,
                style = GlossyStyle.TonalAccent,
                onClick = {}
            )
            GlossyPillButton(
                text = "Clear",
                leadingIcon = Icons.Rounded.DeleteSweep,
                style = GlossyStyle.DestructiveJewel,
                onClick = {}
            )
            GlossyPillButton(
                text = "Ready",
                leadingIcon = Icons.Rounded.Check,
                style = GlossyStyle.SuccessJewel,
                onClick = {}
            )
        }

        // Icon Orbs
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            GlossyIconButton(contentDescription = "Gallery", icon = Icons.Rounded.GridView, onClick = {})
            GlossyIconButton(contentDescription = "Undo", icon = Icons.AutoMirrored.Rounded.Undo, onClick = {})
            GlossyIconButton(contentDescription = "Redo", icon = Icons.AutoMirrored.Rounded.Redo, enabled = false, onClick = {})
            GlossyIconButton(contentDescription = "Layers", icon = Icons.Rounded.Layers, selected = true, onClick = {})
            GlossyIconButton(contentDescription = "Save", icon = Icons.Rounded.Download, style = GlossyStyle.PrimaryJewel, onClick = {})
            GlossyIconButton(contentDescription = "Camera", icon = Icons.Rounded.WbSunny, style = GlossyStyle.FrostedCamera, onClick = {})
        }

        // Segmented Control
        GlossySegmentedControl(
            items = listOf(
                GlossySegmentItem("Size & BG", Icons.Rounded.Crop),
                GlossySegmentItem("Lighting", Icons.Rounded.WbSunny),
                GlossySegmentItem("Details", Icons.Rounded.Tune)
            ),
            selectedIndex = 0,
            onSelected = {},
            modifier = Modifier.fillMaxWidth()
        )

        // Chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlossyChip(label = "S", selected = false, onClick = {})
            GlossyChip(label = "M", selected = true, onClick = {})
            GlossyChip(label = "L", selected = false, onClick = {})
            GlossyChip(label = "Bounce", leadingIcon = Icons.Rounded.AutoAwesome, selected = true, selectedStyle = GlossyStyle.PrimaryJewel, onClick = {})
        }

        // Jewel Color Orbs (including Yellow & White contrast check)
        GlossyDockSurface(shape = RoundedCornerShape(24.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(
                    DrawingoPalette.grid[0][0] to "Black",
                    DrawingoPalette.grid[0][1] to "Red",
                    DrawingoPalette.grid[0][3] to "Yellow",
                    DrawingoPalette.grid[0][5] to "Blue",
                    DrawingoPalette.grid[0][6] to "Purple",
                    Color.White to "White"
                ).forEachIndexed { idx, (color, name) ->
                    GlossyColorOrb(
                        color = color,
                        selected = idx == 2 || idx == 4 || idx == 5,
                        colorName = name,
                        onClick = {},
                        touchSize = 46.dp
                    )
                }
            }
        }

        // Cutout Motion Dock
        DrawingoObjectDockControls(selectedMotion = "BOUNCE", onMotionSelected = {})
    }
}

/**
 * 2. Pure White Canvas Studio — Collapsed Dock & 2-Cluster Glossy Top HUD
 */
@Preview(name = "Canvas Studio - Collapsed Dock", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun CanvasStudioCollapsedPreview() {
    DrawingoTheme(themeMode = DrawingoThemeMode.LIGHT) {
        PreviewCanvasScaffold(dockExpanded = false)
    }
}

/**
 * 3. Pure White Canvas Studio — Expanded Dock (9 Tools + Live Material Previews + Size Controls)
 */
@Preview(name = "Canvas Studio - Expanded Dock", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun CanvasStudioExpandedPreview() {
    DrawingoTheme(themeMode = DrawingoThemeMode.LIGHT) {
        PreviewCanvasScaffold(dockExpanded = true)
    }
}

@Composable
private fun PreviewCanvasScaffold(dockExpanded: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Sample graceful strokes on crisp pure white paper
        Canvas(modifier = Modifier.fillMaxSize()) {
            val wave1 = Path().apply {
                moveTo(size.width * 0.14f, size.height * 0.44f)
                cubicTo(
                    size.width * 0.34f, size.height * 0.28f,
                    size.width * 0.62f, size.height * 0.54f,
                    size.width * 0.84f, size.height * 0.36f
                )
            }
            drawPath(
                path = wave1,
                color = Color(0xFF6342AD).copy(alpha = 0.72f),
                style = Stroke(width = 26f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val wave2 = Path().apply {
                moveTo(size.width * 0.22f, size.height * 0.50f)
                cubicTo(
                    size.width * 0.44f, size.height * 0.38f,
                    size.width * 0.60f, size.height * 0.58f,
                    size.width * 0.78f, size.height * 0.46f
                )
            }
            drawPath(
                path = wave2,
                color = Color(0xFF38BDF8).copy(alpha = 0.62f),
                style = Stroke(width = 18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // Sculpted 2-Capsule Atelier Top HUD (with Zoom 140% reset pill on expanded preview)
        GlossyCanvasTopHud(
            canUndo = true,
            canRedo = false,
            isAnimationDockVisible = false,
            symmetryMode = if (dockExpanded) SymmetryMode.VERTICAL else SymmetryMode.NONE,
            canvasScale = if (dockExpanded) 1.4f else 1.0f,
            canvasOffsetX = 0f,
            canvasOffsetY = 0f,
            saveStatus = DrawingViewModel.ProjectSaveStatus.SAVED,
            hasActiveProject = true,
            onGalleryClick = {},
            onUndo = {},
            onRedo = {},
            onResetZoom = {},
            onLayersClick = {},
            onToggleAnimationDock = {},
            onOpenStudioMenu = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .align(Alignment.TopCenter)
        )

        if (dockExpanded) {
            LiveBrushSizeBubble(
                tool = DrawingTool.WATERCOLOR,
                strokeWidth = 36f,
                color = DrawingoPalette.grid[0][5],
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 318.dp)
            )
        }

        StudioToolDock(
            selectedTool = DrawingTool.WATERCOLOR,
            selectedStrokeWidth = 36f,
            selectedEraserWidth = 96f,
            selectedColor = DrawingoPalette.grid[0][5],
            isExpanded = dockExpanded,
            onExpandedChange = {},
            onColorSelected = {},
            onToolSelected = {},
            onStrokeWidthSelected = {},
            onEraserWidthSelected = {},
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

/**
 * 4. Animation Bottom Dock Preview (Flipbook + Motion Tabs on Pure White Canvas)
 */
@Preview(name = "Animation Dock - Flipbook & Motion", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
fun AnimationDockPreview() {
    DrawingoTheme(themeMode = DrawingoThemeMode.LIGHT) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.Bottom)
        ) {
            AnimationBottomDock(
                selectedTab = 0,
                currentFrameIndex = 1,
                frameCount = 4,
                isPlaying = false,
                playbackFps = 12,
                onionSkinEnabled = true,
                activePresets = emptySet(),
                canReplay = true,
                isReplayPlaying = false,
                replayProgress = 0.45f,
                onFrameSelect = {},
                onAddFrame = {},
                onDuplicateFrame = {},
                onDeleteFrame = {},
                onTogglePlayback = {},
                onPlaybackFpsChange = {},
                onToggleOnionSkin = {},
                onTogglePreset = {},
                onClearPresets = {},
                onToggleReplay = {},
                onReplaySeek = {},
                onResetReplay = {},
                onClose = {}
            )

            AnimationBottomDock(
                selectedTab = 2,
                currentFrameIndex = 0,
                frameCount = 2,
                isPlaying = false,
                playbackFps = 12,
                onionSkinEnabled = false,
                activePresets = setOf(QuickMagicPreset.SPARKLE, QuickMagicPreset.BOUNCE),
                canReplay = true,
                isReplayPlaying = false,
                replayProgress = 0f,
                onFrameSelect = {},
                onAddFrame = {},
                onDuplicateFrame = {},
                onDeleteFrame = {},
                onTogglePlayback = {},
                onPlaybackFpsChange = {},
                onToggleOnionSkin = {},
                onTogglePreset = {},
                onClearPresets = {},
                onToggleReplay = {},
                onReplaySeek = {},
                onResetReplay = {},
                onClose = {}
            )
        }
    }
}

/**
 * 5. Studio Gallery & Passport Sticky Footer Preview (Pure White Surface)
 */
@Preview(name = "Gallery & Passport Chrome", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun GalleryAndPassportChromePreview() {
    DrawingoTheme(themeMode = DrawingoThemeMode.LIGHT) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(StudioSurface)
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Gallery Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlossyIconButton(contentDescription = "Back", icon = Icons.AutoMirrored.Rounded.ArrowBack, visualSize = 42.dp, onClick = {})
                        Column {
                            Text("DRAWINGO", color = StudioAccentUi, style = MaterialTheme.typography.labelSmall)
                            Text("Your drawings", color = StudioText, style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                    Text(
                        text = "4 drawings",
                        color = StudioMutedText,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(StudioControl)
                            .border(1.dp, StudioOutline, CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Zero-clipping 2-row Atelier Studio Launcher
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlossyPillButton(text = "New canvas", leadingIcon = Icons.Rounded.Brush, style = GlossyStyle.PrimaryJewel, modifier = Modifier.weight(1.15f), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp), onClick = {})
                        GlossyPillButton(text = "From photo", leadingIcon = Icons.Rounded.PhotoLibrary, style = GlossyStyle.Porcelain, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp), onClick = {})
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GalleryStudioTile(title = "Cutout Stickers", subtitle = "Isolate & place", icon = Icons.Rounded.AutoFixHigh, onClick = {}, modifier = Modifier.weight(1f))
                        GalleryStudioTile(title = "Passport Photo", subtitle = "3 official sizes", icon = Icons.Rounded.Badge, onClick = {}, modifier = Modifier.weight(1f))
                    }
                }

                // Sample 2-column portrait gallery cards
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    listOf("Sunset Sketch" to "Edited Dec 18, 2026", "Watercolor Bird" to "Edited Dec 15, 2026").forEach { (title, date) ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .shadow(4.dp, RoundedCornerShape(22.dp), ambientColor = Color(0xFF1E2942).copy(alpha = 0.12f)),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = StudioSurface),
                            border = BorderStroke(1.dp, StudioOutline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(170.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(StudioControl)
                                            .border(1.dp, StudioOutline, RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Brush, contentDescription = null, tint = StudioMutedText, modifier = Modifier.size(30.dp))
                                    }
                                    GlossyIconButton(
                                        contentDescription = "Options",
                                        icon = Icons.Rounded.MoreHoriz,
                                        visualSize = 34.dp,
                                        iconSize = 18.dp,
                                        restingElevation = 4.dp,
                                        onClick = {},
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(title, style = MaterialTheme.typography.titleSmall, color = StudioText, maxLines = 1)
                                    Text(date, style = MaterialTheme.typography.bodySmall, color = StudioMutedText, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // Passport Studio Sticky Glossy Export Footer
            GlossyDockSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlossyPillButton(
                        text = "Open in canvas",
                        leadingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                        style = GlossyStyle.Porcelain,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        onClick = {}
                    )
                    GlossyPillButton(
                        text = "Save all 3 sizes",
                        leadingIcon = Icons.Rounded.Download,
                        style = GlossyStyle.PrimaryJewel,
                        modifier = Modifier.weight(1f),
                        onClick = {}
                    )
                }
            }
        }
    }
}

/**
 * 6. Visual HSV Color Picker & Glossy Layers Sheet (with Live Vector Thumbnails)
 */
@Preview(name = "Visual HSV Color Picker", showBackground = true, widthDp = 390, heightDp = 640)
@Composable
fun VisualHsvColorPickerPreview() {
    DrawingoTheme(themeMode = DrawingoThemeMode.LIGHT) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F6FA))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            ColorMixerCardContent(
                initialColor = Color(0xFF0066FF),
                onColorMixed = {},
                onDismiss = {}
            )
        }
    }
}

@Preview(name = "Glossy Layers Panel", showBackground = true, widthDp = 390, heightDp = 620)
@Composable
fun GlossyLayersPanelPreview() {
    DrawingoTheme(themeMode = DrawingoThemeMode.LIGHT) {
        val sampleLayers = listOf(
            DrawingLayer(
                id = 1L,
                name = "Foreground Ink",
                isVisible = true,
                opacity = 0.88f,
                frames = listOf(
                    DrawingFrame(
                        strokes = listOf(
                            DrawnStroke(
                                id = 1L,
                                color = Color(0xFF6342AD),
                                strokeWidth = 18f,
                                tool = DrawingTool.PEN,
                                points = listOf(Offset(20f, 80f), Offset(60f, 30f), Offset(110f, 90f), Offset(150f, 40f))
                            ),
                            DrawnStroke(
                                id = 2L,
                                color = Color(0xFF38BDF8),
                                strokeWidth = 14f,
                                tool = DrawingTool.WATERCOLOR,
                                points = listOf(Offset(30f, 110f), Offset(90f, 70f), Offset(140f, 105f))
                            )
                        )
                    )
                )
            ),
            DrawingLayer(
                id = 2L,
                name = "Warm Wash",
                isVisible = true,
                opacity = 0.65f,
                frames = listOf(
                    DrawingFrame(
                        strokes = listOf(
                            DrawnStroke(
                                id = 3L,
                                color = Color(0xFFFF8000),
                                strokeWidth = 28f,
                                tool = DrawingTool.WATERCOLOR,
                                points = listOf(Offset(20f, 40f), Offset(120f, 55f), Offset(160f, 120f))
                            )
                        )
                    )
                )
            ),
            DrawingLayer(
                id = 3L,
                name = "Sketch Guide",
                isVisible = false,
                opacity = 1.0f,
                frames = listOf(DrawingFrame())
            )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(StudioSurface)
                .padding(20.dp)
        ) {
            LayersPanelContent(
                layers = sampleLayers,
                selectedLayerId = 1L,
                currentFrameIndex = 0,
                onAddLayer = {},
                onSelectLayer = {},
                onToggleVisibility = {},
                onDeleteLayer = {},
                onOpacityChange = { _, _ -> }
            )
        }
    }
}

/**
 * 7. Movable Canvas Sticker Selection Frame, Corner Handle & Floating Porcelain Gloss Bar
 */
@Preview(name = "Movable Canvas Sticker", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun MovableStickerCanvasPreview() {
    DrawingoTheme(themeMode = DrawingoThemeMode.LIGHT) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            val selectionAccent = StudioAccentUi
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.44f)
                val sticker = CanvasSticker(
                    id = 1L,
                    imagePath = "preview_cutout.png",
                    centerX = center.x,
                    centerY = center.y,
                    width = size.width * 0.46f,
                    height = size.width * 0.46f,
                    rotationDegrees = -8f,
                    scale = 1.0f
                )

                // Soft decorative cutout sticker illustration (warm pastel badge + cute mountain & sun)
                withTransform({
                    translate(sticker.centerX, sticker.centerY)
                    rotate(sticker.rotationDegrees, pivot = Offset.Zero)
                }) {
                    val w = sticker.width
                    val h = sticker.height
                    drawRoundRect(
                        color = Color(0xFFFFF4D6),
                        topLeft = Offset(-w / 2f, -h / 2f),
                        size = androidx.compose.ui.geometry.Size(w, h),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(42f, 42f)
                    )
                    drawCircle(
                        color = Color(0xFFFFB703),
                        radius = w * 0.16f,
                        center = Offset(w * 0.2f, -h * 0.2f)
                    )
                    val mountain = Path().apply {
                        moveTo(-w * 0.36f, h * 0.28f)
                        lineTo(-w * 0.06f, -h * 0.08f)
                        lineTo(w * 0.14f, h * 0.12f)
                        lineTo(w * 0.28f, -h * 0.02f)
                        lineTo(w * 0.38f, h * 0.28f)
                        close()
                    }
                    drawPath(mountain, color = Color(0xFF4F46E5).copy(alpha = 0.85f))
                }

                // Playful hand-drawn stroke arcing over the sticker to show doodle-over-sticker layering
                val doodle = Path().apply {
                    moveTo(center.x - 180f, center.y + 110f)
                    cubicTo(
                        center.x - 90f, center.y - 160f,
                        center.x + 120f, center.y - 140f,
                        center.x + 190f, center.y + 80f
                    )
                }
                drawPath(
                    path = doodle,
                    color = Color(0xFFFF2A7A),
                    style = Stroke(width = 12f, cap = StrokeCap.Round)
                )

                // Live sticker selection overlay with crisp technical studio blue frame & corner handle
                drawStickerSelectionOverlay(sticker = sticker, accentColor = AtelierSelectionBlue, canvasScale = 1f)
            }

            // Sculpted 2-Capsule Atelier Top HUD
            GlossyCanvasTopHud(
                canUndo = true,
                canRedo = false,
                isAnimationDockVisible = false,
                symmetryMode = SymmetryMode.NONE,
                canvasScale = 1f,
                canvasOffsetX = 0f,
                canvasOffsetY = 0f,
                saveStatus = DrawingViewModel.ProjectSaveStatus.SAVED,
                hasActiveProject = false,
                onGalleryClick = {},
                onUndo = {},
                onRedo = {},
                onResetZoom = {},
                onLayersClick = {},
                onToggleAnimationDock = {},
                onOpenStudioMenu = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp)
                    .align(Alignment.TopCenter)
            )

            // Floating Porcelain Gloss Sticker Action Bar above bottom dock
            GlossyStickerActionBar(
                canBringToFront = true,
                onDuplicate = {},
                onBringToFront = {},
                onDelete = {},
                onDone = {},
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 112.dp)
            )

            StudioToolDock(
                selectedTool = DrawingTool.LASSO,
                selectedStrokeWidth = 24f,
                selectedEraserWidth = 96f,
                selectedColor = DrawingoPalette.grid[0][5],
                isExpanded = false,
                onExpandedChange = {},
                onColorSelected = {},
                onToolSelected = {},
                onStrokeWidthSelected = {},
                onEraserWidthSelected = {},
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

/**
 * 8. Atelier Visual Studio Menu Sheet (Live Paper Swatches, 4-Way Symmetry, Export, Preferences)
 */
@Preview(name = "Atelier Studio Menu Sheet", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun AtelierStudioMenuSheetPreview() {
    DrawingoTheme(themeMode = DrawingoThemeMode.LIGHT) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(StudioSurface)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            StudioMenuSheetContent(
                paperStyle = CanvasPaperStyle.GRID,
                symmetryMode = SymmetryMode.QUAD,
                themeMode = DrawingoThemeMode.LIGHT,
                reducedMotionEnabled = false,
                savedCutouts = emptyList(),
                onSelectPaperStyle = {},
                onSelectSymmetryMode = {},
                onSelectThemeMode = {},
                onToggleReducedMotion = {},
                onOpenCutoutStudio = {},
                onDropSavedCutout = {},
                onOpenPassportStudio = {},
                onFocusModeClick = {},
                onSaveProject = {},
                onExportClick = {},
                onClearRequest = {}
            )
        }
    }
}

/**
 * 9. AR Sticker Live Camera Studio Preview (Multi-Sticker Zoom/Rotate/Flip/Vinyl + Shutter + Atelier Dock)
 */
@Preview(name = "AR Sticker Camera Studio", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ArStickerCameraStudioPreview() {
    DrawingoTheme(themeMode = DrawingoThemeMode.LIGHT) {
        val dummyBitmap = android.graphics.Bitmap.createBitmap(120, 120, android.graphics.Bitmap.Config.ARGB_8888)
        val activeSticker = ArPlacedSticker(
            id = 1L,
            bitmap = dummyBitmap,
            scale = 1.25f,
            rotationDegrees = -12f,
            flipHorizontal = false,
            style = ArStickerStyle.VINYL,
            shadowEnabled = true
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Color(0xFF283449), Color(0xFF3E4F6B), Color(0xFF212B3D))
                    )
                )
        ) {
            // Simulated live camera viewfinder scene + Vinyl die-cut AR sticker + selection frame
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Soft bokeh sunlight spots in simulated camera viewfinder
                drawCircle(Color(0x33FFD166), radius = 140f, center = Offset(size.width * 0.22f, size.height * 0.24f))
                drawCircle(Color(0x2838BDF8), radius = 180f, center = Offset(size.width * 0.80f, size.height * 0.34f))

                val stickerCenter = Offset(size.width * 0.5f, size.height * 0.36f)
                val stickerW = size.width * 0.44f
                val stickerH = size.width * 0.44f

                // Grounded AR contact shadow
                drawOval(
                    color = Color.Black.copy(alpha = 0.36f),
                    topLeft = Offset(stickerCenter.x - stickerW * 0.36f, stickerCenter.y + stickerH * 0.44f),
                    size = androidx.compose.ui.geometry.Size(stickerW * 0.72f, 28f)
                )

                // Vinyl white die-cut sticker illustration tilted at -12 degrees
                withTransform({
                    translate(stickerCenter.x, stickerCenter.y)
                    rotate(-12f, pivot = Offset.Zero)
                }) {
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(-stickerW / 2f - 10f, -stickerH / 2f - 10f),
                        size = androidx.compose.ui.geometry.Size(stickerW + 20f, stickerH + 20f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(44f, 44f)
                    )
                    drawRoundRect(
                        color = Color(0xFFFFE7A8),
                        topLeft = Offset(-stickerW / 2f, -stickerH / 2f),
                        size = androidx.compose.ui.geometry.Size(stickerW, stickerH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(36f, 36f)
                    )
                    drawCircle(Color(0xFFFF8C42), radius = stickerW * 0.18f, center = Offset(stickerW * 0.18f, -stickerH * 0.18f))
                    val peak = Path().apply {
                        moveTo(-stickerW * 0.34f, stickerH * 0.28f)
                        lineTo(-stickerW * 0.04f, -stickerH * 0.10f)
                        lineTo(stickerW * 0.34f, stickerH * 0.28f)
                        close()
                    }
                    drawPath(peak, color = Color(0xFF2563EB))
                }

                // Crisp Atelier AR selection frame
                val previewSticker = CanvasSticker(
                    id = 1L,
                    imagePath = "",
                    centerX = stickerCenter.x,
                    centerY = stickerCenter.y,
                    width = stickerW + 22f,
                    height = stickerH + 22f,
                    rotationDegrees = -12f,
                    scale = 1f
                )
                drawStickerSelectionOverlay(sticker = previewSticker, accentColor = AtelierSelectionBlue, canvasScale = 1f)
            }

            // Frosted Top Camera Bar
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlossyIconButton(contentDescription = "Back", icon = Icons.AutoMirrored.Rounded.ArrowBack, style = GlossyStyle.FrostedCamera, visualSize = 40.dp, onClick = {})
                    GlossyPillButton(text = "Stickers (2)", leadingIcon = Icons.Rounded.PhotoLibrary, style = GlossyStyle.FrostedCamera, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp), onClick = {})
                    GlossyPillButton(text = "3s", leadingIcon = Icons.Rounded.Tune, style = GlossyStyle.TonalAccent, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp), onClick = {})
                    GlossyPillButton(text = "Canvas", leadingIcon = Icons.Rounded.AutoFixHigh, style = GlossyStyle.PrimaryJewel, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp), onClick = {})
                }
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Drag to move · Pinch to zoom & rotate",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x8812151E))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // Full Atelier AR Camera Studio Dock (Shutter + Transform sliders & quick chips)
            ArCameraStudioDock(
                activeSticker = activeSticker,
                stickerCount = 2,
                stageMode = ArStageMode.ARRANGE,
                doodleColor = Color.White,
                hasDoodles = false,
                isHarmonized = true,
                isCapturing = false,
                initialExpanded = true,
                onCaptureClick = {},
                onStageModeChange = {},
                onToggleHarmonize = {},
                onScaleChange = {},
                onRotationChange = {},
                onToggleFlip = {},
                onResetTransform = {},
                onDuplicateSticker = {},
                onDeleteSticker = {},
                onStyleSelected = {},
                onToggleShadow = {},
                onAlphaChange = {},
                onMotionSelected = {},
                onDoodleColorSelected = {},
                onUndoDoodle = {},
                onClearDoodles = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
