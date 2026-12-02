package com.example.ui.score

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.music.Accidental
import com.example.music.Clef
import com.example.music.Exercise
import com.example.music.Measure
import com.example.music.MusicEvent
import com.example.music.NoteHeadStyle
import com.example.music.TupletKind
import com.example.music.TupletPos
import com.example.ui.theme.ActiveMeasureHighlight
import com.example.ui.theme.ActiveNoteHighlight
import com.example.ui.theme.HarmonyAnnotationColor
import com.example.ui.theme.NoteNameAnnotationColor
import com.example.ui.theme.PlayheadCursorColor
import com.example.ui.theme.RehearsalBoxFill
import com.example.ui.theme.RehearsalBoxStroke
import com.example.ui.theme.StaffInk
import com.example.ui.theme.StaffLineColor

private data class PositionedEvent(
    val eventIndex: Int,
    val event: MusicEvent,
    val startTick: Int,
    val x: Float,
    val y: Float,
    val staffStep: Int
)

/**
 * Renders one horizontal engraved musical system (2 to 4 measures) with clefs, key/time signatures,
 * beamed groups, tuplets, ties, rehearsal section boxes, Roman numerals, Spanish note names,
 * live playback playhead/note highlighting, and tap-to-jump measure selection.
 */
@Composable
fun ScoreSystemCanvas(
    exercise: Exercise,
    measures: List<Measure>,
    firstMeasureGlobalIndex: Int,
    isFirstSystem: Boolean,
    isLastSystem: Boolean,
    activeMeasureIndex: Int,
    activeEventIndex: Int,
    activeMeasureProgress: Float,
    showHarmony: Boolean,
    showNoteNames: Boolean,
    onMeasureTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val systemHeightDp = remember(showHarmony, showNoteNames) {
        var base = 148
        if (showHarmony) base += 22
        if (showNoteNames) base += 20
        base.dp
    }

    val measureStartLabel = measures.firstOrNull()?.number ?: 1
    val measureEndLabel = measures.lastOrNull()?.number ?: measureStartLabel

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(systemHeightDp)
            .semantics {
                contentDescription = "Sistema musical de compases $measureStartLabel a $measureEndLabel"
            }
            .pointerInput(measures, firstMeasureGlobalIndex, isFirstSystem) {
                detectTapGestures { tapOffset ->
                    val sp = 9.5f * density
                    val headerWidth = computeHeaderWidth(exercise, isFirstSystem, sp)
                    val leftMargin = 10f * density
                    val rightMargin = 10f * density
                    val contentStart = leftMargin + headerWidth
                    val contentWidth = (size.width - contentStart - rightMargin).coerceAtLeast(1f)
                    if (tapOffset.x >= contentStart && measures.isNotEmpty()) {
                        val rel = ((tapOffset.x - contentStart) / contentWidth).coerceIn(0f, 0.999f)
                        val localIdx = (rel * measures.size).toInt().coerceIn(0, measures.lastIndex)
                        onMeasureTap(firstMeasureGlobalIndex + localIdx)
                    } else if (measures.isNotEmpty()) {
                        onMeasureTap(firstMeasureGlobalIndex)
                    }
                }
            }
    ) {
        val sp = 9.5f * density // Staff line spacing (~9.5dp)
        val leftMargin = 10f * density
        val rightMargin = 10f * density
        val topPadding = if (showNoteNames) 56f * density else 44f * density
        val topLineY = topPadding
        val bottomLineY = topLineY + 4f * sp
        val rightEdgeX = size.width - rightMargin

        // 1. Draw the 5 staff lines across full system width
        for (line in 0..4) {
            val y = topLineY + line * sp
            drawLine(
                color = StaffLineColor,
                start = Offset(leftMargin, y),
                end = Offset(rightEdgeX, y),
                strokeWidth = 1.05f * density
            )
        }
        // Left initial barline
        drawLine(
            color = StaffInk,
            start = Offset(leftMargin, topLineY),
            end = Offset(leftMargin, bottomLineY),
            strokeWidth = 1.4f * density
        )

        // 2. Draw Clef, Key Signature, and (on first system) Time Signature
        var cursorX = leftMargin + sp * 1.45f
        when (exercise.clef) {
            Clef.TREBLE -> drawTrebleClef(cursorX, bottomLineY, sp, StaffInk)
            Clef.BASS -> drawBassClef(cursorX, bottomLineY, sp, StaffInk)
        }
        cursorX += sp * 1.85f

        val keySteps = exercise.keySignature.keySignatureStaffSteps(exercise.clef)
        val keyAcc = if (exercise.keySignature.accidentalsCount > 0) Accidental.SHARP else Accidental.FLAT
        keySteps.forEach { step ->
            val ay = bottomLineY - step * (sp * 0.5f)
            drawAccidentalSymbol(keyAcc, cursorX, ay, sp, StaffInk)
            cursorX += sp * 0.95f
        }
        if (keySteps.isNotEmpty()) cursorX += sp * 0.35f

        if (isFirstSystem) {
            drawTimeSignature(
                numerator = exercise.meter.numerator.toString(),
                denominator = exercise.meter.denominator.toString(),
                centerX = cursorX + sp * 0.65f,
                topLineY = topLineY,
                sp = sp
            )
            cursorX += sp * 1.85f
        } else {
            cursorX += sp * 0.45f
        }

        // Measure number subtly above top-left of system
        drawTextNative(
            text = "${measures.first().number}",
            x = leftMargin + 2f * density,
            y = topLineY - sp * 1.55f,
            sizePx = sp * 1.05f,
            color = StaffLineColor.copy(alpha = 0.72f),
            bold = false,
            serif = false,
            alignCenter = false
        )

        // 3. Layout measures evenly across remaining horizontal space
        val contentStartX = cursorX
        val totalContentWidth = (rightEdgeX - contentStartX).coerceAtLeast(40f)
        val measureWidth = totalContentWidth / measures.size.coerceAtLeast(1)

        var prevMeasureLastNote: PositionedEvent? = null

        measures.forEachIndexed { localIdx, measure ->
            val globalIdx = firstMeasureGlobalIndex + localIdx
            val mLeft = contentStartX + localIdx * measureWidth
            val mRight = mLeft + measureWidth
            val isMeasureActive = globalIdx == activeMeasureIndex

            // Active measure warm gold wash + playhead bar
            if (isMeasureActive) {
                drawRoundRect(
                    color = ActiveMeasureHighlight,
                    topLeft = Offset(mLeft, topLineY - sp * 1.25f),
                    size = Size(measureWidth, 4f * sp + sp * 2.5f),
                    cornerRadius = CornerRadius(6f * density, 6f * density)
                )
                val playheadX = mLeft + sp * 0.6f + activeMeasureProgress * (measureWidth - sp * 1.2f)
                drawLine(
                    color = PlayheadCursorColor,
                    start = Offset(playheadX, topLineY - sp * 1.4f),
                    end = Offset(playheadX, bottomLineY + sp * 1.4f),
                    strokeWidth = 2.2f * density,
                    cap = StrokeCap.Round
                )
            }

            // Double barline before a new formal section (inside system)
            if (measure.doubleBarBefore && localIdx > 0) {
                drawLine(
                    color = StaffInk,
                    start = Offset(mLeft - sp * 0.36f, topLineY),
                    end = Offset(mLeft - sp * 0.36f, bottomLineY),
                    strokeWidth = 1.2f * density
                )
                drawLine(
                    color = StaffInk,
                    start = Offset(mLeft, topLineY),
                    end = Offset(mLeft, bottomLineY),
                    strokeWidth = 1.2f * density
                )
            }

            // Rehearsal section box (A, A', B, C, Coda)
            measure.sectionLabel?.let { label ->
                drawRehearsalBox(
                    label = label,
                    x = mLeft + sp * 0.25f,
                    y = topLineY - sp * 3.15f,
                    sp = sp
                )
            }

            // Compute proportional-plus-minimum horizontal positions for notes/rests in this measure
            val innerLeft = mLeft + sp * 1.05f
            val innerRight = mRight - sp * 0.85f
            val innerWidth = (innerRight - innerLeft).coerceAtLeast(10f)
            val positioned = layoutEventsInMeasure(
                measure = measure,
                clef = exercise.clef,
                innerLeft = innerLeft,
                innerWidth = innerWidth,
                bottomLineY = bottomLineY,
                sp = sp
            )

            // Draw incoming tie from previous measure across barline if applicable
            val firstPos = positioned.firstOrNull()
            if (firstPos != null && firstPos.event.tieFromPrev && !firstPos.event.isRest) {
                if (prevMeasureLastNote != null && prevMeasureLastNote!!.event.tieToNext) {
                    val prev = prevMeasureLastNote!!
                    val curveUp = prev.staffStep >= 4
                    val tieY = prev.y + if (curveUp) -sp * 0.52f else sp * 0.52f
                    drawTieArc(prev.x + sp * 0.45f, firstPos.x - sp * 0.45f, tieY, curveUp, sp, StaffInk)
                } else {
                    // Tied from previous system's end
                    val curveUp = firstPos.staffStep >= 4
                    val tieY = firstPos.y + if (curveUp) -sp * 0.52f else sp * 0.52f
                    drawTieArc(mLeft - sp * 0.3f, firstPos.x - sp * 0.45f, tieY, curveUp, sp, StaffInk)
                }
            }

            // Draw noteheads, ledger lines, accidentals, dots, rests, and intra-measure ties
            drawMeasureNotation(
                exercise = exercise,
                measure = measure,
                positioned = positioned,
                isMeasureActive = isMeasureActive,
                activeEventIndex = activeEventIndex,
                topLineY = topLineY,
                bottomLineY = bottomLineY,
                sp = sp,
                showNoteNames = showNoteNames
            )

            // Draw Roman numeral harmonic analysis below the staff
            if (showHarmony) {
                val harmonyY = bottomLineY + sp * 3.35f
                measure.chords.forEach { chord ->
                    val frac = chord.startTick.toFloat() / exercise.meter.measureTicks.toFloat()
                    val cx = innerLeft + frac * innerWidth
                    drawTextNative(
                        text = chord.roman,
                        x = cx,
                        y = harmonyY,
                        sizePx = sp * 1.32f,
                        color = HarmonyAnnotationColor,
                        bold = true,
                        serif = true,
                        alignCenter = false
                    )
                }
            }

            // Right barline (regular, section double bar at end of system, or final thick-thin bar)
            val isVeryLastMeasure = isLastSystem && localIdx == measures.lastIndex
            val nextMeasureIsDoubleBar = (localIdx == measures.lastIndex) &&
                (globalIdx + 1 < exercise.measures.size) &&
                exercise.measures[globalIdx + 1].doubleBarBefore

            when {
                isVeryLastMeasure -> {
                    drawLine(
                        color = StaffInk,
                        start = Offset(mRight - sp * 0.52f, topLineY),
                        end = Offset(mRight - sp * 0.52f, bottomLineY),
                        strokeWidth = 1.25f * density
                    )
                    drawLine(
                        color = StaffInk,
                        start = Offset(mRight - sp * 0.14f, topLineY),
                        end = Offset(mRight - sp * 0.14f, bottomLineY),
                        strokeWidth = 3.4f * density
                    )
                }
                nextMeasureIsDoubleBar -> {
                    drawLine(
                        color = StaffInk,
                        start = Offset(mRight - sp * 0.38f, topLineY),
                        end = Offset(mRight - sp * 0.38f, bottomLineY),
                        strokeWidth = 1.25f * density
                    )
                    drawLine(
                        color = StaffInk,
                        start = Offset(mRight, topLineY),
                        end = Offset(mRight, bottomLineY),
                        strokeWidth = 1.25f * density
                    )
                }
                else -> {
                    drawLine(
                        color = StaffInk,
                        start = Offset(mRight, topLineY),
                        end = Offset(mRight, bottomLineY),
                        strokeWidth = 1.2f * density
                    )
                }
            }

            prevMeasureLastNote = positioned.lastOrNull()
        }
    }
}

private fun computeHeaderWidth(exercise: Exercise, isFirstSystem: Boolean, sp: Float): Float {
    var w = sp * 1.45f + sp * 1.85f
    val accCount = kotlin.math.abs(exercise.keySignature.accidentalsCount)
    if (accCount > 0) {
        w += accCount * sp * 0.95f + sp * 0.35f
    }
    w += if (isFirstSystem) sp * 1.85f else sp * 0.45f
    return w
}

private fun layoutEventsInMeasure(
    measure: Measure,
    clef: Clef,
    innerLeft: Float,
    innerWidth: Float,
    bottomLineY: Float,
    sp: Float
): List<PositionedEvent> {
    // Combine musical tick proportion with visual minimum weight so 16th notes never collide
    val weights = measure.events.map { e ->
        0.52f * e.duration.ticks.toFloat() + 0.48f * 16f
    }
    val totalWeight = weights.sum().coerceAtLeast(1f)
    var accWeight = 0f
    var accTick = 0

    return measure.events.mapIndexed { idx, event ->
        val x = innerLeft + (accWeight / totalWeight) * innerWidth
        val step = event.pitch?.staffStepsFromBottom(clef) ?: 4
        val y = bottomLineY - step * (sp * 0.5f)
        accWeight += weights[idx]
        val item = PositionedEvent(idx, event, accTick, x, y, step)
        accTick += event.duration.ticks
        item
    }
}

private fun DrawScope.drawMeasureNotation(
    exercise: Exercise,
    measure: Measure,
    positioned: List<PositionedEvent>,
    isMeasureActive: Boolean,
    activeEventIndex: Int,
    topLineY: Float,
    bottomLineY: Float,
    sp: Float,
    showNoteNames: Boolean
) {
    // Identify beam groups within the same beat (simple: 24 ticks, compound: 36 ticks)
    val beatTicks = exercise.meter.beatTicks
    val beamGroups = mutableListOf<List<PositionedEvent>>()
    val beamedIndices = mutableSetOf<Int>()

    var idx = 0
    while (idx < positioned.size) {
        val cur = positioned[idx]
        if (!cur.event.isRest && cur.event.duration.beams >= 1) {
            val beatNum = cur.startTick / beatTicks
            val group = mutableListOf(cur)
            var nextIdx = idx + 1
            while (nextIdx < positioned.size) {
                val cand = positioned[nextIdx]
                val candBeat = cand.startTick / beatTicks
                if (!cand.event.isRest && cand.event.duration.beams >= 1 && candBeat == beatNum) {
                    group.add(cand)
                    nextIdx++
                } else {
                    break
                }
            }
            if (group.size >= 2) {
                beamGroups.add(group)
                group.forEach { beamedIndices.add(it.eventIndex) }
            }
            idx = nextIdx
        } else {
            idx++
        }
    }

    // Draw noteheads, rests, ledger lines, accidentals, dots, un-beamed stems/flags, note names
    positioned.forEachIndexed { i, pos ->
        val ev = pos.event
        val isActive = isMeasureActive && pos.eventIndex == activeEventIndex
        val inkColor = if (isActive) ActiveNoteHighlight else StaffInk

        if (ev.isRest) {
            drawRestSymbol(ev.duration, pos.x, bottomLineY, sp, inkColor)
            return@forEachIndexed
        }

        // Ledger lines above or below staff
        if (pos.staffStep <= -2) {
            var s = -2
            while (s >= pos.staffStep) {
                val ly = bottomLineY - s * (sp * 0.5f)
                drawLine(StaffInk, Offset(pos.x - sp * 0.92f, ly), Offset(pos.x + sp * 0.92f, ly), strokeWidth = 1.15f * density)
                s -= 2
            }
        } else if (pos.staffStep >= 10) {
            var s = 10
            while (s <= pos.staffStep) {
                val ly = bottomLineY - s * (sp * 0.5f)
                drawLine(StaffInk, Offset(pos.x - sp * 0.92f, ly), Offset(pos.x + sp * 0.92f, ly), strokeWidth = 1.15f * density)
                s += 2
            }
        }

        // Written accidental
        ev.displayAccidental?.let { acc ->
            drawAccidentalSymbol(acc, pos.x - sp * 1.15f, pos.y, sp, inkColor)
        }

        // Notehead
        drawNoteHead(ev.duration.headStyle, pos.x, pos.y, sp, inkColor, isHighlighted = isActive)

        // Augmentation dot
        if (ev.duration.dots > 0) {
            val dotY = if (pos.staffStep % 2 == 0) pos.y - sp * 0.35f else pos.y
            drawCircle(
                color = inkColor,
                radius = sp * 0.17f,
                center = Offset(pos.x + sp * 0.92f, dotY)
            )
        }

        // Stem & flag for notes NOT inside a beam group
        if (ev.duration.headStyle != NoteHeadStyle.WHOLE && pos.eventIndex !in beamedIndices) {
            val stemUp = pos.staffStep < 4
            val stemX = pos.x + if (stemUp) sp * 0.58f else -sp * 0.58f
            val stemLen = sp * 3.15f
            val stemEndY = pos.y + if (stemUp) -stemLen else stemLen
            drawLine(
                color = inkColor,
                start = Offset(stemX, pos.y),
                end = Offset(stemX, stemEndY),
                strokeWidth = 1.35f * density,
                cap = StrokeCap.Round
            )
            if (ev.duration.beams >= 1) {
                drawFlag(stemX, stemEndY, stemUp, ev.duration.beams, sp, inkColor)
            }
        }

        // Intra-measure tie to next note
        if (ev.tieToNext && i + 1 < positioned.size) {
            val next = positioned[i + 1]
            if (!next.event.isRest) {
                val curveUp = pos.staffStep >= 4
                val tieY = pos.y + if (curveUp) -sp * 0.52f else sp * 0.52f
                drawTieArc(pos.x + sp * 0.45f, next.x - sp * 0.45f, tieY, curveUp, sp, StaffInk)
            }
        }

        // Optional Spanish note names (Do, Re, Mi...)
        if (showNoteNames && ev.pitch != null) {
            val labelY = topLineY - sp * 1.42f
            drawTextNative(
                text = ev.pitch.solfegeNameEs(),
                x = pos.x,
                y = labelY,
                sizePx = sp * 1.02f,
                color = if (isActive) ActiveNoteHighlight else NoteNameAnnotationColor,
                bold = isActive,
                serif = false,
                alignCenter = true
            )
        }
    }

    // Draw beamed groups (stems + primary beam + secondary 16th beams)
    beamGroups.forEach { group ->
        val avgStep = group.map { it.staffStep }.average()
        val stemUp = avgStep < 4.0
        val dir = if (stemUp) -1f else 1f
        val extremeY = if (stemUp) group.minOf { it.y } else group.maxOf { it.y }
        val beamY = extremeY + dir * (sp * 3.1f)
        val stemOffsetX = if (stemUp) sp * 0.58f else -sp * 0.58f

        val stemXs = group.map { it.x + stemOffsetX }
        group.forEachIndexed { idxInGroup, item ->
            val isActive = isMeasureActive && item.eventIndex == activeEventIndex
            drawLine(
                color = if (isActive) ActiveNoteHighlight else StaffInk,
                start = Offset(stemXs[idxInGroup], item.y),
                end = Offset(stemXs[idxInGroup], beamY),
                strokeWidth = 1.35f * density,
                cap = StrokeCap.Butt
            )
        }

        // Primary 8th-note beam spanning full group
        val beamThickness = sp * 0.40f
        drawLine(
            color = StaffInk,
            start = Offset(stemXs.first() - 0.6f * density, beamY),
            end = Offset(stemXs.last() + 0.6f * density, beamY),
            strokeWidth = beamThickness,
            cap = StrokeCap.Butt
        )

        // Secondary 16th-note beams or partial beamlets
        val secondBeamY = beamY - dir * (sp * 0.62f)
        var k = 0
        while (k < group.size) {
            if (group[k].event.duration.beams >= 2) {
                var endK = k
                while (endK + 1 < group.size && group[endK + 1].event.duration.beams >= 2) {
                    endK++
                }
                if (endK > k) {
                    drawLine(
                        color = StaffInk,
                        start = Offset(stemXs[k], secondBeamY),
                        end = Offset(stemXs[endK], secondBeamY),
                        strokeWidth = beamThickness * 0.88f
                    )
                } else {
                    // Single 16th note (e.g., dotted-8th + 16th): draw crisp short inward beamlet
                    val stubLen = sp * 0.85f
                    val xStart = stemXs[k]
                    val xEnd = if (k == 0) xStart + stubLen else xStart - stubLen
                    drawLine(
                        color = StaffInk,
                        start = Offset(xStart, secondBeamY),
                        end = Offset(xEnd, secondBeamY),
                        strokeWidth = beamThickness * 0.88f
                    )
                }
                k = endK + 1
            } else {
                k++
            }
        }
    }

    // Draw tuplet brackets ("3" for triplets, "2" for duplets)
    var tIdx = 0
    while (tIdx < positioned.size) {
        val start = positioned[tIdx]
        if (start.event.tupletPos == TupletPos.START && start.event.duration.tupletKind != TupletKind.NONE) {
            var endIdx = tIdx
            while (endIdx + 1 < positioned.size && positioned[endIdx].event.tupletPos != TupletPos.END) {
                endIdx++
            }
            val end = positioned[endIdx]
            val kind = start.event.duration.tupletKind
            val topY = minOf(topLineY - sp * 0.55f, positioned.subList(tIdx, endIdx + 1).minOf { it.y } - sp * 1.4f)
            val leftX = start.x - sp * 0.4f
            val rightX = end.x + sp * 0.4f
            val midX = (leftX + rightX) / 2f

            // Bracket arms with gap for numeral
            val gap = sp * 0.68f
            drawLine(StaffInk, Offset(leftX, topY + sp * 0.35f), Offset(leftX, topY), strokeWidth = 1.15f * density)
            drawLine(StaffInk, Offset(leftX, topY), Offset(midX - gap, topY), strokeWidth = 1.15f * density)
            drawLine(StaffInk, Offset(midX + gap, topY), Offset(rightX, topY), strokeWidth = 1.15f * density)
            drawLine(StaffInk, Offset(rightX, topY), Offset(rightX, topY + sp * 0.35f), strokeWidth = 1.15f * density)

            drawTextNative(
                text = kind.numeral,
                x = midX,
                y = topY + sp * 0.38f,
                sizePx = sp * 1.18f,
                color = StaffInk,
                bold = true,
                serif = true,
                alignCenter = true
            )
            tIdx = endIdx + 1
        } else {
            tIdx++
        }
    }
}

private fun DrawScope.drawTimeSignature(
    numerator: String,
    denominator: String,
    centerX: Float,
    topLineY: Float,
    sp: Float
) {
    val fontSize = sp * 2.35f
    drawTextNative(
        text = numerator,
        x = centerX,
        y = topLineY + sp * 1.82f,
        sizePx = fontSize,
        color = StaffInk,
        bold = true,
        serif = true,
        alignCenter = true
    )
    drawTextNative(
        text = denominator,
        x = centerX,
        y = topLineY + sp * 3.82f,
        sizePx = fontSize,
        color = StaffInk,
        bold = true,
        serif = true,
        alignCenter = true
    )
}

private fun DrawScope.drawRehearsalBox(
    label: String,
    x: Float,
    y: Float,
    sp: Float
) {
    val boxHeight = sp * 1.75f
    val boxWidth = (label.length * sp * 0.85f + sp * 1.15f).coerceAtLeast(sp * 1.85f)
    drawRoundRect(
        color = RehearsalBoxFill,
        topLeft = Offset(x, y),
        size = Size(boxWidth, boxHeight),
        cornerRadius = CornerRadius(4f * density, 4f * density)
    )
    drawRoundRect(
        color = RehearsalBoxStroke,
        topLeft = Offset(x, y),
        size = Size(boxWidth, boxHeight),
        cornerRadius = CornerRadius(4f * density, 4f * density),
        style = Stroke(width = 1.25f * density)
    )
    drawTextNative(
        text = label,
        x = x + boxWidth / 2f,
        y = y + boxHeight * 0.76f,
        sizePx = sp * 1.18f,
        color = RehearsalBoxStroke,
        bold = true,
        serif = true,
        alignCenter = true
    )
}

private fun DrawScope.drawTextNative(
    text: String,
    x: Float,
    y: Float,
    sizePx: Float,
    color: Color,
    bold: Boolean,
    serif: Boolean,
    alignCenter: Boolean
) {
    val paint = Paint().apply {
        isAntiAlias = true
        textSize = sizePx
        this.color = color.toArgb()
        textAlign = if (alignCenter) Paint.Align.CENTER else Paint.Align.LEFT
        typeface = Typeface.create(
            if (serif) Typeface.SERIF else Typeface.SANS_SERIF,
            if (bold) Typeface.BOLD else Typeface.NORMAL
        )
    }
    drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
}
