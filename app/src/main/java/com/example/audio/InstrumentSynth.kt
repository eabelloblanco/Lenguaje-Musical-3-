package com.example.audio

import com.example.music.Instrument
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

const val AUDIO_SAMPLE_RATE = 44100
private const val TWO_PI = 2.0 * PI

fun midiToFreq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

enum class VoiceChannel {
    MELODY,
    ACCOMPANIMENT,
    METRONOME
}

interface AudioVoice {
    val channel: VoiceChannel
    val pan: Double
    val isFinished: Boolean
    fun nextSample(): Double
}

/**
 * Plays a real decoded FluidR3_GM SoundFont sample with smooth linear pitch interpolation,
 * legato sustain crossfade looping for sustained instruments, natural release tail,
 * and optional warm low-pass shaping (for authentic round Bombardino timbre).
 */
class SampledVoice(
    override val channel: VoiceChannel,
    private val sample: DecodedSample,
    targetMidi: Int,
    private val durationSamples: Int,
    private val gain: Double,
    override val pan: Double = 0.0,
    private val releaseSec: Double = 0.16,
    private val attackSec: Double = 0.008,
    private val lowPassCutoffHz: Double = 0.0,
    private val allowLoop: Boolean = true
) : AudioVoice {

    private val pcm = sample.pcm
    private val pitchRatio = 2.0.pow((targetMidi - sample.midi) / 12.0)
    private val attackSamples = (attackSec * AUDIO_SAMPLE_RATE).toInt().coerceAtLeast(16)
    private val releaseSamples = (releaseSec * AUDIO_SAMPLE_RATE).toInt().coerceAtLeast(320)
    private val totalSamples = durationSamples + releaseSamples

    private val loopStart = (pcm.size * 0.30).toDouble().coerceAtLeast(2000.0)
    private val loopEnd = (pcm.size * 0.72).toDouble().coerceAtMost((pcm.size - 512).toDouble())
    private val canLoop = allowLoop && loopEnd - loopStart > 4000.0

    private var sampleIndex = 0
    private var readPos = 0.0
    private var lp1 = 0.0
    private var lp2 = 0.0

    override val isFinished: Boolean
        get() = sampleIndex >= totalSamples || (!canLoop && readPos >= pcm.lastIndex)

    override fun nextSample(): Double {
        if (isFinished) return 0.0

        val idx0 = readPos.toInt().coerceIn(0, pcm.lastIndex)
        val idx1 = (idx0 + 1).coerceAtMost(pcm.lastIndex)
        val frac = readPos - idx0
        var s = pcm[idx0] + (pcm[idx1] - pcm[idx0]) * frac

        readPos += pitchRatio
        if (canLoop && sampleIndex < durationSamples && readPos >= loopEnd) {
            readPos = loopStart + (readPos - loopEnd)
        }

        val env = when {
            sampleIndex < attackSamples -> sampleIndex.toDouble() / attackSamples
            sampleIndex >= durationSamples -> {
                val rel = (sampleIndex - durationSamples).toDouble() / releaseSamples
                (1.0 - rel).coerceIn(0.0, 1.0)
            }
            else -> 1.0
        }

        if (lowPassCutoffHz > 0.0) {
            val alpha = (TWO_PI * lowPassCutoffHz / AUDIO_SAMPLE_RATE).coerceIn(0.02, 0.92)
            lp1 += alpha * (s - lp1)
            lp2 += alpha * (lp1 - lp2)
            s = lp2
        }

        sampleIndex++
        return s * env * gain
    }
}

/**
 * Clean acoustic fallback synthesizer used only for metronome clicks or if offline before
 * SoundFont samples are cached locally.
 */
class SynthVoice(
    override val channel: VoiceChannel,
    private val preset: SynthPreset,
    private val baseFreq: Double,
    private val durationSamples: Int,
    private val gain: Double,
    override val pan: Double = 0.0
) : AudioVoice {
    private var sampleIndex = 0
    private var phase = 0.0
    private var lpState1 = 0.0
    private var lpState2 = 0.0
    private val releaseSamples = (preset.releaseSec * AUDIO_SAMPLE_RATE).toInt().coerceAtLeast(120)
    private val totalSamples = durationSamples + releaseSamples

    override val isFinished: Boolean get() = sampleIndex >= totalSamples

    override fun nextSample(): Double {
        if (sampleIndex >= totalSamples) return 0.0
        val t = sampleIndex.toDouble() / AUDIO_SAMPLE_RATE
        val env = computeEnvelope(t)

        val vibratoFactor = if (preset.vibratoDepthCents > 0.0 && t > preset.vibratoDelaySec) {
            val ramp = ((t - preset.vibratoDelaySec) / 0.25).coerceIn(0.0, 1.0)
            val cents = preset.vibratoDepthCents * ramp * sin(TWO_PI * preset.vibratoRateHz * t)
            2.0.pow(cents / 1200.0)
        } else {
            1.0
        }

        val instFreq = baseFreq * vibratoFactor
        phase += TWO_PI * instFreq / AUDIO_SAMPLE_RATE
        if (phase > TWO_PI * 1024.0) phase -= TWO_PI * 1024.0

        val brightness = if (preset.brightnessDecay > 0.0) exp(-t * preset.brightnessDecay) else 1.0
        var raw = 0.0
        val harmonics = preset.harmonics
        for (i in harmonics.indices) {
            val hNum = i + 1
            if (instFreq * hNum >= AUDIO_SAMPLE_RATE * 0.42) break
            val hWeight = harmonics[i]
            if (hWeight == 0.0) continue
            val dynamicWeight = if (hNum == 1) hWeight else hWeight * (0.25 + 0.75 * brightness)
            raw += dynamicWeight * sin(phase * hNum)
        }
        raw *= preset.normFactor

        if (preset.transientAmount > 0.0 && t < 0.035) {
            raw += preset.transientAmount * exp(-t * 140.0) * sin(phase * 3.07 + 0.4)
        }

        val filtered = if (preset.lowPassCutoffHz > 0.0) {
            val alpha = (TWO_PI * preset.lowPassCutoffHz / AUDIO_SAMPLE_RATE).coerceIn(0.02, 0.92)
            lpState1 += alpha * (raw - lpState1)
            lpState2 += alpha * (lpState1 - lpState2)
            lpState2
        } else {
            raw
        }

        sampleIndex++
        return filtered * env * gain
    }

    private fun computeEnvelope(t: Double): Double {
        val attackSec = preset.attackSec
        if (sampleIndex >= durationSamples) {
            val relPos = (sampleIndex - durationSamples).toDouble() / releaseSamples
            val holdEnv = sustainEnvelope(durationSamples.toDouble() / AUDIO_SAMPLE_RATE)
            return holdEnv * (1.0 - relPos).coerceIn(0.0, 1.0)
        }
        if (t < attackSec && attackSec > 0.0) {
            return (t / attackSec).coerceIn(0.0, 1.0)
        }
        return sustainEnvelope(t)
    }

    private fun sustainEnvelope(t: Double): Double {
        return if (preset.percussiveDecay > 0.0) {
            val dt = (t - preset.attackSec).coerceAtLeast(0.0)
            preset.sustainLevel + (1.0 - preset.sustainLevel) * exp(-dt * preset.percussiveDecay)
        } else {
            preset.sustainLevel + (1.0 - preset.sustainLevel) * exp(-((t - preset.attackSec).coerceAtLeast(0.0)) * 3.0)
        }
    }
}

/**
 * Lightweight stereo Schroeder concert-hall reverb for natural conservatory room warmth
 * on the acoustic grand piano accompaniment and solo instruments.
 */
class StereoHallReverb {
    private val combDelaysL = intArrayOf(1116, 1188, 1277, 1356)
    private val combDelaysR = intArrayOf(1139, 1211, 1300, 1379)
    private val combGains = doubleArrayOf(0.74, 0.72, 0.70, 0.68)

    private val bufL = Array(4) { DoubleArray(combDelaysL[it]) }
    private val bufR = Array(4) { DoubleArray(combDelaysR[it]) }
    private val idxL = IntArray(4)
    private val idxR = IntArray(4)
    private val dampL = DoubleArray(4)
    private val dampR = DoubleArray(4)

    fun processLeft(input: Double): Double {
        var acc = 0.0
        for (i in 0..3) {
            val buf = bufL[i]
            val idx = idxL[i]
            val delayed = buf[idx]
            dampL[i] = delayed * 0.72 + dampL[i] * 0.28
            buf[idx] = input + dampL[i] * combGains[i]
            idxL[i] = if (idx + 1 >= buf.size) 0 else idx + 1
            acc += delayed
        }
        return acc * 0.25
    }

    fun processRight(input: Double): Double {
        var acc = 0.0
        for (i in 0..3) {
            val buf = bufR[i]
            val idx = idxR[i]
            val delayed = buf[idx]
            dampR[i] = delayed * 0.72 + dampR[i] * 0.28
            buf[idx] = input + dampR[i] * combGains[i]
            idxR[i] = if (idx + 1 >= buf.size) 0 else idx + 1
            acc += delayed
        }
        return acc * 0.25
    }
}

data class SynthPreset(
    val harmonics: DoubleArray,
    val attackSec: Double,
    val releaseSec: Double,
    val sustainLevel: Double,
    val percussiveDecay: Double = 0.0,
    val brightnessDecay: Double = 0.0,
    val vibratoRateHz: Double = 0.0,
    val vibratoDepthCents: Double = 0.0,
    val vibratoDelaySec: Double = 0.18,
    val lowPassCutoffHz: Double = 0.0,
    val transientAmount: Double = 0.0
) {
    val normFactor: Double = 1.0 / (harmonics.sum().coerceAtLeast(1.0))
}

object InstrumentPresets {
    private val violin = SynthPreset(
        harmonics = doubleArrayOf(1.0, 0.72, 0.54, 0.42, 0.30, 0.22, 0.14, 0.08),
        attackSec = 0.048, releaseSec = 0.09, sustainLevel = 0.88,
        vibratoRateHz = 5.5, vibratoDepthCents = 7.5, lowPassCutoffHz = 3600.0
    )
    private val piano = SynthPreset(
        harmonics = doubleArrayOf(1.0, 0.52, 0.28, 0.18, 0.10, 0.06, 0.03),
        attackSec = 0.006, releaseSec = 0.24, sustainLevel = 0.14,
        percussiveDecay = 2.5, brightnessDecay = 4.2, transientAmount = 0.12, lowPassCutoffHz = 4200.0
    )
    private val flute = SynthPreset(
        harmonics = doubleArrayOf(1.0, 0.34, 0.11, 0.04),
        attackSec = 0.035, releaseSec = 0.08, sustainLevel = 0.90,
        vibratoRateHz = 4.8, vibratoDepthCents = 6.0, transientAmount = 0.05, lowPassCutoffHz = 3200.0
    )
    private val clarinetChalumeau = SynthPreset(
        harmonics = doubleArrayOf(1.0, 0.08, 0.64, 0.06, 0.36, 0.04, 0.16, 0.02),
        attackSec = 0.028, releaseSec = 0.085, sustainLevel = 0.90,
        vibratoRateHz = 4.5, vibratoDepthCents = 3.5, lowPassCutoffHz = 2400.0
    )
    private val bassoon = SynthPreset(
        harmonics = doubleArrayOf(0.82, 1.0, 0.86, 0.68, 0.42, 0.24, 0.14, 0.08),
        attackSec = 0.024, releaseSec = 0.075, sustainLevel = 0.88,
        vibratoRateHz = 4.8, vibratoDepthCents = 4.5, lowPassCutoffHz = 1850.0
    )
    private val euphonium = SynthPreset(
        harmonics = doubleArrayOf(1.0, 0.88, 0.66, 0.45, 0.28, 0.16, 0.08),
        attackSec = 0.032, releaseSec = 0.11, sustainLevel = 0.92,
        vibratoRateHz = 4.6, vibratoDepthCents = 4.0, lowPassCutoffHz = 1050.0
    )
    private val cello = SynthPreset(
        harmonics = doubleArrayOf(1.0, 0.84, 0.60, 0.40, 0.26, 0.17, 0.10, 0.06),
        attackSec = 0.055, releaseSec = 0.12, sustainLevel = 0.88,
        vibratoRateHz = 5.0, vibratoDepthCents = 7.0, lowPassCutoffHz = 2300.0
    )
    val accompanimentPiano = SynthPreset(
        harmonics = doubleArrayOf(1.0, 0.42, 0.20, 0.10, 0.05),
        attackSec = 0.012, releaseSec = 0.32, sustainLevel = 0.18,
        percussiveDecay = 2.3, brightnessDecay = 3.5, lowPassCutoffHz = 2200.0
    )
    val metronomeAccent = SynthPreset(
        harmonics = doubleArrayOf(1.0, 0.35, 0.15),
        attackSec = 0.001, releaseSec = 0.015, sustainLevel = 0.0,
        percussiveDecay = 42.0, transientAmount = 0.28
    )
    val metronomeBeat = SynthPreset(
        harmonics = doubleArrayOf(1.0, 0.25),
        attackSec = 0.001, releaseSec = 0.012, sustainLevel = 0.0,
        percussiveDecay = 50.0, transientAmount = 0.18
    )

    fun forInstrument(instrument: Instrument): SynthPreset = when (instrument) {
        Instrument.VIOLIN -> violin
        Instrument.PIANO -> piano
        Instrument.FLUTE -> flute
        Instrument.CLARINET_CHALUMEAU -> clarinetChalumeau
        Instrument.BASSOON -> bassoon
        Instrument.EUPHONIUM -> euphonium
        Instrument.CELLO -> cello
    }
}
