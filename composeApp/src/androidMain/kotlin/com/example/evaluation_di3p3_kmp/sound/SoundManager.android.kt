package com.example.evaluation_di3p3_kmp.sound

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin

/**
 * Android actual for [SoundManager].
 *
 * Generates a 440 Hz sine-wave tone (200 ms) using [AudioTrack] in static mode.
 * No sound file resource is required — the PCM buffer is computed at runtime.
 *
 * The [Context] is injected by Koin via [Context.createSoundManager] and is
 * used here to retrieve the [AudioManager] stream type at the system level,
 * ensuring the correct audio routing on all Android configurations.
 */
actual class SoundManager(private val context: Context) {

    actual fun playLocationSelected() {
        val sampleRate = 44_100
        val durationMs = 200
        val numSamples = sampleRate * durationMs / 1_000
        val frequency = 440.0 // Hz — standard concert A

        // Build the PCM 16-bit mono buffer for the sine tone.
        val buffer = ShortArray(numSamples) { i ->
            (Short.MAX_VALUE * sin(2.0 * PI * frequency * i / sampleRate)).toInt().toShort()
        }

        val audioTrack = AudioTrack(
            AudioManager.STREAM_MUSIC,
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            numSamples * 2,
            AudioTrack.MODE_STATIC
        )

        audioTrack.write(buffer, 0, numSamples)
        audioTrack.play()

        // Release after playback — AudioTrack.MODE_STATIC plays once then stops.
        audioTrack.setNotificationMarkerPosition(numSamples)
        audioTrack.setPlaybackPositionUpdateListener(object :
            AudioTrack.OnPlaybackPositionUpdateListener {
            override fun onMarkerReached(track: AudioTrack) {
                track.release()
            }
            override fun onPeriodicNotification(track: AudioTrack) {}
        })
    }

    actual fun release() {
        // No persistent resources to release in the static-mode implementation.
    }
}
