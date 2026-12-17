package com.example

import com.example.domain.PlayMode
import com.example.domain.SlotEngine
import com.example.domain.SlotSymbol
import com.example.domain.TestScenario
import com.example.domain.WinTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SlotEngineTest {

    @Test
    fun `grand jackpot scenario lands 5 sevens on center line and triggers pool`() {
        val outcome = SlotEngine.spin(
            activeLines = 5,
            betPerLine = 25,
            jackpotPool = 30_000L,
            streakMultiplier = 1,
            mode = PlayMode.TEST_MODE,
            testScenario = TestScenario.GRAND_JACKPOT
        )

        assertEquals(WinTier.JACKPOT, outcome.winTier)
        assertTrue(outcome.triggeredJackpotPool)
        assertTrue(outcome.totalPayout >= 30_000)
        for (col in 0 until SlotEngine.REEL_COUNT) {
            assertEquals(SlotSymbol.SEVEN, outcome.grid[col][1])
        }
    }

    @Test
    fun `big win scenario awards 5 crowns on center payline`() {
        val outcome = SlotEngine.spin(
            activeLines = 5,
            betPerLine = 25,
            jackpotPool = 25_000L,
            streakMultiplier = 1,
            mode = PlayMode.TEST_MODE,
            testScenario = TestScenario.BIG_WIN
        )

        assertEquals(WinTier.BIG_WIN, outcome.winTier)
        assertFalse(outcome.triggeredJackpotPool)
        assertTrue(outcome.winningLines.any { it.symbol == SlotSymbol.CROWN && it.matchCount == 5 })
    }

    @Test
    fun `near miss tease places 4 sevens on row 1 and seventh on row 0 of reel 5`() {
        val outcome = SlotEngine.spin(
            activeLines = 5,
            betPerLine = 25,
            jackpotPool = 25_000L,
            streakMultiplier = 1,
            mode = PlayMode.TEST_MODE,
            testScenario = TestScenario.NEAR_MISS_TEASE
        )

        assertTrue(outcome.isNearMissTease)
        assertFalse(outcome.triggeredJackpotPool)
        assertEquals(SlotSymbol.SEVEN, outcome.grid[4][0])
        assertTrue(outcome.winningLines.any { it.symbol == SlotSymbol.SEVEN && it.matchCount == 4 })
    }

    @Test
    fun `wild diamond substitutes for adjacent matching symbols`() {
        val customGrid = listOf(
            listOf(SlotSymbol.CLOVER, SlotSymbol.CROWN, SlotSymbol.BAR),
            listOf(SlotSymbol.CHERRY, SlotSymbol.DIAMOND, SlotSymbol.BELL),
            listOf(SlotSymbol.BAR, SlotSymbol.CROWN, SlotSymbol.CHERRY),
            listOf(SlotSymbol.BELL, SlotSymbol.CLOVER, SlotSymbol.BAR),
            listOf(SlotSymbol.CHERRY, SlotSymbol.BELL, SlotSymbol.CLOVER)
        )
        val outcome = SlotEngine.evaluateGrid(
            stopIndices = listOf(0, 0, 0, 0, 0),
            grid = customGrid,
            activeLines = 1,
            betPerLine = 10,
            jackpotPool = 25_000L,
            streakMultiplier = 2
        )

        assertEquals(1, outcome.winningLines.size)
        val win = outcome.winningLines.first()
        assertEquals(SlotSymbol.CROWN, win.symbol)
        assertEquals(3, win.matchCount)
        assertEquals(SlotSymbol.CROWN.payout3 * 10, win.payout)
        assertEquals(win.payout * 2, outcome.totalPayout)
    }
}
