package com.example.music

internal fun buildExercisesPartTwo(): List<Exercise> = listOf(
    exercise6SchumannMerryFarmer(),
    exercise7BrahmsLullaby(),
    exercise8LaTarara(),
    exercise9ALaNanitaNana(),
    exercise10BarcarolaPastoral()
)

private fun exercise6SchumannMerryFarmer(): Exercise {
    val key = KeySignature.F_MAJOR
    val meter = Meter.FOUR_FOUR
    val measures = buildScore(meter, key) {
        // Sección A (c. 1-4)
        m(section = "A", doubleBar = false) {
            r(Q); n("C3", Q); n("F3", DQ); n("A3", E)
            c("I", 0, "F2", "F3", "A3", "C4")
        }
        m {
            n("C4", Q); n("A3", Q); n("D4", Q); n("B3", Q)
            c("I", 0, "F2", "F3", "A3", "C4")
            c("IV", 48, "Bb2", "D3", "F3", "Bb3")
        }
        m {
            n("C4", Q); n("A3", Q); n("G3", E); n("A3", E); n("B3", E); n("G3", E)
            c("I64", 0, "C2", "F3", "A3", "C4")
            c("V7", 48, "C2", "E3", "G3", "Bb3")
        }
        m {
            n("A3", Q); n("F3", Q); n("C3", Q); r(Q)
            c("I", 0, "F2", "F3", "A3", "C4")
        }

        // Sección B (c. 5-8)
        m(section = "B") {
            n("G3", Q); n("G3", DQ); n("A3", E); n("B3", Q)
            c("V7", 0, "C2", "E3", "G3", "Bb3")
        }
        m {
            n("A3", E); n("C4", Q); n("B3", E); n("A3", Q); n("G3", Q) // Síncopa
            c("I", 0, "F2", "F3", "A3", "C4")
            c("V", 48, "C2", "E3", "G3", "C4")
        }
        m {
            n("A3", Q); n("B3", S); n("A3", S); n("G3", E); n("F3", Q); n("E3", Q)
            c("ii", 0, "G2", "D3", "G3", "Bb3")
            c("V7", 48, "C2", "E3", "G3", "Bb3")
        }
        m {
            n("G3", H); r(Q); n("C3", Q)
            c("V", 0, "C2", "E3", "G3", "C4")
        }

        // Sección A (c. 9-12)
        m(section = "A") {
            n("F3", DQ); n("A3", E); n("C4", Q); n("A3", Q)
            c("I", 0, "F2", "F3", "A3", "C4")
        }
        m {
            n("D4", Q); n("B3", Q); n("C4", Q); n("A3", Q)
            c("IV", 0, "Bb2", "D3", "F3", "Bb3")
            c("I", 48, "F2", "F3", "A3", "C4")
        }
        m {
            n("B3", Q); n("G3", E); n("A3", E); n("B3", E); n("G3", E); n("E3", Q)
            c("ii6", 0, "Bb2", "D3", "G3", "Bb3")
            c("V7", 48, "C2", "E3", "G3", "Bb3")
        }
        m {
            n("F3", H, tie = true); n("F3", Q); r(Q)
            c("I", 0, "F2", "F3", "A3", "C4")
        }

        // Sección C (c. 13-16)
        m(section = "C") {
            n("D3", Q); n("F3", E); n("A3", E); n("D4", Q); n("C4", Q)
            c("vi", 0, "D2", "D3", "F3", "A3")
        }
        m {
            n("B3", DE); n("A3", S); n("G3", Q); tri("A3", "B3", "C4"); n("A3", Q)
            c("IV", 0, "Bb2", "D3", "F3", "Bb3")
            c("I", 48, "F2", "F3", "A3", "C4")
        }
        m {
            n("G3", S); n("A3", S); n("B3", S); n("C4", S); n("D4", Q); n("C4", E); n("B3", E); n("A3", E); n("G3", E)
            c("ii", 0, "G2", "D3", "G3", "Bb3")
            c("V7", 48, "C2", "E3", "G3", "Bb3")
        }
        m {
            n("C4", H); r(Q); n("C3", Q)
            c("V", 0, "C2", "E3", "G3", "C4")
        }

        // Sección A (c. 17-20)
        m(section = "A") {
            n("F3", DQ); n("A3", E); n("C4", Q); n("A3", Q)
            c("I", 0, "F2", "F3", "A3", "C4")
        }
        m {
            n("D4", Q); n("B3", Q); n("C4", Q); n("A3", Q)
            c("IV", 0, "Bb2", "D3", "F3", "Bb3")
            c("I", 48, "F2", "F3", "A3", "C4")
        }
        m {
            n("G3", E); n("A3", E); n("B3", E); n("G3", E); n("A3", Q); n("G3", Q)
            c("V7", 0, "C2", "E3", "G3", "Bb3")
        }
        m {
            n("F3", W)
            c("I", 0, "F2", "F3", "A3", "C4")
        }
    }

    return Exercise(
        id = "ex_06_schumann_farmer",
        order = 6,
        title = "El campesino alegre (Op. 68 n.º 10)",
        workSubtitle = "Álbum para la juventud",
        composer = "Robert Schumann",
        period = Period.ROMANTIC,
        periodLabel = "Romanticismo",
        meter = meter,
        clef = Clef.BASS,
        keySignature = key,
        isOriginalKey = true,
        tonalityBadge = "Tonalidad original · Fa Mayor (1♭)",
        form = "ABACA",
        defaultBpm = 100,
        tempoMarking = "Frisch und munter",
        rhythmicFeatures = listOf("Negra con puntillo", "Síncopas", "Semicorcheas", "Tresillo"),
        pedagogicalNote = "Tema originalmente escrito para la mano izquierda en Clave de Fa en 4.ª. Desarrolla agilidad sobre el arpegio de tónica en Fa Mayor y estructura rondó ABACA.",
        measures = measures
    )
}

private fun exercise7BrahmsLullaby(): Exercise {
    val key = KeySignature.EB_MAJOR
    val meter = Meter.THREE_FOUR
    val measures = buildScore(meter, key) {
        // Sección A (c. 1-8)
        m(section = "A", doubleBar = false) {
            r(Q); n("G4", E); n("G4", E); n("B4", Q)
            c("I", 0, "Eb3", "G3", "Bb3", "Eb4")
        }
        m {
            n("G4", DQ); n("G4", E); n("B4", Q)
            c("I", 0, "Eb3", "G3", "Bb3", "Eb4")
        }
        m {
            n("G4", E); n("B4", E); n("E5", Q); n("D5", Q)
            c("I", 0, "Eb3", "G3", "Bb3", "Eb4")
            c("V7", 48, "Bb2", "Ab3", "Bb3", "D4")
        }
        m {
            n("C5", Q); n("C5", Q); n("B4", Q)
            c("IV", 0, "Ab2", "Ab3", "C4", "Eb4")
            c("I6", 48, "G2", "G3", "Bb3", "Eb4")
        }
        m {
            n("F4", E); n("G4", E); n("A4", Q); n("F4", Q)
            c("V7", 0, "Bb2", "Ab3", "Bb3", "D4")
        }
        m {
            n("F4", E); n("G4", E); n("A4", Q); r(E); n("F4", E) // Contratiempo suave
            c("V7", 0, "Bb2", "Ab3", "Bb3", "D4")
        }
        m {
            n("A4", E); n("D5", E); n("C5", Q); n("B4", Q)
            c("V7", 0, "Bb2", "Ab3", "Bb3", "D4")
        }
        m {
            n("E5", H, tie = true); n("E5", Q)
            c("I", 0, "Eb3", "G3", "Bb3", "Eb4")
        }

        // Sección B (c. 9-12)
        m(section = "B") {
            n("E4", E); n("E4", E); n("E5", H)
            c("I", 0, "Eb3", "G3", "Bb3", "Eb4")
        }
        m {
            n("C5", DE); n("A4", S); n("B4", H)
            c("IV", 0, "Ab2", "Ab3", "C4", "Eb4")
            c("I", 24, "Eb3", "G3", "Bb3", "Eb4")
        }
        m {
            n("G4", E); n("E4", E); n("A4", Q); n("B4", Q)
            c("IV", 0, "Ab2", "Ab3", "C4", "Eb4")
        }
        m {
            n("C5", E); n("B4", Q); n("A4", E); n("B4", Q) // Síncopa dulce
            c("ii6", 0, "Ab2", "F3", "Ab3", "C4")
            c("V7", 48, "Bb2", "Ab3", "Bb3", "D4")
        }

        // Sección A (c. 13-20)
        m(section = "A") {
            n("E4", E); n("E4", E); n("E5", H)
            c("I", 0, "Eb3", "G3", "Bb3", "Eb4")
        }
        m {
            n("C5", E); n("A4", E); n("B4", Q); n("G4", Q)
            c("IV", 0, "Ab2", "Ab3", "C4", "Eb4")
            c("I", 24, "Eb3", "G3", "Bb3", "Eb4")
        }
        m {
            n("G4", E); n("E4", E); n("A4", Q); n("G4", Q)
            c("IV", 0, "Ab2", "Ab3", "C4", "Eb4")
            c("I64", 48, "Bb2", "G3", "Bb3", "Eb4")
        }
        m {
            n("F4", DQ); n("G4", E); n("A4", Q)
            c("V7", 0, "Bb2", "Ab3", "Bb3", "D4")
        }
        m {
            n("B4", Q); tri("C5", "B4", "A4"); n("G4", Q) // Tresillo expresivo
            c("I", 0, "Eb3", "G3", "Bb3", "Eb4")
        }
        m {
            n("A4", Q); n("G4", Q); n("F4", Q)
            c("ii6", 0, "Ab2", "F3", "Ab3", "C4")
            c("V7", 48, "Bb2", "Ab3", "Bb3", "D4")
        }
        m {
            n("G4", DE); n("F4", S); n("E4", Q); n("F4", Q)
            c("V7", 0, "Bb2", "Ab3", "Bb3", "D4")
        }
        m {
            n("E4", DH)
            c("I", 0, "Eb3", "G3", "Bb3", "Eb4")
        }
    }

    return Exercise(
        id = "ex_07_brahms_lullaby",
        order = 7,
        title = "Canción de cuna (Op. 49 n.º 4)",
        workSubtitle = "Wiegenlied",
        composer = "Johannes Brahms",
        period = Period.ROMANTIC,
        periodLabel = "Romanticismo",
        meter = meter,
        clef = Clef.TREBLE,
        keySignature = key,
        isOriginalKey = true,
        tonalityBadge = "Tonalidad original · Mi♭ Mayor (3♭)",
        form = "ABA",
        defaultBpm = 76,
        tempoMarking = "Zart bewegt",
        rhythmicFeatures = listOf("Negra con puntillo", "Corchea con puntillo", "Tresillo", "Síncopa"),
        pedagogicalNote = "Entonación romántica con el límite máximo de 3 bemoles (Si♭, Mi♭, La♭). Ideal para trabajar saltos de sexta y octava ligados con afinación estable.",
        measures = measures
    )
}

private fun exercise8LaTarara(): Exercise {
    val key = KeySignature.A_MINOR
    val meter = Meter.TWO_FOUR
    val measures = buildScore(meter, key) {
        // Sección A (c. 1-4)
        m(section = "A", doubleBar = false) {
            n("E3", E); n("A3", E); n("B3", E); n("C4", E)
            c("i", 0, "A2", "A3", "C4", "E4")
        }
        m {
            n("B3", E); n("A3", Q); n("G#3", E) // Síncopa española
            c("V7", 0, "E2", "G#3", "B3", "D4")
        }
        m {
            n("A3", DE); n("B3", S); n("C4", E); n("B3", E)
            c("i", 0, "A2", "A3", "C4", "E4")
        }
        m {
            n("A3", Q); r(E); n("E3", E) // Contratiempo
            c("i", 0, "A2", "A3", "C4", "E4")
        }

        // Sección B (c. 5-8)
        m(section = "B") {
            n("C4", E); n("C4", E); n("D4", E); n("C4", E)
            c("III", 0, "C3", "G3", "C4", "E4")
        }
        m {
            n("B3", S); n("C4", S); n("B3", S); n("A3", S); n("G#3", Q)
            c("V", 0, "E2", "G#3", "B3", "E4")
        }
        m {
            n("A3", E); n("B3", E); n("C4", E); n("D4", E)
            c("iv", 0, "D2", "F3", "A3", "D4")
        }
        m {
            n("B3", Q, tie = true); n("B3", Q)
            c("V", 0, "E2", "G#3", "B3", "E4")
        }

        // Sección A (c. 9-12)
        m(section = "A") {
            n("E3", E); n("A3", E); n("B3", E); n("C4", E)
            c("i", 0, "A2", "A3", "C4", "E4")
        }
        m {
            n("B3", E); n("A3", Q); n("G#3", E)
            c("V7", 0, "E2", "G#3", "B3", "D4")
        }
        m {
            n("A3", E); n("C4", E); n("B3", E); n("G#3", E)
            c("i", 0, "A2", "A3", "C4", "E4")
            c("V", 24, "E2", "G#3", "B3", "E4")
        }
        m {
            n("A3", H)
            c("i", 0, "A2", "A3", "C4", "E4")
        }

        // Sección C (c. 13-16) — Episodio con tresillos y aire popular
        m(section = "C") {
            tri("A3", "B3", "C4"); n("D4", E); n("C4", E)
            c("iv", 0, "D2", "F3", "A3", "D4")
        }
        m {
            n("B3", DE); n("A3", S); n("G#3", E); n("E3", E)
            c("V7", 0, "E2", "G#3", "B3", "D4")
        }
        m {
            r(E); n("F3", E); n("E3", S); n("F3", S); n("G#3", E)
            c("VI", 0, "F2", "F3", "A3", "C4")
            c("V", 24, "E2", "G#3", "B3", "E4")
        }
        m {
            n("B3", Q); r(E); n("E3", E)
            c("V", 0, "E2", "G#3", "B3", "E4")
        }

        // Sección A (c. 17-20)
        m(section = "A") {
            n("E3", E); n("A3", E); n("B3", E); n("C4", E)
            c("i", 0, "A2", "A3", "C4", "E4")
        }
        m {
            n("B3", E); n("A3", Q); n("G#3", E)
            c("V7", 0, "E2", "G#3", "B3", "D4")
        }
        m {
            tri("C4", "B3", "A3"); n("G#3", E); n("B3", E)
            c("i64", 0, "E2", "A3", "C4", "E4")
            c("V7", 24, "E2", "G#3", "B3", "D4")
        }
        m {
            n("A3", H)
            c("i", 0, "A2", "A3", "C4", "E4")
        }
    }

    return Exercise(
        id = "ex_08_la_tarara",
        order = 8,
        title = "La tarara (adaptación rítmica 3.º EE)",
        workSubtitle = "Cancionero Popular Español",
        composer = "Tradicional Español",
        period = Period.TRADITIONAL,
        periodLabel = "Tradicional Español",
        meter = meter,
        clef = Clef.BASS,
        keySignature = key,
        isOriginalKey = false,
        tonalityBadge = "Adaptada a La menor (0 alt.)",
        form = "ABACA",
        defaultBpm = 92,
        tempoMarking = "Allegretto con garbo",
        rhythmicFeatures = listOf("Síncopas", "Contratiempos", "Tresillos", "Semicorcheas"),
        pedagogicalNote = "Adaptación del popular romance español en Clave de Fa en 4.ª y modo menor armónico (Sol♯). Refuerza síncopas de corchea-negra-corchea, contratiempos y tresillos.",
        measures = measures
    )
}

private fun exercise9ALaNanitaNana(): Exercise {
    val key = KeySignature.D_MINOR
    val meter = Meter.SIX_EIGHT
    val measures = buildScore(meter, key) {
        // Sección A (c. 1-8)
        m(section = "A", doubleBar = false) {
            n("A4", Q); n("F4", E); n("G4", Q); n("A4", E)
            c("i", 0, "D3", "F3", "A3", "D4")
        }
        m {
            n("B4", Q); n("A4", E); n("G4", DQ)
            c("iv", 0, "G2", "G3", "Bb3", "D4")
        }
        m {
            n("G4", DE); n("A4", S); n("G4", E); n("F4", Q); n("E4", E)
            c("V7", 0, "A2", "G3", "A3", "C#4")
        }
        m {
            n("F4", DQ, tie = true); n("F4", Q); r(E)
            c("i", 0, "D3", "F3", "A3", "D4")
        }
        m {
            n("A4", Q); n("A4", E); n("D5", Q); n("C5", E)
            c("i", 0, "D3", "F3", "A3", "D4")
            c("VII", 36, "C3", "G3", "C4", "E4")
        }
        m {
            n("B4", Q); n("A4", E); n("G4", Q); n("F4", E)
            c("VI", 0, "Bb2", "F3", "Bb3", "D4")
            c("iv", 36, "G2", "G3", "Bb3", "D4")
        }
        m {
            n("E4", Q); n("G4", E); n("F4", Q); n("E4", E)
            c("V7", 0, "A2", "G3", "A3", "C#4")
        }
        m {
            n("D4", DQ, tie = true); n("D4", Q); r(E)
            c("i", 0, "D3", "F3", "A3", "D4")
        }

        // Sección B (c. 9-12) — Incluye dosillo expresivo en 6/8 y contratiempo
        m(section = "B") {
            r(E); n("F4", E); n("G4", E); n("A4", Q); n("A4", E) // Contratiempo inicial
            c("III", 0, "F2", "F3", "A3", "C4")
        }
        m {
            dup("C5", "B4"); n("A4", Q); n("G4", E) // Dosillo en 6/8
            c("VI", 0, "Bb2", "F3", "Bb3", "D4")
            c("VII", 36, "C3", "G3", "C4", "E4")
        }
        m {
            n("A4", DE); n("B4", S); n("A4", E); n("G4", E); n("F4", E); n("E4", E)
            c("iv", 0, "G2", "G3", "Bb3", "D4")
            c("V", 36, "A2", "E3", "A3", "C#4")
        }
        m {
            n("E4", DQ); n("C#4", Q); r(E)
            c("V7", 0, "A2", "G3", "A3", "C#4")
        }

        // Sección A (c. 13-20)
        m(section = "A") {
            n("A4", Q); n("F4", E); n("G4", Q); n("A4", E)
            c("i", 0, "D3", "F3", "A3", "D4")
        }
        m {
            n("B4", Q); n("A4", E); n("G4", DQ)
            c("iv", 0, "G2", "G3", "Bb3", "D4")
        }
        m {
            n("G4", DE); n("A4", S); n("G4", E); n("F4", Q); n("E4", E)
            c("V7", 0, "A2", "G3", "A3", "C#4")
        }
        m {
            n("F4", DQ); n("A4", Q); n("A4", E)
            c("i", 0, "D3", "F3", "A3", "D4")
        }
        m {
            n("D5", Q); n("C5", E); dup("B4", "A4") // Segundo dosillo cadencial
            c("i", 0, "D3", "F3", "A3", "D4")
            c("iv", 36, "G2", "G3", "Bb3", "D4")
        }
        m {
            n("G4", Q); n("F4", E); n("E4", Q); n("C#4", E)
            c("V7", 0, "A2", "G3", "A3", "C#4")
        }
        m {
            n("E4", DE); n("F4", S); n("G4", E); n("F4", Q); n("E4", E)
            c("V7", 0, "A2", "G3", "A3", "C#4")
        }
        m {
            n("D4", DQ, tie = true); n("D4", DQ)
            c("i", 0, "D3", "F3", "A3", "D4")
        }
    }

    return Exercise(
        id = "ex_09_nanita_nana",
        order = 9,
        title = "A la nanita nana (arreglo ternario)",
        workSubtitle = "Villancico tradicional español",
        composer = "Tradicional Español",
        period = Period.TRADITIONAL,
        periodLabel = "Tradicional Español",
        meter = meter,
        clef = Clef.TREBLE,
        keySignature = key,
        isOriginalKey = false,
        tonalityBadge = "Transportada a Re menor (1♭)",
        form = "ABA",
        defaultBpm = 52,
        tempoMarking = "Dolce · Andantino",
        rhythmicFeatures = listOf("Dosillo en 6/8", "Corchea con puntillo", "Ligadura", "Contratiempo"),
        pedagogicalNote = "Arreglo lírico en 6/8 con sensible accidental (Do♯) y dosillos característicos de 3.º EE que contrastan con el balanceo ternario natural del villancico.",
        measures = measures
    )
}

private fun exercise10BarcarolaPastoral(): Exercise {
    val key = KeySignature.BB_MAJOR
    val meter = Meter.NINE_EIGHT
    val measures = buildScore(meter, key) {
        // Sección A (c. 1-4)
        m(section = "A", doubleBar = false) {
            n("D3", Q); n("E3", E); n("F3", Q); n("D3", E); n("B2", DQ)
            c("I", 0, "Bb1", "D3", "F3", "Bb3")
        }
        m {
            n("E3", Q); n("F3", E); n("G3", Q); n("E3", E); n("F3", DQ)
            c("IV", 0, "Eb2", "Eb3", "G3", "Bb3")
            c("I64", 72, "F2", "D3", "F3", "Bb3")
        }
        m {
            n("G3", E); n("F3", E); n("E3", E); n("D3", Q); n("C3", E); n("D3", Q); n("B2", E)
            c("ii6", 0, "Eb2", "C3", "G3", "Bb3")
            c("I", 72, "Bb1", "D3", "F3", "Bb3")
        }
        m {
            n("C3", DQ, tie = true); n("C3", Q); n("D3", E); n("C3", DQ)
            c("V7", 0, "F2", "Eb3", "F3", "A3")
        }

        // Sección A' (c. 5-8) — Con corchea con puntillo + semicorchea
        m(section = "A'") {
            n("D3", DE); n("E3", S); n("F3", E); n("G3", Q); n("F3", E); n("D3", DQ)
            c("I", 0, "Bb1", "D3", "F3", "Bb3")
        }
        m {
            n("E3", DE); n("F3", S); n("G3", E); n("A3", Q); n("G3", E); n("F3", DQ)
            c("IV", 0, "Eb2", "Eb3", "G3", "Bb3")
            c("I", 72, "Bb1", "D3", "F3", "Bb3")
        }
        m {
            n("F3", E); n("E3", E); n("D3", E); n("C3", Q); n("A2", E); n("C3", Q); n("E3", E)
            c("V7", 0, "F2", "Eb3", "F3", "A3")
        }
        m {
            n("B2", DQ, tie = true); n("B2", DQ); r(Q); n("F3", E)
            c("I", 0, "Bb1", "D3", "F3", "Bb3")
        }

        // Sección B (c. 9-12) — Con dosillo en 9/8
        m(section = "B") {
            n("G3", Q); n("A3", E); n("B3", Q); n("A3", E); n("G3", DQ)
            c("vi", 0, "G2", "D3", "G3", "Bb3")
        }
        m {
            dup("A3", "G3"); n("F3", Q); n("D3", E); n("F3", DQ) // Dosillo en 9/8
            c("V/V", 0, "C2", "E3", "G3", "Bb3")
            c("I64", 36, "F2", "D3", "F3", "Bb3")
        }
        m {
            n("E3", E); n("F3", E); n("G3", E); n("F3", Q); n("E3", E); n("D3", Q); n("C3", E)
            c("IV", 0, "Eb2", "Eb3", "G3", "Bb3")
            c("V7", 72, "F2", "Eb3", "F3", "A3")
        }
        m {
            n("C3", DQ); n("F3", Q); n("E3", E); n("D3", DQ)
            c("V", 0, "F2", "C3", "F3", "A3")
        }

        // Sección B' (c. 13-16)
        m(section = "B'") {
            n("G3", DE); n("A3", S); n("G3", E); n("F3", Q); n("D3", E); n("E3", DQ)
            c("vi", 0, "G2", "D3", "G3", "Bb3")
            c("IV", 72, "Eb2", "Eb3", "G3", "Bb3")
        }
        m {
            n("D3", Q); n("F3", E); dup("G3", "F3"); n("E3", Q); n("D3", E) // Dosillo en pulso 2
            c("I", 0, "Bb1", "D3", "F3", "Bb3")
            c("ii6", 36, "Eb2", "C3", "G3", "Bb3")
        }
        m {
            r(E); n("C3", E); n("D3", E); n("E3", Q); n("G3", E); n("F3", Q); n("A3", E) // Contratiempo
            c("ii", 0, "C2", "Eb3", "G3", "C4")
            c("V7", 72, "F2", "Eb3", "F3", "A3")
        }
        m {
            n("F3", DQ, tie = true); n("F3", Q); n("E3", E); n("D3", Q); n("C3", E)
            c("V7", 0, "F2", "Eb3", "F3", "A3")
        }

        // Sección A'' (c. 17-20)
        m(section = "A''") {
            n("D3", Q); n("E3", E); n("F3", DE); n("G3", S); n("F3", E); n("D3", DQ)
            c("I", 0, "Bb1", "D3", "F3", "Bb3")
        }
        m {
            n("E3", Q); n("G3", E); n("B3", Q); n("G3", E); n("F3", DQ)
            c("IV", 0, "Eb2", "Eb3", "G3", "Bb3")
            c("I", 72, "Bb1", "D3", "F3", "Bb3")
        }
        m {
            n("G3", E); n("F3", E); n("E3", E); dup("D3", "C3"); n("A2", Q); n("C3", E)
            c("ii6", 0, "Eb2", "C3", "G3", "Bb3")
            c("V7", 72, "F2", "Eb3", "F3", "A3")
        }
        m {
            n("B2", DQ, tie = true); n("B2", DQ); r(Q); n("D3", E)
            c("I", 0, "Bb1", "D3", "F3", "Bb3")
        }

        // Coda (c. 21-24)
        m(section = "Coda") {
            n("F3", Q); n("D3", E); n("E3", Q); n("C3", E); n("D3", DQ)
            c("I", 0, "Bb1", "D3", "F3", "Bb3")
            c("V7", 36, "F2", "Eb3", "F3", "A3")
            c("I", 72, "Bb1", "D3", "F3", "Bb3")
        }
        m {
            n("G3", Q); n("E3", E); n("F3", Q); n("D3", E); n("C3", Q); n("A2", E)
            c("IV", 0, "Eb2", "Eb3", "G3", "Bb3")
            c("V7", 72, "F2", "Eb3", "F3", "A3")
        }
        m {
            n("B2", Q); n("D3", E); n("F3", Q); n("D3", E); n("C3", Q); n("F3", E)
            c("I", 0, "Bb1", "D3", "F3", "Bb3")
            c("V7", 72, "F2", "Eb3", "F3", "A3")
        }
        m {
            n("B2", DQ, tie = true); n("B2", DQ, tie = true); n("B2", DQ)
            c("I", 0, "Bb1", "D3", "F3", "Bb3")
        }
    }

    return Exercise(
        id = "ex_10_barcarola_pastoral",
        order = 10,
        title = "Barcarola / Melodía pastoral",
        workSubtitle = "Estilo romántico-popular castellano",
        composer = "Romanticismo / Tradicional",
        period = Period.ROMANTIC,
        secondaryPeriod = Period.TRADITIONAL,
        periodLabel = "Romanticismo / Trad.",
        meter = meter,
        clef = Clef.BASS,
        keySignature = key,
        isOriginalKey = true,
        tonalityBadge = "Tonalidad original · Si♭ Mayor (2♭)",
        form = "AA'BB'A''CODA",
        defaultBpm = 48,
        tempoMarking = "Andante pastorale",
        rhythmicFeatures = listOf("Compás de 9/8", "Dosillos", "Corchea con puntillo", "Ligaduras"),
        pedagogicalNote = "Barcarola pastoral en 9/8 diseñada para dominar la medida ternaria compuesta en Clave de Fa en 4.ª, combinando balanceo amplio, dosillos y fraseo romántico en Si♭ Mayor.",
        measures = measures
    )
}
