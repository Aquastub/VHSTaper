package com.chickengamer.circuitbender.core

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class V6Test {
    @Test
    fun \`VHS processor reuses a caller supplied output buffer\`() {
        val width = 160
        val height = 120
        val src = IntArray(width * height) { index ->
            val value = index * 37 and 0xFF
            (0xFF shl 24) or (value shl 16) or (value shl 8) or value
        }
        val original = src.copyOf()
        val output = IntArray(src.size)
        val settings = VhsSettings().noiseless()

        val first = Vhs.process(src, width, height, settings, 7, 0, output)
        assertSame(output, first)
        assertContentEquals(original, src)

        val second = Vhs.process(src, width, height, settings, 7, 1, output)
        assertSame(output, second)
        assertContentEquals(original, src)
    }

    @Test
    fun \`default output buffers are independent\`() {
        val src = IntArray(64 * 48) { 0xFF808080.toInt() }
        val settings = VhsSettings().noiseless()
        val first = Vhs.process(src, 64, 48, settings, 1, 0)
        val snapshot = first.copyOf()
        val second = Vhs.process(src, 64, 48, settings, 1, 1)
        assertNotSame(first, second)
        assertContentEquals(snapshot, first)
    }
}
