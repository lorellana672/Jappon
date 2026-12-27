package com.example.jappon.ui.screens.draw

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.jappon.data.AssetsKanjiRepository
import com.example.jappon.data.KanjiEntry
import com.example.jappon.data.KanjiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DrawViewModel(
    private val repository: KanjiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DrawUiState())
    val uiState: StateFlow<DrawUiState> = _uiState.asStateFlow()

    private var lastSessionId: Int = -1

    init {
        loadEntries()
    }

    private fun loadEntries() {
        viewModelScope.launch {
            runCatching { repository.getKanjiEntries() }
                .onSuccess { entries ->
                    _uiState.update {
                        it.copy(
                            entries = entries.shuffled(),
                            currentIndex = 0,
                            isHintVisible = false,
                            isRevealed = false,
                            strokes = emptyList(),
                            isLoading = false,
                            loadFailed = false
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadFailed = true
                        )
                    }
                }
        }
    }

    fun startNewSessionIfNeeded(sessionId: Int) {
        if (sessionId == lastSessionId) return
        lastSessionId = sessionId

        _uiState.update { state ->
            if (state.entries.isEmpty()) return@update state
            state.copy(
                entries = state.entries.shuffledAvoidingFirst(state.currentEntry),
                currentIndex = 0,
                isHintVisible = false,
                isRevealed = false,
                strokes = emptyList()
            )
        }
    }

    fun onHintClick() {
        _uiState.update { state ->
            if (state.currentEntry == null) return@update state
            state.copy(isHintVisible = !state.isHintVisible)
        }
    }

    fun onStrokeFinished(points: List<Offset>) {
        if (points.isEmpty()) return
        _uiState.update { state ->
            state.copy(strokes = state.strokes + listOf(points))
        }
    }

    fun onUndoLastStroke() {
        _uiState.update { state ->
            if (state.strokes.isEmpty()) return@update state
            state.copy(strokes = state.strokes.dropLast(1))
        }
    }

    fun onClearAllStrokes() {
        _uiState.update { state ->
            if (state.strokes.isEmpty()) return@update state
            state.copy(strokes = emptyList())
        }
    }

    fun onPrimaryActionClick() {
        _uiState.update { state ->
            if (state.entries.isEmpty()) return@update state
            if (!state.isRevealed) {
                return@update state.copy(isRevealed = true)
            }

            val nextIndex = state.currentIndex + 1
            if (nextIndex < state.entries.size) {
                state.copy(
                    currentIndex = nextIndex,
                    isHintVisible = false,
                    isRevealed = false,
                    strokes = emptyList()
                )
            } else {
                state.copy(
                    entries = state.entries.shuffledAvoidingFirst(state.currentEntry),
                    currentIndex = 0,
                    isHintVisible = false,
                    isRevealed = false,
                    strokes = emptyList()
                )
            }
        }
    }

    private fun List<KanjiEntry>.shuffledAvoidingFirst(previous: KanjiEntry?): List<KanjiEntry> {
        if (size <= 1) return this
        val shuffled = shuffled()
        return if (previous != null && shuffled.first() == previous) {
            shuffled.drop(1) + shuffled.first()
        } else {
            shuffled
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(DrawViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return DrawViewModel(AssetsKanjiRepository(appContext)) as T
                }
            }
        }
    }
}
