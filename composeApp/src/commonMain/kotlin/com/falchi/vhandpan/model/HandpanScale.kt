package com.falchi.vhandpan.model

enum class HandpanScale(
    val scaleName: String,
    val ding: String,
    val notes: List<String>
) {
    CELTIC_MINOR(
        "Celtic Minor",
        "D3",
        listOf("A3", "C4", "D4", "E4", "F4", "G4", "A4", "C5")
    ),
    INTEGRAL(
        "Integral",
        "D3",
        listOf("A3", "Bb3", "C4", "D4", "E4", "F4", "A4")
    ),
    KURD(
        "Kurd",
        "D3",
        listOf("A3", "Bb3", "C4", "D4", "E4", "F4", "G4", "A4")
    ),
    PYGMY(
        "Pygmy",
        "F3",
        listOf("G3", "Ab3", "C4", "Eb4", "F4", "G4", "Ab4", "C5")
    ),
    AMARA(
        "Amara",
        "D3",
        listOf("A3", "C4", "D4", "E4", "F4", "G4", "A4")
    ),
    EQUINOX(
        "Equinox",
        "E3",
        listOf("G3", "B3", "C4", "D4", "E4", "F#4", "G4")
    )
}
