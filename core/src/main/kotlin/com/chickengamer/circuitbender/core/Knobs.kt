package com.chickengamer.circuitbender.core

/** Maps the four user-facing VHS controls onto the signal model. */
object Knobs {
    /** Wear controls tape noise/dropouts; bleed controls colour bandwidth; softness and glow affect luma. */
    fun vhs(wear: Float, bleed: Float, soft: Float, glow: Float): VhsSettings {
        val w = wear.coerceIn(0f, 1f)
        val b = bleed.coerceIn(0f, 1f)
        val s = soft.coerceIn(0f, 1f)
        val g = glow.coerceIn(0f, 1f)
        return VhsSettings(
            lumaNoise = 0.002f + 0.02f * w,
            chromaNoise = 0.02f + 0.2f * w,
            snow = 0.000005f + 0.00025f * w,
            dropouts = 0.03f + 0.9f * w,
            jitterPx = 0.2f + 1.6f * w,
            headSwitchLines = 3 + (5 * w).toInt(),
            tracking = if (w > 0.7f) (w - 0.7f) / 0.3f * 0.6f else 0f,
            chromaDivisor = 6 + (8 * b).toInt(),
            chromaDelayPx = 1f + 2.5f * b,
            saturation = 0.85f + 0.25f * b,
            lumaSmear = 0.3f + 0.7f * s,
            sharpen = 0.7f - 0.5f * s,
            bloom = 1.6f * g,
            blackLift = 6f + 24f * g,
        )
    }
}
