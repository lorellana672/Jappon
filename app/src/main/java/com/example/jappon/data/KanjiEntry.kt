package com.example.jappon.data

data class KanjiEntry(
    val id: String,
    val kanji: String,
    val furigana: String,
    val book: Int? = null,
    val lesson: Int? = null
)
