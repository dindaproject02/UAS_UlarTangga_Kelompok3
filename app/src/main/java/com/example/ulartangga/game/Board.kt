package com.example.ulartangga.game

import com.example.ulartangga.model.BoardItem
import com.example.ulartangga.model.ItemType.LADDER
import com.example.ulartangga.model.ItemType.SNAKE

object Board {
    const val SIZE = 10
    const val LAST = 100

    val items = listOf(

        BoardItem(LADDER, 4, 14),
        BoardItem(LADDER, 9, 31),
        BoardItem(LADDER, 20, 38),
        BoardItem(LADDER, 28, 84),
        BoardItem(LADDER, 40, 59),
        BoardItem(LADDER, 51, 67),
        BoardItem(LADDER, 63, 81),

        BoardItem(SNAKE, 17, 7),
        BoardItem(SNAKE, 54, 34),
        BoardItem(SNAKE, 62, 19),
        BoardItem(SNAKE, 64, 60),
        BoardItem(SNAKE, 87, 24),
        BoardItem(SNAKE, 93, 73),
        BoardItem(SNAKE, 95, 75),
        BoardItem(SNAKE, 99, 78),
    )

    private val byStart = items.associateBy { it.start }
    fun itemAt(cell: Int): BoardItem? = byStart[cell]

    /** Kolom (0..9, kiri ke kanan) dengan pola zig-zag boustrophedon. */
    fun col(cell: Int): Int {
        val i = cell - 1
        val c = i % SIZE
        return if ((i / SIZE) % 2 == 0) c else SIZE - 1 - c
    }

    /** Baris dihitung dari atas (0 = baris teratas, berisi 91..100). */
    fun rowFromTop(cell: Int): Int = SIZE - 1 - (cell - 1) / SIZE
}