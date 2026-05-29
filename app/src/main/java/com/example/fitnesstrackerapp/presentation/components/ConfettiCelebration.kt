package com.example.fitnesstrackerapp.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class ConfettiParticle(
    var x: Float,
    var y: Float,
    val size: Float,
    val color: Color,
    val speedY: Float,
    val speedX: Float,
    var rotation: Float,
    val rotationSpeed: Float
)

@Composable
fun ConfettiCelebration(
    isTriggered: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isTriggered) return

    var particles by remember { mutableStateOf(emptyList<ConfettiParticle>()) }

    // Colors list
    val colors = listOf(
        Color(0xFF00E5FF), // Cyan
        Color(0xFF00E676), // Green
        Color(0xFFFF5252), // Red/Coral
        Color(0xFFFF9100), // Orange
        Color(0xFF7C4DFF), // Purple
        Color(0xFFFFEB3B)  // Yellow
    )

    LaunchedEffect(isTriggered) {
        if (isTriggered) {
            // Generate initial particles
            particles = List(100) {
                ConfettiParticle(
                    x = Random.nextFloat(), // fractional width [0,1]
                    y = -Random.nextFloat() * 500f - 50f, // initial Y position above screen
                    size = Random.nextFloat() * 15f + 10f,
                    color = colors.random(),
                    speedY = Random.nextFloat() * 8f + 5f,
                    speedX = Random.nextFloat() * 4f - 2f,
                    rotation = Random.nextFloat() * 360f,
                    rotationSpeed = Random.nextFloat() * 6f - 3f
                )
            }

            // Animation frame loop
            while (particles.any { it.y < 3000f }) {
                delay(16) // ~60fps
                particles = particles.map { p ->
                    p.copy(
                        x = (p.x + p.speedX * 0.001f).coerceIn(0f, 1f),
                        y = p.y + p.speedY,
                        rotation = p.rotation + p.rotationSpeed
                    )
                }
            }
            // Clear when done
            particles = emptyList()
        }
    }

    if (particles.isNotEmpty()) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val width = size.width
            particles.forEach { p ->
                val px = p.x * width
                rotate(degrees = p.rotation, pivot = Offset(px + p.size/2, p.y + p.size/2)) {
                    drawRect(
                        color = p.color,
                        topLeft = Offset(px, p.y),
                        size = Size(p.size, p.size * 0.6f)
                    )
                }
            }
        }
    }
}
