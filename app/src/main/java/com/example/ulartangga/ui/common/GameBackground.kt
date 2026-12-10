package com.example.ulartangga.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun GameBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF6C63FF), Color(0xFF8E9BFF), Color(0xFF9AD8FF))
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = .10f), size.width * .55f, Offset(size.width * .95f, size.height * .05f))
            drawCircle(Color.White.copy(alpha = .08f), size.width * .45f, Offset(0f, size.height * .55f))
            drawCircle(Color(0xFFFFD66B).copy(alpha = .18f), size.width * .25f, Offset(size.width * .15f, size.height * .12f))
            drawCircle(Color.White.copy(alpha = .10f), size.width * .35f, Offset(size.width * .9f, size.height * .95f))
        }
        content()
    }
}