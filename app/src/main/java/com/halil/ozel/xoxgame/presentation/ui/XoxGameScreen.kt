package com.halil.ozel.xoxgame.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.halil.ozel.xoxgame.R
import com.halil.ozel.xoxgame.di.AppModule
import com.halil.ozel.xoxgame.domain.model.Board
import com.halil.ozel.xoxgame.domain.model.Cell
import com.halil.ozel.xoxgame.domain.model.Player
import com.halil.ozel.xoxgame.presentation.state.GameUiState
import com.halil.ozel.xoxgame.presentation.viewmodel.GameViewModel
import com.halil.ozel.xoxgame.ui.theme.XoxGameTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XoxGameScreen(
    viewModel: GameViewModel = viewModel(factory = AppModule.gameViewModelFactory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text(stringResource(R.string.game_title)) }) }
    ) { padding ->
        GameContent(uiState, viewModel::onCellClicked, viewModel::resetGame, Modifier.padding(padding))
    }

    if (uiState.isResultVisible) {
        ResultDialog(uiState.board, onPlayAgain = viewModel::resetGame, onDismiss = viewModel::dismissResult)
    }
}

@Composable
private fun GameContent(
    uiState: GameUiState,
    onCellClicked: (Int, Int) -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Player.entries.forEach { player ->
                Score(player, uiState.wins[player] ?: 0, isTurn = !uiState.board.isOver && uiState.board.currentPlayer == player)
            }
        }
        BoardGrid(uiState.board, onCellClicked)
        Text(
            text = status(uiState.board),
            style = MaterialTheme.typography.titleLarge,
            // Screen readers announce the next player after every move.
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        Button(onClick = onRestart, enabled = uiState.board.hasMarks) {
            Text(stringResource(R.string.restart))
        }
    }
}

@Composable
private fun Score(player: Player, wins: Int, isTurn: Boolean) {
    val container = if (isTurn) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer
    Surface(color = container, shape = RoundedCornerShape(16.dp)) {
        Column(
            modifier = Modifier.width(120.dp).padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(player.name, style = MaterialTheme.typography.titleLarge, color = markColor(player))
            Text(pluralStringResource(R.plurals.wins, wins, wins), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun BoardGrid(board: Board, onCellClicked: (Int, Int) -> Unit) {
    val winningLine = board.winningLine
    Column(
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (row in 0 until Board.SIZE) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (col in 0 until Board.SIZE) {
                    BoardCell(
                        mark = board.cell(row, col),
                        description = cellDescription(board, row, col),
                        isWinning = Cell(row, col) in winningLine,
                        isEnabled = !board.isOver && board.cell(row, col) == null,
                        onClick = { onCellClicked(row, col) },
                        modifier = Modifier.weight(1f).aspectRatio(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardCell(
    mark: Player?,
    description: String,
    isWinning: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = if (isWinning) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    Surface(
        onClick = onClick,
        enabled = isEnabled,
        color = container,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.semantics { contentDescription = description }
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (mark != null) {
                Text(
                    text = mark.name,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isWinning) contentColorFor(container) else markColor(mark)
                )
            }
        }
    }
}

@Composable
private fun ResultDialog(board: Board, onPlayAgain: () -> Unit, onDismiss: () -> Unit) {
    val winner = board.winner
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onPlayAgain) { Text(stringResource(R.string.play_again)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.show_board)) } },
        title = { Text(stringResource(if (winner != null) R.string.game_over else R.string.draw_title)) },
        text = {
            Text(if (winner != null) stringResource(R.string.winner_message, winner.name) else stringResource(R.string.draw_message))
        }
    )
}

@Composable
private fun status(board: Board): String {
    val winner = board.winner
    return when {
        winner != null -> stringResource(R.string.winner_status, winner.name)
        board.isDraw -> stringResource(R.string.draw_status)
        else -> stringResource(R.string.next_player, board.currentPlayer.name)
    }
}

@Composable
private fun cellDescription(board: Board, row: Int, col: Int): String {
    val mark = board.cell(row, col)?.name ?: stringResource(R.string.empty_cell)
    return stringResource(R.string.cell_description, row + 1, col + 1, mark)
}

@Composable
private fun markColor(player: Player): Color = when (player) {
    Player.X -> MaterialTheme.colorScheme.primary
    Player.O -> MaterialTheme.colorScheme.error
}

@Preview
@Composable
private fun GamePreview() {
    val board = Board.empty().play(1, 1).play(0, 0).play(2, 0)
    XoxGameTheme { Surface { GameContent(GameUiState(board), { _, _ -> }, {}) } }
}
