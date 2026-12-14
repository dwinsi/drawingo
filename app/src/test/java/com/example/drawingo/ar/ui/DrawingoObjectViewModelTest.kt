package com.example.drawingo.ar.ui

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawnStroke
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
class DrawingoObjectViewModelTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testViewModel_loadCutout_emitsReadyUiState() {
        val viewModel = DrawingoObjectViewModel()
        assertTrue(viewModel.uiState.value is DrawingoObjectUiState.Loading)

        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        viewModel.loadCutout(bitmap)

        val state = viewModel.uiState.value
        assertTrue(state is DrawingoObjectUiState.Ready)
        assertEquals(bitmap, (state as DrawingoObjectUiState.Ready).cutoutBitmap)
    }

    @Test
    fun testViewModel_applyMagicMotion_updatesSelectedMotionState() {
        val viewModel = DrawingoObjectViewModel()
        val bitmap = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)
        viewModel.loadCutout(bitmap)

        viewModel.applyMagicMotion("SWIM")

        val state = viewModel.uiState.value as DrawingoObjectUiState.Ready
        assertEquals("SWIM", state.selectedMotion)
    }

    @Test
    fun testViewModel_addStroke_updatesStrokesList() {
        val viewModel = DrawingoObjectViewModel()
        val bitmap = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)
        viewModel.loadCutout(bitmap)

        val stroke = DrawnStroke(
            id = 1L,
            color = Color.Red,
            tool = DrawingTool.PEN,
            points = listOf(Offset(0f, 0f), Offset(10f, 10f)),
            boundingBox = androidx.compose.ui.geometry.Rect(0f, 0f, 10f, 10f)
        )

        viewModel.addStroke(stroke)
        val state = viewModel.uiState.value as DrawingoObjectUiState.Ready
        assertEquals(1, state.strokes.size)
        assertEquals(stroke, state.strokes.first())
    }

    @Test
    fun testDockControls_motionSelection_triggersCallback() {
        var selectedMotion = "NONE"

        composeTestRule.setContent {
            DrawingoObjectDockControls(
                selectedMotion = selectedMotion,
                onMotionSelected = { selectedMotion = it }
            )
        }

        // Initially NONE
        assertEquals("NONE", selectedMotion)

        // Click Bounce
        composeTestRule.onNodeWithText("Bounce").performClick()
        assertEquals("BOUNCE", selectedMotion)

        // Click Swim
        composeTestRule.onNodeWithText("Swim").performClick()
        assertEquals("SWIM", selectedMotion)
    }

    @Test
    fun testComposeCanvas_rendersCutoutWithOverlaidStrokes() {
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        val stroke = DrawnStroke(
            id = 1L,
            color = Color.Blue,
            tool = DrawingTool.PEN,
            points = listOf(Offset(10f, 10f), Offset(50f, 50f)),
            boundingBox = androidx.compose.ui.geometry.Rect(10f, 10f, 50f, 50f)
        )

        val readyState = DrawingoObjectUiState.Ready(
            cutoutBitmap = bitmap,
            strokes = listOf(stroke)
        )

        composeTestRule.setContent {
            DrawingoObjectCanvasOverlay(
                uiState = readyState,
                onStrokeDrawn = {}
            )
        }

        // Just verify the Compose tree renders without crashing,
        // Since custom drawing via `Canvas` isn't fully queryable by standard semantics nodes
        composeTestRule.waitForIdle()
    }
}
