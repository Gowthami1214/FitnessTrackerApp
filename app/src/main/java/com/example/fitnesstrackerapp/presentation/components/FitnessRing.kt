package com.example.fitnesstrackerapp.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.fitnesstrackerapp.ui.theme.ElectricCyan
import com.example.fitnesstrackerapp.ui.theme.NeonGreen

@Composable
fun FitnessRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    strokeWidth: Dp = 16.dp,
    gradientColors: List<Color> = listOf(ElectricCyan, NeonGreen),
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
    content: @Composable () -> Unit = {}
) {
    // Limit progress to [0f, 1f]
    val safeProgress = progress.coerceIn(0f, 1f)

    // Animated progress sweep
    val animatedProgress by animateFloatAsState(
        targetValue = safeProgress,
        animationSpec = tween(durationMillis = 1500),
        label = "ProgressRingAnimation"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidthPx = strokeWidth.toPx()
            
            // Draw background circle
            drawCircle(
                color = backgroundColor,
                radius = (this.size.minDimension - strokeWidthPx) / 2,
                style = Stroke(width = strokeWidthPx)
            )

            // Draw progress arc with gradient
            val gradientBrush = Brush.sweepGradient(
                colors = gradientColors + gradientColors.first() // end where we start for seamless blend
            )

            drawArc(
                brush = gradientBrush,
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )
        }
        
        // Inner content (text, counters, etc.)
        content()
    }
}
