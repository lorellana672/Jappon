package com.example.jappon.ui.screens.read

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ReadViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ReadUiState())
    val uiState: StateFlow<ReadUiState> = _uiState.asStateFlow()

    fun onCardClick() {
        _uiState.update { state ->
            state.copy(
                isFlipped = !state.isFlipped,
                hasFlippedOnce = true
            )
        }
    }

    fun onNextClick() {
        _uiState.update { state ->
            state.copy(
                isFlipped = false,
                hasFlippedOnce = false
            )
        }
    }
}
