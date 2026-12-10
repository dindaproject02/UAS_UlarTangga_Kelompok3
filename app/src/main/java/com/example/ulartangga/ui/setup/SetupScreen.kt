package com.example.ulartangga.ui.setup

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ulartangga.model.PawnTokens
import com.example.ulartangga.model.SetupState
import com.example.ulartangga.ui.common.GameBackground
import com.example.ulartangga.ui.common.GradientButton
import com.example.ulartangga.ui.common.PawnBadge
import com.example.ulartangga.ui.theme.Ink
import com.example.ulartangga.ui.theme.Purple

@Composable
fun SetupScreen(
    state: SetupState,
    onCount: (Int) -> Unit,
    onName: (Int, String) -> Unit,
    onToken: (Int, Int) -> Unit,
    onStart: () -> Unit,
) {
    val scrollState = rememberScrollState()

    GameBackground {
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .padding(end = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Header()


                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(6.dp),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("👥 Jumlah Pemain", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Ink, modifier = Modifier.weight(1f))
                            Text("${state.count} pemain", fontSize = 13.sp, color = Ink.copy(alpha = .55f), fontWeight = FontWeight.Bold)
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1EEFF), RoundedCornerShape(20.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            (2..5).forEach { n ->
                                val selected = n == state.count
                                val bg by animateColorAsState(if (selected) Purple else Color.Transparent, label = "seg")
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(bg)
                                        .clickable { onCount(n) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "$n", fontSize = 22.sp, fontWeight = FontWeight.Black,
                                        color = if (selected) Color.White else Ink,
                                    )
                                }
                            }
                        }
                    }
                }


                Column(
                    Modifier.fillMaxWidth().animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    for (i in 0 until state.count) {
                        PlayerCard(i, state, onName, onToken)
                    }
                }

                GradientButton(
                    text = "MULAI BERMAIN 🚀",
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 20.sp,
                    pulse = true,
                )
                Spacer(Modifier.height(8.dp))
            }


            if (scrollState.maxValue > 0) {
                val progress = scrollState.value.toFloat() / scrollState.maxValue
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(end = 4.dp, top = 16.dp, bottom = 16.dp)
                        .fillMaxHeight()
                        .width(6.dp)
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(3.dp))
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.3f)
                            .graphicsLayer {
                                val trackHeight = size.height
                                val thumbHeight = trackHeight * 0.3f
                                translationY = progress * (trackHeight - thumbHeight)
                            }
                            .background(Purple, RoundedCornerShape(3.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun Header() {
    val t = rememberInfiniteTransition(label = "wiggle")
    val wig by t.animateFloat(
        initialValue = -8f, targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wig",
    )
    val glow = TextStyle(shadow = Shadow(Color(0x66000000), Offset(0f, 6f), 14f))
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("🪜", fontSize = 40.sp, modifier = Modifier.rotate(wig))
            Text("🎲", fontSize = 40.sp, modifier = Modifier.rotate(-wig))
            Text("🐍", fontSize = 40.sp, modifier = Modifier.rotate(wig))
        }
        Text("Ular Tangga", fontSize = 42.sp, fontWeight = FontWeight.Black, color = Color.White, style = glow)
        Text("Siapa yang lebih dulu sampai petak 100?", color = Color.White.copy(alpha = .9f), fontSize = 14.sp)
    }
}

@Composable
private fun PlayerCard(
    i: Int,
    state: SetupState,
    onName: (Int, String) -> Unit,
    onToken: (Int, Int) -> Unit,
) {
    val token = PawnTokens[state.tokens[i]]
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(3.dp, token.color),
        elevation = CardDefaults.cardElevation(6.dp),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PawnBadge(token, 56.dp)
                Column(Modifier.weight(1f)) {
                    Text("PEMAIN ${i + 1}", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Ink.copy(alpha = .5f))
                    OutlinedTextField(
                        value = state.names[i],
                        onValueChange = { onName(i, it) },
                        placeholder = { Text("Pemain ${i + 1}") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = token.color,
                            unfocusedBorderColor = Color(0xFFE2DEF3),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Text("Pilih pion", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink.copy(alpha = .55f))
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PawnTokens.forEachIndexed { t, option ->
                    val takenByOther = (0 until state.count).any { it != i && state.tokens[it] == t }
                    val selected = state.tokens[i] == t
                    val sc by animateFloatAsState(if (selected) 1.15f else 1f, label = "tok")
                    Box(
                        Modifier
                            .size(38.dp)
                            .scale(sc)
                            .alpha(if (takenByOther) .25f else 1f)
                            .clip(CircleShape)
                            .background(option.color)
                            .border(if (selected) 3.dp else 1.5.dp, if (selected) Ink else Color.White, CircleShape)
                            .clickable(enabled = !takenByOther) { onToken(i, t) },
                        contentAlignment = Alignment.Center,
                    ) { Text(option.emoji, fontSize = 18.sp) }
                }
            }
        }
    }
}
