package com.example.jappon.ui.screens.read

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.jappon.data.AssetsKanjiRepository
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

    init {
        loadEntries()
    }

    private fun loadEntries() {
        viewModelScope.launch {
            runCatching { repository.getKanjiEntries() }
                .onSuccess { entries ->
                    _uiState.update {
                        it.copy(
                            entries = entries,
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
            val nextIndex = (state.currentIndex + 1) % state.entries.size
            state.copy(
                currentIndex = nextIndex,
                isFlipped = false,
                hasFlippedOnce = false
            )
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
