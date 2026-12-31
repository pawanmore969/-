package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundSynth {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    @Volatile
    var enabled: Boolean = true

    fun playStar(combo: Int) {
        if (!enabled) return
        val semitoneShift = (combo.coerceIn(1, 7) - 1) * 1.5
        val baseFreq = 587.33 * Math.pow(2.0, semitoneShift / 12.0)
        playToneSequence(
            listOf(
                ToneSpec(baseFreq, 0.08, 0.22),
                ToneSpec(baseFreq * 1.25, 0.11, 0.18),
            )
        )
    }

    fun playOrb() {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(440.0, 0.06, 0.18),
                ToneSpec(660.0, 0.09, 0.18),
            )
        )
    }

    fun playPowerUp() {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(523.25, 0.07, 0.2),
                ToneSpec(659.25, 0.07, 0.2),
                ToneSpec(783.99, 0.09, 0.22),
                ToneSpec(1046.50, 0.18, 0.22),
            )
        )
    }

    fun playBoost() {
        if (!enabled) return
        scope.launch {
            val durationSec = 0.28
            val count = (sampleRate * durationSec).toInt()
            val samples = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val freq = 220.0 + 620.0 * t * t
                phase += 2.0 * PI * freq / sampleRate
                val env = sin(PI * t) * 0.28
                samples[i] = (sin(phase) * env * Short.MAX_VALUE).toInt().toShort()
            }
            writeSamples(samples)
        }
    }

    fun playNearMiss() {
        if (!enabled) return
        playToneSequence(listOf(ToneSpec(880.0, 0.06, 0.12)))
    }

    fun playShieldPop() {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(740.0, 0.07, 0.2),
                ToneSpec(440.0, 0.12, 0.18),
            )
        )
    }

    fun playHit() {
        if (!enabled) return
        scope.launch {
            val durationSec = 0.22
            val count = (sampleRate * durationSec).toInt()
            val samples = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val freq = 170.0 - 95.0 * t
                phase += 2.0 * PI * freq / sampleRate
                val env = exp(-t * 6.5) * 0.35
                samples[i] = (sin(phase) * env * Short.MAX_VALUE).toInt().toShort()
            }
            writeSamples(samples)
        }
    }

    fun playGameOver() {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(392.0, 0.14, 0.2),
                ToneSpec(329.63, 0.16, 0.2),
                ToneSpec(261.63, 0.28, 0.22),
            )
        )
    }

    fun playSlice() {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(720.0, 0.05, 0.15),
                ToneSpec(980.0, 0.07, 0.15),
            )
        )
    }

    private data class ToneSpec(val freqHz: Double, val durationSec: Double, val gain: Double)

    private fun playToneSequence(specs: List<ToneSpec>) {
        scope.launch {
            val totalSamples = specs.sumOf { (it.durationSec * sampleRate).toInt() }
            if (totalSamples <= 0) return@launch
            val buffer = ShortArray(totalSamples)
            var offset = 0
            for (spec in specs) {
                val count = (spec.durationSec * sampleRate).toInt()
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val progress = i.toDouble() / count
                    val attack = (progress * 14.0).coerceAtMost(1.0)
                    val decay = exp(-progress * 4.2)
                    val env = attack * decay * spec.gain
                    val value = sin(2.0 * PI * spec.freqHz * t) * env
                    buffer[offset + i] = (value * Short.MAX_VALUE).toInt().toShort()
                }
                offset += count
            }
            writeSamples(buffer)
        }
    }

    private fun writeSamples(samples: ShortArray) {
        try {
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            val byteSize = maxOf(minBuffer, samples.size * 2)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((samples.size * 1000L / sampleRate) + 40L)
            track.stop()
            track.release()
        } catch (_: Exception) {
            // AudioTrack may fail quietly on muted or headless environments
        }
    }
}
