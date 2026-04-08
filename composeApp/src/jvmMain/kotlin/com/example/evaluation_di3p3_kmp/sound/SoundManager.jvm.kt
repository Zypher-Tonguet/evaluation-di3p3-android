package com.example.evaluation_di3p3_kmp.sound

import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.DataLine

/**
 * JVM/Desktop actual for [SoundManager].
 *
 * Generates a 440 Hz sine-wave tone (200 ms) using [javax.sound.sampled.Clip].
 * No external sound file is required — the PCM buffer is synthesised at runtime,
 * mirroring the Android implementation for consistency.
 */
actual class SoundManager {

    actual fun playLocationSelected() {
        try {
            val sampleRate = 44_100f
            val durationMs = 200
            val numSamples = (sampleRate * durationMs / 1_000).toInt()
            val frequency = 440.0

            val buffer = ByteArray(numSamples * 2)
            for (i in 0 until numSamples) {
                val sample = (Short.MAX_VALUE * kotlin.math.sin(
                    2.0 * kotlin.math.PI * frequency * i / sampleRate
                )).toInt().toShort()
                // Little-endian PCM 16-bit
                buffer[i * 2] = (sample.toInt() and 0xFF).toByte()
                buffer[i * 2 + 1] = (sample.toInt() shr 8 and 0xFF).toByte()
            }

            val format = AudioFormat(sampleRate, 16, 1, true, false)
            val info = DataLine.Info(Clip::class.java, format)

            if (!AudioSystem.isLineSupported(info)) return

            val clip = AudioSystem.getLine(info) as Clip
            clip.open(format, buffer, 0, buffer.size)
            clip.start()
        } catch (_: Exception) {
            // Audio may not be available in headless environments — fail silently.
        }
    }

    actual fun release() {
        // No persistent resources — clips are self-contained.
    }
}
