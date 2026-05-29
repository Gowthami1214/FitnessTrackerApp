package com.example.fitnesstrackerapp.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnesstrackerapp.ui.theme.ElectricCyan
import com.example.fitnesstrackerapp.ui.theme.ElectricPurple

@Composable
fun AnimatedBarChart(
    data: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    barColors: List<Color> = listOf(ElectricCyan, ElectricPurple),
    maxBarValue: Float = (data.maxOrNull() ?: 100f).coerceAtLeast(10f) * 1.15f
) {
    val animProgress = remember { Animatable(0f) }

    LaunchedEffect(data) {
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
    }

    val isDark = isSystemInDarkTheme()
    val gridColor = if (isDark) Color(0x1F90A4AE) else Color(0xFFECEFF1)
    val textPaintColor = if (isDark) android.graphics.Color.WHITE else android.graphics.Color.DKGRAY

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        if (data.isEmpty()) {
            Text("No activity logged yet", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // Layout padding
                val leftPadding = 50f
                val bottomPadding = 50f
                val topPadding = 20f
                val rightPadding = 20f

                val graphWidth = canvasWidth - leftPadding - rightPadding
                val graphHeight = canvasHeight - bottomPadding - topPadding

                // 1. Draw Grid Lines and Y-Axis Labels
                val gridLinesCount = 4
                val yStepValue = maxBarValue / gridLinesCount
                val yStepHeight = graphHeight / gridLinesCount

                val paint = android.graphics.Paint().apply {
                    color = textPaintColor
                    textSize = 28f
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.RIGHT
                }

                for (i in 0..gridLinesCount) {
                    val y = canvasHeight - bottomPadding - (i * yStepHeight)
                    val value = i * yStepValue

                    // Draw grid line
                    drawLine(
                        color = gridColor,
                        start = Offset(leftPadding, y),
                        end = Offset(canvasWidth - rightPadding, y),
                        strokeWidth = 2f
                    )

                    // Draw Y axis text label
                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText(
                            "%.0f".format(value),
                            leftPadding - 15f,
                            y + 10f,
                            paint
                        )
                    }
                }

                // 2. Draw Bars and X-Axis Labels
                val barCount = data.size
                val spaceBetweenBars = graphWidth / barCount
                val barWidth = (spaceBetweenBars * 0.5f).coerceAtLeast(10f)

                val labelPaint = android.graphics.Paint().apply {
                    color = textPaintColor
                    textSize = 24f
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }

                for (i in data.indices) {
                    val x = leftPadding + (i * spaceBetweenBars) + (spaceBetweenBars / 2)
                    val rawValue = data[i]
                    val animatedValue = rawValue * animProgress.value
                    
                    val barHeight = (animatedValue / maxBarValue) * graphHeight
                    val y = canvasHeight - bottomPadding - barHeight

                    // Bar Gradient
                    val gradient = Brush.verticalGradient(
                        colors = barColors
                    )

                    // Draw Bar
                    if (barHeight > 0) {
                        drawRoundRect(
                            brush = gradient,
                            topLeft = Offset(x - (barWidth / 2), y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }

                    // Draw X axis label
                    if (i < labels.size) {
                        drawIntoCanvas { canvas ->
                            canvas.nativeCanvas.drawText(
                                labels[i],
                                x,
                                canvasHeight - bottomPadding + 35f,
                                labelPaint
                            )
                        }
                    }
                }
            }
        }
    }
}
