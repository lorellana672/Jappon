package com.example.jappon.ui

enum class AppScreen {
    Home,
    Read,
    Draw
}

data class MainUiState(
    val currentScreen: AppScreen = AppScreen.Home,
    val readSessionId: Int = 0,
    val drawSessionId: Int = 0
)
