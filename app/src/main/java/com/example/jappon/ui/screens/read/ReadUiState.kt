package com.example.jappon.ui.screens.read

import androidx.annotation.StringRes
import com.example.jappon.R

data class ReadUiState(
    @param:StringRes val frontTextRes: Int = R.string.read_card_kanji,
    @param:StringRes val backTextRes: Int = R.string.read_card_hiragana,
    val isFlipped: Boolean = false,
    val hasFlippedOnce: Boolean = false
)
