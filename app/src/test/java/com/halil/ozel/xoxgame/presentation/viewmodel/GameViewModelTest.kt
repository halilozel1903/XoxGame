package com.halil.ozel.xoxgame.presentation.viewmodel

import com.halil.ozel.xoxgame.data.GameRepositoryImpl
import com.halil.ozel.xoxgame.domain.model.Player
import com.halil.ozel.xoxgame.domain.repository.GameRepository
import com.halil.ozel.xoxgame.domain.usecase.GetBoardUseCase
import com.halil.ozel.xoxgame.domain.usecase.MakeMoveUseCase
import com.halil.ozel.xoxgame.domain.usecase.ResetGameUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {

    private val viewModel = viewModel(GameRepositoryImpl())
    private val state get() = viewModel.uiState.value

    @Test
    fun playersTakeTurns() {
        assertEquals(Player.X, state.board.currentPlayer)
        viewModel.play(0 to 0)
        assertEquals(Player.O, state.board.currentPlayer)
        viewModel.play(0 to 0)
        assertEquals("A tap on a taken cell is not a move", Player.O, state.board.currentPlayer)
    }

    @Test
    fun aNewViewModelContinuesWithTheRightPlayer() {
        val repository = GameRepositoryImpl()
        viewModel(repository).play(0 to 0)
        assertEquals(Player.O, viewModel(repository).uiState.value.board.currentPlayer)
    }

    @Test
    fun aWinIsCountedOnceAndEndsTheGame() {
        viewModel.play(0 to 0, 1 to 0, 0 to 1, 1 to 1, 0 to 2)
        assertEquals(Player.X, state.board.winner)
        assertTrue(state.isResultVisible)
        val finished = state.board
        viewModel.play(2 to 2)
        assertEquals(finished, state.board)
        assertEquals(mapOf(Player.X to 1), state.wins)
    }

    @Test
    fun theScoreSurvivesANewGame() {
        viewModel.play(0 to 0, 1 to 0, 0 to 1, 1 to 1, 0 to 2)
        viewModel.resetGame()
        assertFalse(state.board.hasMarks)
        assertFalse(state.isResultVisible)
        assertEquals(1, state.wins[Player.X])
    }

    @Test
    fun closingTheDialogKeepsTheBoard() {
        viewModel.play(0 to 0, 1 to 0, 0 to 1, 1 to 1, 0 to 2)
        viewModel.dismissResult()
        assertFalse(state.isResultVisible)
        assertEquals(Player.X, state.board.winner)
    }

    private fun viewModel(repository: GameRepository) = GameViewModel(
        GetBoardUseCase(repository),
        MakeMoveUseCase(repository),
        ResetGameUseCase(repository)
    )

    private fun GameViewModel.play(vararg cells: Pair<Int, Int>) =
        cells.forEach { (row, col) -> onCellClicked(row, col) }
}
