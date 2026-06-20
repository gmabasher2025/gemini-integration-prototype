package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

class FunAnimationParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val emoji: String,
    val sizePx: Float,
    var alpha: Float = 1f
)

@Composable
fun KidFriendlyParticleConfetti(
    trigger: Int,
    onAnimationEnd: () -> Unit = {}
) {
    val particles = remember { mutableStateListOf<FunAnimationParticle>() }
    val density = LocalDensity.current
    val sizePx = with(density) { 26.sp.toPx() }

    val textPaint = remember {
        android.graphics.Paint().apply {
            textSize = sizePx
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            particles.clear()
            val emojis = listOf("⭐", "✨", "🎈", "🎒", "🔥", "🍪", "🚀", "🎉", "🦕", "🦄", "🎯", "🍎", "🧁", "🦁")
            // Generate multiple sparkly emojis flying out
            repeat(32) {
                val angle = Random.nextFloat() * 2f * Math.PI.toFloat()
                val speed = Random.nextFloat() * 10f + 5f
                particles.add(
                    FunAnimationParticle(
                        x = -999f, // Centered below
                        y = -999f,
                        vx = kotlin.math.cos(angle) * speed,
                        vy = kotlin.math.sin(angle) * speed - 5f, // Upward initial torque
                        emoji = emojis.random(),
                        sizePx = sizePx
                    )
                )
            }

            var ticks = 0
            while (particles.isNotEmpty() && ticks < 140) {
                delay(16)
                ticks++
                var allDead = true
                for (i in particles.indices) {
                    val p = particles[i]
                    p.x += p.vx
                    p.y += p.vy
                    p.vy += 0.32f // Gravity
                    p.vx *= 0.98f // Friction drag
                    p.alpha = (1.0f - (ticks.toFloat() / 140f)).coerceIn(0f..1f)
                    if (p.alpha > 0f) {
                        allDead = false
                    }
                }
                if (allDead) {
                    particles.clear()
                }
            }
            particles.clear()
            onAnimationEnd()
        }
    }

    if (particles.isNotEmpty()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val screenWidth = size.width
            val screenHeight = size.height

            // Initialize position to center of view on first frame
            particles.forEach { p ->
                if (p.x == -999f && p.y == -999f) {
                    p.x = screenWidth / 2f
                    p.y = screenHeight * 0.5f
                }
            }

            drawIntoCanvas { canvas ->
                particles.forEach { p ->
                    if (p.alpha > 0f) {
                        textPaint.alpha = (p.alpha * 255).toInt().coerceIn(0..255)
                        canvas.nativeCanvas.drawText(p.emoji, p.x, p.y, textPaint)
                    }
                }
            }
        }
    }
}
