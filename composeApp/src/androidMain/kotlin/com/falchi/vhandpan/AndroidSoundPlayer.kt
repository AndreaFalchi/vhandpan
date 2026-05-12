package com.falchi.vhandpan

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.exp

class AndroidSoundPlayer : SoundPlayer {
    private val sampleRate = 44100
    private val activeTracks = ConcurrentHashMap<String, AudioTrack>()
    private val scheduler = Executors.newSingleThreadScheduledExecutor()
    
    // Limit the total number of simultaneous tracks to prevent native crashes
    private val maxSimultaneousTracks = 20
    private val allTracks = mutableListOf<Pair<Long, AudioTrack>>()

    override fun playNote(note: String, transposition: Int, sustained: Boolean, resonance: Float) {
        synchronized(this) {
            stopNote(note)
            ensureTrackLimit()
        }

        val frequency = noteToFrequency(note, transposition)
        
        if (sustained) {
            val audioTrack = createAudioTrack(sampleRate * 2) // 2s buffer for loop
            val cycleSamples = (sampleRate / frequency).toInt().coerceAtLeast(10)
            val samples = ShortArray(cycleSamples)
            val normalizedResonance = resonance / 10f
            
            for (i in 0 until cycleSamples) {
                val t = i.toDouble() / sampleRate
                val vibrato = 1.0 + (sin(2.0 * PI * 10.0 * t) * 0.01 * normalizedResonance)
                val freq = frequency * vibrato
                var sample = sin(2.0 * PI * freq * t) * 0.35
                sample += sin(2.0 * PI * freq * 2.0 * t) * 0.12
                sample += sin(2.0 * PI * freq * 3.0 * t) * 0.06
                
                val finalSample = (sample * Short.MAX_VALUE * 0.5)
                samples[i] = finalSample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            
            audioTrack.write(samples, 0, cycleSamples)
            audioTrack.setLoopPoints(0, cycleSamples, -1)
            audioTrack.play()
            activeTracks[note] = audioTrack
            synchronized(this) {
                allTracks.add(System.currentTimeMillis() to audioTrack)
            }
        } else {
            val duration = resonance.toDouble().coerceAtLeast(0.2)
            val numSamples = (sampleRate * duration).toInt()
            val bufferSize = numSamples * 2
            
            val audioTrack = try {
                createAudioTrack(bufferSize)
            } catch (e: Exception) {
                return // Fail gracefully if we can't create more
            }

            val baseDecay = 4.6 / duration 
            val normalizedResonance = resonance / 10f
            val samples = ShortArray(numSamples)
            
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                
                // Lower gains and cleaner synthesis to prevent clipping when multiple notes ring
                var sample = sin(2.0 * PI * frequency * t) * 0.4 * exp(-baseDecay * t)
                sample += sin(2.0 * PI * frequency * 2.0 * t) * 0.15 * exp(-baseDecay * 1.5 * t)
                sample += sin(2.0 * PI * frequency * 3.0 * t) * 0.08 * exp(-baseDecay * 2.0 * t)
                
                // Cleaner beating effect
                val beating = 1.0 + (sin(2.0 * PI * 12.0 * t) * 0.08 * normalizedResonance * exp(-baseDecay * 0.5 * t))
                
                if (i < 300) { // Reduced strike noise
                    sample += (Math.random() * 2 - 1) * 0.05 * (1.0 - i/300.0)
                }

                // Final gain reduction to 0.4 (from 0.7) to allow more simultaneous notes without noise
                val finalSample = (sample * Short.MAX_VALUE * 0.4 * beating)
                samples[i] = finalSample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            
            audioTrack.write(samples, 0, numSamples)
            audioTrack.play()
            
            synchronized(this) {
                allTracks.add(System.currentTimeMillis() to audioTrack)
            }

            scheduler.schedule({
                synchronized(this) {
                    try {
                        audioTrack.stop()
                        audioTrack.release()
                        allTracks.removeAll { it.second == audioTrack }
                    } catch (e: Exception) {}
                }
            }, (duration * 1000).toLong() + 100, TimeUnit.MILLISECONDS)
        }
    }

    private fun createAudioTrack(bufferSizeInBytes: Int): AudioTrack {
        return AudioTrack.Builder()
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
            .setBufferSizeInBytes(bufferSizeInBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
    }

    private fun ensureTrackLimit() {
        while (allTracks.size >= maxSimultaneousTracks) {
            val oldest = allTracks.removeAt(0)
            try {
                oldest.second.stop()
                oldest.second.release()
            } catch (e: Exception) {}
        }
    }

    override fun stopNote(note: String) {
        activeTracks.remove(note)?.let { track ->
            synchronized(this) {
                try {
                    track.stop()
                    track.release()
                    allTracks.removeAll { it.second == track }
                } catch (e: Exception) {}
            }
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
