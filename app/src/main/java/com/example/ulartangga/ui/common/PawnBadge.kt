package com.example.ulartangga.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ulartangga.model.PawnToken

@Composable
fun PawnBadge(
    token: PawnToken,
    size: Dp,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.White,
    borderWidth: Dp = 2.5.dp,
) {
    val fontSize = with(LocalDensity.current) { (size * 0.55f).toSp() }
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(token.color)
            .drawBehind {
                // kilau kecil di kiri atas supaya terlihat glossy
                drawCircle(
                    Color.White.copy(alpha = .35f),
                    radius = this.size.width * .16f,
                    center = Offset(this.size.width * .30f, this.size.height * .28f),
                )
            }
            .border(borderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) { Text(token.emoji, fontSize = fontSize) }
}