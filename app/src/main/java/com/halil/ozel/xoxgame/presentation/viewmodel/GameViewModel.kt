package com.halil.ozel.xoxgame.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.halil.ozel.xoxgame.domain.usecase.GetBoardUseCase
import com.halil.ozel.xoxgame.domain.usecase.MakeMoveUseCase
import com.halil.ozel.xoxgame.domain.usecase.ResetGameUseCase
import com.halil.ozel.xoxgame.presentation.state.GameUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel(
    getBoardUseCase: GetBoardUseCase,
    private val makeMoveUseCase: MakeMoveUseCase,
    private val resetGameUseCase: ResetGameUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState(getBoardUseCase()))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun onCellClicked(row: Int, col: Int) {
        if (_uiState.value.board.isOver) return
        val board = makeMoveUseCase(row, col)
        _uiState.update { state ->
            val winner = board.winner
            state.copy(
                board = board,
                wins = if (winner == null) state.wins else state.wins + (winner to state.wins.getOrDefault(winner, 0) + 1),
                isResultVisible = board.isOver
            )
        }
    }

    /** Closes the dialog and leaves the finished board on screen. */
    fun dismissResult() = _uiState.update { it.copy(isResultVisible = false) }

    fun resetGame() {
        val board = resetGameUseCase()
        _uiState.update { it.copy(board = board, isResultVisible = false) }
    }
}
