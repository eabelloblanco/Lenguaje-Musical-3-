package com.example.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BurnishedBrassBright
import com.example.ui.theme.CastilianBurgundy
import com.example.ui.theme.ConservatoryNavy

/**
 * Corporate logo slot for Conservatorio Profesional de Música de Palencia.
 * Renders the user-uploaded official logo stored locally, or a refined institutional
 * burgundy/navy/gold crest placeholder with a direct tap affordance to upload a custom image.
 */
@Composable
fun ConservatoryLogoBadge(
    customLogoBitmap: Bitmap?,
    logoVersion: Int,
    size: Dp = 52.dp,
    showEditOverlay: Boolean = true,
    onClickUpload: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val imageBitmap = remember(customLogoBitmap, logoVersion) {
        customLogoBitmap?.asImageBitmap()
    }

    Box(
        modifier = modifier
            .size(size)
            .let { base ->
                if (onClickUpload != null) {
                    base
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onClickUpload)
                        .testTag("cpm_logo_upload_slot")
                } else {
                    base
                }
            }
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFFFBF4),
            border = BorderStroke(1.5.dp, BurnishedBrassBright),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxSize()
        ) {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = stringResource(R.string.cd_center_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            } else {
                // Refined institutional CPM Palencia crest placeholder (lyre + staves in burgundy, navy & gold)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                ) {
                    val w = this.size.width
                    val h = this.size.height

                    // Heraldic shield split burgundy / institutional navy
                    val shield = Path().apply {
                        moveTo(w * 0.5f, h * 0.04f)
                        lineTo(w * 0.92f, h * 0.16f)
                        lineTo(w * 0.88f, h * 0.60f)
                        quadraticTo(w * 0.82f, h * 0.86f, w * 0.5f, h * 0.96f)
                        quadraticTo(w * 0.18f, h * 0.86f, w * 0.12f, h * 0.60f)
                        lineTo(w * 0.08f, h * 0.16f)
                        close()
                    }
                    drawPath(shield, color = ConservatoryNavy)

                    // Upper burgundy chevron band
                    val band = Path().apply {
                        moveTo(w * 0.08f, h * 0.16f)
                        lineTo(w * 0.5f, h * 0.04f)
                        lineTo(w * 0.92f, h * 0.16f)
                        lineTo(w * 0.90f, h * 0.42f)
                        lineTo(w * 0.10f, h * 0.42f)
                        close()
                    }
                    drawPath(band, color = CastilianBurgundy)

                    // Gold shield border
                    drawPath(shield, color = BurnishedBrassBright, style = Stroke(width = w * 0.045f))

                    // Classical golden lyre silhouette in center
                    val lyre = Path().apply {
                        moveTo(w * 0.32f, h * 0.30f)
                        cubicTo(w * 0.24f, h * 0.54f, w * 0.34f, h * 0.72f, w * 0.50f, h * 0.74f)
                        cubicTo(w * 0.66f, h * 0.72f, w * 0.76f, h * 0.54f, w * 0.68f, h * 0.30f)
                    }
                    drawPath(lyre, color = BurnishedBrassBright, style = Stroke(width = w * 0.065f, cap = StrokeCap.Round))
                    drawLine(
                        color = BurnishedBrassBright,
                        start = Offset(w * 0.32f, h * 0.32f),
                        end = Offset(w * 0.68f, h * 0.32f),
                        strokeWidth = w * 0.055f,
                        cap = StrokeCap.Round
                    )
                    // 3 vertical lyre strings
                    for (dx in listOf(0.42f, 0.50f, 0.58f)) {
                        drawLine(
                            color = Color(0xFFFFFBF4).copy(alpha = 0.9f),
                            start = Offset(w * dx, h * 0.34f),
                            end = Offset(w * dx, h * 0.72f),
                            strokeWidth = w * 0.025f
                        )
                    }
                }
            }
        }

        if (showEditOverlay && onClickUpload != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.action_load_logo),
                    tint = Color.White,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}
