package com.chickengamer.circuitbender.core

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertTrue

class V7Test {
    @Test
    fun \`same seed and frame produce identical tape noise\`() {
        val width = 160
        val height = 120
        val src = IntArray(width * height) { index ->
            val value = (index / width * 3 + index % width) and 0xFF
            (0xFF shl 24) or (value shl 16) or (value shl 8) or value
        }
        val settings = VhsSettings()
        val first = Vhs.process(src, width, height, settings, 1234, 42)
        val repeat = Vhs.process(src, width, height, settings, 1234, 42)
        val nextFrame = Vhs.process(src, width, height, settings, 1234, 43)

        assertContentEquals(first, repeat)
        assertTrue(first.indices.any { first[it] != nextFrame[it] })
    }
}
