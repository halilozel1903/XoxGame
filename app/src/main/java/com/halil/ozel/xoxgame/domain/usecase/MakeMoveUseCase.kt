package com.halil.ozel.xoxgame.domain.usecase

import com.halil.ozel.xoxgame.domain.model.Board
import com.halil.ozel.xoxgame.domain.repository.GameRepository

class MakeMoveUseCase(private val repository: GameRepository) {
    operator fun invoke(row: Int, col: Int): Board = repository.makeMove(row, col)
}
