package com.example.tasks.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import java.io.IOException

/** Ключи настроек: выбранная дата и порядок сортировки. */
internal object PreferencesKeys {
    val selectedDate = longPreferencesKey("selected_date")
    val sortOrder = stringPreferencesKey("sort_order")
}

/** Один DataStore на процесс. Делегат создаётся лениво и переиспользуется. */
val Context.userPreferencesDataStore: DataStore<Preferences> by
    preferencesDataStore(name = "user_preferences")

/**
 * Поток настроек.
 * IOException означает «файл ещё не создан или временно недоступен» — в этом
 * случае не падаем, а берём значения по умолчанию (сегодня + «Сначала ранние»).
 */
fun DataStore<Preferences>.preferencesFlow(): Flow<UserPreferences> =
    data
        .map { prefs ->
            UserPreferences(
                selectedDate = prefs[PreferencesKeys.selectedDate] ?: todayStartMillis(),
                sortOrder = prefs[PreferencesKeys.sortOrder]
                    ?.let { name -> SortOrder.entries.firstOrNull { it.name == name } }
                    ?: SortOrder.DATE_ASC
            )
        }
        .catch { error -> if (error is IOException) emitAll(emptyFlow()) else throw error }
        .distinctUntilChanged()
