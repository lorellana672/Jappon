package com.example.jappon.ui.screens.read

import android.content.Context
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

class ReadViewModel(
    private val repository: KanjiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReadUiState())
    val uiState: StateFlow<ReadUiState> = _uiState.asStateFlow()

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
                            isFlipped = false,
                            hasFlippedOnce = false,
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
                isFlipped = false,
                hasFlippedOnce = false
            )
        }
    }

    fun onCardClick() {
        _uiState.update { state ->
            if (state.currentEntry == null) return@update state
            state.copy(
                isFlipped = !state.isFlipped,
                hasFlippedOnce = true
            )
        }
    }

    fun onNextClick() {
        _uiState.update { state ->
            if (state.entries.isEmpty()) return@update state
            val nextIndex = state.currentIndex + 1
            if (nextIndex < state.entries.size) {
                state.copy(
                    currentIndex = nextIndex,
                    isFlipped = false,
                    hasFlippedOnce = false
                )
            } else {
                state.copy(
                    entries = state.entries.shuffledAvoidingFirst(state.currentEntry),
                    currentIndex = 0,
                    isFlipped = false,
                    hasFlippedOnce = false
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
                    require(modelClass.isAssignableFrom(ReadViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return ReadViewModel(AssetsKanjiRepository(appContext)) as T
                }
            }
        }
    }
}
