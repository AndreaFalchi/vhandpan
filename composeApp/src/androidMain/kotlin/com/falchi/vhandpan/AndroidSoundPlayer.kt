package com.falchi.vhandpan

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.exp

class AndroidSoundPlayer : SoundPlayer {
    private val sampleRate = 44100
    private val activeTracks = ConcurrentHashMap<String, AudioTrack>()

    override fun playNote(note: String, transposition: Int, sustained: Boolean, resonance: Float) {
        stopNote(note)

        val frequency = noteToFrequency(note, transposition)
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
            .setBufferSizeInBytes(sampleRate * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        if (sustained) {
            // Sustained: Add a bit of vibrato based on resonance
            val cycleSamples = (sampleRate / frequency).toInt().coerceAtLeast(10)
            val samples = ShortArray(cycleSamples)
            for (i in 0 until cycleSamples) {
                val t = i.toDouble() / sampleRate
                // Resonance adds a subtle frequency wobble (vibrato)
                val vibrato = 1.0 + (sin(2.0 * PI * 5.0 * t) * 0.005 * resonance)
                val freq = frequency * vibrato
                
                var sample = sin(2.0 * PI * freq * t) * 0.5
                sample += sin(2.0 * PI * freq * 2.0 * t) * 0.2
                sample += sin(2.0 * PI * freq * 3.0 * t) * 0.1
                
                samples[i] = (sample * Short.MAX_VALUE * 0.6).toInt().toShort()
            }
            audioTrack.write(samples, 0, cycleSamples)
            audioTrack.setLoopPoints(0, cycleSamples, -1)
            audioTrack.play()
            activeTracks[note] = audioTrack
        } else {
            // Transient: Resonance affects the decay duration
            val duration = 1.0 + (resonance * 2.0) // 1s to 3s duration
            val numSamples = (sampleRate * duration).toInt()
            val samples = ShortArray(numSamples)
            
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                // Decay is slower if resonance is high
                val decayFactor = 3.0 / (1.0 + resonance)
                val decay = exp(-decayFactor * i / (sampleRate * 1.0))
                
                var sample = sin(2.0 * PI * frequency * t) * 0.6 * exp(-2.0 * t)
                sample += sin(2.0 * PI * frequency * 2.0 * t) * 0.3 * exp(-4.0 * t)
                sample += sin(2.0 * PI * frequency * 3.0 * t) * 0.15 * exp(-6.0 * t)
                
                if (i < 500) {
                    sample += (Math.random() * 2 - 1) * 0.1 * (1.0 - i/500.0)
                }

                samples[i] = (sample * Short.MAX_VALUE * 0.7 * decay).toInt().toShort()
            }
            audioTrack.write(samples, 0, numSamples)
            audioTrack.play()
            
            Thread {
                try {
                    Thread.sleep((duration * 1000).toLong())
                    audioTrack.stop()
                    audioTrack.release()
                } catch (e: Exception) {}
            }.start()
        }
    }

    override fun stopNote(note: String) {
        activeTracks.remove(note)?.let { track ->
            try {
                track.stop()
                track.release()
            } catch (e: Exception) {}
        }
    }

    private fun noteToFrequency(note: String, transposition: Int): Double {
        val notes = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
        val keyName = note.substring(0, note.length - 1).uppercase()
        val octaveChar = note.last()
        val octave = if (octaveChar.isDigit()) octaveChar.toString().toInt() else 4
        val keyIndex = notes.indexOf(keyName)
        if (keyIndex == -1) return 440.0 
        
        val midiNote = (octave + 1) * 12 + keyIndex + transposition
        return 440.0 * Math.pow(2.0, (midiNote - 69) / 12.0)
    }
}

actual fun getSoundPlayer(): SoundPlayer = AndroidSoundPlayer()
