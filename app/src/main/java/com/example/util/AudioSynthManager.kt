package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.*
import kotlin.math.sin
import kotlin.math.PI

object AudioSynthManager {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var melodyJob: Job? = null
    var isMusicOn = false
    var isSoundFxOn = true

    // Generate simple sine wave buffer with pleasant volumetric scaling
    private fun generateSineWave(frequency: Double, durationMs: Int, sampleRate: Int = 8000): ShortArray {
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val angle = 2.0 * PI * i / (sampleRate / frequency)
            // Volume is scaled to 0.25 to make it gentle on young children's ears
            buffer[i] = (sin(angle) * Short.MAX_VALUE * 0.22).toInt().toShort()
        }
        return buffer
    }

    // Generate square wave buffer for retro synth 8-bit feedback sounds!
    private fun generateSquareWave(frequency: Double, durationMs: Int, sampleRate: Int = 8000): ShortArray {
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
        val buffer = ShortArray(numSamples)
        val periodSamples = (sampleRate / frequency).toInt().coerceAtLeast(1)
        for (i in 0 until numSamples) {
            val phase = i % periodSamples
            val value = if (phase < periodSamples / 2) Short.MAX_VALUE * 0.15 else -Short.MAX_VALUE * 0.15
            buffer[i] = value.toInt().toShort()
        }
        return buffer
    }

    // High quality synthesized gaming feedback sound effects
    fun playSound(type: SoundType) {
        if (!isSoundFxOn) return
        scope.launch {
            try {
                val sampleRate = 16000
                val buffer: ShortArray = when (type) {
                    SoundType.CORRECT -> {
                        // Quick beautiful ascending clean melody (C5 -> E5 -> G5)
                        val b1 = generateSineWave(523.25, 90, sampleRate) // C5
                        val b2 = generateSineWave(659.25, 90, sampleRate) // E5
                        val b3 = generateSineWave(783.99, 180, sampleRate) // G5
                        b1 + b2 + b3
                    }
                    SoundType.CORRECT_FAST -> {
                        // Rapid exciting sound for high streaks (G5 -> C6)
                        val b1 = generateSineWave(783.99, 70, sampleRate) // G5
                        val b2 = generateSineWave(1046.50, 220, sampleRate) // C6
                        b1 + b2
                    }
                    SoundType.WRONG -> {
                        // Downward custom sound (F#3 -> D3)
                        val b1 = generateSquareWave(185.00, 120, sampleRate) // F#3
                        val b2 = generateSquareWave(146.83, 200, sampleRate) // D3
                        b1 + b2
                    }
                    SoundType.CLICK -> {
                        // Bubble burst sound
                        generateSineWave(880.0, 30, sampleRate)
                    }
                    SoundType.POWER_UP -> {
                        // Lovely up-sweep arpeggio
                        val b1 = generateSineWave(261.63, 50, sampleRate)
                        val b2 = generateSineWave(329.63, 50, sampleRate)
                        val b3 = generateSineWave(392.00, 50, sampleRate)
                        val b4 = generateSineWave(523.25, 50, sampleRate)
                        val b5 = generateSineWave(1046.50, 140, sampleRate)
                        b1 + b2 + b3 + b4 + b5
                    }
                }

                val audioTrack = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(buffer, 0, buffer.size)
                audioTrack.play()
                delay((buffer.size.toFloat() / sampleRate * 1000).toLong() + 50)
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Toggle background music on/off dynamically with comfortable note sequencing
    fun startBackgroundMusic() {
        isMusicOn = true
        if (melodyJob != null && melodyJob!!.isActive) return
        melodyJob = scope.launch(Dispatchers.Default) {
            val sampleRate = 8000
            // Cheerful retro nursery rhyme progression
            val melodyNotes = listOf(
                261.63, 261.63, 293.66, 329.63, 261.63, 329.63, 293.66, 196.00, // C4 C4 D4 E4 C4 E4 D4 G3
                261.63, 261.63, 293.66, 329.63, 261.63, 196.00, 261.63, 261.63  // C4 C4 D4 E4 C4 G3 C4 C4
            )
            val noteDurations = listOf(
                300, 300, 300, 300, 300, 300, 450, 450,
                300, 300, 300, 300, 300, 300, 450, 700
            )

            while (isActive && isMusicOn) {
                for (i in melodyNotes.indices) {
                    if (!isActive || !isMusicOn) break
                    val freq = melodyNotes[i]
                    val dur = noteDurations[i]
                    
                    val activeLen = (dur * 0.85).toInt()
                    val buffer = generateSineWave(freq, activeLen, sampleRate)
                    val silenceLen = (dur * 0.15).toInt()
                    val silenceBuffer = ShortArray((sampleRate * (silenceLen / 1000.0)).toInt())
                    val playBuffer = buffer + silenceBuffer

                    try {
                        val audioTrack = AudioTrack.Builder()
                            .setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                    .build()
                            )
                            .setAudioFormat(
                                AudioFormat.Builder()
                                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                    .setSampleRate(sampleRate)
                                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                    .build()
                            )
                            .setBufferSizeInBytes(playBuffer.size * 2)
                            .setTransferMode(AudioTrack.MODE_STATIC)
                            .build()

                        audioTrack.write(playBuffer, 0, playBuffer.size)
                        audioTrack.play()
                        delay(dur.toLong())
                        audioTrack.stop()
                        audioTrack.release()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        delay(dur.toLong()) // Safe fallback
                    }
                }
                delay(1200) // Beautiful 1.2 second resting pause before cycling loop
            }
        }
    }

    fun stopBackgroundMusic() {
        isMusicOn = false
        melodyJob?.cancel()
        melodyJob = null
    }
}

enum class SoundType {
    CORRECT, CORRECT_FAST, WRONG, CLICK, POWER_UP
}
