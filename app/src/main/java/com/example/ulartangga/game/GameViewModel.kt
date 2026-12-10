package com.example.ulartangga.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ulartangga.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel : ViewModel() {

    private val _setup = MutableStateFlow(SetupState())
    val setup: StateFlow<SetupState> = _setup.asStateFlow()

    private val _game = MutableStateFlow(GameState())
    val game: StateFlow<GameState> = _game.asStateFlow()

    private var job: Job? = null


    fun setCount(n: Int) = _setup.update { it.copy(count = n.coerceIn(2, 5)) }

    fun setName(i: Int, name: String) = _setup.update { s ->
        s.copy(names = s.names.toMutableList().also { it[i] = name.take(12) })
    }

    /** Token unik: jika dipakai pemain aktif lain -> ditolak; jika dipakai pemain tersembunyi -> ditukar. */
    fun setToken(i: Int, token: Int) = _setup.update { s ->
        val other = s.tokens.indices.firstOrNull { it != i && s.tokens[it] == token }
        if (other != null && other < s.count) return@update s
        val list = s.tokens.toMutableList()
        if (other != null) list[other] = list[i]
        list[i] = token
        s.copy(tokens = list)
    }

    fun startGame() {
        val s = _setup.value
        val players = (0 until s.count).map { i ->
            Player(i, s.names[i].trim().ifBlank { "Pemain ${i + 1}" }, s.tokens[i])
        }
        _game.value = newGame(players)
    }

    fun restart() {
        job?.cancel()
        _game.value = newGame(_game.value.players.map { it.copy(position = 0) })
    }

    fun backToSetup() {
        job?.cancel()
        _game.value = GameState()
    }

    private fun newGame(players: List<Player>) = GameState(
        started = true,
        players = players,
        logs = listOf("Permainan dimulai! Giliran ${players.first().name} 🎲"),
    )


    fun rollDice() {
        val s = _game.value
        if (!s.started || s.isBusy || s.winner != null) return

        job = viewModelScope.launch {
            update { it.copy(isBusy = true, isRolling = true) }


            repeat(12) {
                update { s -> s.copy(diceValue = Random.nextInt(1, 7)) }
                delay(70)
            }
            val dice = Random.nextInt(1, 7)
            update { it.copy(diceValue = dice, isRolling = false) }
            delay(250)

            val idx = _game.value.currentIndex
            val player = _game.value.players[idx]
            log("${player.name} melempar dadu: $dice")


            var pos = player.position
            var dir = 1
            var bounced = false
            repeat(dice) {
                if (pos == Board.LAST) { dir = -1; bounced = true }
                pos += dir
                setPosition(idx, pos)
                delay(260)
            }
            if (bounced) log("${player.name} memantul mundur ke petak $pos ↩️")


            if (pos == Board.LAST) {
                update { s -> s.copy(winner = s.players[idx], isBusy = false) }
                log("🏆 ${player.name} mencapai petak 100!")
                return@launch
            }

            // Ular / tangga
            Board.itemAt(pos)?.let { item ->
                delay(300)
                setPosition(idx, item.end)
                if (item.type == ItemType.LADDER)
                    log("🪜 ${player.name} naik tangga: ${item.start} → ${item.end}")
                else
                    log("🐍 ${player.name} digigit ular: ${item.start} → ${item.end}")
                delay(600)
            }

            if (dice == 6) {
                log("🎉 ${player.name} dapat bonus lempar lagi!")
                update { it.copy(isBusy = false) }
            } else {
                update { s ->
                    val next = (s.currentIndex + 1) % s.players.size
                    s.copy(currentIndex = next, isBusy = false)
                        .withLog("Giliran ${s.players[next].name} 🎲")
                }
            }
        }
    }

    private fun update(f: (GameState) -> GameState) = _game.update(f)
    private fun log(msg: String) = update { it.withLog(msg) }
    private fun GameState.withLog(msg: String) = copy(logs = (logs + msg).takeLast(50))

    private fun setPosition(idx: Int, pos: Int) = update { s ->
        s.copy(players = s.players.mapIndexed { i, p -> if (i == idx) p.copy(position = pos) else p })
    }
}