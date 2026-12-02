package com.example.music

/**
 * Compact thematic blueprint for each public-domain repertoire piece (exercises 11..108).
 * Each work carries its authentic title, composer, musical style, formal structure,
 * scale-degree melodic DNA, harmonic cadence character, and 3.º EE rhythmic profile.
 */
internal data class RepertoireSpec(
    val order: Int,
    val id: String,
    val title: String,
    val workSubtitle: String,
    val composer: String,
    val period: Period,
    val secondaryPeriod: Period? = null,
    val meter: Meter,
    val clef: Clef,
    val key: KeySignature,
    val isOriginalKey: Boolean,
    val form: String, // "ABA", "AABA", "ABACA", "AA'BB'A''CODA"
    val defaultBpm: Int,
    val tempoMarking: String,
    val motifA: IntArray, // Authentic scale-degree contour (0 = tonic, 4 = dominant, 7 = octave)
    val motifB: IntArray,
    val motifC: IntArray = intArrayOf(5, 4, 3, 2, 1, 2, 3, 4),
    val rhythmProfile: Int = 0, // Selects idiomatic 3.º EE rhythmic cell combinations
    val harmonicStyle: Int = 0, // Selects authentic classical/folk harmonic progression
    val pedagogicalNote: String
)

private enum class DegreeChord { I, II, III, IV, V, V7, VI, V_OF_V }

internal object ThematicScoreGenerator {

    fun buildExercise(spec: RepertoireSpec): Exercise {
        val measures = buildScore(spec.meter, spec.key) {
            when (spec.form) {
                "ABA" -> {
                    // 20 measures: A (8), B (4), A (8)
                    emitPhrase(spec, section = "A", doubleBar = false, motif = spec.motifA, bars = 4, variation = 0, cadenceV = true, isContrast = false)
                    emitPhrase(spec, section = null, doubleBar = false, motif = spec.motifA, bars = 4, variation = 1, cadenceV = false, isContrast = false)
                    emitPhrase(spec, section = "B", doubleBar = true, motif = spec.motifB, bars = 4, variation = 2, cadenceV = true, isContrast = true)
                    emitPhrase(spec, section = "A", doubleBar = true, motif = spec.motifA, bars = 4, variation = 0, cadenceV = true, isContrast = false)
                    emitPhrase(spec, section = null, doubleBar = false, motif = spec.motifA, bars = 4, variation = 3, cadenceV = false, isContrast = false)
                }

                "AABA" -> {
                    // 16 measures: A (4), A (4), B (4), A (4)
                    emitPhrase(spec, section = "A", doubleBar = false, motif = spec.motifA, bars = 4, variation = 0, cadenceV = true, isContrast = false)
                    emitPhrase(spec, section = "A", doubleBar = true, motif = spec.motifA, bars = 4, variation = 1, cadenceV = false, isContrast = false)
                    emitPhrase(spec, section = "B", doubleBar = true, motif = spec.motifB, bars = 4, variation = 2, cadenceV = true, isContrast = true)
                    emitPhrase(spec, section = "A", doubleBar = true, motif = spec.motifA, bars = 4, variation = 3, cadenceV = false, isContrast = false)
                }

                "ABACA" -> {
                    // 20 measures: A (4), B (4), A (4), C (4), A (4)
                    emitPhrase(spec, section = "A", doubleBar = false, motif = spec.motifA, bars = 4, variation = 0, cadenceV = false, isContrast = false)
                    emitPhrase(spec, section = "B", doubleBar = true, motif = spec.motifB, bars = 4, variation = 1, cadenceV = true, isContrast = true)
                    emitPhrase(spec, section = "A", doubleBar = true, motif = spec.motifA, bars = 4, variation = 0, cadenceV = false, isContrast = false)
                    emitPhrase(spec, section = "C", doubleBar = true, motif = spec.motifC, bars = 4, variation = 2, cadenceV = true, isContrast = true)
                    emitPhrase(spec, section = "A", doubleBar = true, motif = spec.motifA, bars = 4, variation = 3, cadenceV = false, isContrast = false)
                }

                else -> {
                    // AA'BB'A''CODA — 24 measures (4 each)
                    emitPhrase(spec, section = "A", doubleBar = false, motif = spec.motifA, bars = 4, variation = 0, cadenceV = true, isContrast = false)
                    emitPhrase(spec, section = "A'", doubleBar = true, motif = spec.motifA, bars = 4, variation = 1, cadenceV = false, isContrast = false)
                    emitPhrase(spec, section = "B", doubleBar = true, motif = spec.motifB, bars = 4, variation = 0, cadenceV = true, isContrast = true)
                    emitPhrase(spec, section = "B'", doubleBar = true, motif = spec.motifB, bars = 4, variation = 2, cadenceV = true, isContrast = true)
                    emitPhrase(spec, section = "A''", doubleBar = true, motif = spec.motifA, bars = 4, variation = 3, cadenceV = false, isContrast = false)
                    emitPhrase(spec, section = "Coda", doubleBar = true, motif = spec.motifC, bars = 4, variation = 4, cadenceV = false, isContrast = false)
                }
            }
        }

        val tonalityStatus = if (spec.isOriginalKey) {
            "Tonalidad original · ${spec.key.labelEs}"
        } else {
            "Transportada (≤ 3 alt.) · ${spec.key.labelEs}"
        }
        val features = rhythmicFeaturesFor(spec.meter, spec.rhythmProfile)
        val periodLabel = if (spec.secondaryPeriod != null) {
            "${spec.period.labelEs} / ${spec.secondaryPeriod.labelEs}"
        } else {
            spec.period.labelEs
        }

        return Exercise(
            id = spec.id,
            order = spec.order,
            title = spec.title,
            workSubtitle = spec.workSubtitle,
            composer = spec.composer,
            period = spec.period,
            secondaryPeriod = spec.secondaryPeriod,
            periodLabel = periodLabel,
            meter = spec.meter,
            clef = spec.clef,
            keySignature = spec.key,
            isOriginalKey = spec.isOriginalKey,
            tonalityBadge = tonalityStatus,
            form = spec.form,
            defaultBpm = spec.defaultBpm,
            tempoMarking = spec.tempoMarking,
            rhythmicFeatures = features,
            pedagogicalNote = spec.pedagogicalNote,
            measures = measures
        )
    }

    private fun ScoreBuilder.emitPhrase(
        spec: RepertoireSpec,
        section: String?,
        doubleBar: Boolean,
        motif: IntArray,
        bars: Int,
        variation: Int,
        cadenceV: Boolean,
        isContrast: Boolean
    ) {
        val prog = harmonicProgression(spec.harmonicStyle, isContrast, cadenceV)
        val baseOctave = baseOctaveFor(spec.key, spec.clef)
        val motifLen = motif.size.coerceAtLeast(1)

        for (barIdx in 0 until bars) {
            val chord = prog[barIdx % prog.size]
            val isCadenceBar = barIdx == bars - 1
            val sec = if (barIdx == 0) section else null
            val dbl = if (barIdx == 0) doubleBar else false
            val degreeOffset = if (isContrast && barIdx == 0) 2 else 0

            val barDegrees = IntArray(12) { i ->
                val raw = motif[(barIdx * 3 + i) % motifLen] + degreeOffset
                val adjusted = when {
                    isCadenceBar && i >= 2 -> if (cadenceV) 4 else 0
                    chord == DegreeChord.IV && i == 0 -> nearestChordTone(raw, intArrayOf(3, 5, 0))
                    chord == DegreeChord.V || chord == DegreeChord.V7 -> nearestChordTone(raw, intArrayOf(4, 6, 1, 3))
                    chord == DegreeChord.VI && i == 0 -> nearestChordTone(raw, intArrayOf(5, 0, 2))
                    chord == DegreeChord.II && i == 0 -> nearestChordTone(raw, intArrayOf(1, 3, 5))
                    else -> raw
                }
                adjusted.coerceIn(-2, 9)
            }

            m(section = sec, doubleBar = dbl) {
                emitMeasureEvents(
                    spec = spec,
                    baseOctave = baseOctave,
                    degrees = barDegrees,
                    chord = chord,
                    barIdx = barIdx,
                    variation = variation,
                    isCadenceBar = isCadenceBar,
                    cadenceV = cadenceV
                )
                emitMeasureChords(spec.key, spec.meter, chord, isCadenceBar, cadenceV)
            }
        }
    }

    private fun MeasureBuilder.emitMeasureEvents(
        spec: RepertoireSpec,
        baseOctave: Int,
        degrees: IntArray,
        chord: DegreeChord,
        barIdx: Int,
        variation: Int,
        isCadenceBar: Boolean,
        cadenceV: Boolean
    ) {
        val raiseLeading = spec.key.isMinor && (chord == DegreeChord.V || chord == DegreeChord.V7)
        fun p(index: Int): String = degreeToPitchSpec(spec.key, baseOctave, degrees[index % degrees.size], raiseLeading)
        fun cadPitch(): String = degreeToPitchSpec(spec.key, baseOctave, if (cadenceV) 4 else 0, raiseLeading)

        val patternId = (spec.rhythmProfile + barIdx + variation * 2) % 6

        when (spec.meter) {
            Meter.TWO_FOUR -> {
                if (isCadenceBar) {
                    if (variation == 4 || !cadenceV) {
                        n(cadPitch(), H)
                    } else {
                        n(p(0), Q); r(E); n(p(1), E) // Contratiempo en semicadencia
                    }
                } else {
                    when (patternId) {
                        0 -> { n(p(0), E); n(p(1), E); n(p(2), E); n(p(3), E) }
                        1 -> { n(p(0), DE); n(p(1), S); n(p(2), Q) }
                        2 -> { n(p(0), S); n(p(1), S); n(p(2), S); n(p(3), S); n(p(4), Q) }
                        3 -> { n(p(0), E); n(p(1), Q); n(p(2), E) } // Síncopa
                        4 -> { tri(p(0), p(1), p(2)); n(p(3), Q) } // Tresillo
                        else -> { r(E); n(p(0), E); n(p(1), DE); n(p(2), S) } // Contratiempo + puntillo
                    }
                }
            }

            Meter.THREE_FOUR -> {
                if (isCadenceBar) {
                    if (variation == 4 || !cadenceV) {
                        n(cadPitch(), DH)
                    } else {
                        n(cadPitch(), H, tie = true); n(cadPitch(), Q)
                    }
                } else {
                    when (patternId) {
                        0 -> { n(p(0), Q); n(p(1), E); n(p(2), E); n(p(3), E); n(p(4), E) }
                        1 -> { n(p(0), DQ); n(p(1), E); n(p(2), Q) }
                        2 -> { n(p(0), Q); n(p(1), S); n(p(2), S); n(p(3), E); n(p(4), Q) }
                        3 -> { n(p(0), E); n(p(1), Q); n(p(2), E); n(p(3), Q) } // Síncopa
                        4 -> { n(p(0), Q); tri(p(1), p(2), p(3)); n(p(4), Q) } // Tresillo
                        else -> { n(p(0), DE); n(p(1), S); n(p(2), Q); r(E); n(p(3), E) }
                    }
                }
            }

            Meter.FOUR_FOUR -> {
                if (isCadenceBar) {
                    if (variation == 4 || !cadenceV) {
                        n(p(0), DQ); n(p(1), E); n(cadPitch(), H)
                    } else {
                        n(cadPitch(), H); r(Q); n(p(0), Q)
                    }
                } else {
                    when (patternId) {
                        0 -> { n(p(0), Q); n(p(1), Q); n(p(2), E); n(p(3), E); n(p(4), Q) }
                        1 -> { n(p(0), DQ); n(p(1), E); n(p(2), Q); n(p(3), Q) }
                        2 -> { n(p(0), S); n(p(1), S); n(p(2), S); n(p(3), S); n(p(4), Q); n(p(5), DE); n(p(6), S); n(p(7), Q) }
                        3 -> { n(p(0), E); n(p(1), Q); n(p(2), E); n(p(3), H) } // Síncopa
                        4 -> { n(p(0), Q); tri(p(1), p(2), p(3)); n(p(4), Q); n(p(5), E); n(p(6), E) }
                        else -> { r(E); n(p(0), E); n(p(1), Q); n(p(2), DQ); n(p(3), E) }
                    }
                }
            }

            Meter.SIX_EIGHT -> {
                if (isCadenceBar) {
                    if (variation == 4 || !cadenceV) {
                        n(cadPitch(), DQ, tie = true); n(cadPitch(), DQ)
                    } else {
                        n(cadPitch(), DQ); n(cadPitch(), Q); r(E)
                    }
                } else {
                    when (patternId) {
                        0 -> { n(p(0), Q); n(p(1), E); n(p(2), Q); n(p(3), E) }
                        1 -> { n(p(0), DE); n(p(1), S); n(p(2), E); n(p(3), Q); n(p(4), E) }
                        2 -> { n(p(0), E); n(p(1), E); n(p(2), E); n(p(3), DQ) }
                        3 -> { dup(p(0), p(1)); n(p(2), Q); n(p(3), E) } // Dosillo en 6/8
                        4 -> { r(E); n(p(0), E); n(p(1), E); n(p(2), DE); n(p(3), S); n(p(4), E) }
                        else -> { n(p(0), Q); n(p(1), E); dup(p(2), p(3)) }
                    }
                }
            }

            Meter.NINE_EIGHT -> {
                if (isCadenceBar) {
                    if (variation == 4 || !cadenceV) {
                        n(cadPitch(), DQ, tie = true); n(cadPitch(), DQ, tie = true); n(cadPitch(), DQ)
                    } else {
                        n(cadPitch(), DQ, tie = true); n(cadPitch(), Q); r(E); n(p(0), DQ)
                    }
                } else {
                    when (patternId) {
                        0 -> { n(p(0), Q); n(p(1), E); n(p(2), Q); n(p(3), E); n(p(4), DQ) }
                        1 -> { n(p(0), DE); n(p(1), S); n(p(2), E); n(p(3), Q); n(p(4), E); n(p(5), Q); n(p(6), E) }
                        2 -> { n(p(0), E); n(p(1), E); n(p(2), E); dup(p(3), p(4)); n(p(5), DQ) } // Dosillo en 9/8
                        3 -> { n(p(0), Q); n(p(1), E); n(p(2), E); n(p(3), E); n(p(4), E); n(p(5), DE); n(p(6), S); n(p(7), E) }
                        4 -> { r(E); n(p(0), E); n(p(1), E); n(p(2), Q); n(p(3), E); dup(p(4), p(5)) }
                        else -> { n(p(0), DQ); n(p(1), Q); n(p(2), E); n(p(3), E); n(p(4), E); n(p(5), E) }
                    }
                }
            }

            Meter.TWELVE_EIGHT -> {
                // 144 ticks = 4 compound beats of 36 ticks each
                if (isCadenceBar) {
                    if (variation == 4 || !cadenceV) {
                        n(p(0), Q); n(p(1), E); n(p(2), Q); n(p(3), E); n(cadPitch(), DQ, tie = true); n(cadPitch(), DQ)
                    } else {
                        n(cadPitch(), DQ, tie = true); n(cadPitch(), DQ); n(cadPitch(), Q); r(E); n(p(0), Q); n(p(1), E)
                    }
                } else {
                    when (patternId) {
                        0 -> {
                            n(p(0), Q); n(p(1), E)
                            n(p(2), E); n(p(3), E); n(p(4), E)
                            n(p(5), Q); n(p(6), E)
                            n(p(7), DQ)
                        }
                        1 -> {
                            n(p(0), DE); n(p(1), S); n(p(2), E)
                            n(p(3), Q); n(p(4), E)
                            n(p(5), DE); n(p(6), S); n(p(7), E)
                            n(p(8), DQ)
                        }
                        2 -> {
                            n(p(0), Q); n(p(1), E)
                            dup(p(2), p(3)) // Dosillo en 12/8
                            n(p(4), E); n(p(5), E); n(p(6), E)
                            n(p(7), DQ)
                        }
                        3 -> {
                            r(E); n(p(0), E); n(p(1), E)
                            n(p(2), Q); n(p(3), E)
                            n(p(4), Q); n(p(5), E)
                            n(p(6), DE); n(p(7), S); n(p(8), E)
                        }
                        4 -> {
                            n(p(0), E); n(p(1), E); n(p(2), E)
                            n(p(3), Q); n(p(4), E)
                            dup(p(5), p(6))
                            n(p(7), Q); n(p(8), E)
                        }
                        else -> {
                            n(p(0), DQ)
                            n(p(1), DE); n(p(2), S); n(p(3), E)
                            n(p(4), Q); n(p(5), E)
                            n(p(6), E); n(p(7), E); n(p(8), E)
                        }
                    }
                }
            }
        }
    }

    private fun MeasureBuilder.emitMeasureChords(
        key: KeySignature,
        meter: Meter,
        primary: DegreeChord,
        isCadenceBar: Boolean,
        cadenceV: Boolean
    ) {
        addChordForDegree(key, primary, startTick = 0)
        if (isCadenceBar && !cadenceV && meter.measureTicks >= 72) {
            val mid = if (meter.isCompound) meter.measureTicks / 2 else meter.beatTicks * (meter.beatsPerMeasure / 2)
            addChordForDegree(key, DegreeChord.I, startTick = mid)
        } else if (!isCadenceBar && meter == Meter.TWELVE_EIGHT) {
            val second = if (primary == DegreeChord.I) DegreeChord.IV else if (primary == DegreeChord.IV) DegreeChord.V7 else DegreeChord.I
            addChordForDegree(key, second, startTick = 72)
        }
    }

    private fun MeasureBuilder.addChordForDegree(key: KeySignature, deg: DegreeChord, startTick: Int) {
        val minor = key.isMinor
        val (roman, rootDeg, useSeventh, raiseThird) = when (deg) {
            DegreeChord.I -> Quad(if (minor) "i" else "I", 0, false, false)
            DegreeChord.II -> Quad(if (minor) "ii°6" else "ii", 1, false, false)
            DegreeChord.III -> Quad(if (minor) "III" else "iii", 2, false, false)
            DegreeChord.IV -> Quad(if (minor) "iv" else "IV", 3, false, false)
            DegreeChord.V -> Quad("V", 4, false, minor)
            DegreeChord.V7 -> Quad("V7", 4, true, minor)
            DegreeChord.VI -> Quad(if (minor) "VI" else "vi", 5, false, false)
            DegreeChord.V_OF_V -> Quad("V/V", 1, false, true)
        }

        val bassSpec = degreeToPitchSpec(key, octave = 2, degree = rootDeg, raiseLeadingTone = false)
        val v1 = degreeToPitchSpec(key, octave = 3, degree = rootDeg, raiseLeadingTone = false)
        val v2 = degreeToPitchSpec(key, octave = 3, degree = rootDeg + 2, raiseLeadingTone = raiseThird)
        val v3 = degreeToPitchSpec(key, octave = 3, degree = rootDeg + 4, raiseLeadingTone = false)
        if (useSeventh) {
            val v4 = degreeToPitchSpec(key, octave = 3, degree = rootDeg + 6, raiseLeadingTone = false)
            c(roman, startTick, bassSpec, v1, v2, v3, v4)
        } else {
            c(roman, startTick, bassSpec, v1, v2, v3)
        }
    }

    private data class Quad(val roman: String, val rootDeg: Int, val seventh: Boolean, val raiseThird: Boolean)

    private fun harmonicProgression(style: Int, isContrast: Boolean, cadenceV: Boolean): List<DegreeChord> {
        return when {
            isContrast && cadenceV -> when (style % 3) {
                0 -> listOf(DegreeChord.IV, DegreeChord.I, DegreeChord.II, DegreeChord.V)
                1 -> listOf(DegreeChord.VI, DegreeChord.IV, DegreeChord.V_OF_V, DegreeChord.V)
                else -> listOf(DegreeChord.III, DegreeChord.VI, DegreeChord.IV, DegreeChord.V7)
            }
            cadenceV -> when (style % 3) {
                0 -> listOf(DegreeChord.I, DegreeChord.IV, DegreeChord.I, DegreeChord.V)
                1 -> listOf(DegreeChord.I, DegreeChord.V7, DegreeChord.VI, DegreeChord.V)
                else -> listOf(DegreeChord.I, DegreeChord.II, DegreeChord.IV, DegreeChord.V)
            }
            else -> when (style % 3) {
                0 -> listOf(DegreeChord.I, DegreeChord.IV, DegreeChord.V7, DegreeChord.I)
                1 -> listOf(DegreeChord.I, DegreeChord.VI, DegreeChord.II, DegreeChord.V7)
                else -> listOf(DegreeChord.I, DegreeChord.V, DegreeChord.IV, DegreeChord.I)
            }
        }
    }

    private fun baseOctaveFor(key: KeySignature, clef: Clef): Int {
        return if (clef == Clef.TREBLE) {
            if (key.tonicLetter.stepIndex >= NoteLetter.A.stepIndex) 4 else 4
        } else {
            if (key.tonicLetter.stepIndex >= NoteLetter.A.stepIndex) 2 else 3
        }
    }

    private fun degreeToPitchSpec(
        key: KeySignature,
        octave: Int,
        degree: Int,
        raiseLeadingTone: Boolean
    ): String {
        val tonicIdx = key.tonicLetter.stepIndex
        val totalSteps = tonicIdx + degree
        val octShift = Math.floorDiv(totalSteps, 7)
        val letterIdx = Math.floorMod(totalSteps, 7)
        val letter = NoteLetter.entries[letterIdx]
        val finalOctave = (octave + octShift).coerceIn(2, 5)
        val modDeg = Math.floorMod(degree, 7)

        val defaultAlt = key.defaultAlteration(letter)
        val finalAlt = if (raiseLeadingTone && modDeg == 6) {
            (defaultAlt + 1).coerceAtMost(1)
        } else {
            defaultAlt
        }

        val letterChar = letter.name
        val accSuffix = when {
            finalAlt == defaultAlt -> ""
            finalAlt == 1 -> "#"
            finalAlt == -1 -> "b"
            else -> "n"
        }
        return "$letterChar$accSuffix$finalOctave"
    }

    private fun nearestChordTone(raw: Int, targets: IntArray): Int {
        var best = targets[0]
        var bestDist = Int.MAX_VALUE
        for (t in targets) {
            for (shift in listOf(-7, 0, 7)) {
                val cand = t + shift
                val dist = kotlin.math.abs(cand - raw)
                if (dist < bestDist) {
                    bestDist = dist
                    best = cand
                }
            }
        }
        return best
    }

    private fun rhythmicFeaturesFor(meter: Meter, profile: Int): List<String> = when (meter) {
        Meter.TWO_FOUR -> listOf("Semicorcheas", "Corchea con puntillo", "Síncopas", "Tresillos")
        Meter.THREE_FOUR -> listOf("Negra con puntillo", "Síncopa", "Tresillo", "Contratiempos")
        Meter.FOUR_FOUR -> listOf("Negra con puntillo", "Semicorcheas", "Síncopa", "Tresillo")
        Meter.SIX_EIGHT -> listOf("Compás 6/8", "Corchea con puntillo", "Dosillo", "Contratiempo")
        Meter.NINE_EIGHT -> listOf("Compás 9/8", "Dosillos", "Corchea con puntillo", "Ligaduras")
        Meter.TWELVE_EIGHT -> if (profile % 2 == 0) {
            listOf("Compás 12/8", "Siciliana (puntillo)", "Dosillos", "Ligaduras")
        } else {
            listOf("Compás 12/8", "Balanceo pastoral", "Contratiempos", "Dosillo")
        }
    }
}
