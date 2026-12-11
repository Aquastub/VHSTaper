package com.chickengamer.circuitbender.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class V4Test {
    @Test
    fun `quality selects real camcorder sample widths`() {
        assertEquals(listOf(160, 240, 320, 480, 640), Quality.entries.map { it.samples })
        for (quality in Quality.entries) {
            val landscape = PipelineSettings(quality = quality)
            assertEquals(quality.samples, landscape.width)
            assertEquals(480, landscape.height)
            assertEquals(4 to 3, landscape.displayWidth to landscape.displayHeight)

            val portrait = PipelineSettings(quality = quality, portrait = true)
            assertEquals(quality.samples * 3 / 4, portrait.width)
            assertEquals(480, portrait.height)
            assertEquals(3 to 4, portrait.displayWidth to portrait.displayHeight)
        }
    }

    @Test
    fun `camera sampler respects padded YUV plane strides`() {
        val w = 64
        val h = 48
        val yStride = 80
        val uvStride = 80
        val y = ByteArray(yStride * h) { 90 }
        val uv = ByteArray(uvStride * h / 2) { 128.toByte() }
        val planes = YuvPlanes(w, h, y, yStride, uv, 0, uv, 1, uvStride, 2)
        val sampled = CameraSampler.sample(planes, 0, 32, 24)
        assertEquals(32 * 24, sampled.size)
        assertTrue(sampled.all { (it and 0xFF) in 85..95 })
    }
}
