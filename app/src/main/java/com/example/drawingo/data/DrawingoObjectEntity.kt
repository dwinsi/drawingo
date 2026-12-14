package com.example.drawingo.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "drawingo_objects",
    indices = [Index(value = ["projectId"])]
)
data class DrawingoObjectEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val projectId: Long,
    val originalImagePath: String,
    val cutoutImagePath: String,
    val drawingLayerPath: String? = null,
    val isExtruded3D: Boolean = false,
    val motionType: String = "NONE",
    val soundEffectId: Int? = null,
    val createdAt: Long = System.currentTimeMillis()
)
