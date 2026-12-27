package com.example.jappon.ui.screens.draw

import androidx.compose.ui.geometry.Offset
import com.example.jappon.data.KanjiEntry

data class DrawUiState(
    val entries: List<KanjiEntry> = emptyList(),
    val currentIndex: Int = 0,
    val isHintVisible: Boolean = false,
    val isRevealed: Boolean = false,
    val strokes: List<List<Offset>> = emptyList(),
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false
) {
    val currentEntry: KanjiEntry?
        get() = entries.getOrNull(currentIndex)

    val hasStrokes: Boolean
        get() = strokes.isNotEmpty()
}
