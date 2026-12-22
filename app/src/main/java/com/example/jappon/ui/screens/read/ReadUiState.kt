package com.example.jappon.ui.screens.read

import com.example.jappon.data.KanjiEntry

data class ReadUiState(
    val entries: List<KanjiEntry> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val hasFlippedOnce: Boolean = false,
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false
) {
    val currentEntry: KanjiEntry?
        get() = entries.getOrNull(currentIndex)
}
