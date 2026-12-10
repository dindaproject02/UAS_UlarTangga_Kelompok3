package com.example.ulartangga.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.ulartangga.game.Board
import com.example.ulartangga.model.ItemType
import com.example.ulartangga.model.Player
import com.example.ulartangga.ui.common.PawnBadge
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private val CellA = Color(0xFFFFF7E0)
private val CellB = Color(0xFFD6F2E7)
private val LadderCell = Color(0xFFB6EFCB)
private val SnakeCell = Color(0xFFFFCFCF)
private val Gold = Color(0xFFFFD66B)
private val NumberColor = Color(0xFF6B6785)
private val SnakeColors = listOf(Color(0xFF2ECC71), Color(0xFFFF6B81), Color(0xFF9B59B6), Color(0xFFFFA726))

private fun cellCenter(n: Int, cs: Float) =
    Offset((Board.col(n) + .5f) * cs, (Board.rowFromTop(n) + .5f) * cs)

private fun Color.darken(f: Float) = lerp(this, Color.Black, f)
private fun Color.lighten(f: Float) = lerp(this, Color.White, f)

/** Papan 10x10 + area START di bawah. Tinggi total = 10.7 x lebar petak. */
@Composable
fun BoardView(players: List<Player>, currentIndex: Int, cell: Dp, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val cellPx = with(LocalDensity.current) { cell.toPx() }

    Box(
        modifier
            .size(cell * 10, cell * 10.7f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFF3D6))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val cs = size.width / 10f


            for (n in 1..100) {
                val tl = Offset(Board.col(n) * cs, Board.rowFromTop(n) * cs)
                val color = when {
                    n == 100 -> Gold
                    n == 1 -> Color(0xFFB8F2C0)
                    Board.itemAt(n)?.type == ItemType.LADDER -> LadderCell
                    Board.itemAt(n)?.type == ItemType.SNAKE -> SnakeCell
                    (Board.col(n) + Board.rowFromTop(n)) % 2 == 0 -> CellA
                    else -> CellB
                }
                val corner = CornerRadius(cs * .16f)
                drawRoundRect(color.darken(.12f), tl + Offset(1.5f, 2.5f), Size(cs - 3f, cs - 3f), corner)
                drawRoundRect(color, tl + Offset(1.5f, 1.5f), Size(cs - 3f, cs - 4f), corner)
                drawText(
                    measurer, if (n == 100) "🏁 100" else "$n",
                    topLeft = tl + Offset(cs * .09f, cs * .04f),
                    style = TextStyle(
                        fontSize = (cs * .25f).toSp(),
                        fontWeight = FontWeight.ExtraBold,
                        color = NumberColor,
                    ),
                )
            }


            drawRoundRect(
                Color(0xFFEDE7FF), Offset(cs * .15f, cs * 10.08f), Size(size.width - cs * .3f, cs * .56f),
                CornerRadius(cs * .28f),
            )
            drawText(
                measurer, "START 🚩",
                topLeft = Offset(cs * 8.0f, cs * 10.18f),
                style = TextStyle(fontSize = (cs * .28f).toSp(), fontWeight = FontWeight.Black, color = Color(0xFF7C6FD6)),
            )


            Board.items.filter { it.type == ItemType.LADDER }
                .forEach { drawLadder(cellCenter(it.start, cs), cellCenter(it.end, cs), cs) }
            Board.items.filter { it.type == ItemType.SNAKE }.forEachIndexed { i, it ->
                drawSnake(cellCenter(it.start, cs), cellCenter(it.end, cs), cs, SnakeColors[i % SnakeColors.size], i)
            }
        }


        val groups = players.groupBy { it.position }
        val offs = listOf(Offset(-.21f, -.21f), Offset(.21f, -.21f), Offset(-.21f, .21f), Offset(.21f, .21f), Offset(0f, 0f))
        players.forEachIndexed { idx, p ->
            val group = groups.getValue(p.position)
            val k = group.indexOfFirst { it.id == p.id }
            val sizeFactor = when (group.size) { 1 -> .58f; 2, 3, 4 -> .42f; else -> .35f }
            val target =
                if (p.position == 0) Offset(cellPx * (1.0f + 1.5f * idx), cellPx * 10.36f)
                else cellCenter(p.position, cellPx) + (if (group.size > 1) offs[k] * cellPx else Offset.Zero)
            BoardPawn(p, target, cellPx * sizeFactor, isCurrent = idx == currentIndex)
        }
    }
}

@Composable
private fun BoardPawn(player: Player, target: Offset, sizePx: Float, isCurrent: Boolean) {
    val pos by animateOffsetAsState(target, tween(240, easing = LinearOutSlowInEasing), label = "pawn")

    val hop = remember { Animatable(0f) }
    LaunchedEffect(player.position) {
        hop.snapTo(0f)
        hop.animateTo(1f, tween(100))
        hop.animateTo(0f, tween(140))
    }


    val idle by rememberInfiniteTransition(label = "idle").animateFloat(
        initialValue = 1f, targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "idleScale",
    )
    val s = if (isCurrent) idle else 1f

    val sizeDp = with(LocalDensity.current) { sizePx.toDp() }
    PawnBadge(
        token = player.token,
        size = sizeDp,
        modifier = Modifier
            .offset {
                IntOffset(
                    (pos.x - sizePx / 2).roundToInt(),
                    (pos.y - sizePx / 2 - hop.value * sizePx * .45f).roundToInt(),
                )
            }
            .graphicsLayer { scaleX = s; scaleY = s }
            .zIndex(if (isCurrent) 2f else 1f),
        borderColor = if (isCurrent) Color(0xFF3B3355) else Color.White,
    )
}


private fun DrawScope.drawLadder(a: Offset, b: Offset, cs: Float) {
    val d = b - a
    val len = d.getDistance()
    val dir = d / len
    val nrm = Offset(-dir.y, dir.x)
    val w = cs * .17f
    val steps = max(2, (len / (cs * .38f)).toInt())
    val sh = Offset(cs * .04f, cs * .07f)
    val shadow = Color.Black.copy(alpha = .16f)


    drawLine(shadow, a + nrm * w + sh, b + nrm * w + sh, cs * .11f, StrokeCap.Round)
    drawLine(shadow, a - nrm * w + sh, b - nrm * w + sh, cs * .11f, StrokeCap.Round)


    for (i in 0..steps) {
        val c = a + d * (i / steps.toFloat())
        drawLine(Color(0xFF9C6B3A), c + nrm * w, c - nrm * w, cs * .09f, StrokeCap.Round)
        drawLine(Color(0xFFE2B070), c + nrm * w, c - nrm * w, cs * .055f, StrokeCap.Round)
    }

    listOf(1f, -1f).forEach { s ->
        drawLine(Color(0xFF8D5A2B), a + nrm * w * s, b + nrm * w * s, cs * .11f, StrokeCap.Round)
        drawLine(Color(0xFFC98B4B), a + nrm * w * s, b + nrm * w * s, cs * .05f, StrokeCap.Round)
    }
}

private fun DrawScope.drawSnake(head: Offset, tail: Offset, cs: Float, color: Color, seed: Int) {
    val d = tail - head
    val len = d.getDistance()
    val dir = d / len
    val nrm = Offset(-dir.y, dir.x)
    val waves = max(2, (len / (cs * 2.2f)).roundToInt())
    val amp = cs * .38f
    val n = 48

    val pts = List(n + 1) { i ->
        val t = i / n.toFloat()
        val envelope = sin(PI * t).toFloat()
        val phase = if (seed % 2 == 0) 1f else -1f
        head + d * t + nrm * (amp * envelope * phase * sin(2 * PI * waves * t).toFloat())
    }
    fun width(i: Int) = cs * (.29f - .23f * (i / n.toFloat()))


    val sh = Offset(cs * .04f, cs * .07f)
    for (i in 0 until n) drawLine(Color.Black.copy(alpha = .16f), pts[i] + sh, pts[i + 1] + sh, width(i) + cs * .07f, StrokeCap.Round)

    for (i in 0 until n) drawLine(color.darken(.55f), pts[i], pts[i + 1], width(i) + cs * .07f, StrokeCap.Round)

    val band = color.darken(.15f)
    for (i in 0 until n) drawLine(if ((i / 3) % 2 == 0) band else color, pts[i], pts[i + 1], width(i), StrokeCap.Round)

    val belly = color.lighten(.6f)
    for (i in 0 until n) drawLine(belly, pts[i], pts[i + 1], width(i) * .32f, StrokeCap.Round)


    val face = (pts[0] - pts[2]).let { it / it.getDistance() }
    val side = Offset(-face.y, face.x)
    val r = cs * .24f
    val base = pts[0] + face * r
    val tip = pts[0] + face * r * 2f
    val red = Color(0xFFD63031)
    drawLine(red, base, tip, cs * .04f, StrokeCap.Round)
    drawLine(red, tip, tip + (face + side * .7f) * r * .4f, cs * .035f, StrokeCap.Round)
    drawLine(red, tip, tip + (face - side * .7f) * r * .4f, cs * .035f, StrokeCap.Round)

    drawCircle(color.darken(.55f), r + cs * .035f, pts[0])
    drawCircle(color, r, pts[0])
    listOf(1f, -1f).forEach { s ->

        drawCircle(Color(0xFFFF9FB2).copy(alpha = .8f), r * .2f, pts[0] - face * r * .1f + side * (r * .72f * s))

        val e = pts[0] + face * r * .3f + side * (r * .48f * s)
        drawCircle(Color.White, r * .34f, e)
        drawCircle(Color(0xFF2D3436), r * .17f, e + face * r * .08f)
        drawCircle(Color.White, r * .06f, e + face * r * .08f - Offset(r * .04f, r * .04f))
    }
}