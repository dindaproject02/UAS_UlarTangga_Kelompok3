package com.example.ulartangga.ui.game

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ulartangga.ui.theme.Coral
import com.example.ulartangga.ui.theme.Ink
import com.example.ulartangga.ui.theme.Purple

private val Dots = mapOf(
    1 to listOf(4),
    2 to listOf(0, 8),
    3 to listOf(0, 4, 8),
    4 to listOf(0, 2, 6, 8),
    5 to listOf(0, 2, 4, 6, 8),
    6 to listOf(0, 2, 3, 5, 6, 8),
)

@Composable
fun DiceView(value: Int, rolling: Boolean, size: Dp = 72.dp, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "dice")
    val rot by t.animateFloat(
        initialValue = -20f, targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(110, easing = LinearEasing), RepeatMode.Reverse),
        label = "rot",
    )
    val scale by t.animateFloat(
        initialValue = 0.9f, targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(140), RepeatMode.Reverse),
        label = "scale",
    )
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier
            .size(size)
            .graphicsLayer {
                rotationZ = if (rolling) rot else 0f
                scaleX = if (rolling) scale else 1f
                scaleY = if (rolling) scale else 1f
            }
            .shadow(8.dp, shape)
            .background(Brush.linearGradient(listOf(Color.White, Color(0xFFE6E0FF))), shape)
            .border(3.dp, Purple, shape),
    ) {
        Canvas(Modifier.size(size)) {
            val w = this.size.width
            val pad = w * 0.24f
            val step = (w - 2 * pad) / 2f
            val r = w * 0.085f
            val pip = if (value == 1) Coral else Ink
            Dots[value.coerceIn(1, 6)]!!.forEach { idx ->
                val c = Offset(pad + (idx % 3) * step, pad + (idx / 3) * step)
                drawCircle(pip, r, c)
                drawCircle(Color.White.copy(alpha = .35f), r * .35f, c - Offset(r * .3f, r * .3f))
            }
        }
    }
}