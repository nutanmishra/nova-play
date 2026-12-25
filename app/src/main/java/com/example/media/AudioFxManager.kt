package com.example.media

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer

/**
 * Attaches real hardware/DSP Equalizer, BassBoost, Virtualizer, and LoudnessEnhancer effects
 * to ExoPlayer's audio session ID. All calls degrade safely if an audiofx unit is unsupported.
 */
class AudioFxManager {
    private var attachedSessionId: Int = 0
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId == 0 || audioSessionId == attachedSessionId) return
        release()
        attachedSessionId = audioSessionId
        runCatching { equalizer = Equalizer(0, audioSessionId).apply { enabled = true } }
        runCatching { bassBoost = BassBoost(0, audioSessionId).apply { enabled = true } }
        runCatching { virtualizer = Virtualizer(0, audioSessionId).apply { enabled = true } }
        runCatching { loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply { enabled = true } }
    }

    fun applySettings(
        enabled: Boolean,
        bandsMb: List<Int>,
        bassStrength: Int,
        virtualizerStrength: Int,
        loudnessGainMb: Int,
    ) {
        runCatching {
            equalizer?.let { eq ->
                eq.enabled = enabled
                val count = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val minLevel = range.getOrNull(0)?.toInt() ?: -1500
                val maxLevel = range.getOrNull(1)?.toInt() ?: 1500
                for (i in 0 until minOf(count, bandsMb.size)) {
                    val clamped = bandsMb[i].coerceIn(minLevel, maxLevel).toShort()
                    eq.setBandLevel(i.toShort(), clamped)
                }
            }
        }
        runCatching {
            bassBoost?.let { bb ->
                bb.enabled = enabled && bassStrength > 0
                if (bb.strengthSupported) {
                    bb.setStrength(bassStrength.coerceIn(0, 1000).toShort())
                }
            }
        }
        runCatching {
            virtualizer?.let { vt ->
                vt.enabled = enabled && virtualizerStrength > 0
                if (vt.strengthSupported) {
                    vt.setStrength(virtualizerStrength.coerceIn(0, 1000).toShort())
                }
            }
        }
        runCatching {
            loudnessEnhancer?.let { le ->
                le.enabled = enabled && loudnessGainMb > 0
                le.setTargetGain(loudnessGainMb.coerceIn(0, 1200))
            }
        }
    }

    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        runCatching { loudnessEnhancer?.release() }
        equalizer = null
        bassBoost = null
        virtualizer = null
        loudnessEnhancer = null
        attachedSessionId = 0
    }
}
