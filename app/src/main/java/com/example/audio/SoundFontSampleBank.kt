package com.example.audio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import com.example.music.Instrument
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

enum class SoundFontLoadState {
    IDLE,
    LOADING,
    READY,
    FALLBACK_LOCAL
}

data class SoundFontStatus(
    val state: SoundFontLoadState = SoundFontLoadState.IDLE,
    val loadingInstrumentName: String = ""
)

data class DecodedSample(
    val midi: Int,
    val pcm: FloatArray
)

/**
 * Downloads, caches, and decodes real General MIDI SoundFont instrument samples (FluidR3_GM)
 * using Android's native MediaExtractor + MediaCodec into 44.1 kHz PCM buffers.
 * Automatically caches samples in cacheDir for instant reuse and degrades gracefully if offline.
 */
class SoundFontSampleBank(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cacheRoot = File(appContext.cacheDir, "soundfonts_fluidr3")
    private val loadedBanks = ConcurrentHashMap<String, List<DecodedSample>>()
    private val loadingLocks = ConcurrentHashMap<String, Mutex>()

    private val _status = MutableStateFlow(SoundFontStatus())
    val status: StateFlow<SoundFontStatus> = _status.asStateFlow()

    companion object {
        private const val CDN_BASE = "https://gleitz.github.io/midi-js-soundfonts/FluidR3_GM"
        const val ACCOMPANIMENT_ID = "acoustic_grand_piano"

        private val FLAT_NOTE_NAMES = arrayOf(
            "C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B"
        )

        private fun midiToFluidNoteName(midi: Int): String {
            val octave = (midi / 12) - 1
            val pc = midi % 12
            return "${FLAT_NOTE_NAMES[pc]}$octave"
        }

        private fun anchorMidisFor(soundFontId: String): List<Int> = when (soundFontId) {
            "acoustic_grand_piano" -> listOf(36, 40, 44, 48, 52, 56, 60, 64, 68, 72, 76, 80)
            "violin", "flute" -> listOf(57, 60, 63, 66, 69, 72, 75, 78, 81)
            else -> listOf(40, 43, 46, 49, 52, 55, 58, 61, 64) // clarinet, bassoon, trombone, cello
        }
    }

    fun preloadForInstrument(instrument: Instrument) {
        scope.launch {
            val accompanimentOk = ensureLoaded(ACCOMPANIMENT_ID, "Piano de acompañamiento")
            val soloOk = if (instrument.soundFontId == ACCOMPANIMENT_ID) {
                accompanimentOk
            } else {
                ensureLoaded(instrument.soundFontId, instrument.displayName)
            }
            _status.value = if (accompanimentOk || soloOk) {
                SoundFontStatus(SoundFontLoadState.READY)
            } else {
                SoundFontStatus(SoundFontLoadState.FALLBACK_LOCAL)
            }
        }
    }

    suspend fun ensureInstrumentReady(instrument: Instrument): Boolean {
        val acc = ensureLoaded(ACCOMPANIMENT_ID, "Piano")
        val solo = if (instrument.soundFontId == ACCOMPANIMENT_ID) acc else ensureLoaded(
            instrument.soundFontId,
            instrument.displayName
        )
        _status.value = if (acc || solo) {
            SoundFontStatus(SoundFontLoadState.READY)
        } else {
            SoundFontStatus(SoundFontLoadState.FALLBACK_LOCAL)
        }
        return solo || acc
    }

    fun getNearestSample(soundFontId: String, targetMidi: Int): DecodedSample? {
        val list = loadedBanks[soundFontId] ?: return null
        if (list.isEmpty()) return null
        var best = list[0]
        var bestDist = abs(best.midi - targetMidi)
        for (i in 1 until list.size) {
            val d = abs(list[i].midi - targetMidi)
            if (d < bestDist) {
                bestDist = d
                best = list[i]
            }
        }
        return best
    }

    private suspend fun ensureLoaded(soundFontId: String, label: String): Boolean {
        if (loadedBanks[soundFontId]?.isNotEmpty() == true) return true
        val lock = loadingLocks.getOrPut(soundFontId) { Mutex() }
        return lock.withLock {
            if (loadedBanks[soundFontId]?.isNotEmpty() == true) return@withLock true
            _status.value = SoundFontStatus(SoundFontLoadState.LOADING, label)

            val dir = File(cacheRoot, soundFontId).apply { mkdirs() }
            val anchors = anchorMidisFor(soundFontId)

            val decoded = anchors.map { midi ->
                scope.async(Dispatchers.IO) {
                    val noteName = midiToFluidNoteName(midi)
                    val file = File(dir, "$noteName.mp3")
                    val ready = if (file.exists() && file.length() > 512L) {
                        true
                    } else {
                        downloadSample("$CDN_BASE/${soundFontId}-mp3/$noteName.mp3", file)
                    }
                    if (!ready) return@async null
                    val pcm = decodeMp3ToMono44100(file) ?: return@async null
                    if (pcm.size < 2000) return@async null
                    DecodedSample(midi, pcm)
                }
            }.awaitAll().filterNotNull()

            if (decoded.isNotEmpty()) {
                loadedBanks[soundFontId] = decoded
                true
            } else {
                false
            }
        }
    }

    private fun downloadSample(urlStr: String, target: File): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 4500
                readTimeout = 6000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Solfeo3EE-CPMPalencia/2.0")
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) return false
            val tmp = File(target.parentFile, "${target.name}.tmp")
            conn.inputStream.use { input ->
                FileOutputStream(tmp).use { output ->
                    input.copyTo(output, bufferSize = 8192)
                }
            }
            if (tmp.length() > 512L) {
                tmp.renameTo(target)
                true
            } else {
                tmp.delete()
                false
            }
        } catch (_: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }

    private fun decodeMp3ToMono44100(file: File): FloatArray? {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(file.absolutePath)
            var audioTrackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = f
                    break
                }
            }
            if (audioTrackIndex < 0 || format == null) return null
            extractor.selectTrack(audioTrackIndex)

            val mime = format.getString(MediaFormat.KEY_MIME) ?: return null
            var sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            var channelCount = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)

            codec = MediaCodec.createDecoderByType(mime).apply {
                configure(format, null, null, 0)
                start()
            }

            val rawShorts = ArrayList<Short>(AUDIO_SAMPLE_RATE * 2)
            val bufferInfo = MediaCodec.BufferInfo()
            var sawInputEOS = false
            var sawOutputEOS = false
            val maxSamplesCap = AUDIO_SAMPLE_RATE * 4 // Cap ~4s per sample for memory efficiency

            while (!sawOutputEOS && rawShorts.size < maxSamplesCap * channelCount) {
                if (!sawInputEOS) {
                    val inIdx = codec.dequeueInputBuffer(8000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val sampleSize = extractor.readSampleData(inBuf, 0)
                            if (sampleSize < 0) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                sawInputEOS = true
                            } else {
                                codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(bufferInfo, 8000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = codec.outputFormat
                        if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            sampleRate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        }
                        if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            channelCount = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                        }
                    }

                    outIdx >= 0 -> {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && bufferInfo.size > 0) {
                            outBuf.position(bufferInfo.offset)
                            outBuf.limit(bufferInfo.offset + bufferInfo.size)
                            val shortBuf = outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                            val count = shortBuf.remaining()
                            for (i in 0 until count) {
                                rawShorts.add(shortBuf.get())
                            }
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            sawOutputEOS = true
                        }
                    }
                }
            }

            if (rawShorts.isEmpty()) return null

            // Mix to mono float [-1..1]
            val monoFrames = rawShorts.size / channelCount
            val mono = FloatArray(monoFrames)
            for (f in 0 until monoFrames) {
                var sum = 0f
                for (ch in 0 until channelCount) {
                    sum += rawShorts[f * channelCount + ch] / 32768f
                }
                mono[f] = sum / channelCount
            }

            // Trim tiny leading silence from MP3 encoder delay (~20ms) for razor-sharp timing!
            var startTrim = 0
            while (startTrim < mono.size - 1024 && abs(mono[startTrim]) < 0.0025f && startTrim < 2600) {
                startTrim++
            }
            val trimmed = if (startTrim > 0) mono.copyOfRange(startTrim, mono.size) else mono

            // Resample to 44100 Hz if needed
            return if (sampleRate == AUDIO_SAMPLE_RATE || sampleRate <= 0) {
                trimmed
            } else {
                resampleLinear(trimmed, sampleRate, AUDIO_SAMPLE_RATE)
            }
        } catch (_: Exception) {
            return null
        } finally {
            runCatching { codec?.stop(); codec?.release() }
            runCatching { extractor.release() }
        }
    }

    private fun resampleLinear(src: FloatArray, fromRate: Int, toRate: Int): FloatArray {
        val ratio = fromRate.toDouble() / toRate.toDouble()
        val outLen = (src.size / ratio).toInt().coerceAtLeast(1)
        val out = FloatArray(outLen)
        for (i in 0 until outLen) {
            val pos = i * ratio
            val idx = pos.toInt()
            val frac = (pos - idx).toFloat()
            val s0 = src[idx.coerceIn(0, src.lastIndex)]
            val s1 = src[(idx + 1).coerceIn(0, src.lastIndex)]
            out[i] = s0 + (s1 - s0) * frac
        }
        return out
    }
}
