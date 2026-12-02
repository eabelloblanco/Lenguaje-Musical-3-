package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.CatalogScreen
import com.example.ui.ExamScreen
import com.example.ui.PracticeScreen
import com.example.ui.ProgressScreen
import com.example.ui.SolfeoViewModel
import com.example.ui.theme.SolfeoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SolfeoTheme {
                SolfeoApp()
            }
        }
    }
}

@Composable
fun SolfeoApp(viewModel: SolfeoViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Zero-permission Android Photo Picker for custom CPM Palencia corporate logo
    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.saveCustomLogo(uri)
        }
    }
    val launchLogoPicker = {
        logoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val customLogoBitmap = remember(uiState.progress.customLogoVersion) {
        viewModel.loadCustomLogoBitmap()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            LaunchedEffect(Unit) {
                viewModel.ensureDefaultSelectionForWideScreen()
            }

            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    NavigationRailItem(
                        selected = uiState.activeTab == AppTab.REPERTOIRE,
                        onClick = { viewModel.selectTab(AppTab.REPERTOIRE) },
                        icon = { Icon(Icons.Rounded.LibraryMusic, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_repertoire)) },
                        modifier = Modifier.testTag("nav_repertoire")
                    )
                    NavigationRailItem(
                        selected = uiState.activeTab == AppTab.EXAM,
                        onClick = { viewModel.selectTab(AppTab.EXAM) },
                        icon = { Icon(Icons.Rounded.Hearing, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_exam)) },
                        modifier = Modifier.testTag("nav_exam")
                    )
                    NavigationRailItem(
                        selected = uiState.activeTab == AppTab.PROGRESS,
                        onClick = { viewModel.selectTab(AppTab.PROGRESS) },
                        icon = { Icon(Icons.Rounded.BarChart, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_progress)) },
                        modifier = Modifier.testTag("nav_progress")
                    )
                }

                VerticalDivider()

                when (uiState.activeTab) {
                    AppTab.REPERTOIRE -> {
                        CatalogScreen(
                            state = uiState,
                            customLogoBitmap = customLogoBitmap,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectMeter = viewModel::selectMeterFilter,
                            onSelectClef = viewModel::selectClefFilter,
                            onSelectPeriod = viewModel::selectPeriodFilter,
                            onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                            onSelectCompletionFilter = viewModel::selectCompletionFilter,
                            onResetFilters = viewModel::resetFilters,
                            onOpenExercise = viewModel::openExercise,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onToggleCompleted = viewModel::toggleCompleted,
                            onPickCustomLogo = launchLogoPicker,
                            highlightedExerciseId = uiState.selectedExerciseId,
                            isCompact = false,
                            modifier = Modifier
                                .width(370.dp)
                                .fillMaxHeight()
                        )
                        VerticalDivider()
                        val selected = uiState.currentExercise ?: uiState.allExercises.first()
                        PracticeScreen(
                            exercise = selected,
                            state = uiState,
                            showBackButton = false,
                            logoDataUriProvider = viewModel::loadCustomLogoDataUri,
                            onBack = {},
                            onSelectInstrument = viewModel::selectInstrument,
                            onSetMelodyEnabled = viewModel::setMelodyEnabled,
                            onToggleMetronome = viewModel::toggleMetronome,
                            onSetBpm = viewModel::setBpm,
                            onResetBpm = viewModel::resetBpmToDefault,
                            onToggleShowHarmony = viewModel::toggleShowHarmony,
                            onToggleShowNoteNames = viewModel::toggleShowNoteNames,
                            onToggleFavorite = { viewModel.toggleFavorite(selected.id) },
                            onToggleCompleted = { viewModel.toggleCompleted(selected.id) },
                            onTogglePlayStop = viewModel::togglePlayStop,
                            onPlayTonic = viewModel::playTonicReference,
                            onTapMeasure = viewModel::playFromMeasure,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    AppTab.EXAM -> {
                        ExamScreen(
                            state = uiState,
                            onSelectMode = viewModel::setExamSetupMode,
                            onSelectCount = viewModel::setExamSetupCount,
                            onStartExam = viewModel::startExamSession,
                            onListenCurrent = viewModel::listenExamCurrentQuestion,
                            onReplayExcerpt = viewModel::replayExamExcerpt,
                            onAnswerQuestion = viewModel::answerExamQuestion,
                            onToggleRevealScore = viewModel::toggleRevealExamScore,
                            onNextQuestion = viewModel::nextExamQuestion,
                            onToggleReviewSummaryScore = viewModel::toggleReviewScoreInSummary,
                            onExitExam = viewModel::exitExamSession,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    AppTab.PROGRESS -> {
                        ProgressScreen(
                            state = uiState,
                            customLogoBitmap = customLogoBitmap,
                            dailySeriesProvider = viewModel::dailyActivitySeries,
                            onPickCustomLogo = launchLogoPicker,
                            onResetCustomLogo = viewModel::clearCustomLogo,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            val activeExercise = if (uiState.activeTab == AppTab.REPERTOIRE) uiState.currentExercise else null

            BackHandler(enabled = activeExercise != null) {
                viewModel.closeExercise()
            }

            if (activeExercise != null) {
                PracticeScreen(
                    exercise = activeExercise,
                    state = uiState,
                    showBackButton = true,
                    logoDataUriProvider = viewModel::loadCustomLogoDataUri,
                    onBack = viewModel::closeExercise,
                    onSelectInstrument = viewModel::selectInstrument,
                    onSetMelodyEnabled = viewModel::setMelodyEnabled,
                    onToggleMetronome = viewModel::toggleMetronome,
                    onSetBpm = viewModel::setBpm,
                    onResetBpm = viewModel::resetBpmToDefault,
                    onToggleShowHarmony = viewModel::toggleShowHarmony,
                    onToggleShowNoteNames = viewModel::toggleShowNoteNames,
                    onToggleFavorite = { viewModel.toggleFavorite(activeExercise.id) },
                    onToggleCompleted = { viewModel.toggleCompleted(activeExercise.id) },
                    onTogglePlayStop = viewModel::togglePlayStop,
                    onPlayTonic = viewModel::playTonicReference,
                    onTapMeasure = viewModel::playFromMeasure
                )
            } else {
                Scaffold(
                    bottomBar = {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            NavigationBarItem(
                                selected = uiState.activeTab == AppTab.REPERTOIRE,
                                onClick = { viewModel.selectTab(AppTab.REPERTOIRE) },
                                icon = { Icon(Icons.Rounded.LibraryMusic, contentDescription = null) },
                                label = { Text(stringResource(R.string.nav_repertoire)) },
                                modifier = Modifier.testTag("nav_repertoire")
                            )
                            NavigationBarItem(
                                selected = uiState.activeTab == AppTab.EXAM,
                                onClick = { viewModel.selectTab(AppTab.EXAM) },
                                icon = { Icon(Icons.Rounded.Hearing, contentDescription = null) },
                                label = { Text(stringResource(R.string.nav_exam)) },
                                modifier = Modifier.testTag("nav_exam")
                            )
                            NavigationBarItem(
                                selected = uiState.activeTab == AppTab.PROGRESS,
                                onClick = { viewModel.selectTab(AppTab.PROGRESS) },
                                icon = { Icon(Icons.Rounded.BarChart, contentDescription = null) },
                                label = { Text(stringResource(R.string.nav_progress)) },
                                modifier = Modifier.testTag("nav_progress")
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        AnimatedContent(
                            targetState = uiState.activeTab,
                            label = "main_tab_switch"
                        ) { tab ->
                            when (tab) {
                                AppTab.REPERTOIRE -> CatalogScreen(
                                    state = uiState,
                                    customLogoBitmap = customLogoBitmap,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onSelectMeter = viewModel::selectMeterFilter,
                                    onSelectClef = viewModel::selectClefFilter,
                                    onSelectPeriod = viewModel::selectPeriodFilter,
                                    onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                                    onSelectCompletionFilter = viewModel::selectCompletionFilter,
                                    onResetFilters = viewModel::resetFilters,
                                    onOpenExercise = viewModel::openExercise,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onToggleCompleted = viewModel::toggleCompleted,
                                    onPickCustomLogo = launchLogoPicker,
                                    isCompact = true
                                )

                                AppTab.EXAM -> ExamScreen(
                                    state = uiState,
                                    onSelectMode = viewModel::setExamSetupMode,
                                    onSelectCount = viewModel::setExamSetupCount,
                                    onStartExam = viewModel::startExamSession,
                                    onListenCurrent = viewModel::listenExamCurrentQuestion,
                                    onReplayExcerpt = viewModel::replayExamExcerpt,
                                    onAnswerQuestion = viewModel::answerExamQuestion,
                                    onToggleRevealScore = viewModel::toggleRevealExamScore,
                                    onNextQuestion = viewModel::nextExamQuestion,
                                    onToggleReviewSummaryScore = viewModel::toggleReviewScoreInSummary,
                                    onExitExam = viewModel::exitExamSession
                                )

                                AppTab.PROGRESS -> ProgressScreen(
                                    state = uiState,
                                    customLogoBitmap = customLogoBitmap,
                                    dailySeriesProvider = viewModel::dailyActivitySeries,
                                    onPickCustomLogo = launchLogoPicker,
                                    onResetCustomLogo = viewModel::clearCustomLogo
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
