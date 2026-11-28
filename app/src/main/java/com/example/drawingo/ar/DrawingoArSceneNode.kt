package com.example.drawingo.ar

import android.graphics.Bitmap
import com.example.drawingo.data.DrawingoObjectEntity

/**
 * An abstraction for an AR Node placed in the physical world.
 * This hides the underlying 3D engine implementation (e.g., Filament / Sceneview)
 * from the rest of the application.
 */
interface DrawingoArSceneNode {

    /** The original data entity associated with this physical node. */
    val entity: DrawingoObjectEntity

    /**
     * Initializes the geometry and material of the node using the final cutout and stroke bitmap.
     */
    suspend fun loadTexture(bitmap: Bitmap)

    /**
     * Applies a 3D [SpatialTransform] offset to this node's local position/rotation.
     */
    fun applyTransform(transform: SpatialTransform)

    /**
     * Cleans up hardware resources (textures, meshes) associated with this node.
     */
    fun destroy()
}
