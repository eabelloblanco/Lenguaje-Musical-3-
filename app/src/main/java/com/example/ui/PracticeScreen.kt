package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.PlaybackPhase
import com.example.audio.PlaybackSnapshot
import com.example.audio.SoundFontLoadState
import com.example.audio.SoundFontStatus
import com.example.music.Exercise
import com.example.music.Instrument
import com.example.ui.score.ScorePrintHelper
import com.example.ui.score.ScoreSystemCanvas
import com.example.ui.theme.BurnishedBrass
import com.example.ui.theme.ParchmentOutline
import com.example.ui.theme.ParchmentPaper
import com.example.ui.theme.SuccessForest
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PracticeScreen(
    exercise: Exercise,
    state: SolfeoUiState,
    showBackButton: Boolean,
    logoDataUriProvider: () -> String?,
    onBack: () -> Unit,
    onSelectInstrument: (Instrument) -> Unit,
    onSetMelodyEnabled: (Boolean) -> Unit,
    onToggleMetronome: () -> Unit,
    onSetBpm: (Int) -> Unit,
    onResetBpm: () -> Unit,
    onToggleShowHarmony: () -> Unit,
    onToggleShowNoteNames: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleCompleted: () -> Unit,
    onTogglePlayStop: () -> Unit,
    onPlayTonic: () -> Unit,
    onTapMeasure: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var mixerExpanded by rememberSaveable { mutableStateOf(true) }
    val activeInstrument = state.activeInstrumentFor(exercise)
    val isFavorite = exercise.id in state.progress.favoriteIds
    val isCompleted = exercise.id in state.progress.completedIds

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.statusBars,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("back_to_catalog_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_back)
                            )
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "${exercise.order}. ${exercise.title}",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${exercise.composer} · ${exercise.periodLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("practice_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = stringResource(R.string.cd_favorite_toggle),
                            tint = if (isFavorite) BurnishedBrass else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onToggleCompleted,
                        modifier = Modifier.testTag("practice_completed_button")
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = stringResource(R.string.cd_completed_toggle),
                            tint = if (isCompleted) SuccessForest else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            ScorePrintHelper.printExercise(
                                context = context,
                                exercise = exercise,
                                showHarmony = state.showHarmony,
                                showNoteNames = state.showNoteNames,
                                centerLogoDataUri = logoDataUriProvider()
                            )
                        },
                        modifier = Modifier.testTag("print_score_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Print,
                            contentDescription = stringResource(R.string.cd_print_score),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        bottomBar = {
            StudioControlDeck(
                exercise = exercise,
                activeInstrument = activeInstrument,
                melodyEnabled = state.melodyEnabled,
                metronomeEnabled = state.metronomeEnabled,
                bpm = state.bpm,
                showHarmony = state.showHarmony,
                showNoteNames = state.showNoteNames,
                isPlaying = state.playback.isActive,
                mixerExpanded = mixerExpanded,
                onToggleMixerExpanded = { mixerExpanded = !mixerExpanded },
                onSelectInstrument = onSelectInstrument,
                onSetMelodyEnabled = onSetMelodyEnabled,
                onToggleMetronome = onToggleMetronome,
                onSetBpm = onSetBpm,
                onResetBpm = onResetBpm,
                onToggleShowHarmony = onToggleShowHarmony,
                onToggleShowNoteNames = onToggleShowNoteNames,
                onTogglePlayStop = onTogglePlayStop,
                onPlayTonic = onPlayTonic
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val measuresPerSystem = if (maxWidth >= 660.dp) 4 else 2
            val systems = remember(exercise.id, measuresPerSystem) {
                exercise.measures.chunked(measuresPerSystem)
            }

            // Smoothly auto-scroll ONLY once PlaybackPhase.PLAYING begins (never during count-in!)
            val playingMeasure = if (state.playback.phase == PlaybackPhase.PLAYING) state.playback.measureIndex else -1
            LaunchedEffect(playingMeasure, measuresPerSystem) {
                if (playingMeasure >= 0) {
                    val sysIndex = playingMeasure / measuresPerSystem
                    val targetListIndex = (sysIndex + 2).coerceIn(0, systems.size + 1)
                    listState.animateScrollToItem(targetListIndex)
                }
            }

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "header_meta") {
                    ScoreHeaderCard(
                        exercise = exercise,
                        soundFontStatus = state.soundFontStatus,
                        isCompleted = isCompleted
                    )
                }

                item(key = "status_banner") {
                    PlaybackStatusBanner(
                        exercise = exercise,
                        playback = state.playback,
                        melodyEnabled = state.melodyEnabled
                    )
                }

                itemsIndexed(
                    items = systems,
                    key = { idx, _ -> "${exercise.id}_sys_$idx" }
                ) { sysIdx, sysMeasures ->
                    val firstGlobalIdx = sysIdx * measuresPerSystem
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = ParchmentPaper,
                        border = BorderStroke(1.dp, ParchmentOutline),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ScoreSystemCanvas(
                            exercise = exercise,
                            measures = sysMeasures,
                            firstMeasureGlobalIndex = firstGlobalIdx,
                            isFirstSystem = sysIdx == 0,
                            isLastSystem = sysIdx == systems.lastIndex,
                            activeMeasureIndex = playingMeasure,
                            activeEventIndex = if (playingMeasure >= 0) state.playback.eventIndex else -1,
                            activeMeasureProgress = if (playingMeasure >= 0) state.playback.measureProgress else 0f,
                            showHarmony = state.showHarmony,
                            showNoteNames = state.showNoteNames,
                            onMeasureTap = onTapMeasure,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }

                item(key = "hint_footer") {
                    Text(
                        text = stringResource(R.string.label_pedal_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScoreHeaderCard(
    exercise: Exercise,
    soundFontStatus: SoundFontStatus,
    isCompleted: Boolean
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetadataPill(
                    text = exercise.tonalityBadge,
                    containerColor = if (exercise.isOriginalKey) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    contentColor = if (exercise.isOriginalKey) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    },
                    bold = true
                )
                MetadataPill(
                    text = "${exercise.clef.labelEs} · ${exercise.meter.label}",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    bold = true
                )
                MetadataPill(
                    text = "Forma ${exercise.form}",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MetadataPill(
                    text = "${exercise.tempoMarking} (${exercise.meter.tempoUnitLabel} = ${exercise.defaultBpm})",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isCompleted) {
                    MetadataPill(
                        text = stringResource(R.string.action_completed_badge),
                        containerColor = SuccessForest.copy(alpha = 0.14f),
                        contentColor = SuccessForest,
                        bold = true
                    )
                }
            }

            // SoundFont real-instrument status indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (soundFontStatus.state) {
                    SoundFontLoadState.LOADING -> {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.status_loading_sf),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    SoundFontLoadState.READY -> {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = SuccessForest,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.status_sf_ready),
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessForest
                        )
                    }
                    SoundFontLoadState.FALLBACK_LOCAL -> {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.status_sf_fallback),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SoundFontLoadState.IDLE -> Unit
                }
            }

            Text(
                text = exercise.pedagogicalNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PlaybackStatusBanner(
    exercise: Exercise,
    playback: PlaybackSnapshot,
    melodyEnabled: Boolean
) {
    val containerColor = when (playback.phase) {
        PlaybackPhase.TONIC_REFERENCE -> MaterialTheme.colorScheme.primaryContainer
        PlaybackPhase.COUNT_IN -> MaterialTheme.colorScheme.secondaryContainer
        PlaybackPhase.PLAYING -> if (melodyEnabled) {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        }
        PlaybackPhase.IDLE -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = containerColor,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("playback_status_banner")
    ) {
        AnimatedContent(
            targetState = playback.phase,
            label = "playback_phase_banner"
        ) { phase ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                when (phase) {
                    PlaybackPhase.TONIC_REFERENCE -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Piano,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.status_tonic_ref, exercise.keySignature.labelEs),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    PlaybackPhase.COUNT_IN -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.status_count_in,
                                    playback.countInBeat,
                                    playback.countInTotal
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (b in 1..playback.countInTotal.coerceAtLeast(1)) {
                                    val lit = b <= playback.countInBeat
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (lit) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                            )
                                    ) {
                                        Text(
                                            text = "$b",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (lit) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    PlaybackPhase.PLAYING -> {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(
                                    R.string.status_playing_measure,
                                    (playback.measureIndex + 1).coerceAtLeast(1),
                                    exercise.measures.size,
                                    playback.activeSection.ifEmpty { "A" }
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            if (!melodyEnabled) {
                                Text(
                                    text = stringResource(R.string.status_harmony_only_banner),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    PlaybackPhase.IDLE -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.status_ready),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioControlDeck(
    exercise: Exercise,
    activeInstrument: Instrument,
    melodyEnabled: Boolean,
    metronomeEnabled: Boolean,
    bpm: Int,
    showHarmony: Boolean,
    showNoteNames: Boolean,
    isPlaying: Boolean,
    mixerExpanded: Boolean,
    onToggleMixerExpanded: () -> Unit,
    onSelectInstrument: (Instrument) -> Unit,
    onSetMelodyEnabled: (Boolean) -> Unit,
    onToggleMetronome: () -> Unit,
    onSetBpm: (Int) -> Unit,
    onResetBpm: () -> Unit,
    onToggleShowHarmony: () -> Unit,
    onToggleShowNoteNames: () -> Unit,
    onTogglePlayStop: () -> Unit,
    onPlayTonic: () -> Unit
) {
    val availableInstruments = remember(exercise.clef) { Instrument.forClef(exercise.clef) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onTogglePlayStop,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) BurnishedBrass else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1.35f)
                        .height(48.dp)
                        .testTag("play_stop_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_pause),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(if (isPlaying) R.string.action_stop else R.string.action_play),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                FilledTonalButton(
                    onClick = onPlayTonic,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(48.dp)
                        .testTag("tonic_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = stringResource(R.string.cd_play_tonic),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.action_tonic),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                IconButton(
                    onClick = onToggleMixerExpanded,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("toggle_mixer_panel_button")
                ) {
                    Icon(
                        imageVector = if (mixerExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                        contentDescription = if (mixerExpanded) "Contraer controles" else "Mostrar controles"
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val melodyBtnModifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("mode_melody_harmony")
                val harmonyBtnModifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("mode_harmony_only")

                if (melodyEnabled) {
                    Button(
                        onClick = { onSetMelodyEnabled(true) },
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = melodyBtnModifier
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mode_melody_harmony),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { onSetMelodyEnabled(false) },
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = harmonyBtnModifier
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mode_harmony_only),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { onSetMelodyEnabled(true) },
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = melodyBtnModifier
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mode_melody_harmony),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = { onSetMelodyEnabled(false) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = harmonyBtnModifier
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mode_harmony_only),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            AnimatedVisibility(visible = mixerExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = "${stringResource(R.string.label_instrument)} (${exercise.clef.labelEs})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(availableInstruments, key = { it.name }) { inst ->
                            FilterChip(
                                selected = activeInstrument == inst,
                                onClick = { onSelectInstrument(inst) },
                                label = { Text(inst.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.testTag("instrument_${inst.name.lowercase()}")
                            )
                        }
                    }

                    val minBpm = if (exercise.meter.isCompound) 36f else 56f
                    val maxBpm = if (exercise.meter.isCompound) 84f else 148f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${exercise.meter.tempoUnitLabel} = $bpm",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(68.dp)
                        )
                        Slider(
                            value = bpm.toFloat().coerceIn(minBpm, maxBpm),
                            onValueChange = { onSetBpm(it.roundToInt()) },
                            valueRange = minBpm..maxBpm,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tempo_slider")
                        )
                        if (bpm != exercise.defaultBpm) {
                            IconButton(
                                onClick = onResetBpm,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("reset_tempo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.action_reset_tempo),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Switch(
                                checked = metronomeEnabled,
                                onCheckedChange = { onToggleMetronome() },
                                modifier = Modifier.testTag("metronome_switch")
                            )
                            Text(
                                text = stringResource(R.string.label_metronome),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = showHarmony,
                                onClick = onToggleShowHarmony,
                                label = { Text("Cifrado") },
                                modifier = Modifier.testTag("toggle_harmony_chip")
                            )
                            FilterChip(
                                selected = showNoteNames,
                                onClick = onToggleShowNoteNames,
                                label = { Text("Notas") },
                                modifier = Modifier.testTag("toggle_note_names_chip")
                            )
                        }
                    }
                }
            }
        }
    }
}
