package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.PlayMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.casinoDataStore: DataStore<Preferences> by preferencesDataStore(name = "aurelia_casino_prefs")

data class PersistedCasinoState(
    val fullPlayChips: Long = 5000L,
    val testModeChips: Long = 25000L,
    val jackpotPool: Long = 25000L,
    val playMode: PlayMode = PlayMode.FULL_PLAY,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val totalSpins: Int = 0,
    val totalWins: Int = 0,
    val biggestWin: Long = 0L,
    val totalWagered: Long = 0L,
    val totalWon: Long = 0L,
    val streakCount: Int = 0
)

class CasinoPreferencesRepository(private val context: Context) {

    private object Keys {
        val FULL_PLAY_CHIPS = longPreferencesKey("full_play_chips")
        val TEST_MODE_CHIPS = longPreferencesKey("test_mode_chips")
        val JACKPOT_POOL = longPreferencesKey("jackpot_pool")
        val PLAY_MODE = stringPreferencesKey("play_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val TOTAL_SPINS = intPreferencesKey("total_spins")
        val TOTAL_WINS = intPreferencesKey("total_wins")
        val BIGGEST_WIN = longPreferencesKey("biggest_win")
        val TOTAL_WAGERED = longPreferencesKey("total_wagered")
        val TOTAL_WON = longPreferencesKey("total_won")
        val STREAK_COUNT = intPreferencesKey("streak_count")
    }

    val stateFlow: Flow<PersistedCasinoState> = context.casinoDataStore.data.map { prefs ->
        val modeName = prefs[Keys.PLAY_MODE] ?: PlayMode.FULL_PLAY.name
        val mode = runCatching { PlayMode.valueOf(modeName) }.getOrDefault(PlayMode.FULL_PLAY)
        PersistedCasinoState(
            fullPlayChips = prefs[Keys.FULL_PLAY_CHIPS] ?: 5000L,
            testModeChips = prefs[Keys.TEST_MODE_CHIPS] ?: 25000L,
            jackpotPool = prefs[Keys.JACKPOT_POOL] ?: 25000L,
            playMode = mode,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            totalSpins = prefs[Keys.TOTAL_SPINS] ?: 0,
            totalWins = prefs[Keys.TOTAL_WINS] ?: 0,
            biggestWin = prefs[Keys.BIGGEST_WIN] ?: 0L,
            totalWagered = prefs[Keys.TOTAL_WAGERED] ?: 0L,
            totalWon = prefs[Keys.TOTAL_WON] ?: 0L,
            streakCount = prefs[Keys.STREAK_COUNT] ?: 0
        )
    }

    suspend fun saveState(state: PersistedCasinoState) {
        context.casinoDataStore.edit { prefs ->
            prefs[Keys.FULL_PLAY_CHIPS] = state.fullPlayChips
            prefs[Keys.TEST_MODE_CHIPS] = state.testModeChips
            prefs[Keys.JACKPOT_POOL] = state.jackpotPool
            prefs[Keys.PLAY_MODE] = state.playMode.name
            prefs[Keys.SOUND_ENABLED] = state.soundEnabled
            prefs[Keys.HAPTICS_ENABLED] = state.hapticsEnabled
            prefs[Keys.TOTAL_SPINS] = state.totalSpins
            prefs[Keys.TOTAL_WINS] = state.totalWins
            prefs[Keys.BIGGEST_WIN] = state.biggestWin
            prefs[Keys.TOTAL_WAGERED] = state.totalWagered
            prefs[Keys.TOTAL_WON] = state.totalWon
            prefs[Keys.STREAK_COUNT] = state.streakCount
        }
    }
}
