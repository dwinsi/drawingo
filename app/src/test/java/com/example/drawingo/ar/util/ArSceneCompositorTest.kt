package com.example.drawingo.ar.util

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.drawingo.ar.ui.ArPlacedSticker
import com.example.drawingo.ar.ui.ArStickerStyle
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawnStroke
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
class ArSceneCompositorTest {

    @Test
    fun `vinyl and glow styles expand bitmap bounds cleanly while natural preserves source`() {
        val source = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        source.eraseColor(AndroidColor.RED)

        val natural = ArStickerEffects.createStyledStickerBitmap(source, ArStickerStyle.NATURAL)
        assertEquals(source, natural)

        val vinyl = ArStickerEffects.createStyledStickerBitmap(source, ArStickerStyle.VINYL)
        assertTrue(vinyl.width > source.width)
        assertTrue(vinyl.height > source.height)

        val glow = ArStickerEffects.createStyledStickerBitmap(source, ArStickerStyle.GLOW)
        assertTrue(glow.width > source.width)
        assertTrue(glow.height > source.height)
    }

    @Test
    fun `compositeScene renders transformed stickers and doodles onto camera frame`() {
        val cameraFrame = Bitmap.createBitmap(400, 600, Bitmap.Config.ARGB_8888).apply {
            eraseColor(AndroidColor.DKGRAY)
        }
        val stickerBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888).apply {
            eraseColor(AndroidColor.YELLOW)
        }
        val sticker = ArPlacedSticker(
            id = 1L,
            bitmap = stickerBitmap,
            offsetX = 0f,
            offsetY = 0f,
            scale = 1.2f,
            rotationDegrees = 20f,
            flipHorizontal = true,
            style = ArStickerStyle.VINYL,
            shadowEnabled = true
        )
        val doodle = DrawnStroke(
            id = 10L,
            color = Color.Cyan,
            strokeWidth = 10f,
            tool = DrawingTool.PEN,
            points = listOf(Offset(50f, 50f), Offset(350f, 50f))
        )

        val composited = ArSceneCompositor.compositeScene(
            cameraBitmap = cameraFrame,
            viewportWidth = 400f,
            viewportHeight = 600f,
            stickers = listOf(sticker),
            strokes = listOf(doodle),
            isHarmonized = false
        )

        assertEquals(400, composited.width)
        assertEquals(600, composited.height)
        // Center pixel should now show the yellow sticker rather than the dark gray camera backdrop
        val centerPixel = composited.getPixel(200, 300)
        assertNotEquals(AndroidColor.DKGRAY, centerPixel)
    }
}
