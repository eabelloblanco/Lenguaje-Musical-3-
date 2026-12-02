package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.music.ChordEvent
import com.example.music.Exercise
import com.example.music.Instrument
import com.example.music.Meter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.sqrt
import kotlin.math.tanh

enum class PlaybackPhase {
    IDLE,
    TONIC_REFERENCE,
    COUNT_IN,
    PLAYING
}

data class PlaybackSnapshot(
    val phase: PlaybackPhase = PlaybackPhase.IDLE,
    val countInBeat: Int = 0,
    val countInTotal: Int = 0,
    val measureIndex: Int = -1,
    val eventIndex: Int = -1,
    val measureProgress: Float = 0f,
    val activeSection: String = ""
) {
    val isActive: Boolean get() = phase != PlaybackPhase.IDLE
}

private data class ScheduledNote(
    val startTick: Int,
    val durationTicks: Int,
    val midi: Int
)

private data class ScheduledAccompHit(
    val startTick: Int,
    val durationTicks: Int,
    val midis: List<Int>,
    val gain: Double
)

private data class ScheduledClick(
    val startTick: Int,
    val accented: Boolean
)

private data class CursorStep(
    val startTick: Int,
    val endTick: Int,
    val measureIndex: Int,
    val eventIndex: Int,
    val measureStartTick: Int,
    val measureTicks: Int,
    val sectionLabel: String
)

private data class TempoSegment(
    val startFrame: Long,
    val startTick: Double,
    val ticksPerFrame: Double
)

/**
 * High-precision musical playback engine using real FluidR3_GM SoundFont samples + stereo hall reverb.
 *
 * CRITICAL SYNC ARCHITECTURE:
 * The visual cursor is NEVER driven by the audio writer's lookahead buffer.
 * Instead, a dedicated 60 FPS visual-sync loop reads Android's hardware audio clock
 * (`AudioTrack.playbackHeadPosition`), subtracting the exact PCM frame duration of the
 * tonic reference chord and count-in measure (`countInEndFrame`). During count-in,
 * measureIndex stays -1 and the UI displays "Preparación: 1, 2...". Measure 1 illuminates
 * at the exact sample frame when the first note hits the speakers.
 */
class PlaybackEngine(appContext: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null

    val sampleBank = SoundFontSampleBank(appContext)
    val soundFontStatus: StateFlow<SoundFontStatus> = sampleBank.status

    private val _snapshot = MutableStateFlow(PlaybackSnapshot())
    val snapshot: StateFlow<PlaybackSnapshot> = _snapshot.asStateFlow()

    private val melodyEnabledFlag = AtomicBoolean(true)
    private val metronomeEnabledFlag = AtomicBoolean(true)
    private val bpmValue = AtomicInteger(90)
    private val instrumentRef = AtomicReference(Instrument.VIOLIN)

    fun preloadInstrument(instrument: Instrument) {
        sampleBank.preloadForInstrument(instrument)
    }

    fun setMelodyEnabled(enabled: Boolean) {
        melodyEnabledFlag.set(enabled)
    }

    fun setMetronomeEnabled(enabled: Boolean) {
        metronomeEnabledFlag.set(enabled)
    }

    fun setBpm(bpm: Int) {
        bpmValue.set(bpm.coerceIn(36, 160))
    }

    fun setInstrument(instrument: Instrument) {
        instrumentRef.set(instrument)
        sampleBank.preloadForInstrument(instrument)
    }

    fun stop() {
        val current = playJob
        playJob = null
        current?.cancel()
        _snapshot.value = PlaybackSnapshot()
    }

    fun playTonicReferenceOnly(exercise: Exercise, instrument: Instrument) {
        instrumentRef.set(instrument)
        scope.launch {
            playJob?.cancelAndJoin()
            playJob = launch {
                sampleBank.ensureInstrumentReady(instrument)
                runTonicPreview(exercise, instrument)
            }
        }
    }

    fun startExercise(
        exercise: Exercise,
        instrument: Instrument,
        bpm: Int,
        melodyEnabled: Boolean,
        metronomeEnabled: Boolean,
        startMeasureIndex: Int = 0,
        includeTonicReference: Boolean = true,
        includeCountIn: Boolean = true,
        onCompletedNaturally: (() -> Unit)? = null
    ) {
        instrumentRef.set(instrument)
        bpmValue.set(bpm.coerceIn(36, 160))
        melodyEnabledFlag.set(melodyEnabled)
        metronomeEnabledFlag.set(metronomeEnabled)

        scope.launch {
            playJob?.cancelAndJoin()
            playJob = launch {
                sampleBank.ensureInstrumentReady(instrument)
                runExercisePlayback(
                    exercise = exercise,
                    startMeasureIndex = startMeasureIndex.coerceIn(0, exercise.measures.lastIndex),
                    includeTonicReference = includeTonicReference,
                    includeCountIn = includeCountIn,
                    onCompletedNaturally = onCompletedNaturally
                )
            }
        }
    }

    private fun createAudioTrack(): AudioTrack {
        val minBuf = AudioTrack.getMinBufferSize(
            AUDIO_SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(3528)

        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(AUDIO_SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }

    private fun buildMelodyVoice(
        instrument: Instrument,
        midi: Int,
        durationSamples: Int,
        gain: Double
    ): AudioVoice {
        val sample = sampleBank.getNearestSample(instrument.soundFontId, midi)
        return if (sample != null) {
            val isPercussive = instrument == Instrument.PIANO
            val euphoniumLowPass = if (instrument == Instrument.EUPHONIUM) 1180.0 else 0.0
            val sampleGain = when (instrument) {
                Instrument.VIOLIN -> gain * 1.15
                Instrument.FLUTE -> gain * 1.20
                Instrument.EUPHONIUM -> gain * 1.18
                else -> gain * 1.10
            }
            SampledVoice(
                channel = VoiceChannel.MELODY,
                sample = sample,
                targetMidi = midi,
                durationSamples = durationSamples,
                gain = sampleGain,
                pan = 0.0,
                releaseSec = if (isPercussive) 0.28 else 0.13,
                attackSec = if (isPercussive) 0.005 else 0.018,
                lowPassCutoffHz = euphoniumLowPass,
                allowLoop = !isPercussive
            )
        } else {
            SynthVoice(
                channel = VoiceChannel.MELODY,
                preset = InstrumentPresets.forInstrument(instrument),
                baseFreq = midiToFreq(midi),
                durationSamples = durationSamples,
                gain = gain,
                pan = 0.0
            )
        }
    }

    private fun buildAccompanimentVoice(
        midi: Int,
        durationSamples: Int,
        gain: Double,
        pan: Double
    ): AudioVoice {
        val sample = sampleBank.getNearestSample(SoundFontSampleBank.ACCOMPANIMENT_ID, midi)
        return if (sample != null) {
            SampledVoice(
                channel = VoiceChannel.ACCOMPANIMENT,
                sample = sample,
                targetMidi = midi,
                durationSamples = durationSamples,
                gain = gain * 1.05,
                pan = pan,
                releaseSec = 0.34,
                attackSec = 0.008,
                lowPassCutoffHz = 2800.0,
                allowLoop = false
            )
        } else {
            SynthVoice(
                channel = VoiceChannel.ACCOMPANIMENT,
                preset = InstrumentPresets.accompanimentPiano,
                baseFreq = midiToFreq(midi),
                durationSamples = durationSamples,
                gain = gain,
                pan = pan
            )
        }
    }

    private suspend fun runTonicPreview(exercise: Exercise, instrument: Instrument) {
        val track = createAudioTrack()
        val voices = mutableListOf<AudioVoice>()
        val reverb = StereoHallReverb()
        val chunkFrames = 512
        val pcmBuffer = ShortArray(chunkFrames * 2)

        try {
            track.play()
            _snapshot.value = PlaybackSnapshot(phase = PlaybackPhase.TONIC_REFERENCE)

            val triad = exercise.keySignature.tonicTriadMidis(exercise.clef)
            val firstMidi = exercise.firstNoteMidi
            val totalSamples = (AUDIO_SAMPLE_RATE * 2.2).toInt()
            var rendered = 0
            var arpIndex = 0
            var firstNoteTriggered = false

            while (playJob?.isActive == true && rendered < totalSamples) {
                while (arpIndex < triad.size && rendered >= arpIndex * (AUDIO_SAMPLE_RATE / 16)) {
                    voices.add(
                        buildAccompanimentVoice(
                            midi = triad[arpIndex],
                            durationSamples = (AUDIO_SAMPLE_RATE * 1.15).toInt(),
                            gain = 0.26,
                            pan = -0.18 + arpIndex * 0.12
                        )
                    )
                    arpIndex++
                }
                if (!firstNoteTriggered && rendered >= (AUDIO_SAMPLE_RATE * 0.95).toInt()) {
                    firstNoteTriggered = true
                    voices.add(
                        buildMelodyVoice(
                            instrument = instrument,
                            midi = firstMidi,
                            durationSamples = (AUDIO_SAMPLE_RATE * 0.92).toInt(),
                            gain = 0.56
                        )
                    )
                }

                renderChunk(voices, reverb, pcmBuffer, chunkFrames, melodyOn = true, metronomeOn = false)
                track.write(pcmBuffer, 0, pcmBuffer.size)
                rendered += chunkFrames
            }

            // Wait until hardware playback head finishes outputting the written preview frames
            while (playJob?.isActive == true && readPlaybackHeadFrames(track) < rendered - 512) {
                delay(20L)
            }
        } finally {
            safeRelease(track)
            _snapshot.value = PlaybackSnapshot()
        }
    }

    private suspend fun runExercisePlayback(
        exercise: Exercise,
        startMeasureIndex: Int,
        includeTonicReference: Boolean,
        includeCountIn: Boolean,
        onCompletedNaturally: (() -> Unit)?
    ) {
        val track = createAudioTrack()
        val voices = mutableListOf<AudioVoice>()
        val reverb = StereoHallReverb()
        val chunkFrames = 512 // ~11.6ms low-latency streaming frames
        val pcmBuffer = ShortArray(chunkFrames * 2)

        val meter = exercise.meter
        val timeline = buildTimeline(exercise, startMeasureIndex)

        // Exact frame milestones shared with the 60 FPS hardware-clock cursor coroutine
        val tonicFrames = if (includeTonicReference) (AUDIO_SAMPLE_RATE * 1.10).toLong() else 0L
        val beatsInCountIn = if (includeCountIn) meter.beatsPerMeasure else 0
        val countInBeatStarts = LongArray(beatsInCountIn)
        var countInTotalFrames = 0L
        if (includeCountIn) {
            val beatFrames = samplesPerBeat(meter, bpmValue.get()).toLong()
            for (b in 0 until beatsInCountIn) {
                countInBeatStarts[b] = tonicFrames + b * beatFrames
            }
            countInTotalFrames = beatsInCountIn * beatFrames
        }
        val countInEndFrame = tonicFrames + countInTotalFrames
        val tempoSegments = CopyOnWriteArrayList<TempoSegment>()
        val scoreEndFrameRef = AtomicReference<Long>(Long.MAX_VALUE)

        // Launch 60 FPS UI synchronization loop strictly anchored to hardware `playbackHeadPosition`
        val syncJob = scope.launch {
            while (isActive) {
                val heardFrame = readPlaybackHeadFrames(track)
                when {
                    includeTonicReference && heardFrame < tonicFrames -> {
                        _snapshot.value = PlaybackSnapshot(phase = PlaybackPhase.TONIC_REFERENCE)
                    }

                    includeCountIn && heardFrame < countInEndFrame -> {
                        var currentBeat = 1
                        for (i in countInBeatStarts.indices) {
                            if (heardFrame >= countInBeatStarts[i]) currentBeat = i + 1
                        }
                        _snapshot.value = PlaybackSnapshot(
                            phase = PlaybackPhase.COUNT_IN,
                            countInBeat = currentBeat,
                            countInTotal = beatsInCountIn,
                            measureIndex = -1,
                            eventIndex = -1,
                            measureProgress = 0f
                        )
                    }

                    heardFrame >= countInEndFrame -> {
                        val endFrame = scoreEndFrameRef.get()
                        if (heardFrame >= endFrame) {
                            break
                        }
                        val heardTick = frameToTick(heardFrame, countInEndFrame, tempoSegments)
                        if (heardTick >= 0.0 && heardTick < timeline.totalTicks) {
                            val step = findCursorStep(timeline.cursorSteps, heardTick)
                            if (step != null) {
                                val progress = ((heardTick - step.measureStartTick) / step.measureTicks.toDouble())
                                    .toFloat()
                                    .coerceIn(0f, 1f)
                                _snapshot.value = PlaybackSnapshot(
                                    phase = PlaybackPhase.PLAYING,
                                    measureIndex = step.measureIndex,
                                    eventIndex = step.eventIndex,
                                    measureProgress = progress,
                                    activeSection = step.sectionLabel
                                )
                            }
                        }
                    }
                }
                delay(16L) // ~60 FPS smooth cursor tracking
            }
        }

        var completedCleanly = false
        try {
            track.play()
            var writtenFrames = 0L

            // Stage 1: Tonic reference chord audio generation
            if (includeTonicReference) {
                val triad = exercise.keySignature.tonicTriadMidis(exercise.clef)
                var arpIdx = 0
                while (playJob?.isActive == true && writtenFrames < tonicFrames) {
                    while (arpIdx < triad.size && writtenFrames >= arpIdx * (AUDIO_SAMPLE_RATE / 18)) {
                        voices.add(
                            buildAccompanimentVoice(
                                midi = triad[arpIdx],
                                durationSamples = (AUDIO_SAMPLE_RATE * 0.92).toInt(),
                                gain = 0.25,
                                pan = -0.18 + arpIdx * 0.12
                            )
                        )
                        arpIdx++
                    }
                    val step = minOf(chunkFrames.toLong(), tonicFrames - writtenFrames).toInt()
                    renderChunk(voices, reverb, pcmBuffer, step, melodyOn = true, metronomeOn = true)
                    track.write(pcmBuffer, 0, step * 2)
                    writtenFrames += step
                }
            }

            // Stage 2: Count-in measure (preparación) audio generation
            if (includeCountIn) {
                var nextBeatIdx = 0
                while (playJob?.isActive == true && writtenFrames < countInEndFrame) {
                    while (nextBeatIdx < countInBeatStarts.size && writtenFrames >= countInBeatStarts[nextBeatIdx]) {
                        val isAccent = nextBeatIdx == 0
                        voices.add(
                            SynthVoice(
                                channel = VoiceChannel.METRONOME,
                                preset = if (isAccent) InstrumentPresets.metronomeAccent else InstrumentPresets.metronomeBeat,
                                baseFreq = if (isAccent) 1320.0 else 940.0,
                                durationSamples = (AUDIO_SAMPLE_RATE * 0.038).toInt(),
                                gain = if (isAccent) 0.42 else 0.30
                            )
                        )
                        nextBeatIdx++
                    }
                    val step = minOf(chunkFrames.toLong(), countInEndFrame - writtenFrames).toInt()
                    renderChunk(voices, reverb, pcmBuffer, step, melodyOn = true, metronomeOn = true)
                    track.write(pcmBuffer, 0, step * 2)
                    writtenFrames += step
                }
            }

            // Stage 3: Score synthesis with frame-exact tempo segment tracking
            var currentTick = 0.0
            var melodyIdx = 0
            var accompIdx = 0
            var clickIdx = 0
            var lastBpm = bpmValue.get()
            var ticksPerFrame = ticksPerSample(meter, lastBpm)
            tempoSegments.add(TempoSegment(startFrame = writtenFrames, startTick = 0.0, ticksPerFrame = ticksPerFrame))

            val totalTicks = timeline.totalTicks.toDouble()
            while (playJob?.isActive == true && currentTick < totalTicks) {
                val bpm = bpmValue.get()
                if (bpm != lastBpm) {
                    lastBpm = bpm
                    ticksPerFrame = ticksPerSample(meter, bpm)
                    tempoSegments.add(TempoSegment(writtenFrames, currentTick, ticksPerFrame))
                }
                val melodyOn = melodyEnabledFlag.get()
                val metroOn = metronomeEnabledFlag.get()
                val activeInst = instrumentRef.get()

                while (melodyIdx < timeline.melodyNotes.size && timeline.melodyNotes[melodyIdx].startTick <= currentTick) {
                    val note = timeline.melodyNotes[melodyIdx]
                    val durSamples = ((note.durationTicks / ticksPerFrame) * 0.94).toInt().coerceAtLeast(2400)
                    voices.add(buildMelodyVoice(activeInst, note.midi, durSamples, gain = 0.56))
                    melodyIdx++
                }

                while (accompIdx < timeline.accompHits.size && timeline.accompHits[accompIdx].startTick <= currentTick) {
                    val hit = timeline.accompHits[accompIdx]
                    val durSamples = ((hit.durationTicks / ticksPerFrame) * 0.96).toInt().coerceAtLeast(2200)
                    hit.midis.forEachIndexed { idx, midi ->
                        val pan = if (hit.midis.size == 1) -0.18 else -0.24 + (idx.toDouble() / hit.midis.size) * 0.48
                        voices.add(
                            buildAccompanimentVoice(
                                midi = midi,
                                durationSamples = durSamples,
                                gain = hit.gain / sqrt(hit.midis.size.toDouble()),
                                pan = pan
                            )
                        )
                    }
                    accompIdx++
                }

                while (clickIdx < timeline.clicks.size && timeline.clicks[clickIdx].startTick <= currentTick) {
                    val click = timeline.clicks[clickIdx]
                    voices.add(
                        SynthVoice(
                            channel = VoiceChannel.METRONOME,
                            preset = if (click.accented) InstrumentPresets.metronomeAccent else InstrumentPresets.metronomeBeat,
                            baseFreq = if (click.accented) 1320.0 else 940.0,
                            durationSamples = (AUDIO_SAMPLE_RATE * 0.032).toInt(),
                            gain = if (click.accented) 0.34 else 0.22
                        )
                    )
                    clickIdx++
                }

                renderChunk(voices, reverb, pcmBuffer, chunkFrames, melodyOn = melodyOn, metronomeOn = metroOn)
                track.write(pcmBuffer, 0, pcmBuffer.size)
                writtenFrames += chunkFrames
                currentTick += chunkFrames * ticksPerFrame
            }

            // Record exact end frame of musical content, then render smooth reverb release tail
            scoreEndFrameRef.set(writtenFrames)
            val tailFrames = (AUDIO_SAMPLE_RATE * 0.65).toLong()
            val tailTarget = writtenFrames + tailFrames
            while (playJob?.isActive == true && writtenFrames < tailTarget) {
                val step = minOf(chunkFrames.toLong(), tailTarget - writtenFrames).toInt()
                renderChunk(voices, reverb, pcmBuffer, step, melodyOn = melodyEnabledFlag.get(), metronomeOn = false)
                track.write(pcmBuffer, 0, step * 2)
                writtenFrames += step
            }

            // Wait until the hardware audio clock genuinely reaches the end of the score
            while (playJob?.isActive == true && readPlaybackHeadFrames(track) < scoreEndFrameRef.get() - 512) {
                delay(20L)
            }
            if (playJob?.isActive == true) {
                completedCleanly = true
            }
        } finally {
            syncJob.cancel()
            safeRelease(track)
            _snapshot.value = PlaybackSnapshot()
            if (completedCleanly && startMeasureIndex == 0) {
                onCompletedNaturally?.invoke()
            }
        }
    }

    private fun readPlaybackHeadFrames(track: AudioTrack): Long {
        return try {
            track.playbackHeadPosition.toLong() and 0xFFFFFFFFL
        } catch (_: Exception) {
            0L
        }
    }

    private fun frameToTick(
        heardFrame: Long,
        countInEndFrame: Long,
        segments: List<TempoSegment>
    ): Double {
        if (heardFrame < countInEndFrame || segments.isEmpty()) return -1.0
        var active = segments.first()
        for (i in segments.indices.reversed()) {
            if (heardFrame >= segments[i].startFrame) {
                active = segments[i]
                break
            }
        }
        return active.startTick + (heardFrame - active.startFrame) * active.ticksPerFrame
    }

    private fun findCursorStep(steps: List<CursorStep>, tick: Double): CursorStep? {
        if (steps.isEmpty()) return null
        var low = 0
        var high = steps.lastIndex
        while (low <= high) {
            val mid = (low + high) ushr 1
            val s = steps[mid]
            when {
                tick < s.startTick -> high = mid - 1
                tick >= s.endTick -> low = mid + 1
                else -> return s
            }
        }
        return steps.lastOrNull()
    }

    private fun renderChunk(
        voices: MutableList<AudioVoice>,
        reverb: StereoHallReverb,
        pcmBuffer: ShortArray,
        frames: Int,
        melodyOn: Boolean,
        metronomeOn: Boolean
    ) {
        for (f in 0 until frames) {
            var dryL = 0.0
            var dryR = 0.0
            var revSendL = 0.0
            var revSendR = 0.0

            var i = voices.size - 1
            while (i >= 0) {
                val v = voices[i]
                val s = v.nextSample()
                val audible = when (v.channel) {
                    VoiceChannel.MELODY -> melodyOn
                    VoiceChannel.METRONOME -> metronomeOn
                    VoiceChannel.ACCOMPANIMENT -> true
                }
                if (audible) {
                    val panL = ((1.0 - v.pan) * 0.5).coerceIn(0.0, 1.0)
                    val panR = ((1.0 + v.pan) * 0.5).coerceIn(0.0, 1.0)
                    val l = s * panL * 1.32
                    val r = s * panR * 1.32
                    dryL += l
                    dryR += r
                    when (v.channel) {
                        VoiceChannel.ACCOMPANIMENT -> {
                            revSendL += l * 0.22
                            revSendR += r * 0.22
                        }
                        VoiceChannel.MELODY -> {
                            revSendL += l * 0.12
                            revSendR += r * 0.12
                        }
                        VoiceChannel.METRONOME -> Unit // Keep click crisp and dry
                    }
                }
                if (v.isFinished) voices.removeAt(i)
                i--
            }

            val wetL = reverb.processLeft(revSendL)
            val wetR = reverb.processRight(revSendR)
            val outL = (tanh((dryL + wetL) * 0.90) * 32000.0).toInt().coerceIn(-32767, 32767).toShort()
            val outR = (tanh((dryR + wetR) * 0.90) * 32000.0).toInt().coerceIn(-32767, 32767).toShort()
            pcmBuffer[f * 2] = outL
            pcmBuffer[f * 2 + 1] = outR
        }
    }

    private fun safeRelease(track: AudioTrack) {
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.pause()
                track.flush()
                track.stop()
            }
            track.release()
        }
    }

    private fun samplesPerBeat(meter: Meter, bpm: Int): Int {
        val beatSeconds = 60.0 / bpm.coerceAtLeast(36)
        return (beatSeconds * AUDIO_SAMPLE_RATE).toInt()
    }

    private fun ticksPerSample(meter: Meter, bpm: Int): Double {
        val beatsPerSecond = bpm.coerceAtLeast(36) / 60.0
        val ticksPerSecond = beatsPerSecond * meter.beatTicks
        return ticksPerSecond / AUDIO_SAMPLE_RATE
    }

    private data class PlaybackTimeline(
        val melodyNotes: List<ScheduledNote>,
        val accompHits: List<ScheduledAccompHit>,
        val clicks: List<ScheduledClick>,
        val cursorSteps: List<CursorStep>,
        val totalTicks: Int
    )

    private fun buildTimeline(exercise: Exercise, startMeasureIndex: Int): PlaybackTimeline {
        val melodyNotes = mutableListOf<ScheduledNote>()
        val accompHits = mutableListOf<ScheduledAccompHit>()
        val clicks = mutableListOf<ScheduledClick>()
        val cursorSteps = mutableListOf<CursorStep>()

        val meter = exercise.meter
        var tickOffset = 0
        var activeSection = ""
        for (i in 0 until startMeasureIndex) {
            exercise.measures[i].sectionLabel?.let { activeSection = it }
        }

        var pendingTiedNote: ScheduledNote? = null

        for (mIdx in startMeasureIndex until exercise.measures.size) {
            val measure = exercise.measures[mIdx]
            measure.sectionLabel?.let { activeSection = it }
            val measureStart = tickOffset

            for (b in 0 until meter.beatsPerMeasure) {
                clicks.add(ScheduledClick(measureStart + b * meter.beatTicks, accented = b == 0))
            }

            scheduleAccompanimentForMeasure(meter, measure.chords, measureStart, accompHits)

            var localTick = 0
            measure.events.forEachIndexed { eIdx, event ->
                val absStart = measureStart + localTick
                val dur = event.duration.ticks

                cursorSteps.add(
                    CursorStep(
                        startTick = absStart,
                        endTick = absStart + dur,
                        measureIndex = mIdx,
                        eventIndex = eIdx,
                        measureStartTick = measureStart,
                        measureTicks = meter.measureTicks,
                        sectionLabel = activeSection.ifEmpty { "A" }
                    )
                )

                val pitch = event.pitch
                if (pitch != null) {
                    if (event.tieFromPrev && pendingTiedNote != null && pendingTiedNote.midi == pitch.midi) {
                        pendingTiedNote = pendingTiedNote.copy(durationTicks = pendingTiedNote.durationTicks + dur)
                        if (!event.tieToNext) {
                            melodyNotes.add(pendingTiedNote)
                            pendingTiedNote = null
                        }
                    } else {
                        pendingTiedNote?.let {
                            melodyNotes.add(it)
                            pendingTiedNote = null
                        }
                        val note = ScheduledNote(absStart, dur, pitch.midi)
                        if (event.tieToNext) {
                            pendingTiedNote = note
                        } else {
                            melodyNotes.add(note)
                        }
                    }
                } else {
                    pendingTiedNote?.let {
                        melodyNotes.add(it)
                        pendingTiedNote = null
                    }
                }
                localTick += dur
            }
            tickOffset += meter.measureTicks
        }

        pendingTiedNote?.let { melodyNotes.add(it) }

        return PlaybackTimeline(melodyNotes, accompHits, clicks, cursorSteps, tickOffset)
    }

    private fun scheduleAccompanimentForMeasure(
        meter: Meter,
        chords: List<ChordEvent>,
        measureStart: Int,
        out: MutableList<ScheduledAccompHit>
    ) {
        if (chords.isEmpty()) return

        fun chordAt(localTick: Int): ChordEvent =
            chords.lastOrNull { it.startTick <= localTick } ?: chords.first()

        when (meter) {
            Meter.TWO_FOUR -> {
                val c1 = chordAt(0)
                val c2 = chordAt(24)
                out.add(ScheduledAccompHit(measureStart, 24, listOf(c1.bassMidi), 0.28))
                out.add(ScheduledAccompHit(measureStart, 20, c1.chordMidis, 0.16))
                out.add(ScheduledAccompHit(measureStart + 24, 20, c2.chordMidis, 0.21))
            }

            Meter.THREE_FOUR -> {
                val c1 = chordAt(0)
                val c2 = chordAt(24)
                val c3 = chordAt(48)
                out.add(ScheduledAccompHit(measureStart, 36, listOf(c1.bassMidi), 0.28))
                out.add(ScheduledAccompHit(measureStart + 24, 20, c2.chordMidis, 0.21))
                out.add(ScheduledAccompHit(measureStart + 48, 20, c3.chordMidis, 0.17))
            }

            Meter.FOUR_FOUR -> {
                val c1 = chordAt(0)
                val c2 = chordAt(24)
                val c3 = chordAt(48)
                val c4 = chordAt(72)
                out.add(ScheduledAccompHit(measureStart, 42, listOf(c1.bassMidi), 0.28))
                out.add(ScheduledAccompHit(measureStart, 24, c1.chordMidis, 0.17))
                out.add(ScheduledAccompHit(measureStart + 24, 20, c2.chordMidis, 0.14))
                out.add(ScheduledAccompHit(measureStart + 48, 42, listOf(c3.bassMidi), 0.24))
                out.add(ScheduledAccompHit(measureStart + 48, 24, c3.chordMidis, 0.17))
                out.add(ScheduledAccompHit(measureStart + 72, 20, c4.chordMidis, 0.14))
            }

            Meter.SIX_EIGHT -> {
                for (beat in 0..1) {
                    val base = beat * 36
                    val c = chordAt(base)
                    out.add(ScheduledAccompHit(measureStart + base, 34, listOf(c.bassMidi), if (beat == 0) 0.27 else 0.22))
                    out.add(ScheduledAccompHit(measureStart + base + 12, 16, c.chordMidis.take(2), 0.15))
                    out.add(ScheduledAccompHit(measureStart + base + 24, 14, c.chordMidis.drop(1), 0.13))
                }
            }

            Meter.NINE_EIGHT -> {
                for (beat in 0..2) {
                    val base = beat * 36
                    val c = chordAt(base)
                    out.add(ScheduledAccompHit(measureStart + base, 34, listOf(c.bassMidi), if (beat == 0) 0.27 else 0.20))
                    out.add(ScheduledAccompHit(measureStart + base + 12, 16, c.chordMidis.take(2), 0.15))
                    out.add(ScheduledAccompHit(measureStart + base + 24, 14, c.chordMidis.drop(1), 0.12))
                }
            }

            Meter.TWELVE_EIGHT -> {
                // Compound quadruple pastoral sway: 4 undulating dotted-quarter beats
                for (beat in 0..3) {
                    val base = beat * 36
                    val c = chordAt(base)
                    val bassGain = when (beat) {
                        0 -> 0.28
                        2 -> 0.23
                        else -> 0.18
                    }
                    out.add(ScheduledAccompHit(measureStart + base, 34, listOf(c.bassMidi), bassGain))
                    out.add(ScheduledAccompHit(measureStart + base + 12, 16, c.chordMidis.take(2), 0.14))
                    out.add(ScheduledAccompHit(measureStart + base + 24, 14, c.chordMidis.drop(1), 0.12))
                }
            }
        }
    }
}
