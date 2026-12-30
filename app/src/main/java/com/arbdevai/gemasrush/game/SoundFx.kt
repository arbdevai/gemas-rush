package com.arbdevai.gemasrush.game

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class SoundFx(context: Context, private val soundOn: Boolean, private val vibrateOn: Boolean) {
    private val tone: ToneGenerator? = if (soundOn) {
        try { ToneGenerator(AudioManager.STREAM_MUSIC, 42) } catch (e: Exception) { null }
    } else null
    private val vibrator: Vibrator? = if (vibrateOn) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
        } catch (e: Exception) { null }
    } else null

    fun pickup() { tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 45) }
    fun power() { tone?.startTone(ToneGenerator.TONE_PROP_ACK, 90) }
    fun hurt() {
        tone?.startTone(ToneGenerator.TONE_PROP_NACK, 140)
        buzz(70)
    }
    fun fever() {
        tone?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 160)
        buzz(45)
    }
    fun world() { tone?.startTone(ToneGenerator.TONE_PROP_PROMPT, 110) }

    private fun buzz(ms: Long) {
        try {
            vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (e: Exception) { }
    }

    fun release() { tone?.release() }
}
