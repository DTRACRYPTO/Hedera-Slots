package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.CasinoSoundEngine
import com.example.data.CasinoPreferencesRepository
import com.example.data.PersistedCasinoState
import com.example.domain.PlayMode
import com.example.domain.SlotEngine
import com.example.domain.SpinOutcome
import com.example.domain.SpinRecord
import com.example.domain.SpinSpeed
import com.example.domain.TestScenario
import com.example.domain.WinTier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SlotsUiState(
    val playMode: PlayMode = PlayMode.FULL_PLAY,
    val fullPlayChips: Long = 5000L,
    val testModeChips: Long = 25000L,
    val jackpotPool: Long = 25000L,
    val activeLines: Int = 5,
    val betPerLine: Int = 25,
    val spinSpeed: SpinSpeed = SpinSpeed.STANDARD,
    val testScenario: TestScenario = TestScenario.RANDOM,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val isSpinning: Boolean = false,
    val autoSpinEnabled: Boolean = false,
    val spinId: Long = 0L,
    val stopIndices: List<Int> = listOf(11, 10, 9, 12, 12),
    val pendingOutcome: SpinOutcome? = null,
    val settledOutcome: SpinOutcome? = null,
    val displayWinAmount: Int = 0,
    val teaseActive: Boolean = false,
    val streakCount: Int = 0,
    val totalSpins: Int = 0,
    val totalWins: Int = 0,
    val biggestWin: Long = 0L,
    val totalWagered: Long = 0L,
    val totalWon: Long = 0L,
    val recentHistory: List<SpinRecord> = emptyList(),
    val bannerMessage: String? = null,
    val hapticPulseId: Long = 0L,
    val hapticStrong: Boolean = false
) {
    val currentChips: Long
        get() = if (playMode == PlayMode.FULL_PLAY) fullPlayChips else testModeChips

    val totalBet: Int
        get() = activeLines * betPerLine

    val streakMultiplier: Int
        get() = when {
            streakCount >= 4 -> 5
            streakCount == 3 -> 3
            streakCount == 2 -> 2
            else -> 1
        }

    val winRatePercent: Double
        get() = if (totalSpins == 0) 0.0 else (totalWins.toDouble() / totalSpins.toDouble()) * 100.0
}

class SlotsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CasinoPreferencesRepository(application.applicationContext)
    val soundEngine = CasinoSoundEngine()

    private val _uiState = MutableStateFlow(SlotsUiState())
    val uiState: StateFlow<SlotsUiState> = _uiState.asStateFlow()

    private var winCounterJob: Job? = null
    private var autoSpinJob: Job? = null
    private var bannerJob: Job? = null
    private var spinSettledHandledId: Long = 0L

    init {
        viewModelScope.launch {
            val saved = repository.stateFlow.first()
            soundEngine.setEnabled(saved.soundEnabled)
            _uiState.update {
                it.copy(
                    playMode = saved.playMode,
                    fullPlayChips = saved.fullPlayChips,
                    testModeChips = saved.testModeChips,
                    jackpotPool = saved.jackpotPool,
                    soundEnabled = saved.soundEnabled,
                    hapticsEnabled = saved.hapticsEnabled,
                    totalSpins = saved.totalSpins,
                    totalWins = saved.totalWins,
                    biggestWin = saved.biggestWin,
                    totalWagered = saved.totalWagered,
                    totalWon = saved.totalWon,
                    streakCount = saved.streakCount
                )
            }
        }
    }

    fun setPlayMode(mode: PlayMode) {
        if (_uiState.value.isSpinning) return
        soundEngine.playUiClick()
        _uiState.update {
            it.copy(
                playMode = mode,
                autoSpinEnabled = false,
                settledOutcome = null,
                displayWinAmount = 0,
                bannerMessage = if (mode == PlayMode.TEST_MODE) {
                    "Test Mode active: Sandbox chips & scenario overrides enabled"
                } else {
                    "Full Play active: Virtual entertainment session"
                }
            )
        }
        autoDismissBanner()
        persistCurrentState()
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        soundEngine.setEnabled(next)
        if (next) soundEngine.playUiClick()
        _uiState.update { it.copy(soundEnabled = next) }
        persistCurrentState()
    }

    fun toggleHaptics() {
        soundEngine.playUiClick()
        _uiState.update { it.copy(hapticsEnabled = !it.hapticsEnabled) }
        persistCurrentState()
    }

    fun cycleActiveLines() {
        if (_uiState.value.isSpinning) return
        soundEngine.playUiClick()
        val options = SlotEngine.LINE_OPTIONS
        val currentIdx = options.indexOf(_uiState.value.activeLines)
        val nextLines = options[(currentIdx + 1) % options.size]
        _uiState.update { it.copy(activeLines = nextLines, settledOutcome = null, displayWinAmount = 0) }
    }

    fun stepBetPerLine(delta: Int) {
        if (_uiState.value.isSpinning) return
        soundEngine.playUiClick()
        val options = SlotEngine.BET_OPTIONS
        val currentIdx = options.indexOf(_uiState.value.betPerLine).coerceAtLeast(0)
        val nextIdx = (currentIdx + delta).coerceIn(0, options.lastIndex)
        _uiState.update { it.copy(betPerLine = options[nextIdx], settledOutcome = null, displayWinAmount = 0) }
    }

    fun setMaxBet() {
        if (_uiState.value.isSpinning) return
        soundEngine.playUiClick()
        _uiState.update {
            it.copy(
                activeLines = SlotEngine.LINE_OPTIONS.last(),
                betPerLine = SlotEngine.BET_OPTIONS.last(),
                settledOutcome = null,
                displayWinAmount = 0
            )
        }
    }

    fun setTestScenario(scenario: TestScenario) {
        soundEngine.playUiClick()
        _uiState.update { it.copy(testScenario = scenario) }
    }

    fun setSpinSpeed(speed: SpinSpeed) {
        soundEngine.playUiClick()
        _uiState.update { it.copy(spinSpeed = speed) }
    }

    fun toggleAutoSpin() {
        soundEngine.playUiClick()
        val next = !_uiState.value.autoSpinEnabled
        _uiState.update { it.copy(autoSpinEnabled = next) }
        if (next && !_uiState.value.isSpinning) {
            spin()
        } else if (!next) {
            autoSpinJob?.cancel()
        }
    }

    fun topUpTestChips() {
        soundEngine.playWinChime()
        _uiState.update {
            it.copy(
                testModeChips = it.testModeChips + 10_000L,
                bannerMessage = "+10,000 Sandbox Virtual Chips added"
            )
        }
        autoDismissBanner()
        persistCurrentState()
    }

    fun claimVaultRefill() {
        val current = _uiState.value
        if (current.fullPlayChips >= 5000L) {
            soundEngine.playUiClick()
            _uiState.update {
                it.copy(bannerMessage = "Vault Refill is available whenever Full Play chips drop below 5,000 VC")
            }
            autoDismissBanner()
            return
        }
        soundEngine.playCoinCascade()
        _uiState.update {
            it.copy(
                fullPlayChips = it.fullPlayChips + 2500L,
                bannerMessage = "+2,500 Virtual Chips claimed from Aurelia Vault!"
            )
        }
        autoDismissBanner()
        persistCurrentState()
    }

    fun resetTestTelemetry() {
        soundEngine.playUiClick()
        _uiState.update {
            it.copy(
                testModeChips = 25000L,
                recentHistory = emptyList(),
                bannerMessage = "Sandbox bankroll reset to 25,000 VC"
            )
        }
        autoDismissBanner()
        persistCurrentState()
    }

    fun dismissBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun spin() {
        val state = _uiState.value
        if (state.isSpinning) return

        val totalBet = state.totalBet.toLong()
        if (state.currentChips < totalBet) {
            if (state.playMode == PlayMode.TEST_MODE) {
                // Auto replenish in Test Mode so testing never hits a dead end
                _uiState.update {
                    it.copy(
                        testModeChips = it.testModeChips + 25_000L,
                        bannerMessage = "Sandbox auto-replenished +25,000 VC"
                    )
                }
                autoDismissBanner()
            } else {
                soundEngine.playUiClick()
                _uiState.update {
                    it.copy(
                        autoSpinEnabled = false,
                        bannerMessage = "Low virtual chips! Open Vault or tap Refill to claim +2,500 VC."
                    )
                }
                autoDismissBanner()
                return
            }
        }

        winCounterJob?.cancel()
        autoSpinJob?.cancel()

        val updatedState = _uiState.value
        val nextSpinId = updatedState.spinId + 1L
        val jackpotContribution = (totalBet / 25L).coerceAtLeast(5L)
        val nextPool = updatedState.jackpotPool + jackpotContribution

        val outcome = SlotEngine.spin(
            activeLines = updatedState.activeLines,
            betPerLine = updatedState.betPerLine,
            jackpotPool = nextPool,
            streakMultiplier = updatedState.streakMultiplier,
            mode = updatedState.playMode,
            testScenario = updatedState.testScenario
        )

        soundEngine.playLeverPull()

        _uiState.update { cur ->
            val newFullChips = if (cur.playMode == PlayMode.FULL_PLAY) {
                (cur.fullPlayChips - totalBet).coerceAtLeast(0L)
            } else cur.fullPlayChips
            val newTestChips = if (cur.playMode == PlayMode.TEST_MODE) {
                (cur.testModeChips - totalBet).coerceAtLeast(0L)
            } else cur.testModeChips

            cur.copy(
                fullPlayChips = newFullChips,
                testModeChips = newTestChips,
                jackpotPool = nextPool,
                isSpinning = true,
                spinId = nextSpinId,
                stopIndices = outcome.stopIndices,
                pendingOutcome = outcome,
                settledOutcome = null,
                displayWinAmount = 0,
                teaseActive = false,
                totalWagered = cur.totalWagered + totalBet,
                hapticPulseId = cur.hapticPulseId + 1L,
                hapticStrong = false
            )
        }
    }

    fun onReelTick() {
        soundEngine.playReelTick()
    }

    fun onTeaseStarted(spinId: Long) {
        if (_uiState.value.spinId != spinId || !_uiState.value.isSpinning) return
        soundEngine.playTeasePulse()
        _uiState.update { it.copy(teaseActive = true) }
    }

    fun onReelSettled(spinId: Long, reelIndex: Int) {
        val state = _uiState.value
        if (state.spinId != spinId || !state.isSpinning) return
        soundEngine.playReelStop(reelIndex)
        _uiState.update {
            it.copy(
                hapticPulseId = it.hapticPulseId + 1L,
                hapticStrong = reelIndex == 4
            )
        }
        if (reelIndex == SlotEngine.REEL_COUNT - 1) {
            completeSpin(spinId)
        }
    }

    fun forceSettleActiveSpin() {
        val state = _uiState.value
        if (state.isSpinning) {
            completeSpin(state.spinId)
        }
    }

    private fun completeSpin(spinId: Long) {
        if (spinSettledHandledId >= spinId) return
        spinSettledHandledId = spinId

        val state = _uiState.value
        val outcome = state.pendingOutcome ?: return
        val payout = outcome.totalPayout.toLong()
        val isWin = payout > 0L

        when (outcome.winTier) {
            WinTier.JACKPOT -> soundEngine.playJackpotFanfare()
            WinTier.BIG_WIN -> soundEngine.playCoinCascade()
            WinTier.WIN -> soundEngine.playWinChime()
            WinTier.NONE -> Unit
        }

        val topSymbol = outcome.winningLines.maxByOrNull { it.payout }?.symbol
        val record = SpinRecord(
            id = spinId,
            timestampMillis = System.currentTimeMillis(),
            mode = state.playMode,
            totalBet = state.totalBet,
            totalPayout = outcome.totalPayout,
            winTier = outcome.winTier,
            topSymbol = topSymbol
        )

        _uiState.update { cur ->
            val updatedFull = if (cur.playMode == PlayMode.FULL_PLAY) cur.fullPlayChips + payout else cur.fullPlayChips
            val updatedTest = if (cur.playMode == PlayMode.TEST_MODE) cur.testModeChips + payout else cur.testModeChips
            val resetPool = if (outcome.triggeredJackpotPool) 25000L else cur.jackpotPool
            val nextStreak = if (isWin) cur.streakCount + 1 else 0

            cur.copy(
                fullPlayChips = updatedFull,
                testModeChips = updatedTest,
                jackpotPool = resetPool,
                isSpinning = false,
                teaseActive = false,
                settledOutcome = outcome,
                pendingOutcome = null,
                streakCount = nextStreak,
                totalSpins = cur.totalSpins + 1,
                totalWins = cur.totalWins + if (isWin) 1 else 0,
                biggestWin = maxOf(cur.biggestWin, payout),
                totalWon = cur.totalWon + payout,
                recentHistory = (listOf(record) + cur.recentHistory).take(25),
                hapticPulseId = if (isWin) cur.hapticPulseId + 1L else cur.hapticPulseId,
                hapticStrong = outcome.winTier == WinTier.BIG_WIN || outcome.winTier == WinTier.JACKPOT
            )
        }

        if (outcome.totalPayout > 0) {
            animateWinOdometer(outcome.totalPayout)
        }

        persistCurrentState()

        if (_uiState.value.autoSpinEnabled) {
            autoSpinJob = viewModelScope.launch {
                val waitMs = when (outcome.winTier) {
                    WinTier.JACKPOT -> 2600L
                    WinTier.BIG_WIN -> 1900L
                    WinTier.WIN -> 1150L
                    WinTier.NONE -> 520L
                }
                delay(waitMs)
                if (_uiState.value.autoSpinEnabled && !_uiState.value.isSpinning) {
                    spin()
                }
            }
        }
    }

    private fun animateWinOdometer(target: Int) {
        winCounterJob?.cancel()
        winCounterJob = viewModelScope.launch {
            val steps = 18
            val stepDelay = 32L
            for (s in 1..steps) {
                val value = ((target.toFloat() * s) / steps).toInt()
                _uiState.update { it.copy(displayWinAmount = value) }
                delay(stepDelay)
            }
            _uiState.update { it.copy(displayWinAmount = target) }
        }
    }

    private fun autoDismissBanner() {
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            delay(3600L)
            _uiState.update { it.copy(bannerMessage = null) }
        }
    }

    private fun persistCurrentState() {
        val s = _uiState.value
        viewModelScope.launch {
            repository.saveState(
                PersistedCasinoState(
                    fullPlayChips = s.fullPlayChips,
                    testModeChips = s.testModeChips,
                    jackpotPool = s.jackpotPool,
                    playMode = s.playMode,
                    soundEnabled = s.soundEnabled,
                    hapticsEnabled = s.hapticsEnabled,
                    totalSpins = s.totalSpins,
                    totalWins = s.totalWins,
                    biggestWin = s.biggestWin,
                    totalWagered = s.totalWagered,
                    totalWon = s.totalWon,
                    streakCount = s.streakCount
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
