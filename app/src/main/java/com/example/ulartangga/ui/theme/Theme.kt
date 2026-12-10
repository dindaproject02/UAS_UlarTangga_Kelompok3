package com.example.ulartangga.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF3B3355)
val Purple = Color(0xFF6C5CE7)
val DeepPurple = Color(0xFF4B3FB0)
val Coral = Color(0xFFFF7A8A)
val Sunny = Color(0xFFFFB347)
val Cream = Color(0xFFFFF4DC)
val Sky = Color(0xFFD9F0FF)

private val Scheme = lightColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    secondary = Coral,
    background = Cream,
    surface = Color.White,
    onSurface = Ink,
)

@Composable
fun UlarTanggaTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Scheme, content = content)