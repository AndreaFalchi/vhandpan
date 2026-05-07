package com.falchi.vhandpan

interface SoundPlayer {
    fun playNote(
        note: String,
        transposition: Int = 0,
        sustained: Boolean = false,
        resonance: Float = 0.5f
    )
    fun stopNote(note: String)
}

expect fun getSoundPlayer(): SoundPlayer
