package com.halil.ozel.xoxgame.domain.repository

import com.halil.ozel.xoxgame.domain.model.Board

interface GameRepository {
    fun getBoard(): Board
    fun makeMove(row: Int, col: Int): Board
    fun resetGame(): Board
}
