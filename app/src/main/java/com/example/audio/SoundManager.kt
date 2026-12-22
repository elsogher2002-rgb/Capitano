package com.example.audio

import android.media.AudioManager
import android.media.ToneGenerator

object SoundManager {
    private var toneGen: ToneGenerator? = null

    private fun ensureGen(): ToneGenerator? {
        return try {
            if (toneGen == null) {
                toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 72)
            }
            toneGen
        } catch (_: Exception) {
            null
        }
    }

    fun playWhistle(volume: Float) {
        if (volume <= 0.05f) return
        try {
            ensureGen()?.startTone(ToneGenerator.TONE_SUP_PIP, 200)
        } catch (_: Exception) { }
    }

    fun playGoalCheer(volume: Float) {
        if (volume <= 0.05f) return
        try {
            ensureGen()?.startTone(ToneGenerator.TONE_PROP_ACK, 300)
        } catch (_: Exception) { }
    }

    fun playCardAlert(volume: Float) {
        if (volume <= 0.05f) return
        try {
            ensureGen()?.startTone(ToneGenerator.TONE_SUP_ERROR, 140)
        } catch (_: Exception) { }
    }

    fun playTrophyFanfare(volume: Float) {
        if (volume <= 0.05f) return
        try {
            ensureGen()?.startTone(ToneGenerator.TONE_PROP_BEEP2, 340)
        } catch (_: Exception) { }
    }

    fun playClick(volume: Float) {
        if (volume <= 0.05f) return
        try {
            ensureGen()?.startTone(ToneGenerator.TONE_PROP_BEEP, 40)
        } catch (_: Exception) { }
    }
}
