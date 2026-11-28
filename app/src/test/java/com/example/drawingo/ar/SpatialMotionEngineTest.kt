package com.example.drawingo.ar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SpatialMotionEngineTest {

    private val engine = SpatialMotionEngine()
    private val DELTA = 0.001f

    @Test
    fun calculateTransform_none_returnsZeroTransform() {
        val transform = engine.calculateTransform("NONE", t = 1.0f)
        assertEquals(0f, transform.translateX, DELTA)
        assertEquals(0f, transform.translateY, DELTA)
        assertEquals(0f, transform.translateZ, DELTA)
        assertEquals(0f, transform.rotationY, DELTA)
    }

    @Test
    fun calculateTransform_bounce_returnsPositiveYOffsets() {
        // Bounce motion should be parabolic on the Y axis, never dropping below 0
        for (i in 0..100) {
            val t = i / 100f
            val transform = engine.calculateTransform("BOUNCE", t)

            assertEquals(0f, transform.translateX, DELTA)
            assertEquals(0f, transform.translateZ, DELTA)
            assertEquals(0f, transform.rotationY, DELTA)
            assertTrue("Y offset should be non-negative", transform.translateY >= 0f)
        }

        // At t = 0.25 (sin(90deg)), Y should be near max height (0.2)
        val peakTransform = engine.calculateTransform("BOUNCE", t = 0.25f)
        assertEquals(0.2f, peakTransform.translateY, DELTA)
    }

    @Test
    fun calculateTransform_twirl_returnsYawRotation() {
        // Twirl should only affect rotationY, incrementing by 90 deg/sec
        val t1 = engine.calculateTransform("TWIRL", t = 1.0f)
        assertEquals(90f, t1.rotationY, DELTA)

        val t2 = engine.calculateTransform("TWIRL", t = 2.0f)
        assertEquals(180f, t2.rotationY, DELTA)

        // Should wrap at 360
        val t5 = engine.calculateTransform("TWIRL", t = 5.0f) // 450 degrees
        assertEquals(90f, t5.rotationY, DELTA)
    }

    @Test
    fun calculateTransform_swim_returnsSineWaveOffsets() {
        // Swim should affect X, Z, and rotationY
        val t = 1.0f
        val transform = engine.calculateTransform("SWIM", t)

        assertTrue(abs(transform.translateX) > 0f)
        assertTrue(abs(transform.translateZ) > 0f)
        assertEquals(0f, transform.translateY, DELTA) // Swim stays flat on Y

        // Object should turn to face movement
        assertTrue(abs(transform.rotationY) > 0f)
    }
}
