package com.halil.ozel.xoxgame.data

import com.halil.ozel.xoxgame.domain.model.Board
import com.halil.ozel.xoxgame.domain.repository.GameRepository

class GameRepositoryImpl : GameRepository {
    private var board: Board = Board.empty()

    override fun getBoard(): Board = board

    override fun makeMove(row: Int, col: Int): Board {
        board = board.play(row, col)
        return board
    }

    override fun resetGame(): Board {
        board = Board.empty()
        return board
    }
}
