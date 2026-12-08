package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private const val TAG = "AtlasAudioEngine"
private const val SAMPLE_RATE = 44_100

/**
 * Lightweight, zero-permission PCM audio synthesizer powered by Android AudioTrack.
 * Provides phase-continuous sine wave playback for Frequency Lab and gentle
 * harmonic singing-bowl chimes for Chakra Studio breathing & session completion.
 */
class AtlasAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var targetHz: Float = 440f

    @Volatile
    private var isToneActive: Boolean = false

    private var toneJob: Job? = null
    private var chimeJob: Job? = null

    fun setFrequency(hz: Float) {
        targetHz = hz.coerceIn(40f, 1000f)
    }

    fun startTone(hz: Float) {
        setFrequency(hz)
        if (isToneActive && toneJob?.isActive == true) return
        isToneActive = true
        toneJob?.cancel()
        toneJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val minBufBytes = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(SAMPLE_RATE / 10)
                val bufferSamples = (minBufBytes / 2).coerceIn(512, 4096)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(SAMPLE_RATE)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSamples * 2 * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()

                val pcm = ShortArray(bufferSamples)
                var phase = 0.0
                var smoothedHz = targetHz.toDouble()
                var envelope = 0.0
                val maxAmp = Short.MAX_VALUE * 0.22 // Gentle, safe listening level

                while (isActive && isToneActive) {
                    val goalHz = targetHz.toDouble()
                    for (i in pcm.indices) {
                        // Smooth frequency glides and click-free attack envelope
                        smoothedHz += (goalHz - smoothedHz) * 0.0025
                        envelope = (envelope + 0.0012).coerceAtMost(1.0)
                        val sample = sin(phase) * envelope * maxAmp
                        pcm[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        phase += 2.0 * PI * smoothedHz / SAMPLE_RATE
                        if (phase >= 2.0 * PI) phase -= 2.0 * PI
                    }
                    val written = track.write(pcm, 0, pcm.size)
                    if (written < 0) break
                    if (written == 0) kotlinx.coroutines.delay(16L)
                }

                // Soft release tail before stopping
                if (isToneActive) {
                    for (i in pcm.indices) {
                        envelope *= 0.992
                        val sample = sin(phase) * envelope * maxAmp
                        pcm[i] = sample.toInt().toShort()
                        phase += 2.0 * PI * smoothedHz / SAMPLE_RATE
                    }
                    track.write(pcm, 0, pcm.size)
                }
                track.stop()
            } catch (e: Exception) {
                Log.w(TAG, "AudioTrack tone synthesis unavailable on this device: ${e.message}")
            } finally {
                isToneActive = false
                try {
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun stopTone() {
        isToneActive = false
        toneJob?.cancel()
        toneJob = null
    }

    fun playSingingBowlChime(baseHz: Float = 396f, completionBell: Boolean = false) {
        chimeJob?.cancel()
        chimeJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val durationSec = if (completionBell) 1.5 else 0.95
                val totalSamples = (SAMPLE_RATE * durationSec).toInt()
                val pcm = ShortArray(totalSamples)
                val f0 = baseHz.toDouble().coerceIn(180.0, 880.0)
                val attackSamples = (SAMPLE_RATE * 0.025).toInt().coerceAtLeast(1)
                val maxAmp = Short.MAX_VALUE * if (completionBell) 0.26 else 0.18

                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                    val decay = exp(-t * if (completionBell) 2.2 else 3.4)
                    val fundamental = sin(2.0 * PI * f0 * t) * 0.72
                    val harmonic2 = sin(2.0 * PI * (f0 * 2.0) * t) * 0.20 * exp(-t * 1.4)
                    val shimmer = sin(2.0 * PI * (f0 * 2.756) * t) * 0.08 * exp(-t * 2.5)
                    val valSample = (fundamental + harmonic2 + shimmer) * attack * decay * maxAmp
                    pcm[i] = valSample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(SAMPLE_RATE)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                kotlinx.coroutines.delay((durationSec * 1000).toLong() + 80L)
                track.stop()
            } catch (e: Exception) {
                Log.w(TAG, "AudioTrack chime playback skipped: ${e.message}")
            } finally {
                try {
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun release() {
        stopTone()
        chimeJob?.cancel()
        scope.cancel()
    }
}
