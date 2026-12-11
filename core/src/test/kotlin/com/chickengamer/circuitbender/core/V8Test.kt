package com.chickengamer.circuitbender.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class V8Test {
    @Test
    fun \`chroma line faults leave luma bytes untouched\`() {
        val width = 32
        val height = 8
        val grey = IntArray(width * height) { index ->
            val value = 30 + index % 200
            (0xFF shl 24) or (value shl 16) or (value shl 8) or value
        }
        val bytes = Bus.pack(grey, width, height)
        val before = bytes.copyOf()
        val lines = List(8) { bit ->
            if (bit == 0) DataLine(LineMode.HIGH, pot = 0f) else DataLine()
        }
        Bus.applyChromaLines(bytes, lines, Random(1))

        for (index in bytes.indices step 2) assertEquals(before[index], bytes[index])
        assertTrue((1 until bytes.size step 2).any { bytes[it] != before[it] })
    }

    @Test
    fun \`data line fault changes the selected bit on every byte\`() {
        val bytes = ByteArray(64) { 0 }
        val lines = List(8) { bit ->
            if (bit == 2) DataLine(LineMode.HIGH, pot = 0f) else DataLine()
        }
        Bus.applyDataLines(bytes, lines, Random(2))
        assertTrue(bytes.all { (it.toInt() and 0x04) != 0 })
    }

    @Test
    fun \`neutral bend settings leave the frame unchanged\`() {
        val width = 32
        val height = 24
        val src = IntArray(width * height) { index -> 0xFF000000.toInt() or (index * 7919 and 0xFFFFFF) }
        val out = BendEngine(5).process(src, width, height, BendSettings(), 0)
        assertTrue(src.contentEquals(out))
    }
}
