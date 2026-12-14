package com.example.drawingo.util

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawnStroke
import org.junit.Assert.assertEquals
import org.junit.Test

class StrokeMapperTest {

    @Test
    fun `toEntity and fromEntity preserves points pressures and tool properties`() {
        val originalStroke = DrawnStroke(
            id = 42L,
            color = Color.Red,
            strokeWidth = 12.5f,
            alpha = 0.9f,
            tool = DrawingTool.BRUSH,
            points = listOf(Offset(100f, 200f), Offset(150f, 250f)),
            pressures = listOf(0.5f, 0.8f),
            text = null
        )

        val entity = StrokeMapper.toEntity(originalStroke, projectId = 1L, layerId = 2L, frameIndex = 0, orderIndex = 0)
        assertEquals("BRUSH", entity.tool)

        val restoredStroke = StrokeMapper.fromEntity(entity, strokeId = 42L)
        assertEquals(originalStroke.tool, restoredStroke.tool)
        assertEquals(originalStroke.strokeWidth, restoredStroke.strokeWidth, 0.01f)
        assertEquals(originalStroke.alpha, restoredStroke.alpha, 0.01f)
        assertEquals(originalStroke.points.size, restoredStroke.points.size)
        assertEquals(originalStroke.points[0].x, restoredStroke.points[0].x, 0.1f)
        assertEquals(originalStroke.points[0].y, restoredStroke.points[0].y, 0.1f)
    }

    @Test
    fun `toEntity and fromEntity preserves Offset Unspecified subpath separators for fills`() {
        val fillStroke = DrawnStroke(
            id = 99L,
            color = Color.Blue,
            tool = DrawingTool.FILL,
            points = listOf(Offset(10f, 10f), Offset(50f, 10f), Offset.Unspecified, Offset(20f, 20f))
        )

        val entity = StrokeMapper.toEntity(fillStroke, projectId = 1L, layerId = 1L, frameIndex = 0, orderIndex = 0)
        val restored = StrokeMapper.fromEntity(entity, strokeId = 99L)

        assertEquals(4, restored.points.size)
        assertEquals(Offset(10f, 10f), restored.points[0])
        assertEquals(Offset.Unspecified, restored.points[2])
        assertEquals(Offset(20f, 20f), restored.points[3])
    }
}
