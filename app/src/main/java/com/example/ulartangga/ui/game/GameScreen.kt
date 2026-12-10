package com.example.ulartangga.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ulartangga.model.GameState
import com.example.ulartangga.ui.common.GameBackground
import com.example.ulartangga.ui.common.GradientButton
import com.example.ulartangga.ui.common.PawnBadge
import com.example.ulartangga.ui.theme.DeepPurple
import com.example.ulartangga.ui.theme.Ink

@Composable
fun GameScreen(
    state: GameState,
    onRoll: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit,
) {
    BackHandler(onBack = onExit)
    val current = state.players.getOrNull(state.currentIndex)

    GameBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TopBar(onRestart, onExit)
            ScoreBoard(state)

            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val pad = 6.dp
                val cell = minOf((maxWidth - pad * 2) / 10, (maxHeight - pad * 2) / 10.7f)
                Box(
                    Modifier
                        .shadow(12.dp, RoundedCornerShape(22.dp))
                        .background(DeepPurple, RoundedCornerShape(22.dp))
                        .padding(pad)
                ) {
                    BoardView(state.players, state.currentIndex, cell)
                }
            }

            LogPanel(state.logs.takeLast(2))
            ControlCard(state, current?.name.orEmpty(), current?.token?.color ?: Ink, onRoll)
        }
    }

    state.winner?.let { w -> WinnerDialog(w.name, w, onRestart, onExit) }
}

@Composable
private fun TopBar(onRestart: () -> Unit, onExit: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "🐍 Ular Tangga 🪜",
            fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color.White,
            style = TextStyle(shadow = Shadow(Color(0x55000000), Offset(0f, 4f), 8f)),
            modifier = Modifier.weight(1f),
        )
        PillButton("↻ Ulang", onRestart)
        Spacer(Modifier.width(6.dp))
        PillButton("✕ Keluar", onExit)
    }
}

@Composable
private fun PillButton(text: String, onClick: () -> Unit) {
    Text(
        text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp,
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = .25f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    )
}

@Composable
private fun ScoreBoard(state: GameState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        state.players.forEachIndexed { i, p ->
            val active = i == state.currentIndex && state.winner == null
            val sc by animateFloatAsState(if (active) 1.06f else 0.96f, label = "turn")
            val prog by animateFloatAsState(p.position / 100f, tween(300), label = "prog")
            Column(
                Modifier
                    .weight(1f)
                    .scale(sc)
                    .shadow(if (active) 8.dp else 2.dp, RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = if (active) 1f else .8f), RoundedCornerShape(18.dp))
                    .border(
                        if (active) 3.dp else 0.dp,
                        if (active) p.token.color else Color.Transparent,
                        RoundedCornerShape(18.dp),
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PawnBadge(p.token, 30.dp)
                Text(
                    p.name, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.ExtraBold, color = Ink,
                )
                Text(
                    if (p.position == 0) "START" else "📍 ${p.position}",
                    fontSize = 10.sp, color = Ink.copy(alpha = .6f),
                )
                Spacer(Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { prog },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = p.token.color,
                    trackColor = Color(0xFFE9E6F5),
                )
            }
        }
    }
}

@Composable
private fun LogPanel(logs: List<String>) {
    Column(
        Modifier
            .fillMaxWidth()
            .animateContentSize()
            .background(Color.White.copy(alpha = .9f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        logs.forEachIndexed { i, msg ->
            val latest = i == logs.lastIndex
            Text(
                msg,
                fontSize = if (latest) 14.sp else 12.sp,
                fontWeight = if (latest) FontWeight.ExtraBold else FontWeight.Medium,
                color = Ink.copy(alpha = if (latest) 1f else .5f),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ControlCard(state: GameState, name: String, tokenColor: Color, onRoll: () -> Unit) {
    val nameColor by animateColorAsState(tokenColor, label = "nameColor")
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(28.dp))
            .background(Color.White, RoundedCornerShape(28.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        DiceView(state.diceValue, state.isRolling)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("GILIRAN", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Ink.copy(alpha = .45f))
            Text(
                name, fontSize = 20.sp, fontWeight = FontWeight.Black, color = nameColor,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            GradientButton(
                text = if (state.isBusy) "Tunggu…" else "KOCOK DADU 🎲",
                onClick = onRoll,
                enabled = !state.isBusy && state.winner == null,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 15.sp,
                pulse = true,
            )
        }
    }
}

@Composable
private fun WinnerDialog(
    name: String,
    winner: com.example.ulartangga.model.Player,
    onRestart: () -> Unit,
    onExit: () -> Unit,
) {
    val bounce by rememberInfiniteTransition(label = "trophy").animateFloat(
        initialValue = 1f, targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "bounce",
    )
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Confetti(Modifier.fillMaxSize())
            Card(
                Modifier.padding(32.dp).fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(16.dp),
            ) {
                Column(
                    Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("🏆", fontSize = 56.sp, modifier = Modifier.scale(bounce))
                    Text("SELAMAT!", fontSize = 28.sp, fontWeight = FontWeight.Black, color = DeepPurple)
                    PawnBadge(winner.token, 84.dp)
                    Text(
                        "$name menang!", fontSize = 22.sp, fontWeight = FontWeight.Black,
                        color = Ink, textAlign = TextAlign.Center,
                    )
                    Text(
                        "Berhasil mencapai petak 100 lebih dulu 🎉",
                        fontSize = 13.sp, color = Ink.copy(alpha = .6f), textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    GradientButton("MAIN LAGI 🔁", onRestart, Modifier.fillMaxWidth())
                    TextButton(onClick = onExit) { Text("Menu Utama", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}