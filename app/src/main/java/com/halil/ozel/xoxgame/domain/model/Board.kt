package com.halil.ozel.xoxgame.domain.model

import androidx.compose.foundation.layout.size

/** One position of the game. Everything else, such as whose turn it is, follows from the cells. */
data class Board(
    val cells: List<List<Player?>>
) {
    init {
        require(cells.size == SIZE && cells.all { it.size == SIZE }) {
            "Board must be a ${SIZE}x${SIZE} grid"
        }
    }

    fun cell(row: Int, col: Int): Player? = cells[row][col]

    /** The three cells of the finished row, column or diagonal, or an empty set. */
    val winningLine: Set<Cell>
        get() = lines.firstOrNull { line ->
            val first = line.first()
            val player = cell(first.row, first.col)
            player != null && line.all { cell(it.row, it.col) == player }
        }.orEmpty().toSet()

    val winner: Player?
        get() = winningLine.firstOrNull()?.let { cell(it.row, it.col) }

    val isFull: Boolean
        get() = cells.all { row -> row.all { it != null } }

    val isDraw: Boolean
        get() = winner == null && isFull

    val isOver: Boolean
        get() = winner != null || isFull

    val hasMarks: Boolean
        get() = cells.any { row -> row.any { it != null } }

    /** X always starts, so it is O's turn exactly when X has one mark more. */
    val currentPlayer: Player
        get() {
            val marks = cells.flatten()
            return if (marks.count { it == Player.X } > marks.count { it == Player.O }) Player.O else Player.X
        }

    /** The board after the current player marks this cell. A move that is not allowed changes nothing. */
    fun play(row: Int, col: Int): Board {
        if (isOver || cell(row, col) != null) return this
        val player = currentPlayer
        return Board(
            cells.mapIndexed { r, line ->
                line.mapIndexed { c, mark -> if (r == row && c == col) player else mark }
            }
        )
    }

    companion object {
        const val SIZE = 3

        private val lines: List<List<Cell>> = buildList {
            for (index in 0 until SIZE) {
                add(List(SIZE) { Cell(index, it) })
                add(List(SIZE) { Cell(it, index) })
            }
            add(List(SIZE) { Cell(it, it) })
            add(List(SIZE) { Cell(it, SIZE - 1 - it) })
        }

        fun empty() = Board(List(SIZE) { List(SIZE) { null } })
    }
}

data class Cell(val row: Int, val col: Int)
