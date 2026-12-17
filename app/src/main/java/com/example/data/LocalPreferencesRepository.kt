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
import com.example.chess.BoardTheme
import com.example.chess.BoardViewMode
import com.example.chess.GameMode
import com.example.chess.TimeControlMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.warChessDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "war_chess_prefs"
)

data class LocalCommanderStats(
    val defaultMode: GameMode = GameMode.OFFLINE_AI,
    val difficulty: AiDifficulty = AiDifficulty.TACTICAL,
    val boardViewMode: BoardViewMode = BoardViewMode.VIEW_3D,
    val boardTheme: BoardTheme = BoardTheme.CLASSIC_GREEN,
    val timeControl: TimeControlMode = TimeControlMode.NO_LIMIT,
    val cameraTiltDegrees: Float = 44f,
    val combatVfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val autoFlipInPvp: Boolean = false,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val rating: Int = 1200,
    val rapidRating: Int = 1200,
    val blitzRating: Int = 1200,
    val bulletRating: Int = 1200,
    val puzzleRating: Int = 400,
    val puzzlesSolved: Int = 0,
    val puzzleStreak: Int = 0,
    val visionBestScore: Int = 0
)

class LocalPreferencesRepository(private val context: Context) {

    private val dataStore = context.applicationContext.warChessDataStore

    private object Keys {
        val DEFAULT_MODE = stringPreferencesKey("default_mode")
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val BOARD_VIEW_MODE = stringPreferencesKey("board_view_mode")
        val BOARD_THEME = stringPreferencesKey("board_theme")
        val TIME_CONTROL = stringPreferencesKey("time_control")
        val CAMERA_TILT = floatPreferencesKey("camera_tilt")
        val COMBAT_VFX = booleanPreferencesKey("combat_vfx")
        val HAPTICS = booleanPreferencesKey("haptics")
        val AUTO_FLIP_PVP = booleanPreferencesKey("auto_flip_pvp")
        val WINS = intPreferencesKey("wins")
        val LOSSES = intPreferencesKey("losses")
        val DRAWS = intPreferencesKey("draws")
        val RATING = intPreferencesKey("rating")
        val RAPID_RATING = intPreferencesKey("rapid_rating")
        val BLITZ_RATING = intPreferencesKey("blitz_rating")
        val BULLET_RATING = intPreferencesKey("bullet_rating")
        val PUZZLE_RATING = intPreferencesKey("puzzle_rating")
        val PUZZLES_SOLVED = intPreferencesKey("puzzles_solved")
        val PUZZLE_STREAK = intPreferencesKey("puzzle_streak")
        val VISION_BEST = intPreferencesKey("vision_best")
    }

    val settingsFlow: Flow<LocalCommanderStats> = dataStore.data.map { prefs ->
        LocalCommanderStats(
            defaultMode = GameMode.fromFirestore(prefs[Keys.DEFAULT_MODE]),
            difficulty = AiDifficulty.fromFirestore(prefs[Keys.DIFFICULTY]),
            boardViewMode = BoardViewMode.fromStorage(prefs[Keys.BOARD_VIEW_MODE]),
            boardTheme = BoardTheme.fromStorage(prefs[Keys.BOARD_THEME]),
            timeControl = TimeControlMode.fromStorage(prefs[Keys.TIME_CONTROL]),
            cameraTiltDegrees = (prefs[Keys.CAMERA_TILT] ?: 44f).coerceIn(22f, 56f),
            combatVfxEnabled = prefs[Keys.COMBAT_VFX] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            autoFlipInPvp = prefs[Keys.AUTO_FLIP_PVP] ?: false,
            wins = prefs[Keys.WINS] ?: 0,
            losses = prefs[Keys.LOSSES] ?: 0,
            draws = prefs[Keys.DRAWS] ?: 0,
            rating = prefs[Keys.RATING] ?: 1200,
            rapidRating = prefs[Keys.RAPID_RATING] ?: 1200,
            blitzRating = prefs[Keys.BLITZ_RATING] ?: 1200,
            bulletRating = prefs[Keys.BULLET_RATING] ?: 1200,
            puzzleRating = prefs[Keys.PUZZLE_RATING] ?: 400,
            puzzlesSolved = prefs[Keys.PUZZLES_SOLVED] ?: 0,
            puzzleStreak = prefs[Keys.PUZZLE_STREAK] ?: 0,
            visionBestScore = prefs[Keys.VISION_BEST] ?: 0
        )
    }

    suspend fun setDefaultMode(mode: GameMode) {
        dataStore.edit { it[Keys.DEFAULT_MODE] = mode.firestoreValue }
    }

    suspend fun setDifficulty(difficulty: AiDifficulty) {
        dataStore.edit { it[Keys.DIFFICULTY] = difficulty.firestoreValue }
    }

    suspend fun setBoardViewMode(mode: BoardViewMode) {
        dataStore.edit { it[Keys.BOARD_VIEW_MODE] = mode.name }
    }

    suspend fun setBoardTheme(theme: BoardTheme) {
        dataStore.edit { it[Keys.BOARD_THEME] = theme.name }
    }

    suspend fun setTimeControl(timeControl: TimeControlMode) {
        dataStore.edit { it[Keys.TIME_CONTROL] = timeControl.name }
    }

    suspend fun setCameraTilt(degrees: Float) {
        dataStore.edit { it[Keys.CAMERA_TILT] = degrees.coerceIn(22f, 56f) }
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

    suspend fun recordMatchResult(outcome: String, timeControl: TimeControlMode = TimeControlMode.NO_LIMIT) {
        dataStore.edit { prefs ->
            val w = prefs[Keys.WINS] ?: 0
            val l = prefs[Keys.LOSSES] ?: 0
            val d = prefs[Keys.DRAWS] ?: 0
            val r = prefs[Keys.RATING] ?: 1200
            val delta = when (outcome) {
                "WIN" -> 24
                "LOSS" -> -16
                else -> 4
            }
            when (outcome) {
                "WIN" -> prefs[Keys.WINS] = w + 1
                "LOSS" -> prefs[Keys.LOSSES] = l + 1
                else -> prefs[Keys.DRAWS] = d + 1
            }
            prefs[Keys.RATING] = (r + delta).coerceIn(100, 4000)
            when (timeControl) {
                TimeControlMode.RAPID -> {
                    val cur = prefs[Keys.RAPID_RATING] ?: 1200
                    prefs[Keys.RAPID_RATING] = (cur + delta).coerceIn(100, 4000)
                }
                TimeControlMode.BLITZ -> {
                    val cur = prefs[Keys.BLITZ_RATING] ?: 1200
                    prefs[Keys.BLITZ_RATING] = (cur + delta).coerceIn(100, 4000)
                }
                TimeControlMode.BULLET -> {
                    val cur = prefs[Keys.BULLET_RATING] ?: 1200
                    prefs[Keys.BULLET_RATING] = (cur + delta).coerceIn(100, 4000)
                }
                TimeControlMode.NO_LIMIT -> Unit
            }
        }
    }

    suspend fun recordPuzzleResult(solved: Boolean) {
        dataStore.edit { prefs ->
            val curRating = prefs[Keys.PUZZLE_RATING] ?: 400
            val curSolved = prefs[Keys.PUZZLES_SOLVED] ?: 0
            val curStreak = prefs[Keys.PUZZLE_STREAK] ?: 0
            if (solved) {
                prefs[Keys.PUZZLE_RATING] = (curRating + 18).coerceAtMost(3500)
                prefs[Keys.PUZZLES_SOLVED] = curSolved + 1
                prefs[Keys.PUZZLE_STREAK] = curStreak + 1
            } else {
                prefs[Keys.PUZZLE_RATING] = (curRating - 12).coerceAtLeast(100)
                prefs[Keys.PUZZLE_STREAK] = 0
            }
        }
    }

    suspend fun recordVisionScore(score: Int) {
        dataStore.edit { prefs ->
            val best = prefs[Keys.VISION_BEST] ?: 0
            if (score > best) {
                prefs[Keys.VISION_BEST] = score
            }
        }
    }
}
