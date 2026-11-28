package com.example.drawingo.ar

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3D vector representing relative translation and rotation offsets.
 */
data class SpatialTransform(
    val translateX: Float = 0f,
    val translateY: Float = 0f,
    val translateZ: Float = 0f,
    val rotationY: Float = 0f // Degrees for yaw rotation
)

/**
 * Mathematical engine that translates "Magic Motion" preset names into smooth
 * 3D SpatialTransforms across a relative time [t] (where t represents seconds).
 */
class SpatialMotionEngine {

    fun calculateTransform(motionType: String, t: Float): SpatialTransform {
        return when (motionType) {
            "BOUNCE" -> calculateBounce(t)
            "SWIM" -> calculateSwim(t)
            "TWIRL" -> calculateTwirl(t)
            "FLOAT" -> calculateFloat(t)
            "NONE" -> SpatialTransform()
            else -> SpatialTransform()
        }
    }

    private fun calculateBounce(t: Float): SpatialTransform {
        // Parabolic bounce using abs(sin)
        val frequency = 2f
        val height = 0.2f // 20cm max height
        val yOffset = abs(sin(t * frequency * PI.toFloat())) * height
        return SpatialTransform(translateY = yOffset)
    }

    private fun calculateSwim(t: Float): SpatialTransform {
        // Figure-8 / sine wave motion on X/Z plane
        val frequency = 1.2f
        val radius = 0.3f // 30cm radius
        val xOffset = sin(t * frequency) * radius
        val zOffset = cos(t * frequency * 0.5f) * radius * 0.5f

        // Calculate tangent angle for rotation so object faces movement direction
        val dx = cos(t * frequency) * frequency * radius
        val dz = -sin(t * frequency * 0.5f) * (frequency * 0.5f) * (radius * 0.5f)
        val yawDeg = Math.toDegrees(kotlin.math.atan2(dx.toDouble(), dz.toDouble())).toFloat()

        return SpatialTransform(
            translateX = xOffset,
            translateZ = zOffset,
            rotationY = yawDeg
        )
    }

    private fun calculateTwirl(t: Float): SpatialTransform {
        val rotationSpeed = 90f // 90 degrees per second
        val yawDeg = (t * rotationSpeed) % 360f
        return SpatialTransform(rotationY = yawDeg)
    }

    private fun calculateFloat(t: Float): SpatialTransform {
        // Gentle bobbing motion
        val frequency = 1.5f
        val height = 0.05f // 5cm up and down
        val yOffset = sin(t * frequency) * height
        return SpatialTransform(translateY = yOffset)
    }
}
