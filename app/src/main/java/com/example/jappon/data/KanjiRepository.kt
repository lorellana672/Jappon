package com.example.jappon.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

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
            val jsonText = appContext.assets.open(assetFileName)
                .bufferedReader()
                .use { it.readText() }

            val jsonArray = JSONArray(jsonText)
            val parsedEntries = buildList(jsonArray.length()) {
                for (index in 0 until jsonArray.length()) {
                    val item = jsonArray.getJSONObject(index)
                    add(
                        KanjiEntry(
                            id = item.getString("id"),
                            kanji = item.getString("kanji"),
                            furigana = item.getString("furigana"),
                            book = if (item.has("book") && !item.isNull("book")) {
                                item.getInt("book")
                            } else {
                                null
                            },
                            lesson = if (item.has("lesson") && !item.isNull("lesson")) {
                                item.getInt("lesson")
                            } else {
                                null
                            }
                        )
                    )
                }
            }

            cachedEntries = parsedEntries
            parsedEntries
        }
    }

    private companion object {
        const val DEFAULT_ASSET_FILE = "kanji_list.json"
    }
}
