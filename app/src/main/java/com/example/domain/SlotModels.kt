package com.example.domain

enum class SlotGame(
    val id: Int,
    val title: String,
    val subtitle: String,
    val copyright: String,
    val primaryHex: Long,
    val accentHex: Long,
    val cabinetHex: Long,
    val maxJackpotMultiplier: Int
) {
    AURELIA_777(
        id = 0,
        title = "Aurelia 777",
        subtitle = "Monte Carlo Classic",
        copyright = "© 2016 Safeth Ministries",
        primaryHex = 0xFFF0C451,
        accentHex = 0xFFE03131,
        cabinetHex = 0xFF1A2233,
        maxJackpotMultiplier = 200
    ),
    SAFETH_TEMPLE(
        id = 1,
        title = "Safeth Temple",
        subtitle = "Sacred Relic 3D",
        copyright = "© 2016 Safeth Ministries",
        primaryHex = 0xFFF59E0B,
        accentHex = 0xFF06B6D4,
        cabinetHex = 0xFF151C30,
        maxJackpotMultiplier = 220
    ),
    HEDERA_NEON(
        id = 2,
        title = "Hedera Matrix",
        subtitle = "Hashgraph Cyber 3D",
        copyright = "© 2016 Safeth Ministries",
        primaryHex = 0xFF14B885,
        accentHex = 0xFFA855F7,
        cabinetHex = 0xFF0F1824,
        maxJackpotMultiplier = 250
    )
}

enum class SlotSymbol(
    val id: String,
    val displayName: String,
    val payout3: Int,
    val payout4: Int,
    val payout5: Int,
    val isWild: Boolean = false
) {
    SEVEN(
        id = "777",
        displayName = "Triple Gold 777",
        payout3 = 12,
        payout4 = 45,
        payout5 = 200
    ),
    DIAMOND(
        id = "DIAMOND",
        displayName = "Emerald Wild",
        payout3 = 10,
        payout4 = 35,
        payout5 = 120,
        isWild = true
    ),
    CROWN(
        id = "CROWN",
        displayName = "Royal Crown",
        payout3 = 8,
        payout4 = 24,
        payout5 = 75
    ),
    BELL(
        id = "BELL",
        displayName = "Liberty Bell",
        payout3 = 6,
        payout4 = 16,
        payout5 = 50
    ),
    BAR(
        id = "BAR",
        displayName = "Gold Ingot",
        payout3 = 4,
        payout4 = 12,
        payout5 = 35
    ),
    CHERRY(
        id = "CHERRY",
        displayName = "Ruby Cherries",
        payout3 = 3,
        payout4 = 8,
        payout5 = 22
    ),
    CLOVER(
        id = "CLOVER",
        displayName = "Lucky Clover",
        payout3 = 2,
        payout4 = 6,
        payout5 = 16
    );

    fun multiplierForCount(count: Int, game: SlotGame = SlotGame.AURELIA_777): Int = when (count) {
        3 -> payout3
        4 -> payout4
        5 -> if (this == SEVEN) game.maxJackpotMultiplier else payout5
        else -> 0
    }

    fun titleForGame(game: SlotGame): String = when (game) {
        SlotGame.AURELIA_777 -> displayName
        SlotGame.SAFETH_TEMPLE -> when (this) {
            SEVEN -> "Golden Ark"
            DIAMOND -> "Sacred Ankh Wild"
            CROWN -> "Pharaoh Scarab"
            BELL -> "Emerald Chalice"
            BAR -> "Ancient Scroll"
            CHERRY -> "Ruby Lotus"
            CLOVER -> "Temple Sun"
        }
        SlotGame.HEDERA_NEON -> when (this) {
            SEVEN -> "Hedera H-Core"
            DIAMOND -> "Quantum Prism Wild"
            CROWN -> "Cyber Crown"
            BELL -> "Hash Relay"
            BAR -> "Data Ingot"
            CHERRY -> "Pulse Crystal"
            CLOVER -> "Hex Node"
        }
    }
}

enum class PlayMode(val label: String) {
    FULL_PLAY("Full Play"),
    TEST_MODE("Test Mode")
}

enum class TestScenario(val label: String, val shortHint: String) {
    RANDOM("Random RNG", "Authentic weighted reel strips"),
    LINE_WIN("Line Win", "Guaranteed 3-4 symbol payline"),
    BIG_WIN("Big Win", "5-of-a-kind Royal surge"),
    GRAND_JACKPOT("Jackpot 777", "5x Top Symbol Grand Pool"),
    NEAR_MISS_TEASE("Near Miss", "4x Top + Reel 5 tension tease")
}

enum class SpinSpeed(val label: String, val reelBaseMs: Int, val reelStaggerMs: Int) {
    STANDARD("Standard", 1150, 340),
    TURBO("Turbo", 520, 150),
    SHOWCASE("Showcase", 1700, 520)
}

data class PaylineDef(
    val index: Int,
    val name: String,
    val rows: List<Int>,
    val colorHex: Long
)

data class WinningLine(
    val payline: PaylineDef,
    val symbol: SlotSymbol,
    val matchCount: Int,
    val payout: Int
)

enum class WinTier {
    NONE,
    WIN,
    BIG_WIN,
    JACKPOT
}

data class SpinOutcome(
    val stopIndices: List<Int>,
    val grid: List<List<SlotSymbol>>,
    val winningLines: List<WinningLine>,
    val basePayout: Int,
    val multiplierApplied: Int,
    val totalPayout: Int,
    val winTier: WinTier,
    val isNearMissTease: Boolean,
    val triggeredJackpotPool: Boolean
)

data class SpinRecord(
    val id: Long,
    val timestampMillis: Long,
    val mode: PlayMode,
    val game: SlotGame,
    val currencySymbol: String,
    val totalBet: Int,
    val totalPayout: Int,
    val winTier: WinTier,
    val topSymbol: SlotSymbol?
)
