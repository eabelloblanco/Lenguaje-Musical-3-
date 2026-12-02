package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PlaybackEngine
import com.example.audio.PlaybackSnapshot
import com.example.audio.SoundFontStatus
import com.example.data.ProgressRepository
import com.example.data.StudentProgress
import com.example.music.Clef
import com.example.music.ExamGenerator
import com.example.music.ExamModeType
import com.example.music.ExamSession
import com.example.music.Exercise
import com.example.music.Instrument
import com.example.music.Meter
import com.example.music.Period
import com.example.music.RepertoireCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    REPERTOIRE,
    EXAM,
    PROGRESS
}

enum class CompletionFilter(val labelEs: String) {
    ALL("Todos"),
    PENDING("Pendientes"),
    COMPLETED("Completados")
}

data class SolfeoUiState(
    val activeTab: AppTab = AppTab.REPERTOIRE,
    val allExercises: List<Exercise> = RepertoireCatalog.exercises,
    val searchQuery: String = "",
    val selectedMeterFilter: Meter? = null,
    val selectedClefFilter: Clef? = null,
    val selectedPeriodFilter: Period? = null,
    val favoritesOnly: Boolean = false,
    val completionFilter: CompletionFilter = CompletionFilter.ALL,
    val selectedExerciseId: String? = null,
    val trebleInstrument: Instrument = Instrument.VIOLIN,
    val bassInstrument: Instrument = Instrument.EUPHONIUM,
    val melodyEnabled: Boolean = true,
    val metronomeEnabled: Boolean = true,
    val bpm: Int = 108,
    val showHarmony: Boolean = true,
    val showNoteNames: Boolean = false,
    val playback: PlaybackSnapshot = PlaybackSnapshot(),
    val soundFontStatus: SoundFontStatus = SoundFontStatus(),
    val progress: StudentProgress = StudentProgress(),
    val examSetupMode: ExamModeType = ExamModeType.MIXED,
    val examSetupCount: Int = 5,
    val examSession: ExamSession? = null,
    val examRevealedReviewIndex: Int? = null
) {
    val filteredExercises: List<Exercise>
        get() {
            val q = searchQuery.trim().lowercase()
            return allExercises.filter { ex ->
                val matchesMeter = selectedMeterFilter == null || ex.meter == selectedMeterFilter
                val matchesClef = selectedClefFilter == null || ex.clef == selectedClefFilter
                val matchesPeriod = ex.matchesPeriod(selectedPeriodFilter)
                val matchesFav = !favoritesOnly || ex.id in progress.favoriteIds
                val isDone = ex.id in progress.completedIds
                val matchesStatus = when (completionFilter) {
                    CompletionFilter.ALL -> true
                    CompletionFilter.PENDING -> !isDone
                    CompletionFilter.COMPLETED -> isDone
                }
                val matchesQuery = q.isEmpty() ||
                    ex.title.lowercase().contains(q) ||
                    ex.composer.lowercase().contains(q) ||
                    ex.workSubtitle.lowercase().contains(q) ||
                    ex.keySignature.labelEs.lowercase().contains(q) ||
                    ex.order.toString() == q
                matchesMeter && matchesClef && matchesPeriod && matchesFav && matchesStatus && matchesQuery
            }
        }

    val currentExercise: Exercise?
        get() = selectedExerciseId?.let { id -> allExercises.firstOrNull { it.id == id } }

    fun activeInstrumentFor(exercise: Exercise): Instrument =
        if (exercise.clef == Clef.TREBLE) trebleInstrument else bassInstrument
}

class SolfeoViewModel(application: Application) : AndroidViewModel(application) {
    private val playbackEngine = PlaybackEngine(application.applicationContext)
    private val progressRepo = ProgressRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        SolfeoUiState(progress = progressRepo.load())
    )
    val uiState: StateFlow<SolfeoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            playbackEngine.snapshot.collect { snap ->
                _uiState.update { it.copy(playback = snap) }
            }
        }
        viewModelScope.launch {
            playbackEngine.soundFontStatus.collect { sf ->
                _uiState.update { it.copy(soundFontStatus = sf) }
            }
        }
        // Preload default piano + violin SoundFont samples quietly in background
        playbackEngine.preloadInstrument(Instrument.VIOLIN)
    }

    fun selectTab(tab: AppTab) {
        if (tab != _uiState.value.activeTab) {
            playbackEngine.stop()
            _uiState.update { it.copy(activeTab = tab) }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectMeterFilter(meter: Meter?) {
        _uiState.update { it.copy(selectedMeterFilter = meter) }
    }

    fun selectClefFilter(clef: Clef?) {
        _uiState.update { it.copy(selectedClefFilter = clef) }
    }

    fun selectPeriodFilter(period: Period?) {
        _uiState.update { it.copy(selectedPeriodFilter = period) }
    }

    fun toggleFavoritesOnly() {
        _uiState.update { it.copy(favoritesOnly = !it.favoritesOnly) }
    }

    fun selectCompletionFilter(filter: CompletionFilter) {
        _uiState.update { it.copy(completionFilter = filter) }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedMeterFilter = null,
                selectedClefFilter = null,
                selectedPeriodFilter = null,
                favoritesOnly = false,
                completionFilter = CompletionFilter.ALL
            )
        }
    }

    fun openExercise(exercise: Exercise) {
        playbackEngine.stop()
        val inst = _uiState.value.activeInstrumentFor(exercise)
        playbackEngine.preloadInstrument(inst)
        _uiState.update { state ->
            state.copy(
                activeTab = AppTab.REPERTOIRE,
                selectedExerciseId = exercise.id,
                bpm = exercise.defaultBpm
            )
        }
    }

    fun closeExercise() {
        playbackEngine.stop()
        _uiState.update { it.copy(selectedExerciseId = null) }
    }

    fun ensureDefaultSelectionForWideScreen() {
        _uiState.update { state ->
            if (state.selectedExerciseId == null && state.allExercises.isNotEmpty()) {
                val first = state.allExercises.first()
                state.copy(selectedExerciseId = first.id, bpm = first.defaultBpm)
            } else {
                state
            }
        }
    }

    fun selectInstrument(instrument: Instrument) {
        playbackEngine.setInstrument(instrument)
        _uiState.update { state ->
            if (instrument.clef == Clef.TREBLE) {
                state.copy(trebleInstrument = instrument)
            } else {
                state.copy(bassInstrument = instrument)
            }
        }
    }

    fun setMelodyEnabled(enabled: Boolean) {
        playbackEngine.setMelodyEnabled(enabled)
        _uiState.update { it.copy(melodyEnabled = enabled) }
    }

    fun toggleMetronome() {
        val next = !_uiState.value.metronomeEnabled
        playbackEngine.setMetronomeEnabled(next)
        _uiState.update { it.copy(metronomeEnabled = next) }
    }

    fun setBpm(bpm: Int) {
        val clamped = bpm.coerceIn(36, 152)
        playbackEngine.setBpm(clamped)
        _uiState.update { it.copy(bpm = clamped) }
    }

    fun resetBpmToDefault() {
        val ex = _uiState.value.currentExercise ?: return
        setBpm(ex.defaultBpm)
    }

    fun toggleShowHarmony() {
        _uiState.update { it.copy(showHarmony = !it.showHarmony) }
    }

    fun toggleShowNoteNames() {
        _uiState.update { it.copy(showNoteNames = !it.showNoteNames) }
    }

    fun toggleFavorite(exerciseId: String) {
        val updated = progressRepo.toggleFavorite(exerciseId)
        _uiState.update { it.copy(progress = updated) }
    }

    fun toggleCompleted(exerciseId: String) {
        val updated = progressRepo.toggleCompleted(exerciseId)
        _uiState.update { it.copy(progress = updated) }
    }

    fun togglePlayStop() {
        val state = _uiState.value
        val exercise = state.currentExercise ?: return
        if (state.playback.isActive) {
            playbackEngine.stop()
        } else {
            playbackEngine.startExercise(
                exercise = exercise,
                instrument = state.activeInstrumentFor(exercise),
                bpm = state.bpm,
                melodyEnabled = state.melodyEnabled,
                metronomeEnabled = state.metronomeEnabled,
                startMeasureIndex = 0,
                onCompletedNaturally = {
                    val updated = progressRepo.markCompleted(exercise.id)
                    _uiState.update { it.copy(progress = updated) }
                }
            )
        }
    }

    fun playFromMeasure(measureIndex: Int) {
        val state = _uiState.value
        val exercise = state.currentExercise ?: return
        playbackEngine.startExercise(
            exercise = exercise,
            instrument = state.activeInstrumentFor(exercise),
            bpm = state.bpm,
            melodyEnabled = state.melodyEnabled,
            metronomeEnabled = state.metronomeEnabled,
            startMeasureIndex = measureIndex
        )
    }

    fun playTonicReference() {
        val state = _uiState.value
        val exercise = state.currentExercise ?: return
        playbackEngine.playTonicReferenceOnly(
            exercise = exercise,
            instrument = state.activeInstrumentFor(exercise)
        )
    }

    // ==================== MODO EXAMEN ====================

    fun setExamSetupMode(mode: ExamModeType) {
        _uiState.update { it.copy(examSetupMode = mode) }
    }

    fun setExamSetupCount(count: Int) {
        _uiState.update { it.copy(examSetupCount = count) }
    }

    fun startExamSession() {
        playbackEngine.stop()
        val state = _uiState.value
        val session = ExamGenerator.generateSession(
            catalog = state.allExercises,
            mode = state.examSetupMode,
            questionCount = state.examSetupCount
        )
        _uiState.update { it.copy(examSession = session, examRevealedReviewIndex = null) }
    }

    fun listenExamCurrentQuestion() {
        val session = _uiState.value.examSession ?: return
        val q = session.currentQuestion ?: return
        if (_uiState.value.playback.isActive) {
            playbackEngine.stop()
            return
        }
        if (q.listensRemaining <= 0 && !q.isAnswered) return

        val updatedQuestions = session.questions.mapIndexed { idx, item ->
            if (idx == session.currentIndex && !item.isAnswered) {
                item.copy(listensRemaining = (item.listensRemaining - 1).coerceAtLeast(0))
            } else {
                item
            }
        }
        _uiState.update { it.copy(examSession = session.copy(questions = updatedQuestions)) }

        val inst = _uiState.value.activeInstrumentFor(q.excerpt)
        playbackEngine.startExercise(
            exercise = q.excerpt,
            instrument = inst,
            bpm = q.excerpt.defaultBpm,
            melodyEnabled = true,
            metronomeEnabled = true,
            startMeasureIndex = 0,
            includeTonicReference = true,
            includeCountIn = true
        )
    }

    fun replayExamExcerpt(questionIndex: Int) {
        val session = _uiState.value.examSession ?: return
        val q = session.questions.getOrNull(questionIndex) ?: return
        if (_uiState.value.playback.isActive) {
            playbackEngine.stop()
            return
        }
        val inst = _uiState.value.activeInstrumentFor(q.excerpt)
        playbackEngine.startExercise(
            exercise = q.excerpt,
            instrument = inst,
            bpm = q.excerpt.defaultBpm,
            melodyEnabled = true,
            metronomeEnabled = true,
            startMeasureIndex = 0,
            includeTonicReference = false,
            includeCountIn = true
        )
    }

    fun answerExamQuestion(optionIndex: Int) {
        val session = _uiState.value.examSession ?: return
        val q = session.currentQuestion ?: return
        if (q.isAnswered) return
        val updatedQuestions = session.questions.mapIndexed { idx, item ->
            if (idx == session.currentIndex) item.copy(selectedOptionIndex = optionIndex) else item
        }
        _uiState.update { it.copy(examSession = session.copy(questions = updatedQuestions)) }
    }

    fun toggleRevealExamScore() {
        val session = _uiState.value.examSession ?: return
        val updatedQuestions = session.questions.mapIndexed { idx, item ->
            if (idx == session.currentIndex) item.copy(scoreRevealed = !item.scoreRevealed) else item
        }
        _uiState.update { it.copy(examSession = session.copy(questions = updatedQuestions)) }
    }

    fun nextExamQuestion() {
        playbackEngine.stop()
        val session = _uiState.value.examSession ?: return
        if (session.currentIndex + 1 < session.questions.size) {
            _uiState.update { it.copy(examSession = session.copy(currentIndex = session.currentIndex + 1)) }
        } else {
            val finishedSession = session.copy(finished = true)
            val updatedProgress = progressRepo.recordExamResult(finishedSession.scoreOutOfTen)
            _uiState.update {
                it.copy(
                    examSession = finishedSession,
                    progress = updatedProgress
                )
            }
        }
    }

    fun toggleReviewScoreInSummary(questionIndex: Int) {
        playbackEngine.stop()
        _uiState.update { state ->
            val next = if (state.examRevealedReviewIndex == questionIndex) null else questionIndex
            state.copy(examRevealedReviewIndex = next)
        }
    }

    fun exitExamSession() {
        playbackEngine.stop()
        _uiState.update { it.copy(examSession = null, examRevealedReviewIndex = null) }
    }

    // ==================== PROGRESO Y LOGOTIPO ====================

    fun saveCustomLogo(uri: Uri) {
        val updated = progressRepo.saveCustomLogoFromUri(uri)
        _uiState.update { it.copy(progress = updated) }
    }

    fun clearCustomLogo() {
        val updated = progressRepo.clearCustomLogo()
        _uiState.update { it.copy(progress = updated) }
    }

    fun loadCustomLogoBitmap(): Bitmap? = progressRepo.loadCustomLogoBitmap()

    fun loadCustomLogoDataUri(): String? = progressRepo.loadCustomLogoDataUri()

    fun dailyActivitySeries(days: Int): List<Pair<String, Int>> =
        progressRepo.recentDaysSeries(days, _uiState.value.progress.dailyActivity)

    override fun onCleared() {
        playbackEngine.stop()
        super.onCleared()
    }
}
