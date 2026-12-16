package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.chess.AiDifficulty
import com.example.chess.GameMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.warChessDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "war_chess_prefs"
)

data class LocalCommanderStats(
    val defaultMode: GameMode = GameMode.OFFLINE_AI,
    val difficulty: AiDifficulty = AiDifficulty.TACTICAL,
    val cameraTiltDegrees: Float = 40f,
    val combatVfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val autoFlipInPvp: Boolean = false,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val rating: Int = 1200
)

class LocalPreferencesRepository(private val context: Context) {

    private val dataStore = context.applicationContext.warChessDataStore

    private object Keys {
        val DEFAULT_MODE = stringPreferencesKey("default_mode")
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val CAMERA_TILT = floatPreferencesKey("camera_tilt")
        val COMBAT_VFX = booleanPreferencesKey("combat_vfx")
        val HAPTICS = booleanPreferencesKey("haptics")
        val AUTO_FLIP_PVP = booleanPreferencesKey("auto_flip_pvp")
        val WINS = intPreferencesKey("wins")
        val LOSSES = intPreferencesKey("losses")
        val DRAWS = intPreferencesKey("draws")
        val RATING = intPreferencesKey("rating")
    }

    val settingsFlow: Flow<LocalCommanderStats> = dataStore.data.map { prefs ->
        LocalCommanderStats(
            defaultMode = GameMode.fromFirestore(prefs[Keys.DEFAULT_MODE]),
            difficulty = AiDifficulty.fromFirestore(prefs[Keys.DIFFICULTY]),
            cameraTiltDegrees = (prefs[Keys.CAMERA_TILT] ?: 40f).coerceIn(18f, 54f),
            combatVfxEnabled = prefs[Keys.COMBAT_VFX] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            autoFlipInPvp = prefs[Keys.AUTO_FLIP_PVP] ?: false,
            wins = prefs[Keys.WINS] ?: 0,
            losses = prefs[Keys.LOSSES] ?: 0,
            draws = prefs[Keys.DRAWS] ?: 0,
            rating = prefs[Keys.RATING] ?: 1200
        )
    }

    suspend fun setDefaultMode(mode: GameMode) {
        dataStore.edit { it[Keys.DEFAULT_MODE] = mode.firestoreValue }
    }

    suspend fun setDifficulty(difficulty: AiDifficulty) {
        dataStore.edit { it[Keys.DIFFICULTY] = difficulty.firestoreValue }
    }

    suspend fun setCameraTilt(degrees: Float) {
        dataStore.edit { it[Keys.CAMERA_TILT] = degrees.coerceIn(18f, 54f) }
    }

    suspend fun setCombatVfx(enabled: Boolean) {
        dataStore.edit { it[Keys.COMBAT_VFX] = enabled }
    }

    suspend fun setHaptics(enabled: Boolean) {
        dataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setAutoFlipPvp(enabled: Boolean) {
        dataStore.edit { it[Keys.AUTO_FLIP_PVP] = enabled }
    }

    suspend fun recordMatchResult(outcome: String) {
        dataStore.edit { prefs ->
            val w = prefs[Keys.WINS] ?: 0
            val l = prefs[Keys.LOSSES] ?: 0
            val d = prefs[Keys.DRAWS] ?: 0
            val r = prefs[Keys.RATING] ?: 1200
            when (outcome) {
                "WIN" -> {
                    prefs[Keys.WINS] = w + 1
                    prefs[Keys.RATING] = (r + 24).coerceAtMost(4000)
                }
                "LOSS" -> {
                    prefs[Keys.LOSSES] = l + 1
                    prefs[Keys.RATING] = (r - 16).coerceAtLeast(100)
                }
                else -> {
                    prefs[Keys.DRAWS] = d + 1
                    prefs[Keys.RATING] = (r + 4).coerceAtMost(4000)
                }
            }
        }
    }
}
