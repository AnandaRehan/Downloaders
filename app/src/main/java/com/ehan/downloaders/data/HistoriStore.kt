package com.ehan.downloaders.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ehan.downloaders.model.HistoryItem
import com.ehan.downloaders.model.MediaResult
import com.ehan.downloaders.util.Format
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.historyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "multi_downloader_history",
)

class HistoryStore(private val context: Context) {

    companion object {
        private const val LIMIT = 8
        private val ITEMS_KEY = stringPreferencesKey("items")
    }

    private val json = Json { ignoreUnknownKeys = true }

    val items: Flow<List<HistoryItem>> = context.historyDataStore.data
        .map { prefs -> decode(prefs[ITEMS_KEY]) }
        .flowOn(Dispatchers.IO)

    suspend fun add(result: MediaResult) {
        val sourceUrl = Format.safeUrl(result.sourceUrl) ?: return
        val provider = Providers.get(result.platform)

        context.historyDataStore.edit { prefs ->
            val current = decode(prefs[ITEMS_KEY]).filter { it.sourceUrl != sourceUrl }
            val item = HistoryItem(
                title = result.title,
                thumbnail = Format.safeUrl(result.thumbnail).orEmpty(),
                platform = result.platform,
                platformName = provider?.name ?: result.platform,
                sourceUrl = sourceUrl,
                time = System.currentTimeMillis(),
            )
            prefs[ITEMS_KEY] = json.encodeToString((listOf(item) + current).take(LIMIT))
        }
    }

    suspend fun clear() {
        context.historyDataStore.edit { prefs -> prefs.remove(ITEMS_KEY) }
    }

    private fun decode(raw: String?): List<HistoryItem> = try {
        if (raw.isNullOrBlank()) emptyList() else json.decodeFromString(raw)
    } catch (e: Exception) {
        emptyList()
    }
}