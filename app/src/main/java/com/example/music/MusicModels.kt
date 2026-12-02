package com.example.music

const val TICKS_PER_QUARTER = 24

enum class Period(val labelEs: String) {
    BAROQUE("Barroco"),
    CLASSICAL("Clasicismo"),
    ROMANTIC("Romanticismo"),
    TRADITIONAL("Tradicional Español")
}

enum class Meter(
    val label: String,
    val numerator: Int,
    val denominator: Int,
    val measureTicks: Int,
    val beatsPerMeasure: Int,
    val beatTicks: Int,
    val isCompound: Boolean,
    val tempoUnitLabel: String
) {
    TWO_FOUR("2/4", 2, 4, 48, 2, 24, false, "♩"),
    THREE_FOUR("3/4", 3, 4, 72, 3, 24, false, "♩"),
    FOUR_FOUR("4/4", 4, 4, 96, 4, 24, false, "♩"),
    SIX_EIGHT("6/8", 6, 8, 72, 2, 36, true, "♩."),
    NINE_EIGHT("9/8", 9, 8, 108, 3, 36, true, "♩."),
    TWELVE_EIGHT("12/8", 12, 8, 144, 4, 36, true, "♩.")
}

enum class Clef(
    val labelEs: String,
    val shortLabel: String,
    val bottomLineDiatonicStep: Int
) {
    TREBLE("Clave de Sol", "Sol", 4 * 7 + 2), // E4
    BASS("Clave de Fa en 4.ª", "Fa 4.ª", 2 * 7 + 4) // G2
}

enum class Instrument(
    val displayName: String,
    val clef: Clef,
    val subtitle: String,
    val soundFontId: String
) {
    VIOLIN("Violín", Clef.TREBLE, "Cuerda frotada · Soprano", "violin"),
    PIANO("Piano", Clef.TREBLE, "Piano de cola · Neutro", "acoustic_grand_piano"),
    FLUTE("Flauta travesera", Clef.TREBLE, "Viento madera · Soprano", "flute"),
    CLARINET_CHALUMEAU("Clarinete (chalumeau)", Clef.BASS, "Registro grave cálido", "clarinet"),
    BASSOON("Fagot", Clef.BASS, "Doble lengüeta · Tenor/grave", "bassoon"),
    EUPHONIUM("Bombardino", Clef.BASS, "Metal grave redondo", "trombone"),
    CELLO("Violonchelo", Clef.BASS, "Cuerda frotada · Tenor/grave", "cello");

    companion object {
        fun forClef(clef: Clef): List<Instrument> = entries.filter { it.clef == clef }
    }
}

enum class NoteLetter(val stepIndex: Int, val semitoneOffset: Int, val solfegeEs: String) {
    C(0, 0, "Do"),
    D(1, 2, "Re"),
    E(2, 4, "Mi"),
    F(3, 5, "Fa"),
    G(4, 7, "Sol"),
    A(5, 9, "La"),
    B(6, 11, "Si")
}

enum class Accidental(val semitoneDelta: Int, val symbol: String) {
    FLAT(-1, "♭"),
    NATURAL(0, "♮"),
    SHARP(1, "♯")
}

enum class KeySignature(
    val labelEs: String,
    val shortLabel: String,
    val accidentalsCount: Int, // >0 sharps, <0 flats (always within -3..+3)
    val isMinor: Boolean,
    val tonicLetter: NoteLetter,
    val tonicAlteration: Int,
    val tonicMidiTreble: Int,
    val tonicMidiBass: Int
) {
    C_MAJOR("Do Mayor (0 alt.)", "Do M", 0, false, NoteLetter.C, 0, 60, 48),
    A_MINOR("La menor (0 alt.)", "La m", 0, true, NoteLetter.A, 0, 69, 45),
    G_MAJOR("Sol Mayor (1♯)", "Sol M (1♯)", 1, false, NoteLetter.G, 0, 67, 43),
    E_MINOR("Mi menor (1♯)", "Mi m (1♯)", 1, true, NoteLetter.E, 0, 64, 40),
    D_MAJOR("Re Mayor (2♯)", "Re M (2♯)", 2, false, NoteLetter.D, 0, 62, 50),
    B_MINOR("Si menor (2♯)", "Si m (2♯)", 2, true, NoteLetter.B, 0, 71, 47),
    A_MAJOR("La Mayor (3♯)", "La M (3♯)", 3, false, NoteLetter.A, 0, 69, 45),
    FS_MINOR("Fa♯ menor (3♯)", "Fa♯ m (3♯)", 3, true, NoteLetter.F, 1, 66, 42),
    F_MAJOR("Fa Mayor (1♭)", "Fa M (1♭)", -1, false, NoteLetter.F, 0, 65, 41),
    D_MINOR("Re menor (1♭)", "Re m (1♭)", -1, true, NoteLetter.D, 0, 62, 50),
    BB_MAJOR("Si♭ Mayor (2♭)", "Si♭ M (2♭)", -2, false, NoteLetter.B, -1, 70, 46),
    G_MINOR("Sol menor (2♭)", "Sol m (2♭)", -2, true, NoteLetter.G, 0, 67, 43),
    EB_MAJOR("Mi♭ Mayor (3♭)", "Mi♭ M (3♭)", -3, false, NoteLetter.E, -1, 63, 51),
    C_MINOR("Do menor (3♭)", "Do m (3♭)", -3, true, NoteLetter.C, 0, 60, 48);

    private val sharpOrder = listOf(
        NoteLetter.F, NoteLetter.C, NoteLetter.G, NoteLetter.D, NoteLetter.A, NoteLetter.E, NoteLetter.B
    )
    private val flatOrder = listOf(
        NoteLetter.B, NoteLetter.E, NoteLetter.A, NoteLetter.D, NoteLetter.G, NoteLetter.C, NoteLetter.F
    )

    fun defaultAlteration(letter: NoteLetter): Int {
        return when {
            accidentalsCount > 0 && letter in sharpOrder.take(accidentalsCount) -> 1
            accidentalsCount < 0 && letter in flatOrder.take(-accidentalsCount) -> -1
            else -> 0
        }
    }

    fun tonicTriadMidis(clef: Clef): List<Int> {
        val root = if (clef == Clef.TREBLE) tonicMidiTreble else tonicMidiBass
        val third = if (isMinor) 3 else 4
        return listOf(root - 12, root, root + third, root + 7)
    }

    /** Diatonic staff steps from bottom line for each accidental in the key signature */
    fun keySignatureStaffSteps(clef: Clef): List<Int> {
        val count = kotlin.math.abs(accidentalsCount)
        if (count == 0) return emptyList()
        return if (accidentalsCount > 0) {
            if (clef == Clef.TREBLE) listOf(8, 5, 9).take(count) // F5, C5, G5
            else listOf(6, 3, 7).take(count) // F3, C3, G3
        } else {
            if (clef == Clef.TREBLE) listOf(4, 7, 3).take(count) // B4, E5, A4
            else listOf(2, 5, 1).take(count) // B2, E3, A2
        }
    }
}

enum class NoteHeadStyle { WHOLE, HALF, FILLED }

enum class TupletKind(val numeral: String) {
    NONE(""),
    TRIPLET("3"),
    DUPLET("2")
}

enum class TupletPos { NONE, START, MIDDLE, END }

enum class NoteDuration(
    val ticks: Int,
    val headStyle: NoteHeadStyle,
    val dots: Int,
    val beams: Int,
    val tupletKind: TupletKind = TupletKind.NONE
) {
    WHOLE(96, NoteHeadStyle.WHOLE, 0, 0),
    DOTTED_HALF(72, NoteHeadStyle.HALF, 1, 0),
    HALF(48, NoteHeadStyle.HALF, 0, 0),
    DOTTED_QUARTER(36, NoteHeadStyle.FILLED, 1, 0),
    QUARTER(24, NoteHeadStyle.FILLED, 0, 0),
    DOTTED_EIGHTH(18, NoteHeadStyle.FILLED, 1, 1),
    EIGHTH(12, NoteHeadStyle.FILLED, 0, 1),
    SIXTEENTH(6, NoteHeadStyle.FILLED, 0, 2),
    TRIPLET_EIGHTH(8, NoteHeadStyle.FILLED, 0, 1, TupletKind.TRIPLET),
    DUPLET_EIGHTH(18, NoteHeadStyle.FILLED, 0, 1, TupletKind.DUPLET)
}

data class Pitch(
    val letter: NoteLetter,
    val octave: Int,
    val alteration: Int // -1 flat, 0 natural, +1 sharp
) {
    val midi: Int
        get() = (octave + 1) * 12 + letter.semitoneOffset + alteration

    val diatonicStep: Int
        get() = octave * 7 + letter.stepIndex

    fun staffStepsFromBottom(clef: Clef): Int = diatonicStep - clef.bottomLineDiatonicStep

    fun solfegeNameEs(): String {
        val suffix = when (alteration) {
            1 -> "♯"
            -1 -> "♭"
            else -> ""
        }
        return "${letter.solfegeEs}$suffix"
    }
}

data class MusicEvent(
    val pitch: Pitch?, // null means rest
    val duration: NoteDuration,
    val tieToNext: Boolean = false,
    val tieFromPrev: Boolean = false,
    val displayAccidental: Accidental? = null,
    val tupletPos: TupletPos = TupletPos.NONE
) {
    val isRest: Boolean get() = pitch == null
}

data class ChordEvent(
    val roman: String,
    val startTick: Int,
    val bassMidi: Int,
    val chordMidis: List<Int>
)

data class Measure(
    val number: Int,
    val sectionLabel: String? = null,
    val doubleBarBefore: Boolean = false,
    val events: List<MusicEvent>,
    val chords: List<ChordEvent>
) {
    val totalTicks: Int get() = events.sumOf { it.duration.ticks }
}

data class Exercise(
    val id: String,
    val order: Int,
    val title: String,
    val workSubtitle: String,
    val composer: String,
    val period: Period,
    val secondaryPeriod: Period? = null,
    val periodLabel: String,
    val meter: Meter,
    val clef: Clef,
    val keySignature: KeySignature,
    val isOriginalKey: Boolean,
    val tonalityBadge: String,
    val form: String,
    val defaultBpm: Int,
    val tempoMarking: String,
    val rhythmicFeatures: List<String>,
    val pedagogicalNote: String,
    val measures: List<Measure>
) {
    fun matchesPeriod(filter: Period?): Boolean {
        if (filter == null) return true
        return period == filter || secondaryPeriod == filter
    }

    val firstNoteMidi: Int
        get() = measures.firstNotNullOfOrNull { m -> m.events.firstOrNull { !it.isRest }?.pitch?.midi }
            ?: if (clef == Clef.TREBLE) keySignature.tonicMidiTreble else keySignature.tonicMidiBass

    /** Extracts a 4-bar excerpt (for Exam Mode) with clean renumbered measures and decoupled boundary ties */
    fun excerpt(startIndex: Int, count: Int = 4): Exercise {
        val safeStart = startIndex.coerceIn(0, (measures.size - count).coerceAtLeast(0))
        val slice = measures.subList(safeStart, (safeStart + count).coerceAtMost(measures.size))
            .mapIndexed { idx, m ->
                val cleanedEvents = m.events.mapIndexed { eIdx, ev ->
                    ev.copy(
                        tieFromPrev = if (idx == 0 && eIdx == 0) false else ev.tieFromPrev,
                        tieToNext = if (idx == count - 1 && eIdx == m.events.lastIndex) false else ev.tieToNext
                    )
                }
                m.copy(
                    number = safeStart + idx + 1,
                    doubleBarBefore = false,
                    events = cleanedEvents
                )
            }
        return copy(measures = slice)
    }
}
