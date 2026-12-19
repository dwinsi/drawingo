package com.example.drawingo.ui.previews

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE],
    qualifiers = "w390dp-h844dp-xhdpi"
)
class PorcelainGlossPreviewCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val outputDir = File("build/reports/preview-captures")

    private fun capture(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        outputDir.mkdirs()
        composeTestRule.setContent(content)
        composeTestRule.waitForIdle()
        val bitmap = composeTestRule.onRoot().captureToImage().asAndroidBitmap()
        val file = File(outputDir, "$name.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    @Test
    fun renderGlossyDesignSystemLight() = capture("01_glossy_kit_light") {
        GlossyDesignSystemLightPreview()
    }

    @Test
    fun renderGlossyDesignSystemDark() = capture("02_glossy_kit_dark") {
        GlossyDesignSystemDarkPreview()
    }

    @Test
    fun renderCanvasCollapsed() = capture("03_canvas_collapsed") {
        CanvasStudioCollapsedPreview()
    }

    @Test
    fun renderCanvasExpanded() = capture("04_canvas_expanded") {
        CanvasStudioExpandedPreview()
    }

    @Test
    fun renderAnimationDock() = capture("05_animation_dock") {
        AnimationDockPreview()
    }

    @Test
    fun renderGalleryAndPassport() = capture("06_gallery_passport") {
        GalleryAndPassportChromePreview()
    }

    @Test
    fun renderVisualHsvColorPicker() = capture("07_hsv_color_picker") {
        VisualHsvColorPickerPreview()
    }

    @Test
    fun renderGlossyLayersPanel() = capture("08_layers_panel") {
        GlossyLayersPanelPreview()
    }

    @Test
    fun renderMovableStickerCanvas() = capture("09_movable_sticker") {
        MovableStickerCanvasPreview()
    }

    @Test
    fun renderAtelierStudioMenuSheet() = capture("10_studio_menu_sheet") {
        AtelierStudioMenuSheetPreview()
    }

    @Test
    fun renderArStickerCameraStudio() = capture("11_ar_sticker_camera") {
        ArStickerCameraStudioPreview()
    }
}
