package com.chickengamer.circuitbender.core

import kotlin.test.Test
import kotlin.test.assertTrue

class VhsSpeedTest {
    @Test
    fun `slower tape speeds progressively reduce signal quality`() {
        val sp = VhsSettings.forSpeed("SP")
        val lp = VhsSettings.forSpeed("LP")
        val ep = VhsSettings.forSpeed("EP")

        assertTrue(lp.lumaSmear > sp.lumaSmear)
        assertTrue(ep.lumaSmear > lp.lumaSmear)
        assertTrue(ep.chromaDivisor > lp.chromaDivisor)
        assertTrue(lp.lumaNoise > sp.lumaNoise)
        assertTrue(ep.lumaNoise > lp.lumaNoise)
        assertTrue(lp.chromaNoise > sp.chromaNoise)
        assertTrue(ep.chromaNoise > lp.chromaNoise)
        assertTrue(ep.saturation < lp.saturation)
        assertTrue(lp.jitterPx > sp.jitterPx)
        assertTrue(ep.jitterPx > lp.jitterPx)
    }
}
