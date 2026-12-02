package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.PlaybackPhase
import com.example.audio.PlaybackSnapshot
import com.example.music.ExamModeType
import com.example.music.ExamQuestion
import com.example.music.ExamSession
import com.example.ui.score.ScoreSystemCanvas
import com.example.ui.theme.BurnishedBrass
import com.example.ui.theme.BurnishedBrassBright
import com.example.ui.theme.CastilianBurgundyDeep
import com.example.ui.theme.ConservatoryNavy
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorCrimsonSoft
import com.example.ui.theme.ParchmentOutline
import com.example.ui.theme.ParchmentPaper
import com.example.ui.theme.SuccessForest
import com.example.ui.theme.SuccessForestSoft
import java.util.Locale

@Composable
fun ExamScreen(
    state: SolfeoUiState,
    onSelectMode: (ExamModeType) -> Unit,
    onSelectCount: (Int) -> Unit,
    onStartExam: () -> Unit,
    onListenCurrent: () -> Unit,
    onReplayExcerpt: (Int) -> Unit,
    onAnswerQuestion: (Int) -> Unit,
    onToggleRevealScore: () -> Unit,
    onNextQuestion: () -> Unit,
    onToggleReviewSummaryScore: (Int) -> Unit,
    onExitExam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val session = state.examSession

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        when {
            session == null -> ExamSetupView(
                selectedMode = state.examSetupMode,
                selectedCount = state.examSetupCount,
                examsCompleted = state.progress.examsCompleted,
                bestScore = state.progress.bestExamScoreOutOfTen,
                onSelectMode = onSelectMode,
                onSelectCount = onSelectCount,
                onStartExam = onStartExam
            )

            session.finished -> ExamSummaryView(
                session = session,
                playback = state.playback,
                revealedIndex = state.examRevealedReviewIndex,
                onToggleReveal = onToggleReviewSummaryScore,
                onReplayExcerpt = onReplayExcerpt,
                onNewExam = onStartExam,
                onExitExam = onExitExam
            )

            else -> {
                val question = session.currentQuestion
                if (question != null) {
                    ExamActiveQuestionView(
                        session = session,
                        question = question,
                        playback = state.playback,
                        onListen = onListenCurrent,
                        onReplayRevealed = { onReplayExcerpt(session.currentIndex) },
                        onAnswer = onAnswerQuestion,
                        onToggleRevealScore = onToggleRevealScore,
                        onNext = onNextQuestion,
                        onExit = onExitExam
                    )
                }
            }
        }
    }
}

@Composable
private fun ExamSetupView(
    selectedMode: ExamModeType,
    selectedCount: Int,
    examsCompleted: Int,
    bestScore: Float?,
    onSelectMode: (ExamModeType) -> Unit,
    onSelectCount: (Int) -> Unit,
    onStartExam: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(
                        Brush.linearGradient(
                            listOf(ConservatoryNavy, CastilianBurgundyDeep)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Hearing,
                            contentDescription = null,
                            tint = BurnishedBrassBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "AUDICIÓN Y DICTADO · 3.º EE",
                            style = MaterialTheme.typography.labelSmall,
                            color = BurnishedBrassBright
                        )
                    }
                    Text(
                        text = stringResource(R.string.exam_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFFFFBF4)
                    )
                    Text(
                        text = stringResource(R.string.exam_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFECE4D8)
                    )
                    if (examsCompleted > 0) {
                        val bestText = bestScore?.let { String.format(Locale.getDefault(), "%.1f / 10", it) } ?: "—"
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "$examsCompleted exámenes realizados · Mejor nota: $bestText",
                                style = MaterialTheme.typography.labelMedium,
                                color = BurnishedBrassBright,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Tipo de prueba auditiva",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ExamModeType.entries.forEach { mode ->
                        val selected = mode == selectedMode
                        Surface(
                            onClick = { onSelectMode(mode) },
                            shape = MaterialTheme.shapes.small,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("exam_mode_${mode.name.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = mode.labelEs,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when (mode) {
                                        ExamModeType.MIXED -> "Alterna identificación de progresiones de grados armónicos y esquemas rítmicos."
                                        ExamModeType.HARMONY -> "Escucha 4 compases y reconoce la secuencia de grados (I, IV, V7, vi, ii...)."
                                        ExamModeType.RHYTHM -> "Escucha 4 compases y selecciona el esquema rítmico exacto."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Text(
                        text = "Duración de la tanda",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(5, 10).forEach { count ->
                            FilterChip(
                                selected = selectedCount == count,
                                onClick = { onSelectCount(count) },
                                label = { Text("$count preguntas") },
                                modifier = Modifier.testTag("exam_count_$count")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onStartExam,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_exam_button")
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.exam_start),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamActiveQuestionView(
    session: ExamSession,
    question: ExamQuestion,
    playback: PlaybackSnapshot,
    onListen: () -> Unit,
    onReplayRevealed: () -> Unit,
    onAnswer: (Int) -> Unit,
    onToggleRevealScore: () -> Unit,
    onNext: () -> Unit,
    onExit: () -> Unit
) {
    val letters = listOf("A", "B", "C", "D")

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Header + Progress
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pregunta ${session.currentIndex + 1} de ${session.questions.size}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    MetadataPill(
                        text = question.kind.badgeEs,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        bold = true
                    )
                }
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("exam_exit_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Salir del examen")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (session.currentIndex + 1f) / session.questions.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }

        // Hidden score audio listening card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = ConservatoryNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (playback.isActive) Icons.Rounded.GraphicEq else Icons.Rounded.VisibilityOff,
                        contentDescription = null,
                        tint = BurnishedBrassBright,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = when (playback.phase) {
                            PlaybackPhase.TONIC_REFERENCE -> "Referencia tonal: ${question.excerpt.keySignature.shortLabel}"
                            PlaybackPhase.COUNT_IN -> "Preparación: ${playback.countInBeat} de ${playback.countInTotal}"
                            PlaybackPhase.PLAYING -> "Escuchando compás ${playback.measureIndex + 1} de 4…"
                            PlaybackPhase.IDLE -> stringResource(R.string.exam_hidden_score_label)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFFFFBF4)
                    )

                    Text(
                        text = question.promptEs,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDCE3EF)
                    )

                    val canListen = playback.isActive || question.listensRemaining > 0 || question.isAnswered
                    Button(
                        onClick = onListen,
                        enabled = canListen,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (playback.isActive) BurnishedBrass else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("exam_listen_button")
                    ) {
                        Icon(
                            imageVector = if (playback.isActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (playback.isActive) stringResource(R.string.action_stop)
                            else stringResource(R.string.exam_listen)
                        )
                    }

                    if (!question.isAnswered) {
                        Text(
                            text = if (question.listensRemaining > 0) {
                                stringResource(R.string.exam_listens_left, question.listensRemaining)
                            } else {
                                stringResource(R.string.exam_no_listens_left)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = BurnishedBrassBright
                        )
                    }
                }
            }
        }

        // 4 Answer Option Cards
        itemsIndexed(question.options) { idx, optionText ->
            val isSelected = question.selectedOptionIndex == idx
            val isCorrectOption = idx == question.correctOptionIndex

            val bgColor = when {
                !question.isAnswered -> MaterialTheme.colorScheme.surface
                isCorrectOption -> SuccessForestSoft
                isSelected -> ErrorCrimsonSoft
                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
            }
            val borderColor = when {
                !question.isAnswered -> MaterialTheme.colorScheme.outlineVariant
                isCorrectOption -> SuccessForest
                isSelected -> ErrorCrimson
                else -> MaterialTheme.colorScheme.outlineVariant
            }

            Card(
                onClick = { if (!question.isAnswered) onAnswer(idx) },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(if (isSelected || (question.isAnswered && isCorrectOption)) 1.5.dp else 1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exam_option_$idx")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    question.isAnswered && isCorrectOption -> SuccessForest
                                    question.isAnswered && isSelected -> ErrorCrimson
                                    else -> MaterialTheme.colorScheme.primaryContainer
                                }
                            )
                    ) {
                        Text(
                            text = letters.getOrElse(idx) { "?" },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (question.isAnswered && (isCorrectOption || isSelected)) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Text(
                        text = optionText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Post-answer pedagogical feedback + Reveal Original Score + Next Question
        if (question.isAnswered) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (question.isCorrect) SuccessForestSoft else ErrorCrimsonSoft,
                    border = BorderStroke(1.dp, if (question.isCorrect) SuccessForest else ErrorCrimson),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (question.isCorrect) "¡Correcto!" else "Respuesta incorrecta",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (question.isCorrect) SuccessForest else ErrorCrimson
                        )
                        Text(
                            text = question.explanationEs,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onToggleRevealScore,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("exam_reveal_score_button")
                            ) {
                                Icon(
                                    imageVector = if (question.scoreRevealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (question.scoreRevealed) R.string.exam_hide_score else R.string.exam_reveal_score
                                    ),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        AnimatedVisibility(visible = question.scoreRevealed) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = ParchmentPaper,
                                    border = BorderStroke(1.dp, ParchmentOutline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        val chunks = question.excerpt.measures.chunked(2)
                                        chunks.forEachIndexed { cIdx, sub ->
                                            ScoreSystemCanvas(
                                                exercise = question.excerpt,
                                                measures = sub,
                                                firstMeasureGlobalIndex = cIdx * 2,
                                                isFirstSystem = cIdx == 0,
                                                isLastSystem = cIdx == chunks.lastIndex,
                                                activeMeasureIndex = if (playback.phase == PlaybackPhase.PLAYING) playback.measureIndex else -1,
                                                activeEventIndex = if (playback.phase == PlaybackPhase.PLAYING) playback.eventIndex else -1,
                                                activeMeasureProgress = playback.measureProgress,
                                                showHarmony = true,
                                                showNoteNames = true,
                                                onMeasureTap = { onReplayRevealed() }
                                            )
                                        }
                                    }
                                }
                                FilledTonalButton(
                                    onClick = onReplayRevealed,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = if (playback.isActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.exam_replay_revealed))
                                }
                            }
                        }

                        Button(
                            onClick = onNext,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("exam_next_button")
                        ) {
                            Text(
                                text = stringResource(
                                    if (session.currentIndex + 1 < session.questions.size) R.string.exam_next_question
                                    else R.string.exam_finish
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamSummaryView(
    session: ExamSession,
    playback: PlaybackSnapshot,
    revealedIndex: Int?,
    onToggleReveal: (Int) -> Unit,
    onReplayExcerpt: (Int) -> Unit,
    onNewExam: () -> Unit,
    onExitExam: () -> Unit
) {
    val gradeText = String.format(Locale.getDefault(), "%.1f / 10", session.scoreOutOfTen)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = ConservatoryNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "CALIFICACIÓN FINAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = BurnishedBrassBright
                    )
                    Text(
                        text = gradeText,
                        style = MaterialTheme.typography.displayLarge,
                        color = Color(0xFFFFFBF4)
                    )
                    MetadataPill(
                        text = "${session.gradeLabelEs()} · ${session.correctCount} de ${session.questions.size} aciertos",
                        containerColor = BurnishedBrassBright.copy(alpha = 0.22f),
                        contentColor = BurnishedBrassBright,
                        bold = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onNewExam,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("exam_restart_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.exam_new))
                        }
                        OutlinedButton(
                            onClick = onExitExam,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Configurar")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Revisión de fragmentos y partituras originales",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        itemsIndexed(session.questions) { idx, q ->
            val isExpanded = revealedIndex == idx
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (q.isCorrect) SuccessForest else ErrorCrimson),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${idx + 1}. ${q.sourceExercise.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${q.kind.badgeEs} · Compases ${q.startMeasureIndex + 1}–${q.startMeasureIndex + 4}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (q.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                            contentDescription = null,
                            tint = if (q.isCorrect) SuccessForest else ErrorCrimson,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = "Respuesta correcta: ${q.options[q.correctOptionIndex]}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SuccessForest
                    )

                    OutlinedButton(
                        onClick = { onToggleReveal(idx) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            stringResource(
                                if (isExpanded) R.string.exam_hide_score else R.string.exam_reveal_score
                            )
                        )
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = ParchmentPaper,
                                border = BorderStroke(1.dp, ParchmentOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    val chunks = q.excerpt.measures.chunked(2)
                                    chunks.forEachIndexed { cIdx, sub ->
                                        ScoreSystemCanvas(
                                            exercise = q.excerpt,
                                            measures = sub,
                                            firstMeasureGlobalIndex = cIdx * 2,
                                            isFirstSystem = cIdx == 0,
                                            isLastSystem = cIdx == chunks.lastIndex,
                                            activeMeasureIndex = if (playback.phase == PlaybackPhase.PLAYING) playback.measureIndex else -1,
                                            activeEventIndex = if (playback.phase == PlaybackPhase.PLAYING) playback.eventIndex else -1,
                                            activeMeasureProgress = playback.measureProgress,
                                            showHarmony = true,
                                            showNoteNames = true,
                                            onMeasureTap = { onReplayExcerpt(idx) }
                                        )
                                    }
                                }
                            }
                            FilledTonalButton(
                                onClick = { onReplayExcerpt(idx) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.exam_replay_revealed))
                            }
                        }
                    }
                }
            }
        }
    }
}
