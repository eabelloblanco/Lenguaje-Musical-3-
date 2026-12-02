package com.example

import com.example.music.Clef
import com.example.music.ExamGenerator
import com.example.music.ExamModeType
import com.example.music.Instrument
import com.example.music.Meter
import com.example.music.RepertoireCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class RepertoireIntegrityTest {

    @Test
    fun all108ExercisesMeetConservatoryCurriculumConstraints() {
        val exercises = RepertoireCatalog.exercises
        assertTrue("Expected at least 105 exercises, got ${exercises.size}", exercises.size >= 105)
        assertEquals("Expected exact catalog of 108 exercises", 108, exercises.size)

        // All 6 meters (2/4, 3/4, 4/4, 6/8, 9/8, 12/8) with 18 exercises each
        assertEquals(Meter.entries.toSet(), exercises.map { it.meter }.toSet())
        Meter.entries.forEach { meter ->
            assertEquals(
                "Expected 18 exercises in ${meter.label}",
                18,
                exercises.count { it.meter == meter }
            )
        }

        // Balanced Treble and Bass clefs (54 each)
        assertEquals(54, exercises.count { it.clef == Clef.TREBLE })
        assertEquals(54, exercises.count { it.clef == Clef.BASS })

        // All 4 formal structures present
        val formsPresent = exercises.map { it.form }.toSet()
        assertTrue(formsPresent.containsAll(listOf("ABA", "AABA", "ABACA", "AA'BB'A''CODA")))

        // Unique IDs and sequential orders
        assertEquals(108, exercises.map { it.id }.toSet().size)
        assertEquals((1..108).toList(), exercises.map { it.order })

        exercises.forEach { ex ->
            assertTrue("${ex.title} must have 16..24 measures, got ${ex.measures.size}", ex.measures.size in 16..24)
            assertTrue("${ex.title} exceeds 3 accidentals", abs(ex.keySignature.accidentalsCount) <= 3)
            assertTrue("${ex.title} missing rehearsal section markers", ex.measures.any { it.sectionLabel != null })
            assertTrue("${ex.title} has no instruments for its clef", Instrument.forClef(ex.clef).isNotEmpty())

            ex.measures.forEach { measure ->
                assertEquals(
                    "${ex.title} measure ${measure.number} tick mismatch",
                    ex.meter.measureTicks,
                    measure.totalTicks
                )
                assertTrue(
                    "${ex.title} measure ${measure.number} missing harmonic chord",
                    measure.chords.isNotEmpty()
                )
            }
        }
    }

    @Test
    fun examGeneratorProducesValidFourBarQuestions() {
        val catalog = RepertoireCatalog.exercises
        val session = ExamGenerator.generateSession(
            catalog = catalog,
            mode = ExamModeType.MIXED,
            questionCount = 10,
            random = Random(42)
        )
        assertEquals(10, session.questions.size)
        session.questions.forEach { q ->
            assertEquals(4, q.excerpt.measures.size)
            assertEquals(4, q.options.size)
            assertEquals(3, q.listensRemaining)
            assertTrue(q.correctOptionIndex in 0..3)
            assertEquals(4, q.options.toSet().size)
        }
    }

    @Test
    fun instrumentListsAndSoundFontIdsAreValid() {
        val treble = Instrument.forClef(Clef.TREBLE)
        assertEquals(listOf(Instrument.VIOLIN, Instrument.PIANO, Instrument.FLUTE), treble)

        val bass = Instrument.forClef(Clef.BASS)
        assertEquals(
            listOf(
                Instrument.CLARINET_CHALUMEAU,
                Instrument.BASSOON,
                Instrument.EUPHONIUM,
                Instrument.CELLO
            ),
            bass
        )
        Instrument.entries.forEach { inst ->
            assertTrue(inst.soundFontId.isNotBlank())
        }
    }
}
