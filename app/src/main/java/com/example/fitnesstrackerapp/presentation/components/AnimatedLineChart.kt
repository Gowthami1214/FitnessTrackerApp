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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.dp
import com.example.fitnesstrackerapp.ui.theme.ElectricCyan
import com.example.fitnesstrackerapp.ui.theme.NeonGreen

@Composable
fun AnimatedLineChart(
    data: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    lineColor: Color = ElectricCyan,
    fillColors: List<Color> = listOf(ElectricCyan.copy(alpha = 0.4f), Color.Transparent),
    maxChartValue: Float = (data.maxOrNull() ?: 100f).coerceAtLeast(10f) * 1.15f
) {
    val traceProgress = remember { Animatable(0f) }

    LaunchedEffect(data) {
        traceProgress.snapTo(0f)
        traceProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1500)
        )
    }

    val isDark = isSystemInDarkTheme()
    val surfaceColor = MaterialTheme.colorScheme.surface
    val gridColor = if (isDark) Color(0x1F90A4AE) else Color(0xFFECEFF1)
    val textPaintColor = if (isDark) android.graphics.Color.WHITE else android.graphics.Color.DKGRAY

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        if (data.isEmpty()) {
            Text("No data available", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // Layout padding
                val leftPadding = 60f
                val bottomPadding = 50f
                val topPadding = 20f
                val rightPadding = 20f

                val graphWidth = canvasWidth - leftPadding - rightPadding
                val graphHeight = canvasHeight - bottomPadding - topPadding

                // 1. Draw Grid Lines and Y-Axis Labels
                val gridLinesCount = 4
                val yStepValue = maxChartValue / gridLinesCount
                val yStepHeight = graphHeight / gridLinesCount

                val paint = android.graphics.Paint().apply {
                    color = textPaintColor
                    textSize = 26f
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.RIGHT
                }

                for (i in 0..gridLinesCount) {
                    val y = canvasHeight - bottomPadding - (i * yStepHeight)
                    val value = i * yStepValue

                    drawLine(
                        color = gridColor,
                        start = Offset(leftPadding, y),
                        end = Offset(canvasWidth - rightPadding, y),
                        strokeWidth = 2f
                    )

                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText(
                            "%.0f".format(value),
                            leftPadding - 15f,
                            y + 10f,
                            paint
                        )
                    }
                }

                // 2. Plot Line
                val pointsCount = data.size
                val stepX = graphWidth / (pointsCount - 1).coerceAtLeast(1)

                val points = data.indices.map { i ->
                    val x = leftPadding + (i * stepX)
                    val y = canvasHeight - bottomPadding - ((data[i] / maxChartValue) * graphHeight)
                    Offset(x, y)
                }

                // Smooth tracing clip
                clipRect(
                    left = leftPadding,
                    top = 0f,
                    right = leftPadding + (graphWidth * traceProgress.value),
                    bottom = canvasHeight
                ) {
                    if (points.isNotEmpty()) {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }

                        // Draw Path outline
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )

                        // Draw Gradient Fill beneath the path
                        val fillPath = Path().apply {
                            moveTo(points.first().x, canvasHeight - bottomPadding)
                            for (point in points) {
                                lineTo(point.x, point.y)
                            }
                            lineTo(points.last().x, canvasHeight - bottomPadding)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(colors = fillColors)
                        )

                        // Draw Dots at each data point
                        for (point in points) {
                            drawCircle(
                                color = surfaceColor,
                                radius = 8f,
                                center = point
                            )
                            drawCircle(
                                color = lineColor,
                                radius = 5f,
                                center = point
                            )
                        }
                    }
                }

                // 3. Draw X-Axis Labels (Always visible)
                val labelPaint = android.graphics.Paint().apply {
                    color = textPaintColor
                    textSize = 24f
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }

                for (i in labels.indices) {
                    if (i < pointsCount) {
                        val x = leftPadding + (i * stepX)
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
