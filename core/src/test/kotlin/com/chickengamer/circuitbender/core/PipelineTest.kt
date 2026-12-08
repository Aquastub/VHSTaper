package com.chickengamer.circuitbender.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PipelineTest {
    @Test fun `camcorder frame dimensions follow quality and orientation`() {
        val landscape = PipelineSettings(quality = Quality.VHS_SP)
        assertEquals(320, landscape.width)
        assertEquals(480, landscape.height)
        val portrait = PipelineSettings(quality = Quality.VHS_SP, portrait = true)
        assertEquals(240, portrait.width)
        assertEquals(480, portrait.height)
        assertEquals(3, portrait.displayWidth)
        assertEquals(4, portrait.displayHeight)
    }

    @Test fun `vhs disabled leaves image unchanged`() {
        val src = IntArray(320 * 480) { 0xFF336699.toInt() }
        val out = Pipeline(1).process(src, PipelineSettings(vhsEnabled = false), null, 0)
        assertTrue(src.contentEquals(out))
    }

    @Test fun `vhs pipeline returns correctly sized output`() {
        val src = IntArray(320 * 480) { i -> 0xFF000000.toInt() or (i and 0xFFFFFF) }
        val out = Pipeline(1).process(src, PipelineSettings(), null, 0)
        assertEquals(src.size, out.size)
    }
}
