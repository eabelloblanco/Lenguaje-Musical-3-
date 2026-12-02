package com.example.ui.score

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.music.Accidental
import com.example.music.NoteDuration
import com.example.music.NoteHeadStyle

/**
 * Vector engraving primitives for authentic conservatory sheet music rendering on Compose Canvas.
 * All proportions scale cleanly relative to [sp] (distance between two adjacent staff lines).
 */
fun DrawScope.drawTrebleClef(
    x: Float,
    bottomLineY: Float,
    sp: Float,
    color: Color
) {
    val gLineY = bottomLineY - sp // 2nd line = G4
    val topLineY = bottomLineY - 4f * sp

    val path = Path().apply {
        // Start from lower tail curl
        moveTo(x - sp * 0.25f, bottomLineY + sp * 1.15f)
        cubicTo(
            x + sp * 0.30f, bottomLineY + sp * 1.30f,
            x + sp * 0.35f, bottomLineY + sp * 0.65f,
            x + sp * 0.12f, bottomLineY - sp * 0.20f
        )
        // Main ascending spine to top loop
        lineTo(x - sp * 0.12f, topLineY - sp * 1.05f)
        cubicTo(
            x - sp * 0.18f, topLineY - sp * 1.55f,
            x + sp * 0.42f, topLineY - sp * 1.45f,
            x + sp * 0.42f, topLineY - sp * 0.65f
        )
        // Sweeping S-curve down around G line
        cubicTo(
            x + sp * 0.42f, topLineY + sp * 0.55f,
            x - sp * 0.68f, bottomLineY - sp * 1.75f,
            x - sp * 0.68f, bottomLineY - sp * 0.65f
        )
        // Bottom belly
        cubicTo(
            x - sp * 0.68f, bottomLineY + sp * 0.25f,
            x + sp * 0.66f, bottomLineY + sp * 0.22f,
            x + sp * 0.66f, gLineY - sp * 0.12f
        )
        // Inner spiral curling around 2nd line (G4)
        cubicTo(
            x + sp * 0.66f, gLineY - sp * 0.78f,
            x - sp * 0.22f, gLineY - sp * 0.78f,
            x - sp * 0.22f, gLineY - sp * 0.05f
        )
        cubicTo(
            x - sp * 0.22f, gLineY + sp * 0.38f,
            x + sp * 0.20f, gLineY + sp * 0.42f,
            x + sp * 0.24f, gLineY + sp * 0.05f
        )
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = sp * 0.20f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
    // Lower tail dot
    drawCircle(
        color = color,
        radius = sp * 0.20f,
        center = Offset(x - sp * 0.28f, bottomLineY + sp * 1.05f)
    )
}

fun DrawScope.drawBassClef(
    x: Float,
    bottomLineY: Float,
    sp: Float,
    color: Color
) {
    val fLineY = bottomLineY - 3f * sp // 4th line = F3
    val topLineY = bottomLineY - 4f * sp

    // Starting anchor dot on F3 line
    drawCircle(
        color = color,
        radius = sp * 0.30f,
        center = Offset(x - sp * 0.34f, fLineY)
    )

    val curve = Path().apply {
        moveTo(x - sp * 0.38f, fLineY)
        cubicTo(
            x - sp * 0.50f, topLineY - sp * 0.15f,
            x + sp * 0.56f, topLineY - sp * 0.15f,
            x + sp * 0.56f, bottomLineY - 2.3f * sp
        )
        cubicTo(
            x + sp * 0.56f, bottomLineY - 1.1f * sp,
            x + sp * 0.05f, bottomLineY - 0.45f * sp,
            x - sp * 0.55f, bottomLineY - 0.10f * sp
        )
    }
    drawPath(
        path = curve,
        color = color,
        style = Stroke(
            width = sp * 0.24f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )

    // Two canonical dots straddling the 4th line (F3)
    drawCircle(
        color = color,
        radius = sp * 0.18f,
        center = Offset(x + sp * 0.96f, fLineY - sp * 0.46f)
    )
    drawCircle(
        color = color,
        radius = sp * 0.18f,
        center = Offset(x + sp * 0.96f, fLineY + sp * 0.46f)
    )
}

fun DrawScope.drawAccidentalSymbol(
    accidental: Accidental,
    x: Float,
    y: Float,
    sp: Float,
    color: Color
) {
    val thin = sp * 0.12f
    val thick = sp * 0.22f
    when (accidental) {
        Accidental.SHARP -> {
            val dx = sp * 0.20f
            drawLine(color, Offset(x - dx, y - sp * 0.95f), Offset(x - dx, y + sp * 1.05f), strokeWidth = thin, cap = StrokeCap.Round)
            drawLine(color, Offset(x + dx, y - sp * 1.05f), Offset(x + dx, y + sp * 0.95f), strokeWidth = thin, cap = StrokeCap.Round)
            drawLine(color, Offset(x - sp * 0.42f, y - sp * 0.22f), Offset(x + sp * 0.42f, y - sp * 0.44f), strokeWidth = thick, cap = StrokeCap.Butt)
            drawLine(color, Offset(x - sp * 0.42f, y + sp * 0.44f), Offset(x + sp * 0.42f, y + sp * 0.22f), strokeWidth = thick, cap = StrokeCap.Butt)
        }

        Accidental.FLAT -> {
            val stemX = x - sp * 0.22f
            drawLine(color, Offset(stemX, y - sp * 1.45f), Offset(stemX, y + sp * 0.45f), strokeWidth = sp * 0.14f, cap = StrokeCap.Round)
            val belly = Path().apply {
                moveTo(stemX, y - sp * 0.08f)
                cubicTo(
                    stemX + sp * 0.65f, y - sp * 0.55f,
                    stemX + sp * 0.65f, y + sp * 0.22f,
                    stemX, y + sp * 0.48f
                )
            }
            drawPath(belly, color, style = Stroke(width = sp * 0.17f, cap = StrokeCap.Round))
        }

        Accidental.NATURAL -> {
            val dx = sp * 0.20f
            drawLine(color, Offset(x - dx, y - sp * 1.15f), Offset(x - dx, y + sp * 0.45f), strokeWidth = thin, cap = StrokeCap.Round)
            drawLine(color, Offset(x + dx, y - sp * 0.45f), Offset(x + dx, y + sp * 1.15f), strokeWidth = thin, cap = StrokeCap.Round)
            drawLine(color, Offset(x - dx, y - sp * 0.24f), Offset(x + dx, y - sp * 0.44f), strokeWidth = thick)
            drawLine(color, Offset(x - dx, y + sp * 0.44f), Offset(x + dx, y + sp * 0.24f), strokeWidth = thick)
        }
    }
}

fun DrawScope.drawNoteHead(
    style: NoteHeadStyle,
    cx: Float,
    cy: Float,
    sp: Float,
    color: Color,
    isHighlighted: Boolean = false
) {
    val rx = sp * 0.64f
    val ry = sp * 0.47f

    if (isHighlighted) {
        drawCircle(
            color = color.copy(alpha = 0.20f),
            radius = sp * 1.18f,
            center = Offset(cx, cy)
        )
    }

    rotate(degrees = -22f, pivot = Offset(cx, cy)) {
        val rect = Rect(cx - rx, cy - ry, cx + rx, cy + ry)
        when (style) {
            NoteHeadStyle.FILLED -> {
                drawOval(
                    color = color,
                    topLeft = rect.topLeft,
                    size = Size(rect.width, rect.height)
                )
            }
            NoteHeadStyle.HALF -> {
                drawOval(
                    color = color,
                    topLeft = rect.topLeft,
                    size = Size(rect.width, rect.height),
                    style = Stroke(width = sp * 0.20f)
                )
            }
            NoteHeadStyle.WHOLE -> {
                val wideRx = sp * 0.74f
                drawOval(
                    color = color,
                    topLeft = Offset(cx - wideRx, cy - ry),
                    size = Size(wideRx * 2f, ry * 2f),
                    style = Stroke(width = sp * 0.23f)
                )
            }
        }
    }
}

fun DrawScope.drawRestSymbol(
    duration: NoteDuration,
    x: Float,
    bottomLineY: Float,
    sp: Float,
    color: Color
) {
    val line4Y = bottomLineY - 3f * sp
    val line3Y = bottomLineY - 2f * sp

    when (duration) {
        NoteDuration.WHOLE -> {
            drawRect(
                color = color,
                topLeft = Offset(x - sp * 0.55f, line4Y),
                size = Size(sp * 1.1f, sp * 0.48f)
            )
        }
        NoteDuration.HALF, NoteDuration.DOTTED_HALF -> {
            drawRect(
                color = color,
                topLeft = Offset(x - sp * 0.55f, line3Y - sp * 0.48f),
                size = Size(sp * 1.1f, sp * 0.48f)
            )
        }
        NoteDuration.QUARTER, NoteDuration.DOTTED_QUARTER -> {
            val path = Path().apply {
                moveTo(x - sp * 0.20f, line4Y - sp * 0.35f)
                lineTo(x + sp * 0.30f, line4Y + sp * 0.35f)
                lineTo(x - sp * 0.24f, line3Y + sp * 0.10f)
                lineTo(x + sp * 0.28f, line3Y + sp * 0.72f)
                cubicTo(
                    x - sp * 0.32f, line3Y + sp * 0.58f,
                    x - sp * 0.35f, line3Y + sp * 1.18f,
                    x + sp * 0.14f, line3Y + sp * 1.38f
                )
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = sp * 0.22f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        NoteDuration.EIGHTH, NoteDuration.DOTTED_EIGHTH, NoteDuration.TRIPLET_EIGHTH, NoteDuration.DUPLET_EIGHTH -> {
            drawCircle(color = color, radius = sp * 0.22f, center = Offset(x - sp * 0.18f, line3Y - sp * 0.18f))
            val path = Path().apply {
                moveTo(x - sp * 0.12f, line3Y - sp * 0.12f)
                quadraticTo(x + sp * 0.22f, line3Y + sp * 0.08f, x + sp * 0.34f, line3Y - sp * 0.25f)
                lineTo(x - sp * 0.18f, line3Y + sp * 1.15f)
            }
            drawPath(path, color, style = Stroke(width = sp * 0.16f, cap = StrokeCap.Round))
        }
        NoteDuration.SIXTEENTH -> {
            drawCircle(color = color, radius = sp * 0.20f, center = Offset(x - sp * 0.14f, line3Y - sp * 0.35f))
            drawCircle(color = color, radius = sp * 0.20f, center = Offset(x - sp * 0.28f, line3Y + sp * 0.25f))
            val path = Path().apply {
                moveTo(x + sp * 0.34f, line3Y - sp * 0.42f)
                lineTo(x - sp * 0.22f, line3Y + sp * 1.30f)
            }
            drawPath(path, color, style = Stroke(width = sp * 0.16f, cap = StrokeCap.Round))
        }
    }

    if (duration.dots > 0) {
        drawCircle(
            color = color,
            radius = sp * 0.16f,
            center = Offset(x + sp * 0.72f, line3Y - sp * 0.42f)
        )
    }
}

fun DrawScope.drawFlag(
    stemTipX: Float,
    stemTipY: Float,
    stemUp: Boolean,
    beamCount: Int,
    sp: Float,
    color: Color
) {
    val dir = if (stemUp) 1f else -1f
    for (b in 0 until beamCount) {
        val yStart = stemTipY + dir * (b * sp * 0.62f)
        val flag = Path().apply {
            moveTo(stemTipX, yStart)
            cubicTo(
                stemTipX + sp * 0.95f, yStart + dir * sp * 0.45f,
                stemTipX + sp * 0.92f, yStart + dir * sp * 1.35f,
                stemTipX + sp * 0.25f, yStart + dir * sp * 1.85f
            )
        }
        drawPath(
            path = flag,
            color = color,
            style = Stroke(width = sp * 0.20f, cap = StrokeCap.Round)
        )
    }
}

fun DrawScope.drawTieArc(
    x1: Float,
    x2: Float,
    y: Float,
    curveUp: Boolean,
    sp: Float,
    color: Color
) {
    val dir = if (curveUp) -1f else 1f
    val midX = (x1 + x2) / 2f
    val arcHeight = (sp * 0.95f).coerceAtMost((x2 - x1) * 0.32f + sp * 0.4f)
    val path = Path().apply {
        moveTo(x1, y)
        quadraticTo(midX, y + dir * arcHeight, x2, y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = sp * 0.14f, cap = StrokeCap.Round)
    )
}
