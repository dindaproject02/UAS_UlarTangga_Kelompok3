package com.example.ulartangga.model

import androidx.compose.ui.graphics.Color

/** Pilihan pion: warna + ikon. Dipakai unik per pemain. */
data class PawnToken(val name: String, val color: Color, val emoji: String)

val PawnTokens = listOf(
    PawnToken("Merah", Color(0xFFFF6B6B), "🐱"),
    PawnToken("Biru", Color(0xFF4DABF7), "🐶"),
    PawnToken("Hijau", Color(0xFF51CF66), "🐸"),
    PawnToken("Kuning", Color(0xFFFFC53D), "🐥"),
    PawnToken("Ungu", Color(0xFFB197FC), "🦄"),
    PawnToken("Oranye", Color(0xFFFF922B), "🦊"),
    PawnToken("Tosca", Color(0xFF20C997), "🐼"),
    PawnToken("Pink", Color(0xFFF783AC), "🐰"),
)

/** position 0 = belum masuk papan (di area START). */
data class Player(
    val id: Int,
    val name: String,
    val tokenIndex: Int,
    val position: Int = 0,
) {
    val token: PawnToken get() = PawnTokens[tokenIndex]
}

enum class ItemType { SNAKE, LADDER }

/** start = petak tempat bertemu ular/tangga, end = petak tujuan. */
data class BoardItem(val type: ItemType, val start: Int, val end: Int)

data class SetupState(
    val count: Int = 2,
    val names: List<String> = List(5) { "" },
    val tokens: List<Int> = listOf(0, 1, 2, 3, 4),
)

data class GameState(
    val started: Boolean = false,
    val players: List<Player> = emptyList(),
    val currentIndex: Int = 0,
    val diceValue: Int = 1,
    val isRolling: Boolean = false,
    val isBusy: Boolean = false,      // dadu berputar / pion bergerak
    val logs: List<String> = emptyList(),
    val winner: Player? = null,
)