package com.halil.ozel.xoxgame.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.halil.ozel.xoxgame.data.GameRepositoryImpl
import com.halil.ozel.xoxgame.domain.usecase.GetBoardUseCase
import com.halil.ozel.xoxgame.domain.usecase.MakeMoveUseCase
import com.halil.ozel.xoxgame.domain.usecase.ResetGameUseCase
import com.halil.ozel.xoxgame.presentation.viewmodel.GameViewModel

object AppModule {
    val gameViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            // One repository per ViewModel: the board and the score live equally long.
            val repository = GameRepositoryImpl()
            GameViewModel(
                getBoardUseCase = GetBoardUseCase(repository),
                makeMoveUseCase = MakeMoveUseCase(repository),
                resetGameUseCase = ResetGameUseCase(repository)
            )
        }
    }
}
