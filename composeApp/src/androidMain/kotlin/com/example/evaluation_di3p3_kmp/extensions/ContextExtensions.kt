package com.example.evaluation_di3p3_kmp.extensions

import android.content.Context
import com.example.evaluation_di3p3_kmp.sound.SoundManager

/**
 * Extension function on [Context] to obtain a [SoundManager] scoped to this context.
 *
 * Placing the factory here keeps the Android-specific Context dependency out of
 * commonMain and the Domain/Presentation layers. It is used exclusively inside
 * the Android Koin data module so the DI graph can inject [SoundManager] into
 * any ViewModel that needs it, without leaking Context upward.
 *
 * Example usage (in DataModule.android.kt):
 * ```kotlin
 * single { get<Application>().createSoundManager() }
 * ```
 */
fun Context.createSoundManager(): SoundManager = SoundManager(this)
