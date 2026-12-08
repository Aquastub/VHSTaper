package com.chickengamer.circuitbender.core

/** Optional OSD colour palette descriptor retained for the overlay renderer. */
class Palette(val name: String, val colors: IntArray) {
    internal val byLuma: IntArray = colors.indices.sortedBy { luma(colors[it]) }.toIntArray()
}

internal fun luma(c: Int): Float =
    0.299f * ((c shr 16) and 0xFF) + 0.587f * ((c shr 8) and 0xFF) + 0.114f * (c and 0xFF)

object Palettes {
    internal fun rgb(hex: Int) = hex or (0xFF shl 24)
    val ONE_BIT = Palette("1-bit", intArrayOf(rgb(0x000000), rgb(0xFFFFFF)))
    val GAME_BOY = Palette("Game Boy", intArrayOf(rgb(0x0F380F), rgb(0x306230), rgb(0x8BAC0F), rgb(0x9BBC0F)))
    val PICO_8 = Palette("PICO-8", intArrayOf(
        rgb(0x000000), rgb(0x1D2B53), rgb(0x7E2553), rgb(0x008751),
        rgb(0xAB5236), rgb(0x5F574F), rgb(0xC2C3C7), rgb(0xFFF1E8),
        rgb(0xFF004D), rgb(0xFFA300), rgb(0xFFEC27), rgb(0x00E436),
        rgb(0x29ADFF), rgb(0x83769C), rgb(0xFF77A8), rgb(0xFFCCAA),
    ))
}
