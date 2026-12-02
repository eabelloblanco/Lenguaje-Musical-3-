package com.example.music

import kotlin.random.Random

enum class ExamModeType(val labelEs: String) {
    MIXED("Mixto (Armonía y Ritmo)"),
    HARMONY("Identificación armónica"),
    RHYTHM("Identificación rítmica")
}

enum class ExamQuestionKind(val badgeEs: String) {
    HARMONY("Progresión armónica"),
    RHYTHM("Patrón rítmico")
}

data class ExamQuestion(
    val index: Int,
    val kind: ExamQuestionKind,
    val sourceExercise: Exercise,
    val startMeasureIndex: Int,
    val excerpt: Exercise,
    val promptEs: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanationEs: String,
    val listensRemaining: Int = 3,
    val selectedOptionIndex: Int? = null,
    val scoreRevealed: Boolean = false
) {
    val isAnswered: Boolean get() = selectedOptionIndex != null
    val isCorrect: Boolean get() = selectedOptionIndex == correctOptionIndex
}

data class ExamSession(
    val mode: ExamModeType,
    val questions: List<ExamQuestion>,
    val currentIndex: Int = 0,
    val finished: Boolean = false
) {
    val currentQuestion: ExamQuestion? get() = questions.getOrNull(currentIndex)
    val correctCount: Int get() = questions.count { it.isCorrect }
    val scoreOutOfTen: Float
        get() = if (questions.isEmpty()) 0f else (correctCount.toFloat() / questions.size) * 10f

    fun gradeLabelEs(): String = when {
        scoreOutOfTen >= 9.0f -> "Sobresaliente"
        scoreOutOfTen >= 7.0f -> "Notable"
        scoreOutOfTen >= 6.0f -> "Bien"
        scoreOutOfTen >= 5.0f -> "Suficiente"
        else -> "Necesita repaso"
    }
}

object ExamGenerator {

    fun generateSession(
        catalog: List<Exercise>,
        mode: ExamModeType,
        questionCount: Int,
        random: Random = Random.Default
    ): ExamSession {
        val pool = catalog.shuffled(random)
        val questions = (0 until questionCount).map { qIdx ->
            val source = pool[qIdx % pool.size]
            val kind = when (mode) {
                ExamModeType.HARMONY -> ExamQuestionKind.HARMONY
                ExamModeType.RHYTHM -> ExamQuestionKind.RHYTHM
                ExamModeType.MIXED -> if (qIdx % 2 == 0) ExamQuestionKind.HARMONY else ExamQuestionKind.RHYTHM
            }
            buildQuestion(qIdx, kind, source, random)
        }
        return ExamSession(mode = mode, questions = questions)
    }

    private fun buildQuestion(
        index: Int,
        kind: ExamQuestionKind,
        source: Exercise,
        random: Random
    ): ExamQuestion {
        // Choose a clean 4-bar phrase start (prefer section boundaries)
        val validStarts = source.measures.indices
            .filter { it + 4 <= source.measures.size && (it % 4 == 0 || source.measures[it].sectionLabel != null) }
            .ifEmpty { listOf(0) }
        val startIdx = validStarts[random.nextInt(validStarts.size)]
        val excerpt = source.excerpt(startIdx, 4)

        return when (kind) {
            ExamQuestionKind.HARMONY -> buildHarmonyQuestion(index, source, startIdx, excerpt, random)
            ExamQuestionKind.RHYTHM -> buildRhythmQuestion(index, source, startIdx, excerpt, random)
        }
    }

    private fun buildHarmonyQuestion(
        index: Int,
        source: Exercise,
        startIdx: Int,
        excerpt: Exercise,
        random: Random
    ): ExamQuestion {
        val correctSequence = excerpt.measures.joinToString("  –  ") { m ->
            m.chords.firstOrNull()?.roman ?: if (source.keySignature.isMinor) "i" else "I"
        }

        val minor = source.keySignature.isMinor
        val distractorPool = if (minor) {
            listOf(
                "i  –  iv  –  V7  –  i",
                "i  –  VI  –  iv  –  V",
                "i  –  V7  –  i  –  V",
                "III  –  VI  –  iv  –  V7",
                "iv  –  i  –  V7  –  i",
                "i  –  ii°6  –  V7  –  i",
                "i  –  VII  –  VI  –  V",
                "VI  –  iv  –  V  –  i"
            )
        } else {
            listOf(
                "I  –  IV  –  V7  –  I",
                "I  –  V  –  vi  –  IV",
                "I  –  vi  –  ii  –  V7",
                "I  –  IV  –  I  –  V",
                "IV  –  I  –  ii  –  V",
                "I  –  V7  –  I  –  V",
                "vi  –  IV  –  V/V  –  V",
                "I  –  ii  –  V7  –  I"
            )
        }.filter { it != correctSequence }.shuffled(random).take(3)

        val options = (distractorPool + correctSequence).shuffled(random)
        val correctIdx = options.indexOf(correctSequence)

        return ExamQuestion(
            index = index,
            kind = ExamQuestionKind.HARMONY,
            sourceExercise = source,
            startMeasureIndex = startIdx,
            excerpt = excerpt,
            promptEs = "Escucha el fragmento de 4 compases (${source.keySignature.shortLabel} · ${source.meter.label}) e identifica la progresión armónica de cada compás:",
            options = options,
            correctOptionIndex = correctIdx,
            explanationEs = "Fragmento de «${source.title}» (${source.composer}), compases ${startIdx + 1}–${startIdx + 4}. Progresión real: $correctSequence."
        )
    }

    private fun buildRhythmQuestion(
        index: Int,
        source: Exercise,
        startIdx: Int,
        excerpt: Exercise,
        random: Random
    ): ExamQuestion {
        val correctPattern = summarizeExcerptRhythm(excerpt)

        val sameCategoryDistractors = if (source.meter.isCompound) {
            listOf(
                "♩.  ♩.  |  ♪ ♪ ♪  ♩ ♪  |  ♩.  ♩ ♪  |  ♩. — ♩.",
                "♪. ♬ ♪  ♩ ♪  |  ♩ ♪  ♩ ♪  |  ♪ ♪ ♪  ♩.  |  ♩. — ♩.",
                "[2: ♪♪]  ♩ ♪  |  ♪. ♬ ♪  ♩.  |  ♩ ♪  ♪ ♪ ♪  |  ♩. — ♩.",
                "𝄾 ♪ ♪  ♩ ♪  |  ♩ ♪  [2: ♪♪]  |  ♩.  ♪ ♪ ♪  |  ♩. — ♩.",
                "♩ ♪  ♩ ♪  |  ♪. ♬ ♪  ♩ ♪  |  [2: ♪♪]  ♩.  |  ♩.  ♩ 𝄾"
            )
        } else {
            listOf(
                "♩  ♪ ♪  |  ♩.  ♪  |  ♬♬  ♩  |  𝅗𝅥",
                "♪  ♩  ♪  |  ♪. ♬  ♩  |  [3: ♪♪♪]  ♩  |  𝅗𝅥",
                "𝄾 ♪  ♪ ♪  |  ♬♬  ♪ ♪  |  ♩.  ♪  |  𝅗𝅥",
                "♩  ♩  |  [3: ♪♪♪]  ♪ ♪  |  ♪  ♩  ♪  |  ♩  𝄽",
                "♪. ♬  ♪ ♪  |  ♩  ♩  |  ♬♬  ♩  |  ♩.  ♪"
            )
        }.filter { it != correctPattern }.shuffled(random).take(3)

        val options = (sameCategoryDistractors + correctPattern).shuffled(random)
        val correctIdx = options.indexOf(correctPattern)

        return ExamQuestion(
            index = index,
            kind = ExamQuestionKind.RHYTHM,
            sourceExercise = source,
            startMeasureIndex = startIdx,
            excerpt = excerpt,
            promptEs = "Escucha el fragmento de 4 compases en ${source.meter.label} e identifica el esquema rítmico correspondiente:",
            options = options,
            correctOptionIndex = correctIdx,
            explanationEs = "Fragmento de «${source.title}» (${source.composer}), compases ${startIdx + 1}–${startIdx + 4}, en compás de ${source.meter.label}."
        )
    }

    private fun summarizeExcerptRhythm(excerpt: Exercise): String {
        return excerpt.measures.joinToString("  |  ") { measure ->
            val tokens = mutableListOf<String>()
            var i = 0
            val evs = measure.events
            while (i < evs.size) {
                val ev = evs[i]
                when {
                    ev.isRest -> {
                        tokens.add(
                            when (ev.duration) {
                                NoteDuration.QUARTER, NoteDuration.DOTTED_QUARTER -> "𝄽"
                                NoteDuration.EIGHTH, NoteDuration.DOTTED_EIGHTH -> "𝄾"
                                else -> "𝄼"
                            }
                        )
                        i++
                    }
                    ev.tupletPos == TupletPos.START && ev.duration.tupletKind == TupletKind.TRIPLET -> {
                        tokens.add("[3: ♪♪♪]")
                        i += 3
                    }
                    ev.tupletPos == TupletPos.START && ev.duration.tupletKind == TupletKind.DUPLET -> {
                        tokens.add("[2: ♪♪]")
                        i += 2
                    }
                    ev.duration == NoteDuration.SIXTEENTH && i + 3 < evs.size &&
                        evs[i + 1].duration == NoteDuration.SIXTEENTH &&
                        evs[i + 2].duration == NoteDuration.SIXTEENTH &&
                        evs[i + 3].duration == NoteDuration.SIXTEENTH -> {
                        tokens.add("♬♬")
                        i += 4
                    }
                    ev.duration == NoteDuration.DOTTED_EIGHTH && i + 1 < evs.size &&
                        evs[i + 1].duration == NoteDuration.SIXTEENTH -> {
                        tokens.add("♪.♬")
                        i += 2
                    }
                    else -> {
                        tokens.add(
                            when (ev.duration) {
                                NoteDuration.WHOLE -> "𝅝"
                                NoteDuration.DOTTED_HALF -> "𝅗𝅥."
                                NoteDuration.HALF -> "𝅗𝅥"
                                NoteDuration.DOTTED_QUARTER -> "♩."
                                NoteDuration.QUARTER -> "♩"
                                NoteDuration.DOTTED_EIGHTH -> "♪."
                                NoteDuration.EIGHTH -> "♪"
                                NoteDuration.SIXTEENTH -> "♬"
                                else -> "♪"
                            }
                        )
                        i++
                    }
                }
            }
            tokens.take(4).joinToString(" ")
        }
    }
}
