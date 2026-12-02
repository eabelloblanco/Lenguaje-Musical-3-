package com.example.ui.score

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.music.Accidental
import com.example.music.Clef
import com.example.music.Exercise
import com.example.music.Measure
import com.example.music.NoteHeadStyle
import com.example.music.TupletKind
import com.example.music.TupletPos
import kotlin.math.abs

/**
 * Builds a clean, publication-ready black-and-white vector SVG/HTML sheet music page
 * formatted with @media print styles and launches Android's native PrintManager.
 */
object ScorePrintHelper {
    private var activeWebView: WebView? = null

    fun printExercise(
        context: Context,
        exercise: Exercise,
        showHarmony: Boolean,
        showNoteNames: Boolean,
        centerLogoDataUri: String? = null
    ) {
        val html = buildPrintableHtml(exercise, showHarmony, showNoteNames, centerLogoDataUri)
        val webView = WebView(context).apply {
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

                override fun onPageFinished(view: WebView?, url: String?) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                    val jobName = "Solfeo3EE_${exercise.order}_${exercise.title.take(20)}"
                    val adapter = createPrintDocumentAdapter(jobName)
                    printManager.print(
                        jobName,
                        adapter,
                        PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .build()
                    )
                }
            }
        }
        activeWebView = webView
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun buildPrintableHtml(
        exercise: Exercise,
        showHarmony: Boolean,
        showNoteNames: Boolean,
        centerLogoDataUri: String?
    ): String {
        val systems = exercise.measures.chunked(4)
        val svgSystems = buildString {
            systems.forEachIndexed { sysIdx, sysMeasures ->
                append(
                    renderSystemSvg(
                        exercise = exercise,
                        measures = sysMeasures,
                        isFirst = sysIdx == 0,
                        isLast = sysIdx == systems.lastIndex,
                        showHarmony = showHarmony,
                        showNoteNames = showNoteNames
                    )
                )
            }
        }

        val logoMarkup = if (!centerLogoDataUri.isNullOrBlank()) {
            """<img class="logo" src="$centerLogoDataUri" alt="CPM Palencia" />"""
        } else {
            """
            <svg class="logo" viewBox="0 0 60 60" xmlns="http://www.w3.org/2000/svg">
              <path d="M30 3 L55 10 L52 36 Q48 52 30 57 Q12 52 8 36 L5 10 Z" fill="#1B2E4B" stroke="#C2933B" stroke-width="2.5"/>
              <path d="M5 10 L30 3 L55 10 L54 25 L6 25 Z" fill="#7A1C34"/>
              <path d="M19 18 C14 32 20 43 30 44 C40 43 46 32 41 18" fill="none" stroke="#E7C26F" stroke-width="3.2" stroke-linecap="round"/>
              <line x1="19" y1="19" x2="41" y2="19" stroke="#E7C26F" stroke-width="2.6"/>
              <line x1="25" y1="20" x2="25" y2="43" stroke="#FFFBF4" stroke-width="1.2"/>
              <line x1="30" y1="20" x2="30" y2="44" stroke="#FFFBF4" stroke-width="1.2"/>
              <line x1="35" y1="20" x2="35" y2="43" stroke="#FFFBF4" stroke-width="1.2"/>
            </svg>
            """.trimIndent()
        }

        return """
            <!DOCTYPE html>
            <html lang="es">
            <head>
              <meta charset="utf-8" />
              <title>${escapeHtml(exercise.title)}</title>
              <style>
                @page { size: A4 portrait; margin: 14mm; }
                body {
                  font-family: Georgia, "Times New Roman", serif;
                  color: #161412;
                  margin: 0;
                  padding: 12px;
                  background: #ffffff;
                }
                .header {
                  display: flex;
                  align-items: center;
                  gap: 14px;
                  border-bottom: 2px solid #7A1C34;
                  padding-bottom: 10px;
                  margin-bottom: 16px;
                }
                .logo {
                  width: 54px;
                  height: 54px;
                  object-fit: contain;
                  flex-shrink: 0;
                }
                .header-text {
                  flex: 1;
                }
                .kicker {
                  font-family: sans-serif;
                  font-size: 9px;
                  letter-spacing: 1.2px;
                  text-transform: uppercase;
                  color: #7A1C34;
                  font-weight: bold;
                }
                h1 {
                  margin: 3px 0 2px 0;
                  font-size: 19px;
                  color: #1B2E4B;
                }
                .subtitle {
                  font-size: 12.5px;
                  color: #333;
                  margin: 0 0 5px 0;
                }
                .meta {
                  font-family: sans-serif;
                  font-size: 9.5px;
                  color: #444;
                }
                .system {
                  width: 100%;
                  margin-bottom: 10px;
                  page-break-inside: avoid;
                }
                .footer {
                  margin-top: 14px;
                  font-family: sans-serif;
                  font-size: 9px;
                  color: #555;
                  text-align: center;
                  border-top: 1px solid #ddd;
                  padding-top: 6px;
                }
              </style>
            </head>
            <body>
              <div class="header">
                $logoMarkup
                <div class="header-text">
                  <div class="kicker">Conservatorio Profesional de Música de Palencia · 3.º EE (Decreto 60/2007)</div>
                  <h1>${exercise.order}. ${escapeHtml(exercise.title)}</h1>
                  <div class="subtitle">${escapeHtml(exercise.composer)} — ${escapeHtml(exercise.workSubtitle)}</div>
                  <div class="meta">
                    ${escapeHtml(exercise.periodLabel)} · ${escapeHtml(exercise.clef.labelEs)} · Compás ${exercise.meter.label} · ${escapeHtml(exercise.tonalityBadge)} · Forma ${escapeHtml(exercise.form)} · ${exercise.tempoMarking} (${exercise.meter.tempoUnitLabel} = ${exercise.defaultBpm})
                  </div>
                </div>
              </div>
              $svgSystems
              <div class="footer">${escapeHtml(exercise.pedagogicalNote)}</div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun renderSystemSvg(
        exercise: Exercise,
        measures: List<Measure>,
        isFirst: Boolean,
        isLast: Boolean,
        showHarmony: Boolean,
        showNoteNames: Boolean
    ): String {
        val width = 820f
        val sp = 9.5f
        val topLineY = 42f
        val bottomLineY = topLineY + 4 * sp
        val svgHeight = if (showHarmony) 128f else 108f

        val sb = StringBuilder()
        sb.append("<svg class=\"system\" viewBox=\"0 0 $width $svgHeight\" xmlns=\"http://www.w3.org/2000/svg\">")

        // 5 Staff lines
        for (i in 0..4) {
            val y = topLineY + i * sp
            sb.append("<line x1=\"10\" y1=\"$y\" x2=\"${width - 10}\" y2=\"$y\" stroke=\"#222\" stroke-width=\"1\" />")
        }
        sb.append("<line x1=\"10\" y1=\"$topLineY\" x2=\"10\" y2=\"$bottomLineY\" stroke=\"#111\" stroke-width=\"1.4\" />")

        // Clef label glyph
        val clefGlyph = if (exercise.clef == Clef.TREBLE) "𝄞" else "𝄢"
        val clefY = if (exercise.clef == Clef.TREBLE) bottomLineY + 2f else topLineY + 3.2f * sp
        sb.append("<text x=\"16\" y=\"$clefY\" font-size=\"${sp * 4.4f}\" fill=\"#111\">$clefGlyph</text>")

        var xCursor = 48f
        val keySteps = exercise.keySignature.keySignatureStaffSteps(exercise.clef)
        val accChar = if (exercise.keySignature.accidentalsCount > 0) "♯" else "♭"
        keySteps.forEach { step ->
            val ay = bottomLineY - step * (sp * 0.5f) + 5f
            sb.append("<text x=\"$xCursor\" y=\"$ay\" font-size=\"15\" fill=\"#111\">$accChar</text>")
            xCursor += 9.5f
        }
        if (abs(exercise.keySignature.accidentalsCount) > 0) xCursor += 5f

        if (isFirst) {
            sb.append("<text x=\"${xCursor + 7}\" y=\"${topLineY + 17}\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\">${exercise.meter.numerator}</text>")
            sb.append("<text x=\"${xCursor + 7}\" y=\"${topLineY + 36}\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\">${exercise.meter.denominator}</text>")
            xCursor += 22f
        }

        // System start measure number
        sb.append("<text x=\"12\" y=\"${topLineY - 12}\" font-size=\"9\" font-family=\"sans-serif\" fill=\"#555\">${measures.first().number}</text>")

        val mWidth = (width - 10f - xCursor) / measures.size.coerceAtLeast(1)

        measures.forEachIndexed { mIdx, m ->
            val mLeft = xCursor + mIdx * mWidth
            val mRight = mLeft + mWidth

            if (m.doubleBarBefore && mIdx > 0) {
                sb.append("<line x1=\"${mLeft - 3.5f}\" y1=\"$topLineY\" x2=\"${mLeft - 3.5f}\" y2=\"$bottomLineY\" stroke=\"#111\" stroke-width=\"1.1\" />")
            }

            m.sectionLabel?.let { lbl ->
                val boxW = (lbl.length * 8 + 12).coerceAtLeast(18)
                sb.append("<rect x=\"${mLeft + 2}\" y=\"${topLineY - 30}\" width=\"$boxW\" height=\"16\" rx=\"3\" fill=\"#f5efe2\" stroke=\"#111\" stroke-width=\"1\" />")
                sb.append("<text x=\"${mLeft + 2 + boxW / 2f}\" y=\"${topLineY - 18}\" font-size=\"11\" font-weight=\"bold\" text-anchor=\"middle\">${escapeHtml(lbl)}</text>")
            }

            val innerLeft = mLeft + 12f
            val innerW = (mWidth - 20f).coerceAtLeast(20f)
            val weights = m.events.map { 0.55f * it.duration.ticks + 0.45f * 16f }
            val totalW = weights.sum().coerceAtLeast(1f)
            var accW = 0f

            m.events.forEach { ev ->
                val nx = innerLeft + (accW / totalW) * innerW
                accW += 0.55f * ev.duration.ticks + 0.45f * 16f

                val pitch = ev.pitch
                if (pitch == null) {
                    val restChar = when (ev.duration.ticks) {
                        96, 72, 48 -> "𝄼"
                        36, 24 -> "𝄽"
                        18, 12, 8 -> "𝄾"
                        else -> "𝄿"
                    }
                    sb.append("<text x=\"$nx\" y=\"${topLineY + 26}\" font-size=\"22\" text-anchor=\"middle\" fill=\"#111\">$restChar</text>")
                } else {
                    val step = pitch.staffStepsFromBottom(exercise.clef)
                    val ny = bottomLineY - step * (sp * 0.5f)

                    // Ledger lines
                    if (step <= -2) {
                        var s = -2
                        while (s >= step) {
                            val ly = bottomLineY - s * (sp * 0.5f)
                            sb.append("<line x1=\"${nx - 8}\" y1=\"$ly\" x2=\"${nx + 8}\" y2=\"$ly\" stroke=\"#111\" stroke-width=\"1\" />")
                            s -= 2
                        }
                    } else if (step >= 10) {
                        var s = 10
                        while (s <= step) {
                            val ly = bottomLineY - s * (sp * 0.5f)
                            sb.append("<line x1=\"${nx - 8}\" y1=\"$ly\" x2=\"${nx + 8}\" y2=\"$ly\" stroke=\"#111\" stroke-width=\"1\" />")
                            s += 2
                        }
                    }

                    ev.displayAccidental?.let { acc ->
                        val sym = when (acc) {
                            Accidental.SHARP -> "♯"
                            Accidental.FLAT -> "♭"
                            Accidental.NATURAL -> "♮"
                        }
                        sb.append("<text x=\"${nx - 11}\" y=\"${ny + 4.5f}\" font-size=\"13\" fill=\"#111\">$sym</text>")
                    }

                    val fill = if (ev.duration.headStyle == NoteHeadStyle.FILLED) "#111" else "#fff"
                    sb.append("<ellipse cx=\"$nx\" cy=\"$ny\" rx=\"5.4\" ry=\"3.9\" transform=\"rotate(-20 $nx $ny)\" fill=\"$fill\" stroke=\"#111\" stroke-width=\"1.4\" />")

                    if (ev.duration.dots > 0) {
                        sb.append("<circle cx=\"${nx + 8}\" cy=\"${ny - 2}\" r=\"1.6\" fill=\"#111\" />")
                    }

                    if (ev.duration.headStyle != NoteHeadStyle.WHOLE) {
                        val stemUp = step < 4
                        val sx = nx + if (stemUp) 4.9f else -4.9f
                        val sy2 = ny + if (stemUp) -27f else 27f
                        sb.append("<line x1=\"$sx\" y1=\"$ny\" x2=\"$sx\" y2=\"$sy2\" stroke=\"#111\" stroke-width=\"1.2\" />")
                        if (ev.duration.beams >= 1) {
                            val dir = if (stemUp) 1f else -1f
                            sb.append("<path d=\"M $sx $sy2 Q ${sx + 9} ${sy2 + dir * 7} ${sx + 4} ${sy2 + dir * 15}\" fill=\"none\" stroke=\"#111\" stroke-width=\"1.5\" />")
                            if (ev.duration.beams >= 2) {
                                sb.append("<path d=\"M $sx ${sy2 + dir * 5} Q ${sx + 9} ${sy2 + dir * 12} ${sx + 4} ${sy2 + dir * 20}\" fill=\"none\" stroke=\"#111\" stroke-width=\"1.4\" />")
                            }
                        }
                    }

                    if (ev.tupletPos == TupletPos.START && ev.duration.tupletKind != TupletKind.NONE) {
                        sb.append("<text x=\"${nx + 10}\" y=\"${topLineY - 5}\" font-size=\"10\" font-weight=\"bold\" fill=\"#111\">${ev.duration.tupletKind.numeral}</text>")
                    }

                    if (showNoteNames) {
                        sb.append("<text x=\"$nx\" y=\"${topLineY - 12}\" font-size=\"8.5\" font-family=\"sans-serif\" text-anchor=\"middle\" fill=\"#444\">${escapeHtml(pitch.solfegeNameEs())}</text>")
                    }
                }
            }

            if (showHarmony) {
                m.chords.forEach { ch ->
                    val cx = innerLeft + (ch.startTick.toFloat() / exercise.meter.measureTicks) * innerW
                    sb.append("<text x=\"$cx\" y=\"${bottomLineY + 28}\" font-size=\"11\" font-weight=\"bold\" fill=\"#234B45\">${escapeHtml(ch.roman)}</text>")
                }
            }

            // Right barline
            if (isLast && mIdx == measures.lastIndex) {
                sb.append("<line x1=\"${mRight - 4.5f}\" y1=\"$topLineY\" x2=\"${mRight - 4.5f}\" y2=\"$bottomLineY\" stroke=\"#111\" stroke-width=\"1.1\" />")
                sb.append("<line x1=\"${mRight - 1f}\" y1=\"$topLineY\" x2=\"${mRight - 1f}\" y2=\"$bottomLineY\" stroke=\"#111\" stroke-width=\"3.2\" />")
            } else {
                sb.append("<line x1=\"$mRight\" y1=\"$topLineY\" x2=\"$mRight\" y2=\"$bottomLineY\" stroke=\"#111\" stroke-width=\"1.1\" />")
            }
        }

        sb.append("</svg>")
        return sb.toString()
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
