package com.chickengamer.circuitbender.core

import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class V3Test {
    private fun rgb(v: Int) = (0xFF shl 24) or (v shl 16) or (v shl 8) or v
    private fun y(c: Int) = luma(c).toDouble()

    @Test
    fun \`camcorder pipeline uses analog frame dimensions\`() {
        val settings = PipelineSettings()
        assertEquals(320, settings.width)
        assertEquals(480, settings.height)
        assertEquals(4 to 3, settings.displayWidth to settings.displayHeight)
        val portrait = PipelineSettings(portrait = true)
        assertEquals(240, portrait.width)
        assertEquals(480, portrait.height)
        assertEquals(3 to 4, portrait.displayWidth to portrait.displayHeight)
    }

    @Test
    fun \`blacks lift and whites roll off\`() {
        val clean = VhsSettings().noiseless()
        val black = Vhs.process(IntArray(64 * 48) { rgb(0) }, 64, 48, clean, 1, 0)
        val white = Vhs.process(IntArray(64 * 48) { rgb(255) }, 64, 48, clean, 1, 0)
        val b = y(black[24 * 64 + 32])
        val w = y(white[24 * 64 + 32])
        assertTrue(b in 10.0..30.0, "black should lift to grey: " + b)
        assertTrue(w < 245.0 && w > 190.0, "white should roll off: " + w)
    }

    @Test
    fun \`bright lights glow into nearby dark pixels\`() {
        val w = 64
        val h = 48
        val src = IntArray(w * h) { rgb(10) }
        for (yy in 20 until 28) for (x in 28 until 36) src[yy * w + x] = rgb(255)
        val glow = Vhs.process(src, w, h, VhsSettings().noiseless(), 1, 0)
        val none = Vhs.process(src, w, h, VhsSettings().noiseless().copy(bloom = 0f), 1, 0)
        val i = 17 * w + 32
        assertTrue(y(glow[i]) > y(none[i]) + 4)
    }

    @Test
    fun \`grain is stronger in shadows\`() {
        val w = 96
        val h = 64
        val settings = VhsSettings().noiseless().copy(lumaNoise = 0.01f)
        fun spread(value: Int): Double {
            val out = Vhs.process(IntArray(w * h) { rgb(value) }, w, h, settings, 1, 4)
            val ys = out.map(::y)
            val mean = ys.average()
            return sqrt(ys.sumOf { (it - mean) * (it - mean) } / ys.size)
        }
        assertTrue(spread(40) > spread(200) * 1.3)
    }
}
