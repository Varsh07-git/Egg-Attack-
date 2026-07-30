package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.ToneGenerator
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

class SoundManager(private val context: Context) {

    var soundEnabled: Boolean = true
    var musicEnabled: Boolean = true
    var vibrationEnabled: Boolean = true

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private var toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 80)
    } catch (_: Exception) {
        null
    }

    private var musicJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    // --- SOUND EFFECTS SYNTHESIZER ---

    fun playButtonClick() {
        if (!soundEnabled) return
        scope.launch {
            playToneSweep(startFreq = 400f, endFreq = 600f, durationMs = 50)
        }
    }

    fun playThrow() {
        if (!soundEnabled) return
        scope.launch {
            // Whoosh sound: downward noise glide
            playToneSweep(startFreq = 800f, endFreq = 200f, durationMs = 120)
        }
    }

    fun playHit() {
        if (!soundEnabled) return
        scope.launch {
            // Splat sound: sharp low squish frequency transition
            playToneSweep(startFreq = 250f, endFreq = 90f, durationMs = 150)
        }
    }

    fun playLaugh() {
        if (!soundEnabled) return
        scope.launch {
            // Hilarious cartoon "HA-HA-HA-HA" chuckles
            val pitches = floatArrayOf(523f, 659f, 587f, 698f, 783f)
            for (p in pitches) {
                playToneSweep(startFreq = p, endFreq = p + 80f, durationMs = 60)
                delay(40)
            }
        }
    }

    fun playMiss() {
        if (!soundEnabled) return
        scope.launch {
            // "Boing" upward pitch slide
            playToneSweep(startFreq = 150f, endFreq = 500f, durationMs = 200)
        }
    }

    fun playCombo() {
        if (!soundEnabled) return
        scope.launch {
            // Joyful fanfare chime
            val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f)
            for (note in notes) {
                playToneSweep(startFreq = note, endFreq = note * 1.05f, durationMs = 80)
                delay(60)
            }
        }
    }

    fun playGameOver() {
        if (!soundEnabled) return
        scope.launch {
            val notes = floatArrayOf(440f, 415f, 392f, 349f)
            for (note in notes) {
                playToneSweep(startFreq = note, endFreq = note - 20f, durationMs = 120)
                delay(100)
            }
        }
    }

    // Audio Track Tone Generator for smooth sine sweep
    private fun playToneSweep(startFreq: Float, endFreq: Float, durationMs: Int) {
        val sampleRate = 22050
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / numSamples
            val currentFreq = startFreq + (endFreq - startFreq) * progress
            val angle = 2.0 * Math.PI * currentFreq * t
            // Apply volume fade out envelope to eliminate clicks
            val envelope = 1.0 - progress
            val sample = (sin(angle) * Short.MAX_VALUE * 0.5 * envelope).toInt().toShort()
            buffer[i] = sample
        }

        try {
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
            // Clean up after playing
            scope.launch {
                delay(durationMs.toLong() + 50)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {
            // Fallback to ToneGenerator if AudioTrack fails
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, durationMs)
            } catch (_: Exception) {}
        }
    }

    // --- BACKGROUND MUSIC CHIPTUNE LOOP ---

    fun startMusic() {
        if (musicJob != null || !musicEnabled) return
        musicJob = scope.launch {
            // Fun playful melody loop notes (C major scale chiptune pattern)
            val melody = intArrayOf(
                523, 523, 659, 783, 659, 783, 880, 783,
                659, 523, 587, 523, 440, 523, 587, 659
            )
            var index = 0
            while (isActive && musicEnabled) {
                val note = melody[index % melody.size]
                playToneSweep(startFreq = note.toFloat(), endFreq = note.toFloat(), durationMs = 100)
                index++
                delay(220)
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun updateMusicState(enabled: Boolean) {
        musicEnabled = enabled
        if (enabled) {
            startMusic()
        } else {
            stopMusic()
        }
    }

    // --- VIBRATION FEEDBACK ---

    fun vibrateClick() {
        if (!vibrationEnabled) return
        vibrate(30)
    }

    fun vibrateHit() {
        if (!vibrationEnabled) return
        vibrate(80)
    }

    fun vibrateCombo() {
        if (!vibrationEnabled) return
        vibratePattern(longArrayOf(0, 50, 40, 70))
    }

    fun vibrateGameOver() {
        if (!vibrationEnabled) return
        vibratePattern(longArrayOf(0, 100, 80, 150))
    }

    private fun vibrate(durationMs: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {}
    }

    private fun vibratePattern(pattern: LongArray) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, -1)
            }
        } catch (_: Exception) {}
    }
}
