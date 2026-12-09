package com.chickengamer.circuitbender

import android.content.Context
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import com.chickengamer.circuitbender.core.CameraSampler
import com.chickengamer.circuitbender.core.Pipeline
import com.chickengamer.circuitbender.core.PipelineSettings
import com.chickengamer.circuitbender.core.Quality
import com.chickengamer.circuitbender.core.Vhs
import com.chickengamer.circuitbender.core.VhsSettings
import com.chickengamer.circuitbender.core.YuvPlanes

/**
 * On-device timings for the heavy paths, written to logcat under "CBBench".
 * Started with: adb shell am start -n com.chickengamer.circuitbender/.MainActivity --ez bench true
 *
 * Measures the YUV sampler separately from VHS, then measures the complete
 * portrait pipeline at the app's actual 240x480 VHS SP working size. This
 * makes it possible to tell whether a slow preview is caused by camera-frame
 * conversion, tape processing, or their combined cost.
 */
object Benchmark {
    private const val TAG = "CBBench"

    fun run(context: Context) {
        val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager

        fun time(label: String, reps: Int = 20, block: () -> Unit) {
            Thread.sleep(1500)
            repeat(15) { block() }
            val t0 = SystemClock.elapsedRealtimeNanos()
            repeat(reps) { block() }
            val ms = (SystemClock.elapsedRealtimeNanos() - t0) / 1e6 / reps
            Log.i(TAG, "%-36s %7.1f ms  thermal=%d".format(label, ms, power.currentThermalStatus))
        }

        Log.i(TAG, "cores=${Runtime.getRuntime().availableProcessors()}")

        // Synthetic 640x480 YUV_420_888 frame with planar chroma. The sampler
        // receives the same dimensions and strides as a typical CameraX frame.
        val y = ByteArray(640 * 480) { i -> (16 + (i * 37 ushr 5) % 220).toByte() }
        val u = ByteArray(320 * 240) { 128.toByte() }
        val v = ByteArray(320 * 240) { 128.toByte() }
        val planes = YuvPlanes(
            width = 640,
            height = 480,
            y = y,
            yRowStride = 640,
            u = u,
            uOffset = 0,
            v = v,
            vOffset = 0,
            uvRowStride = 320,
            uvPixelStride = 1,
        )
        val sampled = IntArray(240 * 480)
        time("YUV sample 640x480 -> 240x480") {
            CameraSampler.sample(planes, 90, 240, 480, 3, 4, sampled)
        }

        val src320 = IntArray(320 * 240) { i ->
            (0xFF shl 24) or ((i * 31 and 0xFF) shl 16) or ((i * 17 and 0xFF) shl 8) or (i * 7 and 0xFF)
        }
        val src640 = IntArray(640 * 480) { i ->
            (0xFF shl 24) or ((i * 31 and 0xFF) shl 16) or ((i * 17 and 0xFF) shl 8) or (i * 7 and 0xFF)
        }
        val out320 = IntArray(src320.size)
        val out640 = IntArray(src640.size)

        time("vhs 320x240") { Vhs.process(src320, 320, 240, VhsSettings(), 1, 0, out320) }
        time("vhs 640x480") { Vhs.process(src640, 640, 480, VhsSettings(), 1, 0, out640) }

        com.chickengamer.circuitbender.core.ParallelSwitch.set(false)
        time("vhs 320x240 single thread") { Vhs.process(src320, 320, 240, VhsSettings(), 1, 0, out320) }
        time("vhs 320x240 noiseless single") { Vhs.process(src320, 320, 240, VhsSettings().noiseless(), 1, 0, out320) }
        com.chickengamer.circuitbender.core.ParallelSwitch.set(true)
        time("vhs 320x240 noiseless") { Vhs.process(src320, 320, 240, VhsSettings().noiseless(), 1, 0, out320) }
        com.chickengamer.circuitbender.core.ParallelSwitch.set(false)
        time("SINGLE vhs 640x480") { Vhs.process(src640, 640, 480, VhsSettings(), 1, 0, out640) }
        com.chickengamer.circuitbender.core.ParallelSwitch.set(true)

        // The app's real portrait preset is 240x480, not the 320x240
        // landscape test above. Reuse one Pipeline so its frame buffers warm up.
        val portrait = PipelineSettings(portrait = true, quality = Quality.VHS_SP)
        val portraitFrame = sampled
        val pipeline = Pipeline(seed = 1)
        var frame = 0L
        time("full portrait pipeline 240x480") {
            pipeline.process(portraitFrame, portrait, null, frame++)
        }

        Log.i(TAG, "done")
    }
}
