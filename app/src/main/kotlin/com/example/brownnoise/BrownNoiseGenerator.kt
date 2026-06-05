package com.example.brownnoise

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.abs

class BrownNoiseGenerator {

    private var audioTrack: AudioTrack? = null
    private var playing = false

    // Leaky integrator state — avoids DC drift while keeping the brown character
    private var runningSum = 0.0

    fun start() {
        if (playing) return
        playing = true

        val sampleRate = 44100
        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(8192)

        val track = AudioTrack(
            AudioManager.STREAM_MUSIC,
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize,
            AudioTrack.MODE_STREAM
        )
        audioTrack = track
        track.play()

        thread(name = "brown-noise") {
            val buf = ShortArray(bufferSize / 2)
            val leak = 0.999  // integrator leak — keeps sum from drifting to rail
            val scale = 3200.0 // tuned so signal stays well within Short range
            val rng = java.util.Random()

            while (playing) {
                for (i in buf.indices) {
                    runningSum = runningSum * leak + rng.nextGaussian()
                    // Soft-clip rather than hard clamp to avoid clicks on transients
                    val sample = runningSum / scale
                    val clamped = when {
                        sample > 1.0 -> 1.0
                        sample < -1.0 -> -1.0
                        else -> sample
                    }
                    buf[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                }
                track.write(buf, 0, buf.size)
            }
        }
    }

    fun stop() {
        playing = false
        audioTrack?.stop()
        audioTrack?.release()
        audioTrack = null
        runningSum = 0.0
    }
}
