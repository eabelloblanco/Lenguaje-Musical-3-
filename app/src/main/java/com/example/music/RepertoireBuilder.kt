package com.example.music

/**
 * Clean DSL helper for authoring musically accurate, self-validating conservatory scores.
 * Automatically resolves key-signature alterations, tracks in-measure accidentals,
 * links tied notes across events/measures, and validates exact measure tick sums.
 */
internal class MeasureBuilder(
    private val number: Int,
    private val meter: Meter,
    private val key: KeySignature,
    private val sectionLabel: String? = null,
    private val doubleBarBefore: Boolean = false,
    private var incomingTie: Boolean = false
) {
    private val events = mutableListOf<MusicEvent>()
    private val chords = mutableListOf<ChordEvent>()
    private val activeMeasureAlterations = mutableMapOf<Pair<NoteLetter, Int>, Int>()

    var outgoingTie: Boolean = false
        private set

    fun n(
        pitchSpec: String,
        duration: NoteDuration,
        tie: Boolean = false
    ) {
        val parsed = parsePitch(pitchSpec, key)
        val keyDefault = key.defaultAlteration(parsed.letter)
        val currentState = activeMeasureAlterations[parsed.letter to parsed.octave] ?: keyDefault

        val displayAcc = if (parsed.alteration != currentState) {
            activeMeasureAlterations[parsed.letter to parsed.octave] = parsed.alteration
            when (parsed.alteration) {
                1 -> Accidental.SHARP
                -1 -> Accidental.FLAT
                else -> Accidental.NATURAL
            }
        } else {
            null
        }

        val event = MusicEvent(
            pitch = parsed,
            duration = duration,
            tieToNext = tie,
            tieFromPrev = incomingTie,
            displayAccidental = displayAcc
        )
        incomingTie = tie
        outgoingTie = tie
        events.add(event)
    }

    fun r(duration: NoteDuration) {
        incomingTie = false
        outgoingTie = false
        events.add(MusicEvent(pitch = null, duration = duration))
    }

    /** Adds an eighth-note triplet (3 × 8 ticks = 24 ticks = 1 quarter note) */
    fun tri(p1: String, p2: String, p3: String) {
        addTupletNote(p1, NoteDuration.TRIPLET_EIGHTH, TupletPos.START)
        addTupletNote(p2, NoteDuration.TRIPLET_EIGHTH, TupletPos.MIDDLE)
        addTupletNote(p3, NoteDuration.TRIPLET_EIGHTH, TupletPos.END)
    }

    /** Adds a duplet (dosillo) in compound meter 6/8 or 9/8 (2 × 18 ticks = 36 ticks = 1 dotted quarter) */
    fun dup(p1: String, p2: String) {
        addTupletNote(p1, NoteDuration.DUPLET_EIGHTH, TupletPos.START)
        addTupletNote(p2, NoteDuration.DUPLET_EIGHTH, TupletPos.END)
    }

    private fun addTupletNote(pitchSpec: String, duration: NoteDuration, pos: TupletPos) {
        val parsed = parsePitch(pitchSpec, key)
        val keyDefault = key.defaultAlteration(parsed.letter)
        val currentState = activeMeasureAlterations[parsed.letter to parsed.octave] ?: keyDefault
        val displayAcc = if (parsed.alteration != currentState) {
            activeMeasureAlterations[parsed.letter to parsed.octave] = parsed.alteration
            when (parsed.alteration) {
                1 -> Accidental.SHARP
                -1 -> Accidental.FLAT
                else -> Accidental.NATURAL
            }
        } else {
            null
        }
        events.add(
            MusicEvent(
                pitch = parsed,
                duration = duration,
                tieFromPrev = incomingTie,
                displayAccidental = displayAcc,
                tupletPos = pos
            )
        )
        incomingTie = false
        outgoingTie = false
    }

    fun c(roman: String, startTick: Int, bass: String, vararg voices: String) {
        chords.add(
            ChordEvent(
                roman = roman,
                startTick = startTick,
                bassMidi = parsePitch(bass, key).midi,
                chordMidis = voices.map { parsePitch(it, key).midi }
            )
        )
    }

    fun build(): Measure {
        val sum = events.sumOf { it.duration.ticks }
        check(sum == meter.measureTicks) {
            "Measure $number in ${meter.label} has $sum ticks, expected ${meter.measureTicks}"
        }
        return Measure(
            number = number,
            sectionLabel = sectionLabel,
            doubleBarBefore = doubleBarBefore,
            events = events.toList(),
            chords = chords.toList()
        )
    }
}

internal class ScoreBuilder(
    private val meter: Meter,
    private val key: KeySignature
) {
    private val measures = mutableListOf<Measure>()
    private var tieAcrossBar = false

    fun m(
        section: String? = null,
        doubleBar: Boolean = section != null && measures.isNotEmpty(),
        block: MeasureBuilder.() -> Unit
    ) {
        val builder = MeasureBuilder(
            number = measures.size + 1,
            meter = meter,
            key = key,
            sectionLabel = section,
            doubleBarBefore = doubleBar,
            incomingTie = tieAcrossBar
        )
        builder.block()
        tieAcrossBar = builder.outgoingTie
        measures.add(builder.build())
    }

    fun build(): List<Measure> = measures.toList()
}

internal fun buildScore(
    meter: Meter,
    key: KeySignature,
    block: ScoreBuilder.() -> Unit
): List<Measure> = ScoreBuilder(meter, key).apply(block).build()

/**
 * Parses pitch strings like "G4" (uses key signature), "F#4" (explicit sharp),
 * "Bb3" (explicit flat), "Fn4" (explicit natural).
 */
internal fun parsePitch(spec: String, key: KeySignature): Pitch {
    val letter = when (spec[0].uppercaseChar()) {
        'C' -> NoteLetter.C
        'D' -> NoteLetter.D
        'E' -> NoteLetter.E
        'F' -> NoteLetter.F
        'G' -> NoteLetter.G
        'A' -> NoteLetter.A
        'B' -> NoteLetter.B
        else -> error("Invalid pitch letter in '$spec'")
    }
    var idx = 1
    val explicitAlt: Int? = when (spec.getOrNull(idx)) {
        '#' -> {
            idx++
            1
        }
        'b' -> {
            idx++
            -1
        }
        'n' -> {
            idx++
            0
        }
        else -> null
    }
    val octave = spec.substring(idx).toInt()
    val alteration = explicitAlt ?: key.defaultAlteration(letter)
    return Pitch(letter = letter, octave = octave, alteration = alteration)
}

// Concise duration aliases for readable score definitions
internal val W = NoteDuration.WHOLE
internal val DH = NoteDuration.DOTTED_HALF
internal val H = NoteDuration.HALF
internal val DQ = NoteDuration.DOTTED_QUARTER
internal val Q = NoteDuration.QUARTER
internal val DE = NoteDuration.DOTTED_EIGHTH
internal val E = NoteDuration.EIGHTH
internal val S = NoteDuration.SIXTEENTH
