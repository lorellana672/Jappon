package com.example.jappon.ui.screens.home

import androidx.annotation.StringRes
import com.example.jappon.R

enum class HomeOptionType {
    READ,
    DRAW
}

data class HomeOption(
    val type: HomeOptionType,
    @param:StringRes val labelRes: Int
)

data class HomeUiState(
    val options: List<HomeOption> = listOf(
        HomeOption(type = HomeOptionType.READ, labelRes = R.string.action_read),
        HomeOption(type = HomeOptionType.DRAW, labelRes = R.string.action_draw)
    )
)
