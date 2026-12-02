package com.example.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.music.Clef
import com.example.music.Exercise
import com.example.music.Meter
import com.example.music.Period
import com.example.ui.theme.BurnishedBrass
import com.example.ui.theme.BurnishedBrassBright
import com.example.ui.theme.CastilianBurgundyDeep
import com.example.ui.theme.ConservatoryNavy
import com.example.ui.theme.SuccessForest

@Composable
fun CatalogScreen(
    state: SolfeoUiState,
    customLogoBitmap: Bitmap?,
    onSearchQueryChange: (String) -> Unit,
    onSelectMeter: (Meter?) -> Unit,
    onSelectClef: (Clef?) -> Unit,
    onSelectPeriod: (Period?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onSelectCompletionFilter: (CompletionFilter) -> Unit,
    onResetFilters: () -> Unit,
    onOpenExercise: (Exercise) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleCompleted: (String) -> Unit,
    onPickCustomLogo: () -> Unit,
    highlightedExerciseId: String? = null,
    isCompact: Boolean = true,
    modifier: Modifier = Modifier
) {
    val filtered = state.filteredExercises
    var filtersExpanded by rememberSaveable { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "hero") {
            ConservatoryHeroBanner(
                customLogoBitmap = customLogoBitmap,
                logoVersion = state.progress.customLogoVersion,
                completedCount = state.progress.completedIds.size,
                totalCount = state.allExercises.size,
                compact = !isCompact,
                onPickCustomLogo = onPickCustomLogo
            )
        }

        item(key = "search_and_filters") {
            FilterDeck(
                searchQuery = state.searchQuery,
                selectedMeter = state.selectedMeterFilter,
                selectedClef = state.selectedClefFilter,
                selectedPeriod = state.selectedPeriodFilter,
                favoritesOnly = state.favoritesOnly,
                completionFilter = state.completionFilter,
                resultCount = filtered.size,
                totalCount = state.allExercises.size,
                expanded = filtersExpanded,
                onToggleExpanded = { filtersExpanded = !filtersExpanded },
                onSearchQueryChange = onSearchQueryChange,
                onSelectMeter = onSelectMeter,
                onSelectClef = onSelectClef,
                onSelectPeriod = onSelectPeriod,
                onToggleFavoritesOnly = onToggleFavoritesOnly,
                onSelectCompletionFilter = onSelectCompletionFilter,
                onResetFilters = onResetFilters
            )
        }

        if (filtered.isEmpty()) {
            item(key = "empty") {
                EmptyFilterCard(
                    totalCount = state.allExercises.size,
                    onResetFilters = onResetFilters
                )
            }
        } else {
            items(filtered, key = { it.id }) { exercise ->
                ExerciseCatalogCard(
                    exercise = exercise,
                    isSelected = highlightedExerciseId == exercise.id,
                    isFavorite = exercise.id in state.progress.favoriteIds,
                    isCompleted = exercise.id in state.progress.completedIds,
                    onClick = { onOpenExercise(exercise) },
                    onToggleFavorite = { onToggleFavorite(exercise.id) },
                    onToggleCompleted = { onToggleCompleted(exercise.id) }
                )
            }
        }
    }
}

@Composable
private fun ConservatoryHeroBanner(
    customLogoBitmap: Bitmap?,
    logoVersion: Int,
    completedCount: Int,
    totalCount: Int,
    compact: Boolean,
    onPickCustomLogo: () -> Unit
) {
    val bannerHeight = if (compact) 160.dp else 188.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .clip(MaterialTheme.shapes.large)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_conservatory_hero_1796250501245),
            contentDescription = stringResource(R.string.cd_conservatory_hero),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to ConservatoryNavy.copy(alpha = 0.95f),
                        0.55f to CastilianBurgundyDeep.copy(alpha = 0.84f),
                        1.0f to Color.Black.copy(alpha = 0.34f)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ConservatoryLogoBadge(
                        customLogoBitmap = customLogoBitmap,
                        logoVersion = logoVersion,
                        size = 48.dp,
                        showEditOverlay = true,
                        onClickUpload = onPickCustomLogo
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BurnishedBrassBright.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, BurnishedBrassBright.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = stringResource(R.string.hero_kicker),
                            style = MaterialTheme.typography.labelSmall,
                            color = BurnishedBrassBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column {
                Text(
                    text = stringResource(R.string.hero_title),
                    style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFFFFBF4),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.hero_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF3E7DB),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "$completedCount / $totalCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = BurnishedBrassBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterDeck(
    searchQuery: String,
    selectedMeter: Meter?,
    selectedClef: Clef?,
    selectedPeriod: Period?,
    favoritesOnly: Boolean,
    completionFilter: CompletionFilter,
    resultCount: Int,
    totalCount: Int,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectMeter: (Meter?) -> Unit,
    onSelectClef: (Clef?) -> Unit,
    onSelectPeriod: (Period?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onSelectCompletionFilter: (CompletionFilter) -> Unit,
    onResetFilters: () -> Unit
) {
    val hasActiveFilters = searchQuery.isNotBlank() ||
        selectedMeter != null ||
        selectedClef != null ||
        selectedPeriod != null ||
        favoritesOnly ||
        completionFilter != CompletionFilter.ALL

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text(stringResource(R.string.search_placeholder), style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_search_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.results_count_format, resultCount, totalCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasActiveFilters) {
                        TextButton(
                            onClick = onResetFilters,
                            modifier = Modifier.testTag("reset_filters_button")
                        ) {
                            Text(stringResource(R.string.action_reset_filters), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    IconButton(
                        onClick = onToggleExpanded,
                        modifier = Modifier.testTag("toggle_filters_button")
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Mostrar u ocultar filtros"
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Compás (all 6 meters including 12/8)
                    Text(
                        text = stringResource(R.string.filter_meter_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedMeter == null,
                                onClick = { onSelectMeter(null) },
                                label = { Text(stringResource(R.string.filter_all)) },
                                modifier = Modifier.testTag("filter_meter_all")
                            )
                        }
                        items(Meter.entries) { meter ->
                            FilterChip(
                                selected = selectedMeter == meter,
                                onClick = { onSelectMeter(if (selectedMeter == meter) null else meter) },
                                label = { Text(meter.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("filter_meter_${meter.numerator}_${meter.denominator}")
                            )
                        }
                    }

                    // Clave + Favoritos + Estado
                    Text(
                        text = "${stringResource(R.string.filter_clef_label)} · ${stringResource(R.string.filter_status_label)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedClef == Clef.TREBLE,
                                onClick = { onSelectClef(if (selectedClef == Clef.TREBLE) null else Clef.TREBLE) },
                                label = { Text("Sol") },
                                modifier = Modifier.testTag("filter_clef_treble")
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedClef == Clef.BASS,
                                onClick = { onSelectClef(if (selectedClef == Clef.BASS) null else Clef.BASS) },
                                label = { Text("Fa 4.ª") },
                                modifier = Modifier.testTag("filter_clef_bass")
                            )
                        }
                        item {
                            FilterChip(
                                selected = favoritesOnly,
                                onClick = onToggleFavoritesOnly,
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (favoritesOnly) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(stringResource(R.string.filter_favorites_only)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                modifier = Modifier.testTag("filter_favorites_chip")
                            )
                        }
                        items(listOf(CompletionFilter.PENDING, CompletionFilter.COMPLETED)) { st ->
                            FilterChip(
                                selected = completionFilter == st,
                                onClick = {
                                    onSelectCompletionFilter(
                                        if (completionFilter == st) CompletionFilter.ALL else st
                                    )
                                },
                                label = { Text(st.labelEs) },
                                modifier = Modifier.testTag("filter_status_${st.name.lowercase()}")
                            )
                        }
                    }

                    // Época / estilo
                    Text(
                        text = stringResource(R.string.filter_period_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedPeriod == null,
                                onClick = { onSelectPeriod(null) },
                                label = { Text(stringResource(R.string.filter_all)) },
                                modifier = Modifier.testTag("filter_period_all")
                            )
                        }
                        items(Period.entries) { period ->
                            FilterChip(
                                selected = selectedPeriod == period,
                                onClick = { onSelectPeriod(if (selectedPeriod == period) null else period) },
                                label = { Text(period.labelEs) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiary
                                ),
                                modifier = Modifier.testTag("filter_period_${period.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseCatalogCard(
    exercise: Exercise,
    isSelected: Boolean,
    isFavorite: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    val openDesc = stringResource(R.string.cd_open_exercise, exercise.title)
    val clefContainerColor = if (exercise.clef == Clef.TREBLE) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val clefContentColor = if (exercise.clef == Clef.TREBLE) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = when {
                isSelected -> MaterialTheme.colorScheme.primary
                isCompleted -> SuccessForest.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 0.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.order}")
            .semantics { contentDescription = openDesc }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isCompleted) SuccessForest else MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = exercise.order.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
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

                // Quick Favorite & Completed icon buttons
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("fav_btn_${exercise.order}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = stringResource(R.string.cd_favorite_toggle),
                            tint = if (isFavorite) BurnishedBrass else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onToggleCompleted,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("done_btn_${exercise.order}")
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = stringResource(R.string.cd_completed_toggle),
                            tint = if (isCompleted) SuccessForest else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetadataPill(
                    text = exercise.meter.label,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    bold = true
                )
                MetadataPill(
                    text = exercise.clef.labelEs,
                    containerColor = clefContainerColor,
                    contentColor = clefContentColor,
                    bold = true
                )
                MetadataPill(
                    text = exercise.keySignature.labelEs,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MetadataPill(
                    text = stringResource(R.string.form_prefix, exercise.form),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MetadataPill(
                    text = stringResource(R.string.measures_count_format, exercise.measures.size),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = exercise.tonalityBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = exercise.rhythmicFeatures.take(2).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MetadataPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    bold: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun EmptyFilterCard(totalCount: Int, onResetFilters: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LibraryMusic,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = stringResource(R.string.empty_filter_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.empty_filter_hint, totalCount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onResetFilters,
                modifier = Modifier.testTag("empty_reset_filters_button")
            ) {
                Icon(Icons.Rounded.FilterAltOff, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_reset_filters))
            }
        }
    }
}
