package com.example.ulartangga.ui.game

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

private data class Piece(
    val x: Float, val speed: Float, val size: Float,
    val color: Color, val phase: Float, val spin: Float,
)

@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val colors = listOf(
        Color(0xFFFF6B81), Color(0xFFFFC93C), Color(0xFF2ED3A0),
        Color(0xFF4DABF7), Color(0xFFB197FC), Color(0xFFFF922B),
    )
    val pieces = remember {
        val r = Random(7)
        List(60) {
            Piece(
                x = r.nextFloat(),
                speed = (1 + r.nextInt(2)).toFloat(),   // 1 atau 2 -> loop mulus
                size = 10f + r.nextFloat() * 12f,
                color = colors[r.nextInt(colors.size)],
                phase = r.nextFloat(),
                spin = r.nextFloat() * 360f,
            )
        }
    }
    val t by rememberInfiniteTransition(label = "confetti").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "t",
    )
    Canvas(modifier) {
        pieces.forEach { p ->
            val y = ((p.phase + t * p.speed) % 1f) * size.height
            val x = p.x * size.width + sin(t * 6.2832f * p.speed + p.phase * 6.2832f) * 24f
            rotate(p.spin + t * 360f * p.speed, Offset(x, y)) {
                drawRect(p.color, Offset(x - p.size / 2, y - p.size * .3f), Size(p.size, p.size * .6f))
            }
        }
    }
}