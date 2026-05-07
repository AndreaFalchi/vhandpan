package com.falchi.vhandpan

class IosSoundPlayer : SoundPlayer {
    override fun playNote(note: String, transposition: Int, sustained: Boolean, resonance: Float) {}
    override fun stopNote(note: String) {}
}

actual fun getSoundPlayer(): SoundPlayer = IosSoundPlayer()
