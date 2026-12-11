package com.chickengamer.circuitbender.core

import java.time.LocalDateTime
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SimpleTest {
    private fun rgb(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    private fun chart(w: Int, h: Int) = IntArray(w * h) {
        val x = it % w
        val y = it / w
        rgb((x * 255) / (w - 1), (y * 255) / (h - 1), ((x + y) * 5) and 0xFF)
    }

    private val osd = OsdState(
        recording = true, blinkOn = true, tapeSpeed = "SP", battery = 3,
        counterSeconds = 754, dateTime = LocalDateTime.of(2026, 10, 12, 22, 48, 3),
    )

    private fun meanDiff(a: IntArray, b: IntArray): Double = a.indices.sumOf { i ->
        val x = a[i]
        val y = b[i]
        (abs(((x shr 16) and 0xFF) - ((y shr 16) and 0xFF)) +
            abs(((x shr 8) and 0xFF) - ((y shr 8) and 0xFF)) +
            abs((x and 0xFF) - (y and 0xFF))).toDouble()
    } / a.size

    @Test
    fun \`photos have no overlay\`() {
        val settings = PipelineSettings()
        val src = chart(settings.width, settings.height)
        val withOverlay = Pipeline(9)
        withOverlay.process(src, settings, osd, 7, clean = true)
        val photo = withOverlay.capture(2)
        val bare = Pipeline(9).process(src, settings, null, 7)
        assertEquals(settings.width * 2, photo.width)
        assertEquals(settings.height * 2, photo.height)
        for (y in 0 until photo.height) for (x in 0 until photo.width) {
            assertEquals(bare[(y / 2) * settings.width + x / 2], photo.pixels[y * photo.width + x])
        }
    }

    @Test
    fun \`overlay goes through the tape filter\`() {
        val settings = PipelineSettings()
        val w = settings.width
        val h = settings.height
        val src = IntArray(w * h) { rgb(90, 90, 90) }
        val mask = src.copyOf()
        Osd.drawStamp(mask, w, h, osd, aspect = settings.pixelAspect)
        Osd.drawViewfinder(mask, w, h, osd, aspect = settings.pixelAspect)
        val under = mask.indices.filter { mask[it] != src[it] }
        assertTrue(under.size > 200)
        val shown = Pipeline(2).process(src, settings, osd, 3)
        val crisp = under.count { shown[it] == mask[it] }
        assertTrue(crisp < under.size / 2)
        val bare = Pipeline(2).process(src, settings, null, 3)
        assertTrue(meanDiff(shown, bare) > 1.0)
    }

    @Test
    fun \`portrait frames stay upright and capture at display aspect\`() {
        val settings = PipelineSettings(portrait = true)
        assertEquals(240, settings.width)
        assertEquals(480, settings.height)
        assertEquals(3 to 4, settings.displayWidth to settings.displayHeight)

        val sw = 128
        val sh = 96
        val y = ByteArray(sw * sh) { 20 }
        for (yy in 0 until 24) for (xx in 0 until 24) y[yy * sw + xx] = 230.toByte()
        val uv = ByteArray(sw * sh / 2) { 128.toByte() }
        val planes = YuvPlanes(sw, sh, y, sw, uv, 0, uv, 1, sw, 2)
        val out = CameraSampler.sample(planes, 90, 24, 32)
        fun bright(c: Int) = (c and 0xFF) > 150
        assertTrue(bright(out[1 * 24 + 22]))
        assertTrue(!bright(out[1 * 24 + 1]) && !bright(out[30 * 24 + 22]))

        val pipeline = Pipeline(1)
        pipeline.process(chart(settings.width, settings.height), settings, osd, 0, clean = true)
        val photo = pipeline.capturePhoto(1280)
        assertEquals(960, photo.width)
        assertEquals(1280, photo.height)
    }

    @Test
    fun \`date and time never overlap\`() {
        val sizes = listOf(
            Triple(320, 240, 1), Triple(160, 120, 1), Triple(128, 112, 1),
            Triple(240, 640, 2), Triple(64, 48, 1), Triple(320, 480, 2),
        )
        for ((w, h, aspect) in sizes) {
            val boxes = Osd.stampBoxes(w, h, osd, aspect)
            if (w == 64) {
                assertTrue(boxes.isEmpty())
                continue
            }
            assertEquals(2, boxes.size)
            val (a, b) = boxes
            val overlap = a.left < b.right && b.left < a.right && a.top < b.bottom && b.top < a.bottom
            assertTrue(!overlap)
            for (box in boxes) {
                assertTrue(box.left >= 0 && box.top >= 0 && box.right <= w && box.bottom <= h)
            }
        }
    }
}
