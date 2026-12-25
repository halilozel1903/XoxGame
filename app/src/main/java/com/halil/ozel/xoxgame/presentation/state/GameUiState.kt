package com.halil.ozel.xoxgame.presentation.state

import com.halil.ozel.xoxgame.domain.model.Board
import com.halil.ozel.xoxgame.domain.model.Player

data class GameUiState(
    val board: Board,
    val wins: Map<Player, Int> = emptyMap(),
    val isResultVisible: Boolean = false
)
