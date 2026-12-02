package com.example.music

internal fun buildExercisesPartOne(): List<Exercise> = listOf(
    exercise1MinuetInG(),
    exercise2BourreeInEm(),
    exercise3MozartK331(),
    exercise4BeethovenOdeToJoy(),
    exercise5HaydnSurprise()
)

private fun exercise1MinuetInG(): Exercise {
    val key = KeySignature.G_MAJOR
    val meter = Meter.THREE_FOUR
    val measures = buildScore(meter, key) {
        // Sección A (c. 1-8)
        m(section = "A", doubleBar = false) {
            n("D5", Q); n("G4", E); n("A4", E); n("B4", E); n("C5", E)
            c("I", 0, "G2", "B3", "D4", "G4")
        }
        m {
            n("D5", Q); n("G4", Q); n("G4", Q)
            c("I", 0, "G2", "B3", "D4", "G4")
        }
        m {
            n("E5", Q); n("C5", E); n("D5", E); n("E5", E); n("F5", E)
            c("IV", 0, "C3", "C4", "E4", "G4")
        }
        m {
            n("G5", Q); n("G4", Q); n("G4", Q)
            c("I", 0, "G2", "B3", "D4", "G4")
        }
        m {
            n("C5", Q); n("D5", E); n("C5", E); n("B4", E); n("A4", E)
            c("IV", 0, "C3", "C4", "E4", "G4")
        }
        m {
            n("B4", Q); n("C5", S); n("B4", S); n("A4", E); n("G4", E); n("F4", E)
            c("I6", 0, "B2", "D4", "G4", "B4")
        }
        m {
            n("G4", DQ); n("A4", E); n("B4", E); n("G4", E)
            c("ii6", 0, "C3", "E4", "G4", "A4")
        }
        m {
            n("A4", H, tie = true); n("A4", Q)
            c("V", 0, "D3", "D4", "F#4", "A4")
        }

        // Sección B (c. 9-16)
        m(section = "B") {
            n("B5", Q); n("G5", E); n("A5", E); n("B5", E); n("G5", E)
            c("I", 0, "G2", "B3", "D4", "G4")
        }
        m {
            n("A5", Q); n("D5", E); n("E5", E); n("F5", E); n("D5", E)
            c("V", 0, "D3", "D4", "F#4", "A4")
        }
        m {
            n("G5", Q); n("E5", E); n("F5", E); n("G5", E); n("D5", E)
            c("vi", 0, "E3", "E4", "G4", "B4")
        }
        m {
            n("C#5", E); n("B4", Q); n("C#5", E); n("A4", Q) // Síncopa melódica
            c("V/V", 0, "A2", "C#4", "E4", "G4")
        }
        m {
            n("A4", E); n("B4", E); n("C#5", E); n("D5", E); n("E5", E); n("F5", E)
            c("V/V", 0, "A2", "C#4", "E4", "A4")
        }
        m {
            n("G5", Q); n("F5", Q); n("E5", Q)
            c("V7", 0, "D3", "C4", "F#4", "A4")
        }
        m {
            n("F5", DE); n("E5", S); n("D5", Q); n("C5", Q)
            c("V7", 0, "D3", "C4", "F#4", "A4")
        }
        m {
            n("D5", H); r(Q)
            c("V", 0, "D3", "D4", "F#4", "A4")
        }

        // Sección A (c. 17-24)
        m(section = "A") {
            n("D5", Q); n("G4", E); n("A4", E); n("B4", E); n("C5", E)
            c("I", 0, "G2", "B3", "D4", "G4")
        }
        m {
            n("D5", Q); n("G4", Q); n("G4", Q)
            c("I", 0, "G2", "B3", "D4", "G4")
        }
        m {
            n("E5", Q); n("C5", E); n("D5", E); n("E5", E); n("F5", E)
            c("IV", 0, "C3", "C4", "E4", "G4")
        }
        m {
            n("G5", Q); n("G4", Q); n("G4", Q)
            c("I", 0, "G2", "B3", "D4", "G4")
        }
        m {
            n("C5", Q); n("D5", E); n("C5", E); n("B4", E); n("A4", E)
            c("IV", 0, "C3", "C4", "E4", "G4")
        }
        m {
            n("B4", Q); n("C5", E); n("B4", E); n("A4", E); n("G4", E)
            c("I", 0, "G2", "B3", "D4", "G4")
        }
        m {
            n("A4", Q); n("B4", E); n("A4", E); n("G4", E); n("F4", E)
            c("V7", 0, "D3", "C4", "F#4", "A4")
        }
        m {
            n("G4", DH)
            c("I", 0, "G2", "B3", "D4", "G4")
        }
    }

    return Exercise(
        id = "ex_01_minuet_g",
        order = 1,
        title = "Minueto en Sol Mayor (BWV Anh. 114)",
        workSubtitle = "Cuaderno de Anna Magdalena Bach",
        composer = "Christian Petzold / J. S. Bach",
        period = Period.BAROQUE,
        periodLabel = "Barroco",
        meter = meter,
        clef = Clef.TREBLE,
        keySignature = key,
        isOriginalKey = true,
        tonalityBadge = "Tonalidad original · Sol Mayor (1♯)",
        form = "ABA",
        defaultBpm = 108,
        tempoMarking = "Moderato",
        rhythmicFeatures = listOf("Semicorcheas", "Negra con puntillo", "Síncopa", "Ligadura"),
        pedagogicalNote = "Fraseo barroco en 3/4 con equilibrio entre corcheas articuladas, semicorcheas ornamentales y alteración accidental (Do♯) en la sección B hacia la dominante.",
        measures = measures
    )
}

private fun exercise2BourreeInEm(): Exercise {
    val key = KeySignature.E_MINOR
    val meter = Meter.TWO_FOUR
    val measures = buildScore(meter, key) {
        // Sección A (c. 1-4)
        m(section = "A", doubleBar = false) {
            r(E); n("E3", E); n("F3", E); n("G3", E) // Contratiempo inicial
            c("i", 0, "E2", "E3", "G3", "B3")
        }
        m {
            n("F3", E); n("E3", E); n("D#3", E); n("E3", E)
            c("V7", 0, "B2", "D#3", "F#3", "A3")
        }
        m {
            n("B2", Q); n("C3", S); n("D3", S); n("E3", E)
            c("i", 0, "E2", "E3", "G3", "B3")
        }
        m {
            n("F3", DQ); n("E3", E)
            c("V", 0, "B2", "D#3", "F#3", "B3")
        }

        // Sección A (c. 5-8)
        m(section = "A") {
            n("G3", Q); n("F3", E); n("E3", E)
            c("III", 0, "G2", "G3", "B3", "D4")
        }
        m {
            n("D3", DE); n("C3", S); n("B2", E); n("C3", E)
            c("VII", 0, "D2", "F#3", "A3", "D4")
        }
        m {
            n("D3", E); n("E3", Q); n("D#3", E) // Síncopa
            c("iv", 0, "A2", "C3", "E3", "A3")
            c("V7", 24, "B2", "D#3", "F#3", "A3")
        }
        m {
            n("E3", H)
            c("i", 0, "E2", "E3", "G3", "B3")
        }

        // Sección B (c. 9-12)
        m(section = "B") {
            r(E); n("G3", E); n("A3", E); n("B3", E)
            c("III", 0, "G2", "G3", "B3", "D4")
        }
        m {
            n("A3", S); n("G3", S); n("F3", S); n("G3", S); n("A3", Q)
            c("VII", 0, "D2", "F#3", "A3", "D4")
        }
        m {
            n("G3", E); n("F3", E); n("E3", E); n("D#3", E)
            c("iv6", 0, "C3", "E3", "A3", "C4")
            c("V", 24, "B2", "D#3", "F#3", "B3")
        }
        m {
            n("E3", Q, tie = true); n("E3", E); n("F3", E)
            c("i", 0, "E2", "E3", "G3", "B3")
        }

        // Sección A (c. 13-16)
        m(section = "A") {
            n("G3", Q); n("F3", S); n("E3", S); n("D#3", E)
            c("i", 0, "E2", "E3", "G3", "B3")
        }
        m {
            n("E3", E); n("B2", E); n("C3", DE); n("D3", S)
            c("VI", 0, "C2", "E3", "G3", "C4")
        }
        m {
            n("E3", E); n("C3", E); n("B2", E); n("D#3", E)
            c("V7", 0, "B2", "D#3", "F#3", "A3")
        }
        m {
            n("E3", H)
            c("i", 0, "E2", "E3", "G3", "B3")
        }
    }

    return Exercise(
        id = "ex_02_bourree_em",
        order = 2,
        title = "Bourrée en Mi menor (BWV 996)",
        workSubtitle = "Suite para laúd en Mi menor",
        composer = "J. S. Bach",
        period = Period.BAROQUE,
        periodLabel = "Barroco",
        meter = meter,
        clef = Clef.BASS,
        keySignature = key,
        isOriginalKey = true,
        tonalityBadge = "Tonalidad original · Mi menor (1♯)",
        form = "AABA",
        defaultBpm = 94,
        tempoMarking = "Allegretto",
        rhythmicFeatures = listOf("Contratiempos", "Semicorcheas", "Corchea con puntillo", "Síncopa"),
        pedagogicalNote = "Entrenamiento en Clave de Fa en 4.ª sobre la escala de Mi menor armónica (sensible Re♯), combinando contratiempos barrocos y semicorcheas escalísticas.",
        measures = measures
    )
}

private fun exercise3MozartK331(): Exercise {
    val key = KeySignature.A_MAJOR
    val meter = Meter.SIX_EIGHT
    val measures = buildScore(meter, key) {
        // Sección A (c. 1-4)
        m(section = "A", doubleBar = false) {
            n("C5", DE); n("D5", S); n("C5", E); n("E5", Q); n("E5", E)
            c("I", 0, "A2", "A3", "C#4", "E4")
        }
        m {
            n("B4", DE); n("C5", S); n("B4", E); n("D5", Q); n("D5", E)
            c("V7", 0, "E2", "G#3", "B3", "D4")
        }
        m {
            n("A4", Q); n("A4", E); n("B4", Q); n("B4", E)
            c("I", 0, "A2", "A3", "C#4", "E4")
            c("V", 36, "E2", "G#3", "B3", "E4")
        }
        m {
            n("C5", DE); n("D5", S); n("C5", E); n("B4", Q); r(E)
            c("I6", 0, "C#3", "A3", "C#4", "E4")
            c("V", 36, "E2", "G#3", "B3", "E4")
        }

        // Sección A (c. 5-8)
        m(section = "A") {
            n("C5", DE); n("D5", S); n("C5", E); n("E5", Q); n("E5", E)
            c("I", 0, "A2", "A3", "C#4", "E4")
        }
        m {
            n("B4", DE); n("C5", S); n("B4", E); n("D5", Q); n("D5", E)
            c("V7", 0, "E2", "G#3", "B3", "D4")
        }
        m {
            n("A4", Q); n("C5", E); n("B4", DE); n("A4", S); n("G4", E)
            c("I64", 0, "E2", "A3", "C#4", "E4")
            c("V7", 36, "E2", "G#3", "B3", "D4")
        }
        m {
            n("A4", DQ, tie = true); n("A4", Q); r(E)
            c("I", 0, "A2", "A3", "C#4", "E4")
        }

        // Sección B (c. 9-12)
        m(section = "B") {
            n("B4", Q); n("B4", E); n("C5", Q); n("C5", E)
            c("V", 0, "E2", "G#3", "B3", "E4")
        }
        m {
            n("D5", DE); n("E5", S); n("D5", E); n("C5", Q); n("B4", E)
            c("V7", 0, "E2", "G#3", "B3", "D4")
            c("I", 36, "A2", "A3", "C#4", "E4")
        }
        m {
            dup("E5", "D5"); n("C5", Q); n("B4", E) // Dosillo en 6/8
            c("IV", 0, "D3", "A3", "D4", "F#4")
            c("I6", 36, "C#3", "A3", "C#4", "E4")
        }
        m {
            n("C5", E); n("B4", E); n("A4", E); n("B4", Q); r(E)
            c("ii6", 0, "D3", "B3", "D4", "F#4")
            c("V", 36, "E2", "G#3", "B3", "E4")
        }

        // Sección A (c. 13-18) — Retorno mozartiano completo con extensión cadencial
        m(section = "A") {
            n("C5", DE); n("D5", S); n("C5", E); n("E5", Q); n("E5", E)
            c("I", 0, "A2", "A3", "C#4", "E4")
        }
        m {
            n("B4", DE); n("C5", S); n("B4", E); n("D5", Q); n("D5", E)
            c("V7", 0, "E2", "G#3", "B3", "D4")
        }
        m {
            n("E5", Q); n("F5", E); n("E5", E); n("D5", E); n("C5", E)
            c("vi", 0, "F#2", "A3", "C#4", "F#4")
            c("IV", 36, "D3", "A3", "D4", "F#4")
        }
        m {
            n("B4", DE); n("C5", S); n("D5", E); n("C5", Q); n("B4", E)
            c("ii6", 0, "D3", "B3", "D4", "F#4")
            c("V7", 36, "E2", "G#3", "B3", "D4")
        }
        m {
            n("C5", E); n("D5", E); n("E5", E); n("B4", Q); n("G4", E)
            c("I64", 0, "E2", "A3", "C#4", "E4")
            c("V7", 36, "E2", "G#3", "B3", "D4")
        }
        m {
            n("A4", DQ, tie = true); n("A4", DQ)
            c("I", 0, "A2", "A3", "C#4", "E4")
        }
    }

    return Exercise(
        id = "ex_03_mozart_k331",
        order = 3,
        title = "Tema de la Sonata K. 331",
        workSubtitle = "Sonata para piano n.º 11 en La Mayor",
        composer = "W. A. Mozart",
        period = Period.CLASSICAL,
        periodLabel = "Clasicismo",
        meter = meter,
        clef = Clef.TREBLE,
        keySignature = key,
        isOriginalKey = true,
        tonalityBadge = "Tonalidad original · La Mayor (3♯)",
        form = "AABA",
        defaultBpm = 52,
        tempoMarking = "Andante grazioso",
        rhythmicFeatures = listOf("Corchea con puntillo + semicorchea", "Dosillo en 6/8", "Ligadura", "Compás compuesto"),
        pedagogicalNote = "Célebre tema siciliano en 6/8 con el límite máximo de 3 sostenidos (Fa♯, Do♯, Sol♯). Trabaja la precisión de la corchea con puntillo y un dosillo expresivo en la sección B.",
        measures = measures
    )
}

private fun exercise4BeethovenOdeToJoy(): Exercise {
    val key = KeySignature.D_MAJOR
    val meter = Meter.FOUR_FOUR
    val measures = buildScore(meter, key) {
        // Sección A (c. 1-4)
        m(section = "A", doubleBar = false) {
            n("F3", Q); n("F3", Q); n("G3", Q); n("A3", Q)
            c("I", 0, "D2", "D3", "F#3", "A3")
        }
        m {
            n("A3", Q); n("G3", Q); n("F3", Q); n("E3", Q)
            c("V", 0, "A2", "C#3", "E3", "A3")
        }
        m {
            n("D3", Q); n("D3", Q); n("E3", Q); n("F3", Q)
            c("I", 0, "D2", "D3", "F#3", "A3")
        }
        m {
            n("F3", DQ); n("E3", E); n("E3", H)
            c("I", 0, "D2", "D3", "F#3", "A3")
            c("V", 48, "A2", "C#3", "E3", "A3")
        }

        // Sección A (c. 5-8)
        m(section = "A") {
            n("F3", Q); n("F3", Q); n("G3", Q); n("A3", Q)
            c("I", 0, "D2", "D3", "F#3", "A3")
        }
        m {
            n("A3", Q); n("G3", Q); n("F3", Q); n("E3", Q)
            c("V7", 0, "A2", "C#3", "E3", "G3")
        }
        m {
            n("D3", Q); n("D3", Q); n("E3", Q); n("F3", Q)
            c("I", 0, "D2", "D3", "F#3", "A3")
        }
        m {
            n("E3", DQ); n("D3", E); n("D3", H)
            c("V7", 0, "A2", "C#3", "E3", "G3")
            c("I", 48, "D2", "D3", "F#3", "A3")
        }

        // Sección B (c. 9-12) — Incluye la célebre síncopa ligada de Beethoven
        m(section = "B") {
            n("E3", Q); n("E3", Q); n("F3", Q); n("D3", Q)
            c("V", 0, "A2", "C#3", "E3", "A3")
            c("I", 48, "D2", "D3", "F#3", "A3")
        }
        m {
            n("E3", Q); n("F3", E); n("G3", E); n("F3", Q); n("D3", Q)
            c("V", 0, "A2", "C#3", "E3", "A3")
            c("I", 48, "D2", "D3", "F#3", "A3")
        }
        m {
            n("E3", Q); n("F3", E); n("G3", E); n("F3", Q); n("E3", Q)
            c("V", 0, "A2", "C#3", "E3", "A3")
            c("vi", 48, "B2", "D3", "F#3", "B3")
        }
        m {
            n("D3", Q); n("E3", Q); n("A2", Q); n("F3", Q, tie = true) // Síncopa beethoveniana
            c("V/V", 0, "E2", "G#3", "B3", "E4")
            c("V", 48, "A2", "C#3", "E3", "A3")
        }

        // Sección A (c. 13-16)
        m(section = "A") {
            n("F3", Q); n("F3", Q); n("G3", Q); n("A3", Q)
            c("I", 0, "D2", "D3", "F#3", "A3")
        }
        m {
            n("A3", Q); n("G3", Q); n("F3", Q); n("E3", Q)
            c("V7", 0, "A2", "C#3", "E3", "G3")
        }
        m {
            n("D3", Q); n("D3", Q); tri("E3", "F3", "G3"); n("F3", Q) // Tresillo cadencial
            c("IV", 0, "G2", "B3", "D4", "G4")
            c("I64", 48, "A2", "D3", "F#3", "A3")
        }
        m {
            n("E3", DQ); n("D3", E); n("D3", H)
            c("V7", 0, "A2", "C#3", "E3", "G3")
            c("I", 48, "D2", "D3", "F#3", "A3")
        }
    }

    return Exercise(
        id = "ex_04_beethoven_joy",
        order = 4,
        title = "Himno de la Alegría (Sinfonía n.º 9)",
        workSubtitle = "Finale · Op. 125",
        composer = "L. van Beethoven",
        period = Period.CLASSICAL,
        periodLabel = "Clasicismo",
        meter = meter,
        clef = Clef.BASS,
        keySignature = key,
        isOriginalKey = true,
        tonalityBadge = "Tonalidad original · Re Mayor (2♯)",
        form = "AABA",
        defaultBpm = 104,
        tempoMarking = "Allegro assai",
        rhythmicFeatures = listOf("Negra con puntillo", "Síncopa ligada", "Tresillo", "4/4 clásico"),
        pedagogicalNote = "Lectura cantabile en registro de violonchelo/bombardino (Clave de Fa en 4.ª). Destaca la anticipación sincopada entre los compases 12 y 13, fiel a la partitura sinfónica.",
        measures = measures
    )
}

private fun exercise5HaydnSurprise(): Exercise {
    val key = KeySignature.C_MAJOR
    val meter = Meter.TWO_FOUR
    val measures = buildScore(meter, key) {
        // A (c. 1-4)
        m(section = "A", doubleBar = false) {
            n("C4", E); n("C4", E); n("E4", E); n("E4", E)
            c("I", 0, "C3", "C4", "E4", "G4")
        }
        m {
            n("G4", E); n("G4", E); n("E4", Q)
            c("I", 0, "C3", "C4", "E4", "G4")
        }
        m {
            n("F4", E); n("F4", E); n("D4", E); n("D4", E)
            c("V7", 0, "G2", "B3", "D4", "F4")
        }
        m {
            n("B3", E); n("B3", E); n("G3", Q)
            c("V", 0, "G2", "B3", "D4", "G4")
        }

        // A' (c. 5-8) — Variación con semicorcheas
        m(section = "A'") {
            n("C4", E); n("D4", S); n("E4", S); n("E4", E); n("F4", S); n("G4", S)
            c("I", 0, "C3", "C4", "E4", "G4")
        }
        m {
            n("G4", E); n("A4", S); n("G4", S); n("E4", Q)
            c("I", 0, "C3", "C4", "E4", "G4")
        }
        m {
            n("F4", E); n("G4", S); n("F4", S); n("D4", E); n("E4", S); n("D4", S)
            c("V7", 0, "G2", "B3", "D4", "F4")
        }
        m {
            n("C4", Q); r(E); n("G4", E) // Contratiempo de enlace
            c("I", 0, "C3", "C4", "E4", "G4")
        }

        // B (c. 9-12)
        m(section = "B") {
            n("A4", E); n("A4", E); n("F#4", E); n("F#4", E)
            c("V/V", 0, "D3", "C4", "F#4", "A4")
        }
        m {
            n("G4", E); n("G4", E); n("D4", Q)
            c("V", 0, "G2", "B3", "D4", "G4")
        }
        m {
            n("E4", DE); n("F4", S); n("G4", E); n("A4", E)
            c("vi", 0, "A2", "C4", "E4", "A4")
            c("IV", 24, "F2", "C4", "F4", "A4")
        }
        m {
            n("G4", Q); r(Q)
            c("V", 0, "G2", "B3", "D4", "G4")
        }

        // B' (c. 13-16)
        m(section = "B'") {
            n("A4", E); n("G4", S); n("F#4", S); n("G4", E); n("D4", E)
            c("V/V", 0, "D3", "C4", "F#4", "A4")
            c("V", 24, "G2", "B3", "D4", "G4")
        }
        m {
            n("E4", E); n("G4", Q); n("F4", E) // Síncopa
            c("I6", 0, "E3", "C4", "E4", "G4")
            c("V7", 24, "G2", "B3", "D4", "F4")
        }
        m {
            n("E4", S); n("F4", S); n("G4", S); n("A4", S); n("F4", E); n("D4", E)
            c("ii6", 0, "F2", "A3", "D4", "F4")
        }
        m {
            n("G4", Q, tie = true); n("G4", E); r(E)
            c("V7", 0, "G2", "B3", "D4", "F4")
        }

        // A'' (c. 17-20) — Con tresillos
        m(section = "A''") {
            n("C4", E); n("E4", E); tri("G4", "A4", "G4")
            c("I", 0, "C3", "C4", "E4", "G4")
        }
        m {
            n("E4", DE); n("F4", S); n("G4", Q)
            c("I", 0, "C3", "C4", "E4", "G4")
        }
        m {
            tri("A4", "G4", "F4"); n("D4", E); n("B3", E)
            c("IV", 0, "F2", "C4", "F4", "A4")
            c("V7", 24, "G2", "B3", "D4", "F4")
        }
        m {
            n("C4", Q); r(E); n("E4", E)
            c("I", 0, "C3", "C4", "E4", "G4")
        }

        // Coda (c. 21-24)
        m(section = "Coda") {
            n("G4", E); n("E4", E); n("F4", E); n("D4", E)
            c("I", 0, "C3", "C4", "E4", "G4")
            c("V7", 24, "G2", "B3", "D4", "F4")
        }
        m {
            n("E4", E); n("C4", E); n("D4", DE); n("B3", S)
            c("I", 0, "C3", "C4", "E4", "G4")
            c("V7", 24, "G2", "B3", "D4", "F4")
        }
        m {
            n("C4", E); n("E4", E); n("G4", Q)
            c("I", 0, "C3", "C4", "E4", "G4")
        }
        m {
            n("C5", H)
            c("I", 0, "C3", "C4", "E4", "G4")
        }
    }

    return Exercise(
        id = "ex_05_haydn_surprise",
        order = 5,
        title = "Andante de la Sinfonía «La Sorpresa»",
        workSubtitle = "Sinfonía n.º 94 en Sol Mayor · 2.º mov.",
        composer = "Joseph Haydn",
        period = Period.CLASSICAL,
        periodLabel = "Clasicismo",
        meter = meter,
        clef = Clef.TREBLE,
        keySignature = key,
        isOriginalKey = true,
        tonalityBadge = "Tonalidad original · Do Mayor (0 alt.)",
        form = "AA'BB'A''CODA",
        defaultBpm = 84,
        tempoMarking = "Andante",
        rhythmicFeatures = listOf("Semicorcheas", "Tresillos", "Contratiempos", "Corchea con puntillo"),
        pedagogicalNote = "Forma con variaciones clásicas (AA'BB'A''Coda). Excelente para trabajar la subdivisión binaria en 2/4, las variaciones en semicorcheas y el contraste rítmico con tresillos.",
        measures = measures
    )
}
