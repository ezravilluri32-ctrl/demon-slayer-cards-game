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

class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    var enabled: Boolean = true

    fun playCardSnap() {
        if (!enabled) return
        playTone(startHz = 360.0, endHz = 105.0, durationMs = 75, volume = 0.24)
    }

    fun playSlash(suit: BreathingSuit) {
        if (!enabled) return
        val (f1, f2) = when (suit) {
            BreathingSuit.WATER -> 660.0 to 190.0
            BreathingSuit.FLAME -> 430.0 to 115.0
            BreathingSuit.THUNDER -> 1120.0 to 240.0
            BreathingSuit.BEAST -> 320.0 to 95.0
            BreathingSuit.DEMON -> 520.0 to 80.0
        }
        playTone(startHz = f1, endHz = f2, durationMs = 190, volume = 0.28, harmonic = suit == BreathingSuit.THUNDER)
    }

    fun playTaiko() {
        if (!enabled) return
        playTone(startHz = 148.0, endHz = 44.0, durationMs = 340, volume = 0.36)
    }

    private fun playTone(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        volume: Double,
        harmonic: Boolean = false
    ) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = (sampleRate * durationMs) / 1000
                val pcm = ShortArray(totalSamples)
                var phase = 0.0

                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / totalSamples
                    val freq = startHz + (endHz - startHz) * t
                    phase += 2.0 * PI * freq / sampleRate
                    val env = exp(-4.2 * t)
                    val base = sin(phase)
                    val wave = if (harmonic) (base * 0.7 + sin(phase * 2.5) * 0.3) else base
                    pcm[i] = (wave * env * volume * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }

                val bufferBytes = pcm.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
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
                    .setBufferSizeInBytes(maxOf(bufferBytes, minBuf))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep((durationMs + 40).toLong())
                track.stop()
                track.release()
            }
        }
    }
}
