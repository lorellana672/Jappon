package com.example.jappon.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface KanjiRepository {
    suspend fun getKanjiEntries(): List<KanjiEntry>
}

class AssetsKanjiRepository(
    context: Context,
    private val assetFileName: String = DEFAULT_ASSET_FILE
) : KanjiRepository {

    private val appContext = context.applicationContext

    @Volatile
    private var cachedEntries: List<KanjiEntry>? = null

    override suspend fun getKanjiEntries(): List<KanjiEntry> {
        cachedEntries?.let { return it }

        return withContext(Dispatchers.IO) {
            val parsedEntries = appContext.assets.open(assetFileName)
                .bufferedReader(Charsets.UTF_8)
                .useLines { lines ->
                    buildList {
                        for (line in lines) {
                            if (line.isBlank()) continue
                            val separatorIndex = line.indexOf(SEPARATOR)
                            if (separatorIndex <= 0) continue

                            val kanji = line.substring(0, separatorIndex).trim()
                            val furigana = line.substring(separatorIndex + 1).trim()
                            if (kanji.isNotEmpty() && furigana.isNotEmpty()) {
                                add(KanjiEntry(kanji = kanji, furigana = furigana))
                            }
                        }
                    }
                }

            cachedEntries = parsedEntries
            parsedEntries
        }
    }

    private companion object {
        const val DEFAULT_ASSET_FILE = "kanji_list.tsv"
        const val SEPARATOR = '\t'
    }
}
