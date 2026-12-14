package com.example.drawingo.util

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.drawingo.data.StrokeEntity
import com.example.drawingo.model.DrawingTool
import com.example.drawingo.model.DrawnStroke
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken

object StrokeMapper {
    private val gson = Gson()

    fun toEntity(stroke: DrawnStroke, projectId: Long, layerId: Long, frameIndex: Int, orderIndex: Int): StrokeEntity {
        val dto = StrokeDataDto(
            points = stroke.points.map { pt ->
                if (pt == Offset.Unspecified || pt.x.isNaN() || pt.y.isNaN()) {
                    StrokePointDto(x = 0f, y = 0f, isSeparator = true)
                } else {
                    StrokePointDto(x = pt.x, y = pt.y, isSeparator = false)
                }
            },
            pressures = stroke.pressures
        )
        val bundledJson = gson.toJson(dto)

        return StrokeEntity(
            projectId = projectId,
            layerId = layerId,
            frameIndex = frameIndex,
            tool = stroke.tool.name,
            colorArgb = stroke.color.toArgb(),
            strokeWidth = stroke.strokeWidth,
            alpha = stroke.alpha,
            pointsJson = bundledJson,
            text = stroke.text,
            orderIndex = orderIndex
        )
    }

    fun fromEntity(entity: StrokeEntity, strokeId: Long): DrawnStroke {
        val tool = try {
            DrawingTool.valueOf(entity.tool)
        } catch (_: Exception) {
            DrawingTool.PEN
        }

        var points: List<Offset> = emptyList()
        var pressures: List<Float> = emptyList()

        try {
            val dtoType = object : TypeToken<StrokeDataDto>() {}.type
            val dto: StrokeDataDto? = gson.fromJson(entity.pointsJson, dtoType)
            if (dto != null && dto.points != null) {
                points = dto.points.map { pt ->
                    if (pt.isSeparator) Offset.Unspecified else Offset(pt.x, pt.y)
                }
                pressures = dto.pressures.orEmpty()
            } else {
                val legacyType = object : TypeToken<StrokeDataWrapper>() {}.type
                val wrapper: StrokeDataWrapper? = gson.fromJson(entity.pointsJson, legacyType)
                if (wrapper != null) {
                    points = wrapper.points
                    pressures = wrapper.pressures
                }
            }
        } catch (_: Exception) {
            try {
                // Fallback for legacy raw Offset list schema
                val pointsType = object : TypeToken<List<Offset>>() {}.type
                points = gson.fromJson<List<Offset>>(entity.pointsJson, pointsType).orEmpty()
            } catch (_: Exception) {
                points = emptyList()
            }
        }

        return DrawnStroke(
            id = strokeId,
            color = Color(entity.colorArgb),
            strokeWidth = entity.strokeWidth,
            alpha = entity.alpha,
            tool = tool,
            points = points,
            pressures = pressures,
            text = entity.text
        )
    }
}

data class StrokePointDto(
    @SerializedName("x") val x: Float = 0f,
    @SerializedName("y") val y: Float = 0f,
    @SerializedName("sep") val isSeparator: Boolean = false
)

data class StrokeDataDto(
    @SerializedName("points") val points: List<StrokePointDto>? = null,
    @SerializedName("pressures") val pressures: List<Float>? = null
)

data class StrokeDataWrapper(
    @SerializedName("points") val points: List<Offset>,
    @SerializedName("pressures") val pressures: List<Float>
)
