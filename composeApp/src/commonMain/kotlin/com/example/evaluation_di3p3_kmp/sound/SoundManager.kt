package com.example.evaluation_di3p3_kmp.sound

/**
 * Cross-platform audio manager.
 *
 * Declared as an expect class because playing a sound is intrinsically
 * platform-specific: Android requires AudioTrack/ToneGenerator (SDK APIs),
 * while JVM Desktop uses javax.sound.sampled or AWT. A Koin interface alone
 * would work, but expect/actual is used here to explicitly demonstrate the
 * mechanism as required by the evaluation.
 *
 * Android actual  → [SoundManager(context)] — uses AudioTrack to generate a sine tone.
 * JVM actual      → [SoundManager()]         — uses javax.sound.sampled Clip.
 *
 * The instance is provided by Koin so callers in commonMain never need to
 * know the constructor signature of the actual class.
 */
expect class SoundManager {
    /** Plays a short confirmation tone when a location detail is opened. */
    fun playLocationSelected()

    /** Releases any native audio resources held by this manager. */
    fun release()
}
