package com.ajdoyle.snake.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "snake_prefs")

class HighScoreStore(private val context: Context) {
    private val key = intPreferencesKey("high_score")

    val highScore: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[key] ?: 0
    }

    suspend fun save(score: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[key] ?: 0
            if (score > current) {
                prefs[key] = score
            }
        }
    }
}
