package com.example.domain

import kotlin.random.Random

object SlotEngine {

    const val REEL_COUNT = 5
    const val VISIBLE_ROWS = 3

    val PAYLINES: List<PaylineDef> = listOf(
        PaylineDef(1, "Center Line", listOf(1, 1, 1, 1, 1), 0xFFF0C451),
        PaylineDef(2, "Top Row", listOf(0, 0, 0, 0, 0), 0xFF14B885),
        PaylineDef(3, "Bottom Row", listOf(2, 2, 2, 2, 2), 0xFFFF9F1C),
        PaylineDef(4, "Royal V", listOf(0, 1, 2, 1, 0), 0xFFE03131),
        PaylineDef(5, "Crown Peak", listOf(2, 1, 0, 1, 2), 0xFF60A5FA)
    )

    val BET_OPTIONS = listOf(10, 25, 50, 100, 250)
    val LINE_OPTIONS = listOf(1, 3, 5)

    // Balanced 28-stop virtual reel strips per column so spinning reels show realistic symbol variety
    val REEL_STRIPS: List<List<SlotSymbol>> = listOf(
        listOf(
            SlotSymbol.CLOVER, SlotSymbol.CHERRY, SlotSymbol.BAR, SlotSymbol.BELL,
            SlotSymbol.CLOVER, SlotSymbol.CROWN, SlotSymbol.CHERRY, SlotSymbol.DIAMOND,
            SlotSymbol.BAR, SlotSymbol.CLOVER, SlotSymbol.CHERRY, SlotSymbol.SEVEN,
            SlotSymbol.BELL, SlotSymbol.CLOVER, SlotSymbol.BAR, SlotSymbol.CHERRY,
            SlotSymbol.CROWN, SlotSymbol.CLOVER, SlotSymbol.CHERRY, SlotSymbol.BELL,
            SlotSymbol.BAR, SlotSymbol.DIAMOND, SlotSymbol.CLOVER, SlotSymbol.CHERRY,
            SlotSymbol.CROWN, SlotSymbol.BAR, SlotSymbol.BELL, SlotSymbol.CHERRY
        ),
        listOf(
            SlotSymbol.CHERRY, SlotSymbol.BAR, SlotSymbol.CLOVER, SlotSymbol.CROWN,
            SlotSymbol.CHERRY, SlotSymbol.BELL, SlotSymbol.CLOVER, SlotSymbol.BAR,
            SlotSymbol.DIAMOND, SlotSymbol.CHERRY, SlotSymbol.SEVEN, SlotSymbol.CLOVER,
            SlotSymbol.BAR, SlotSymbol.BELL, SlotSymbol.CHERRY, SlotSymbol.CLOVER,
            SlotSymbol.CROWN, SlotSymbol.BAR, SlotSymbol.CHERRY, SlotSymbol.CLOVER,
            SlotSymbol.BELL, SlotSymbol.CHERRY, SlotSymbol.DIAMOND, SlotSymbol.BAR,
            SlotSymbol.CLOVER, SlotSymbol.CROWN, SlotSymbol.CHERRY, SlotSymbol.BELL
        ),
        listOf(
            SlotSymbol.BAR, SlotSymbol.CLOVER, SlotSymbol.CHERRY, SlotSymbol.BELL,
            SlotSymbol.CROWN, SlotSymbol.CLOVER, SlotSymbol.CHERRY, SlotSymbol.BAR,
            SlotSymbol.CLOVER, SlotSymbol.SEVEN, SlotSymbol.DIAMOND, SlotSymbol.CHERRY,
            SlotSymbol.BELL, SlotSymbol.CLOVER, SlotSymbol.BAR, SlotSymbol.CROWN,
            SlotSymbol.CHERRY, SlotSymbol.CLOVER, SlotSymbol.BELL, SlotSymbol.BAR,
            SlotSymbol.CHERRY, SlotSymbol.CLOVER, SlotSymbol.DIAMOND, SlotSymbol.CROWN,
            SlotSymbol.BAR, SlotSymbol.CHERRY, SlotSymbol.CLOVER, SlotSymbol.BELL
        ),
        listOf(
            SlotSymbol.CLOVER, SlotSymbol.BELL, SlotSymbol.CHERRY, SlotSymbol.BAR,
            SlotSymbol.CLOVER, SlotSymbol.CROWN, SlotSymbol.CHERRY, SlotSymbol.BAR,
            SlotSymbol.DIAMOND, SlotSymbol.CLOVER, SlotSymbol.CHERRY, SlotSymbol.BELL,
            SlotSymbol.SEVEN, SlotSymbol.CLOVER, SlotSymbol.BAR, SlotSymbol.CHERRY,
            SlotSymbol.CROWN, SlotSymbol.CLOVER, SlotSymbol.BELL, SlotSymbol.CHERRY,
            SlotSymbol.BAR, SlotSymbol.CLOVER, SlotSymbol.CROWN, SlotSymbol.DIAMOND,
            SlotSymbol.CHERRY, SlotSymbol.BAR, SlotSymbol.CLOVER, SlotSymbol.BELL
        ),
        listOf(
            SlotSymbol.CHERRY, SlotSymbol.CLOVER, SlotSymbol.BELL, SlotSymbol.BAR,
            SlotSymbol.CROWN, SlotSymbol.CHERRY, SlotSymbol.CLOVER, SlotSymbol.DIAMOND,
            SlotSymbol.BAR, SlotSymbol.CHERRY, SlotSymbol.CLOVER, SlotSymbol.BELL,
            SlotSymbol.SEVEN, SlotSymbol.BAR, SlotSymbol.CHERRY, SlotSymbol.CLOVER,
            SlotSymbol.CROWN, SlotSymbol.BELL, SlotSymbol.CHERRY, SlotSymbol.BAR,
            SlotSymbol.CLOVER, SlotSymbol.CHERRY, SlotSymbol.CROWN, SlotSymbol.BAR,
            SlotSymbol.CLOVER, SlotSymbol.DIAMOND, SlotSymbol.CHERRY, SlotSymbol.BELL
        )
    )

    fun gridForStops(stopIndices: List<Int>): List<List<SlotSymbol>> {
        return List(REEL_COUNT) { reelIdx ->
            val strip = REEL_STRIPS[reelIdx]
            val start = ((stopIndices[reelIdx] % strip.size) + strip.size) % strip.size
            List(VISIBLE_ROWS) { row ->
                strip[(start + row) % strip.size]
            }
        }
    }

    fun spin(
        activeLines: Int,
        betPerLine: Int,
        jackpotPool: Long,
        streakMultiplier: Int,
        mode: PlayMode,
        testScenario: TestScenario,
        random: Random = Random.Default
    ): SpinOutcome {
        val stopIndices = if (mode == PlayMode.TEST_MODE && testScenario != TestScenario.RANDOM) {
            stopIndicesForScenario(testScenario, random)
        } else {
            List(REEL_COUNT) { reelIdx -> random.nextInt(REEL_STRIPS[reelIdx].size) }
        }
        val grid = gridForStops(stopIndices)
        return evaluateGrid(
            stopIndices = stopIndices,
            grid = grid,
            activeLines = activeLines,
            betPerLine = betPerLine,
            jackpotPool = jackpotPool,
            streakMultiplier = streakMultiplier
        )
    }

    private fun stopIndicesForScenario(scenario: TestScenario, random: Random): List<Int> {
        return when (scenario) {
            TestScenario.RANDOM -> List(REEL_COUNT) { idx -> random.nextInt(REEL_STRIPS[idx].size) }

            TestScenario.LINE_WIN -> {
                // Place BELL on center row (row 1 => stopIndex such that strip[(stop+1)%n] == BELL)
                listOf(
                    findStopForSymbolAtRow(0, SlotSymbol.BELL, 1),
                    findStopForSymbolAtRow(1, SlotSymbol.BELL, 1),
                    findStopForSymbolAtRow(2, SlotSymbol.BELL, 1),
                    findStopForSymbolAtRow(3, SlotSymbol.BELL, 1),
                    findStopForSymbolAtRow(4, SlotSymbol.CLOVER, 1)
                )
            }

            TestScenario.BIG_WIN -> {
                // Place CROWN across all 5 reels on center row
                List(REEL_COUNT) { reelIdx ->
                    findStopForSymbolAtRow(reelIdx, SlotSymbol.CROWN, 1)
                }
            }

            TestScenario.GRAND_JACKPOT -> {
                // Place SEVEN across all 5 reels on center row
                List(REEL_COUNT) { reelIdx ->
                    findStopForSymbolAtRow(reelIdx, SlotSymbol.SEVEN, 1)
                }
            }

            TestScenario.NEAR_MISS_TEASE -> {
                // Reels 0..3 hit SEVEN on center row (row 1), Reel 4 lands SEVEN on top row (row 0)
                listOf(
                    findStopForSymbolAtRow(0, SlotSymbol.SEVEN, 1),
                    findStopForSymbolAtRow(1, SlotSymbol.SEVEN, 1),
                    findStopForSymbolAtRow(2, SlotSymbol.SEVEN, 1),
                    findStopForSymbolAtRow(3, SlotSymbol.SEVEN, 1),
                    findStopForSymbolAtRow(4, SlotSymbol.SEVEN, 0)
                )
            }
        }
    }

    private fun findStopForSymbolAtRow(reelIdx: Int, symbol: SlotSymbol, targetRow: Int): Int {
        val strip = REEL_STRIPS[reelIdx]
        val symIdx = strip.indexOf(symbol).coerceAtLeast(0)
        return ((symIdx - targetRow) % strip.size + strip.size) % strip.size
    }

    fun evaluateGrid(
        stopIndices: List<Int>,
        grid: List<List<SlotSymbol>>,
        activeLines: Int,
        betPerLine: Int,
        jackpotPool: Long,
        streakMultiplier: Int
    ): SpinOutcome {
        val enabledLines = PAYLINES.take(activeLines.coerceIn(1, PAYLINES.size))
        val winningLines = mutableListOf<WinningLine>()
        var jackpotTriggered = false

        for (payline in enabledLines) {
            val lineSymbols = List(REEL_COUNT) { col -> grid[col][payline.rows[col]] }
            val match = evaluateSinglePayline(lineSymbols, betPerLine)
            if (match != null) {
                winningLines.add(
                    WinningLine(
                        payline = payline,
                        symbol = match.first,
                        matchCount = match.second,
                        payout = match.third
                    )
                )
                if (match.first == SlotSymbol.SEVEN && match.second == 5) {
                    jackpotTriggered = true
                }
            }
        }

        val basePayout = winningLines.sumOf { it.payout }
        val effectiveMultiplier = if (basePayout > 0) streakMultiplier.coerceIn(1, 5) else 1
        val multipliedPayout = basePayout * effectiveMultiplier
        val totalPayout = if (jackpotTriggered) {
            multipliedPayout + jackpotPool.toInt().coerceAtLeast(0)
        } else {
            multipliedPayout
        }

        val totalBet = activeLines * betPerLine
        val winTier = when {
            jackpotTriggered -> WinTier.JACKPOT
            totalPayout >= totalBet * 8 && totalPayout > 0 -> WinTier.BIG_WIN
            totalPayout > 0 -> WinTier.WIN
            else -> WinTier.NONE
        }

        val isNearMissTease = detectTease(grid)

        return SpinOutcome(
            stopIndices = stopIndices,
            grid = grid,
            winningLines = winningLines,
            basePayout = basePayout,
            multiplierApplied = effectiveMultiplier,
            totalPayout = totalPayout,
            winTier = winTier,
            isNearMissTease = isNearMissTease,
            triggeredJackpotPool = jackpotTriggered
        )
    }

    private fun evaluateSinglePayline(
        lineSymbols: List<SlotSymbol>,
        betPerLine: Int
    ): Triple<SlotSymbol, Int, Int>? {
        // Determine target symbol from left-to-right (skipping initial wilds unless all wilds)
        val firstNonWild = lineSymbols.firstOrNull { !it.isWild }
        val targetSymbol = firstNonWild ?: SlotSymbol.DIAMOND

        var count = 0
        for (sym in lineSymbols) {
            if (sym == targetSymbol || sym.isWild) {
                count++
            } else {
                break
            }
        }

        // Also check pure wild count if line started with wilds
        var wildCount = 0
        for (sym in lineSymbols) {
            if (sym.isWild) wildCount++ else break
        }

        val targetPayout = targetSymbol.multiplierForCount(count) * betPerLine
        val wildPayout = SlotSymbol.DIAMOND.multiplierForCount(wildCount) * betPerLine

        return when {
            wildPayout > targetPayout && wildCount >= 3 -> Triple(SlotSymbol.DIAMOND, wildCount, wildPayout)
            count >= 3 && targetPayout > 0 -> Triple(targetSymbol, count, targetPayout)
            else -> null
        }
    }

    private fun detectTease(grid: List<List<SlotSymbol>>): Boolean {
        // Trigger Reel 5 tension tease if reels 0..2 or 0..3 align high-value SEVEN/CROWN on any payline
        return PAYLINES.any { payline ->
            val firstThree = (0..2).map { col -> grid[col][payline.rows[col]] }
            val nonWild = firstThree.firstOrNull { !it.isWild } ?: SlotSymbol.DIAMOND
            (nonWild == SlotSymbol.SEVEN || nonWild == SlotSymbol.CROWN || nonWild == SlotSymbol.DIAMOND) &&
                firstThree.all { it == nonWild || it.isWild }
        }
    }
}
