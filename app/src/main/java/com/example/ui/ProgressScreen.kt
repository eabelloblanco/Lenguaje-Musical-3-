package com.example.ui

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.music.Meter
import com.example.ui.theme.BurnishedBrass
import com.example.ui.theme.BurnishedBrassBright
import com.example.ui.theme.CastilianBurgundy
import com.example.ui.theme.CastilianBurgundyDeep
import com.example.ui.theme.ConservatoryNavy
import com.example.ui.theme.SuccessForest
import java.util.Locale

@Composable
fun ProgressScreen(
    state: SolfeoUiState,
    customLogoBitmap: Bitmap?,
    dailySeriesProvider: (Int) -> List<Pair<String, Int>>,
    onPickCustomLogo: () -> Unit,
    onResetCustomLogo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var chartDays by rememberSaveable { mutableIntStateOf(7) }
    val totalExercises = state.allExercises.size
    val completedCount = state.progress.completedIds.size
    val favoritesCount = state.progress.favoriteIds.size
    val overallFraction = if (totalExercises > 0) completedCount.toFloat() / totalExercises else 0f
    val dailySeries = remember(chartDays, state.progress.dailyActivity) {
        dailySeriesProvider(chartDays)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Institutional Summary Card
        item(key = "progress_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(Brush.linearGradient(listOf(CastilianBurgundyDeep, ConservatoryNavy)))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ConservatoryLogoBadge(
                            customLogoBitmap = customLogoBitmap,
                            logoVersion = state.progress.customLogoVersion,
                            size = 54.dp,
                            showEditOverlay = true,
                            onClickUpload = onPickCustomLogo
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CPM PALENCIA · 3.º EE",
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedBrassBright
                            )
                            Text(
                                text = stringResource(R.string.progress_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFFFFBF4)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "$completedCount / $totalExercises completados",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFFFFFBF4)
                        )
                        Text(
                            text = "${(overallFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = BurnishedBrassBright,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { overallFraction },
                        color = BurnishedBrassBright,
                        trackColor = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiChip(
                            icon = Icons.Rounded.Star,
                            label = "Favoritos",
                            value = "$favoritesCount",
                            modifier = Modifier.weight(1f)
                        )
                        KpiChip(
                            icon = Icons.Rounded.CheckCircle,
                            label = "Exámenes",
                            value = "${state.progress.examsCompleted}",
                            modifier = Modifier.weight(1f)
                        )
                        KpiChip(
                            icon = Icons.Rounded.EmojiEvents,
                            label = "Mejor nota",
                            value = state.progress.bestExamScoreOutOfTen?.let {
                                String.format(Locale.getDefault(), "%.1f", it)
                            } ?: "—",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Daily Progress Bar Chart (7 days / 30 days)
        item(key = "daily_chart") {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.progress_daily_chart),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = chartDays == 7,
                                onClick = { chartDays = 7 },
                                label = { Text("7 días") },
                                modifier = Modifier.testTag("chart_7d_chip")
                            )
                            FilterChip(
                                selected = chartDays == 30,
                                onClick = { chartDays = 30 },
                                label = { Text("30 días") },
                                modifier = Modifier.testTag("chart_30d_chip")
                            )
                        }
                    }

                    val totalPeriod = dailySeries.sumOf { it.second }
                    Text(
                        text = if (totalPeriod == 0) {
                            "Aún no hay actividad registrada en los últimos $chartDays días. Completa un ejercicio o examen para ver tu evolución."
                        } else {
                            "$totalPeriod ejercicios o exámenes completados en los últimos $chartDays días."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    DailyActivityBarChart(
                        series = dailySeries,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                    )
                }
            }
        }

        // Breakdown by Meter (all 6 meters: 2/4, 3/4, 4/4, 6/8, 9/8, 12/8)
        item(key = "meter_breakdown") {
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
                        text = stringResource(R.string.progress_by_meter),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Meter.entries.forEach { meter ->
                        val meterList = state.allExercises.filter { it.meter == meter }
                        val doneInMeter = meterList.count { it.id in state.progress.completedIds }
                        val frac = if (meterList.isNotEmpty()) doneInMeter.toFloat() / meterList.size else 0f

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Compás ${meter.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$doneInMeter / ${meterList.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (doneInMeter == meterList.size && meterList.isNotEmpty()) SuccessForest
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { frac },
                                color = if (meter.isCompound) ConservatoryNavy else CastilianBurgundy,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
        }

        // Corporate Logo Upload / Management Card
        item(key = "logo_settings") {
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
                        text = stringResource(R.string.progress_logo_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.progress_logo_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ConservatoryLogoBadge(
                            customLogoBitmap = customLogoBitmap,
                            logoVersion = state.progress.customLogoVersion,
                            size = 64.dp,
                            showEditOverlay = false,
                            onClickUpload = onPickCustomLogo
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onPickCustomLogo,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("upload_center_logo_button")
                            ) {
                                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_replace_logo))
                            }
                            if (state.progress.hasCustomLogo) {
                                OutlinedButton(
                                    onClick = onResetCustomLogo,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reset_center_logo_button")
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.action_reset_logo))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = Color.White.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = null, tint = BurnishedBrassBright, modifier = Modifier.size(16.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFFBF4)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE0D7C9)
            )
        }
    }
}

@Composable
private fun DailyActivityBarChart(
    series: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val barColor = CastilianBurgundy
    val todayBarColor = BurnishedBrass

    Canvas(modifier = modifier) {
        if (series.isEmpty()) return@Canvas

        val leftPad = 28f * density
        val rightPad = 8f * density
        val topPad = 14f * density
        val bottomPad = 24f * density
        val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

        val maxVal = (series.maxOfOrNull { it.second } ?: 0).coerceAtLeast(4)
        val labelPaint = Paint().apply {
            isAntiAlias = true
            textSize = 10f * density
            color = labelColor.toArgb()
            textAlign = Paint.Align.CENTER
        }
        val yPaint = Paint().apply {
            isAntiAlias = true
            textSize = 9.5f * density
            color = labelColor.toArgb()
            textAlign = Paint.Align.RIGHT
        }

        // Horizontal gridlines (0, mid, max)
        for (step in 0..2) {
            val frac = step / 2f
            val y = topPad + chartH * (1f - frac)
            drawLine(
                color = gridColor,
                start = Offset(leftPad, y),
                end = Offset(size.width - rightPad, y),
                strokeWidth = 1f * density
            )
            val v = (maxVal * frac).toInt()
            drawContext.canvas.nativeCanvas.drawText("$v", leftPad - 6f * density, y + 3.5f * density, yPaint)
        }

        val count = series.size
        val slotW = chartW / count
        val barW = (slotW * 0.62f).coerceIn(4f * density, 28f * density)
        val labelStep = if (count <= 7) 1 else 5

        series.forEachIndexed { idx, (dateLabel, value) ->
            val centerX = leftPad + slotW * idx + slotW / 2f
            val hFrac = value.toFloat() / maxVal.toFloat()
            val barH = (chartH * hFrac).coerceAtLeast(if (value > 0) 4f * density else 2f * density)
            val topY = topPad + chartH - barH

            val color = when {
                value == 0 -> gridColor.copy(alpha = 0.5f)
                idx == series.lastIndex -> todayBarColor
                else -> barColor
            }

            drawRoundRect(
                color = color,
                topLeft = Offset(centerX - barW / 2f, topY),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(4f * density, 4f * density)
            )

            if (value > 0 && count <= 7) {
                drawContext.canvas.nativeCanvas.drawText(
                    "$value",
                    centerX,
                    topY - 4f * density,
                    labelPaint
                )
            }

            if (idx % labelStep == 0 || idx == series.lastIndex) {
                drawContext.canvas.nativeCanvas.drawText(
                    dateLabel,
                    centerX,
                    size.height - 5f * density,
                    labelPaint
                )
            }
        }
    }
}
