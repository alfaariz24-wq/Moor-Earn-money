package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.random.Random

private data class ConfettiParticle(
    val xRatio: Float,
    val initialY: Float,
    val speed: Float,
    val color: Color,
    val size: Float,
    val rotationSpeed: Float,
    val horizontalWobble: Float
)

@Composable
fun ConfettiCelebration(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    durationMs: Int = 3000
) {
    if (!isActive) return

    val progress = remember { Animatable(0f) }

    val particles = remember {
        val colors = listOf(
            Color(0xFFFFD700), // Gold
            Color(0xFF10B981), // Emerald
            Color(0xFF00E5FF), // Cyan
            Color(0xFFFF3D00), // Orange
            Color(0xFFE040FB), // Purple
            Color(0xFFFFEB3B), // Yellow
            Color(0xFFFFFFFF)  // White
        )
        List(70) {
            ConfettiParticle(
                xRatio = Random.nextFloat(),
                initialY = Random.nextFloat() * -0.3f,
                speed = Random.nextFloat() * 0.7f + 0.5f,
                color = colors.random(),
                size = Random.nextFloat() * 12f + 8f,
                rotationSpeed = Random.nextFloat() * 360f + 180f,
                horizontalWobble = Random.nextFloat() * 40f - 20f
            )
        }
    }

    LaunchedEffect(isActive) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
        )
    }

    if (progress.value < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            particles.forEach { p ->
                val currentY = (p.initialY + (p.speed * progress.value)) * canvasHeight
                val wobble = kotlin.math.sin(progress.value * 10f + p.xRatio * 10f) * p.horizontalWobble
                val currentX = (p.xRatio * canvasWidth) + wobble
                val rotation = progress.value * p.rotationSpeed

                if (currentY in 0f..canvasHeight) {
                    rotate(degrees = rotation, pivot = Offset(currentX, currentY)) {
                        drawRect(
                            color = p.color.copy(alpha = (1f - (progress.value * 0.7f)).coerceIn(0f, 1f)),
                            topLeft = Offset(currentX, currentY),
                            size = Size(p.size, p.size * 0.6f)
                        )
                    }
                }
            }
        }
    }
}
