package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

interface SoundEffectsPlayer {
    fun playFlip()
    fun playMatch(streak: Int)
    fun playMismatch()
    fun playVictory()
    fun release()
}

class SoundEffectsManager : SoundEffectsPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun playFlip() {
        scope.launch {
            playSweep(startFreq = 440.0, endFreq = 680.0, durationMs = 55, volume = 0.28f)
        }
    }

    override fun playMatch(streak: Int) {
        scope.launch {
            val semitoneBoost = (streak - 1).coerceIn(0, 6)
            val multiplier = Math.pow(2.0, semitoneBoost / 12.0)
            playNotes(
                notes = listOf(
                    ToneNote(523.25 * multiplier, 85),
                    ToneNote(659.25 * multiplier, 140)
                ),
                volume = 0.35f
            )
        }
    }

    override fun playMismatch() {
        scope.launch {
            playNotes(
                notes = listOf(
                    ToneNote(230.0, 90),
                    ToneNote(175.0, 130)
                ),
                volume = 0.26f
            )
        }
    }

    override fun playVictory() {
        scope.launch {
            playNotes(
                notes = listOf(
                    ToneNote(523.25, 95),
                    ToneNote(659.25, 95),
                    ToneNote(783.99, 95),
                    ToneNote(1046.50, 260)
                ),
                volume = 0.40f
            )
        }
    }

    override fun release() {
        scope.cancel()
    }

    private data class ToneNote(val frequencyHz: Double, val durationMs: Int)

    private fun playSweep(startFreq: Double, endFreq: Double, durationMs: Int, volume: Float) {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        if (sampleCount <= 0) return
        val samples = ShortArray(sampleCount)
        var phase = 0.0
        for (i in 0 until sampleCount) {
            val progress = i.toDouble() / sampleCount
            val freq = startFreq + (endFreq - startFreq) * progress
            val envelope = sin(PI * progress)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val value = sin(phase) * envelope * volume * Short.MAX_VALUE
            samples[i] = value.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writePcm(samples)
    }

    private fun playNotes(notes: List<ToneNote>, volume: Float) {
        val totalSamples = notes.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
        if (totalSamples <= 0) return
        val samples = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (SAMPLE_RATE * note.durationMs) / 1000
            for (i in 0 until count) {
                val progress = i.toDouble() / count
                val attack = (i / (SAMPLE_RATE * 0.008)).coerceAtMost(1.0)
                val decay = exp(-3.5 * progress)
                val wave = sin(2.0 * PI * note.frequencyHz * i / SAMPLE_RATE) +
                    0.25 * sin(4.0 * PI * note.frequencyHz * i / SAMPLE_RATE)
                val value = (wave / 1.25) * attack * decay * volume * Short.MAX_VALUE
                samples[offset + i] =
                    value.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            offset += count
        }
        writePcm(samples)
    }

    private fun writePcm(samples: ShortArray) {
        runCatching {
            val bufferSizeBytes = samples.size * 2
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
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSizeBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = (samples.size * 1000L) / SAMPLE_RATE + 40L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        }
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
