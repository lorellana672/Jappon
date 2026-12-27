package com.example.jappon.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MainUiState(
            currentScreen = savedStateHandle.get<String>(KEY_CURRENT_SCREEN)
                ?.let { runCatching { AppScreen.valueOf(it) }.getOrNull() }
                ?: AppScreen.Home
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun navigateTo(screen: AppScreen) {
        savedStateHandle[KEY_CURRENT_SCREEN] = screen.name
        _uiState.update { state ->
            state.copy(
                currentScreen = screen,
                readSessionId = if (screen == AppScreen.Read && state.currentScreen != AppScreen.Read) {
                    state.readSessionId + 1
                } else {
                    state.readSessionId
                },
                drawSessionId = if (screen == AppScreen.Draw && state.currentScreen != AppScreen.Draw) {
                    state.drawSessionId + 1
                } else {
                    state.drawSessionId
                }
            )
        }
    }

    fun navigateBack() {
        navigateTo(AppScreen.Home)
    }

    private companion object {
        const val KEY_CURRENT_SCREEN = "current_screen"
    }
}
