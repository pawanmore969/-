package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.patangDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "patang_udaan_prefs"
)

data class PlayerStats(
    val bestScore: Int = 0,
    val totalStars: Int = 0,
    val gamesPlayed: Int = 0,
    val selectedKiteId: String = "kesari",
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
)

class PlayerPrefsRepository(private val context: Context) {

    private object Keys {
        val BEST_SCORE = intPreferencesKey("best_score")
        val TOTAL_STARS = intPreferencesKey("total_stars")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val SELECTED_KITE_ID = stringPreferencesKey("selected_kite_id")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val playerStats: Flow<PlayerStats> = context.patangDataStore.data.map { prefs ->
        PlayerStats(
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            totalStars = prefs[Keys.TOTAL_STARS] ?: 0,
            gamesPlayed = prefs[Keys.GAMES_PLAYED] ?: 0,
            selectedKiteId = prefs[Keys.SELECTED_KITE_ID] ?: "kesari",
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        )
    }

    suspend fun recordGameResult(score: Int, starsCollected: Int) {
        context.patangDataStore.edit { prefs ->
            val currentBest = prefs[Keys.BEST_SCORE] ?: 0
            if (score > currentBest) {
                prefs[Keys.BEST_SCORE] = score
            }
            prefs[Keys.TOTAL_STARS] = (prefs[Keys.TOTAL_STARS] ?: 0) + starsCollected
            prefs[Keys.GAMES_PLAYED] = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
        }
    }

    suspend fun selectKite(kiteId: String) {
        context.patangDataStore.edit { prefs ->
            prefs[Keys.SELECTED_KITE_ID] = kiteId
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.patangDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.patangDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }
}
