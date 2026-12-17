package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.PlayMode
import com.example.domain.SlotGame
import com.example.domain.SpinSpeed
import com.example.domain.TestScenario
import com.example.domain.WinTier
import com.example.ui.SlotsUiState
import com.example.ui.components.SlotCabinet
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.CabinetElevated
import com.example.ui.theme.CabinetSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CrimsonVelvet
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PewterText
import com.example.ui.theme.RubyAccent
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmAmber
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SlotFloorScreen(
    state: SlotsUiState,
    onSelectGame: (SlotGame) -> Unit,
    onOpenWalletSheet: () -> Unit,
    onSelectMode: (PlayMode) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onCycleLines: () -> Unit,
    onStepBet: (Int) -> Unit,
    onMaxBet: () -> Unit,
    onSpin: () -> Unit,
    onToggleAutoSpin: () -> Unit,
    onSelectScenario: (TestScenario) -> Unit,
    onSelectSpeed: (SpinSpeed) -> Unit,
    onTopUpTestChips: () -> Unit,
    onClaimRefill: () -> Unit,
    onReelTick: () -> Unit,
    onTeaseStarted: (Long) -> Unit,
    onReelSettled: (Long, Int) -> Unit,
    onDisposeWhileSpinning: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    val unit = state.activeCurrencySymbol

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_casino_lounge),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.20f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.86f),
                            ObsidianBg.copy(alpha = 0.72f),
                            ObsidianBg.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            val isWide = maxWidth >= 720.dp
            val showSideLever = maxWidth >= 460.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1040.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TopCasinoBar(
                    state = state,
                    onSelectMode = onSelectMode,
                    onOpenWalletSheet = onOpenWalletSheet,
                    onToggleSound = onToggleSound,
                    onToggleHaptics = onToggleHaptics
                )

                // Multi-Game Selector Carousel (© 2016 Safeth Ministries)
                GameSelectorCarousel(
                    selectedGame = state.selectedGame,
                    isSpinning = state.isSpinning,
                    onSelectGame = onSelectGame
                )

                AnimatedVisibility(
                    visible = state.bannerMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDismissBanner() },
                        shape = RoundedCornerShape(12.dp),
                        color = if (state.playMode == PlayMode.TEST_MODE) EmeraldDeep.copy(alpha = 0.85f) else CabinetElevated,
                        border = BorderStroke(1.dp, BrushedGold.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = state.bannerMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryText,
                                modifier = Modifier.weight(1f)
                            )
                            if (state.playMode == PlayMode.FULL_PLAY && state.fullPlayChips < 5000L) {
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = onClaimRefill,
                                    modifier = Modifier.testTag("quick_refill_button"),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    border = BorderStroke(1.dp, BrushedGold)
                                ) {
                                    Text("Refill", color = BrushedGold, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                JackpotMarqueeCard(
                    state = state,
                    formatter = formatter
                )

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.4f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LedgerReadoutRow(state = state, formatter = formatter, unit = unit)
                            SlotCabinet(
                                game = state.selectedGame,
                                spinId = state.spinId,
                                stopIndices = state.stopIndices,
                                isSpinning = state.isSpinning,
                                spinSpeed = state.spinSpeed,
                                activeLines = state.activeLines,
                                pendingOutcome = state.pendingOutcome,
                                settledOutcome = state.settledOutcome,
                                teaseActive = state.teaseActive,
                                showSideLever = showSideLever,
                                onPullLever = onSpin,
                                onReelTick = onReelTick,
                                onTeaseStarted = onTeaseStarted,
                                onReelSettled = onReelSettled,
                                onDisposeWhileSpinning = onDisposeWhileSpinning
                            )
                            ControlDeck(
                                state = state,
                                unit = unit,
                                onCycleLines = onCycleLines,
                                onStepBet = onStepBet,
                                onMaxBet = onMaxBet,
                                onSpin = onSpin,
                                onToggleAutoSpin = onToggleAutoSpin
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (state.playMode == PlayMode.TEST_MODE) {
                                TestModeBenchPanel(
                                    scenario = state.testScenario,
                                    speed = state.spinSpeed,
                                    totalSpins = state.totalSpins,
                                    winRate = state.winRatePercent,
                                    onSelectScenario = onSelectScenario,
                                    onSelectSpeed = onSelectSpeed,
                                    onTopUpTestChips = onTopUpTestChips
                                )
                            } else {
                                FullPlaySessionCard(state = state, formatter = formatter, unit = unit)
                            }
                        }
                    }
                } else {
                    LedgerReadoutRow(state = state, formatter = formatter, unit = unit)

                    SlotCabinet(
                        game = state.selectedGame,
                        spinId = state.spinId,
                        stopIndices = state.stopIndices,
                        isSpinning = state.isSpinning,
                        spinSpeed = state.spinSpeed,
                        activeLines = state.activeLines,
                        pendingOutcome = state.pendingOutcome,
                        settledOutcome = state.settledOutcome,
                        teaseActive = state.teaseActive,
                        showSideLever = showSideLever,
                        onPullLever = onSpin,
                        onReelTick = onReelTick,
                        onTeaseStarted = onTeaseStarted,
                        onReelSettled = onReelSettled,
                        onDisposeWhileSpinning = onDisposeWhileSpinning
                    )

                    if (state.playMode == PlayMode.TEST_MODE) {
                        TestModeBenchPanel(
                            scenario = state.testScenario,
                            speed = state.spinSpeed,
                            totalSpins = state.totalSpins,
                            winRate = state.winRatePercent,
                            onSelectScenario = onSelectScenario,
                            onSelectSpeed = onSelectSpeed,
                            onTopUpTestChips = onTopUpTestChips
                        )
                    }

                    ControlDeck(
                        state = state,
                        unit = unit,
                        onCycleLines = onCycleLines,
                        onStepBet = onStepBet,
                        onMaxBet = onMaxBet,
                        onSpin = onSpin,
                        onToggleAutoSpin = onToggleAutoSpin
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun TopCasinoBar(
    state: SlotsUiState,
    onSelectMode: (PlayMode) -> Unit,
    onOpenWalletSheet: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = VelvetSurface,
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Row(modifier = Modifier.padding(3.dp)) {
                ModePillTab(
                    label = "Full Play",
                    icon = Icons.Filled.Casino,
                    selected = state.playMode == PlayMode.FULL_PLAY,
                    enabled = !state.isSpinning,
                    accent = BrushedGold,
                    tag = "mode_full_play_tab",
                    onClick = { onSelectMode(PlayMode.FULL_PLAY) }
                )
                ModePillTab(
                    label = "Test Mode",
                    icon = Icons.Filled.Science,
                    selected = state.playMode == PlayMode.TEST_MODE,
                    enabled = !state.isSpinning,
                    accent = EmeraldAccent,
                    tag = "mode_test_mode_tab",
                    onClick = { onSelectMode(PlayMode.TEST_MODE) }
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // HashPack / Champagne Wallet Connection Pill
            Surface(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .testTag("wallet_pill_button")
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenWalletSheet),
                shape = RoundedCornerShape(20.dp),
                color = if (state.isWalletConnected) EmeraldDeep.copy(alpha = 0.7f) else CabinetSurface,
                border = BorderStroke(1.dp, if (state.isWalletConnected) EmeraldAccent else DeepBronze)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = "Open Hedera wallet hub",
                        tint = if (state.isWalletConnected) EmeraldAccent else BrushedGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (state.isWalletConnected) state.connectedAccountId else "Wallet",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IvoryText,
                        maxLines = 1
                    )
                }
            }

            IconButton(
                onClick = onToggleSound,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("toggle_sound_button")
                    .clip(CircleShape)
                    .background(CabinetSurface)
            ) {
                Icon(
                    imageVector = if (state.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = if (state.soundEnabled) "Mute sound effects" else "Enable sound effects",
                    tint = if (state.soundEnabled) BrushedGold else PewterText
                )
            }
            IconButton(
                onClick = onToggleHaptics,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("toggle_haptics_button")
                    .clip(CircleShape)
                    .background(CabinetSurface)
            ) {
                Icon(
                    imageVector = Icons.Filled.Vibration,
                    contentDescription = if (state.hapticsEnabled) "Disable haptic feedback" else "Enable haptic feedback",
                    tint = if (state.hapticsEnabled) EmeraldAccent else PewterText
                )
            }
        }
    }
}

@Composable
private fun GameSelectorCarousel(
    selectedGame: SlotGame,
    isSpinning: Boolean,
    onSelectGame: (SlotGame) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SlotGame.entries.forEach { game ->
            val selected = selectedGame == game
            val primary = Color(game.primaryHex)
            Surface(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("game_select_${game.name.lowercase()}")
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !isSpinning) { onSelectGame(game) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) primary.copy(alpha = 0.16f) else CabinetSurface,
                border = BorderStroke(1.dp, if (selected) primary else SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text(
                        text = game.title,
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (selected) primary else IvoryText
                    )
                    Text(
                        text = game.subtitle,
                        fontSize = 10.sp,
                        color = PewterText
                    )
                }
            }
        }
    }
}

@Composable
private fun ModePillTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    enabled: Boolean,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .testTag(tag)
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) accent.copy(alpha = 0.18f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.7f)) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accent else PewterText,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 11.sp,
                color = if (selected) IvoryText else PewterText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun JackpotMarqueeCard(
    state: SlotsUiState,
    formatter: NumberFormat
) {
    val unit = state.activeCurrencySymbol
    val primary = Color(state.selectedGame.primaryHex)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, primary.copy(alpha = 0.75f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_jackpot_crest),
                contentDescription = "Aurelia Grand Jackpot Crest",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88090C12))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${state.selectedGame.title.uppercase()} JACKPOT",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp,
                        color = ChampagneGold
                    )
                    if (state.streakMultiplier > 1) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldDeep,
                            border = BorderStroke(1.dp, EmeraldAccent)
                        ) {
                            Text(
                                text = "${state.streakMultiplier}X STREAK (${state.streakCount})",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${formatter.format(state.jackpotPool)} $unit",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = primary,
                    maxLines = 1
                )
                Text(
                    text = if (state.isWalletConnected) {
                        "${state.hederaNetwork.label} • ${state.walletProvider.displayName} • ${state.selectedGame.copyright}"
                    } else {
                        "${state.selectedGame.copyright} • ${if (state.playMode == PlayMode.TEST_MODE) "SANDBOX TEST" else "FULL PLAY"}"
                    },
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                    color = PewterText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LedgerReadoutRow(
    state: SlotsUiState,
    formatter: NumberFormat,
    unit: String
) {
    val outcome = state.settledOutcome
    val winBannerTitle = when {
        state.teaseActive -> "REEL 5 TEASE!"
        outcome?.winTier == WinTier.JACKPOT -> "GRAND JACKPOT!"
        outcome?.winTier == WinTier.BIG_WIN -> "BIG WIN!"
        outcome?.winTier == WinTier.WIN -> "LINE WIN"
        else -> "LAST WIN"
    }
    val winColor = when {
        state.teaseActive -> WarmAmber
        outcome?.winTier == WinTier.JACKPOT -> ChampagneGold
        outcome?.winTier == WinTier.BIG_WIN -> EmeraldAccent
        outcome?.winTier == WinTier.WIN -> BrushedGold
        else -> PewterText
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            color = CabinetSurface,
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = when {
                        state.playMode == PlayMode.TEST_MODE -> "SANDBOX ($unit)"
                        state.isWalletConnected -> "WALLET (${state.selectedToken?.formattedBalance() ?: "0"} $unit)"
                        else -> "CREDITS ($unit)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = PewterText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatter.format(state.currentChips)} $unit",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            color = CabinetSurface,
            border = BorderStroke(
                width = if (state.displayWinAmount > 0 || state.teaseActive) 1.5.dp else 1.dp,
                color = if (state.displayWinAmount > 0 || state.teaseActive) winColor else SubtleBorder
            )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = winBannerTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = winColor
                )
                Text(
                    text = if (state.displayWinAmount > 0) "+${formatter.format(state.displayWinAmount)} $unit" else "0",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = if (state.displayWinAmount > 0) winColor else PewterText,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TestModeBenchPanel(
    scenario: TestScenario,
    speed: SpinSpeed,
    totalSpins: Int,
    winRate: Double,
    onSelectScenario: (TestScenario) -> Unit,
    onSelectSpeed: (SpinSpeed) -> Unit,
    onTopUpTestChips: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = VelvetSurface,
        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Science, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                    Text("TEST MODE SANDBOX", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("$totalSpins spins • ${"%.1f".format(winRate)}% hit", style = MaterialTheme.typography.labelSmall, color = PewterText)
                    Surface(
                        modifier = Modifier
                            .testTag("test_topup_button")
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onTopUpTestChips),
                        color = EmeraldDeep,
                        border = BorderStroke(1.dp, EmeraldAccent)
                    ) {
                        Text(
                            text = "+10K VC",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TestScenario.entries.forEach { item ->
                    FilterChip(
                        selected = scenario == item,
                        onClick = { onSelectScenario(item) },
                        modifier = Modifier.testTag("scenario_${item.name.lowercase()}"),
                        label = { Text(item.label, fontSize = 11.sp, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldDeep,
                            selectedLabelColor = Color.White,
                            containerColor = CabinetSurface,
                            labelColor = PewterText
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Speed:", style = MaterialTheme.typography.labelSmall, color = PewterText)
                SpinSpeed.entries.forEach { sp ->
                    FilterChip(
                        selected = speed == sp,
                        onClick = { onSelectSpeed(sp) },
                        modifier = Modifier.testTag("speed_${sp.name.lowercase()}"),
                        label = { Text(sp.label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepBronze,
                            selectedLabelColor = ChampagneGold,
                            containerColor = CabinetSurface,
                            labelColor = PewterText
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun FullPlaySessionCard(
    state: SlotsUiState,
    formatter: NumberFormat,
    unit: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = VelvetSurface,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("SESSION TELEMETRY", style = MaterialTheme.typography.labelSmall, color = BrushedGold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Spins Played", color = PewterText, style = MaterialTheme.typography.bodyMedium)
                Text("${state.totalSpins}", color = IvoryText, fontFamily = OrbitronFontFamily, fontSize = 13.sp)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Win Rate", color = PewterText, style = MaterialTheme.typography.bodyMedium)
                Text("${"%.1f".format(state.winRatePercent)}%", color = EmeraldAccent, fontFamily = OrbitronFontFamily, fontSize = 13.sp)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Biggest Win", color = PewterText, style = MaterialTheme.typography.bodyMedium)
                Text("${formatter.format(state.biggestWin)} $unit", color = ChampagneGold, fontFamily = OrbitronFontFamily, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun ControlDeck(
    state: SlotsUiState,
    unit: String,
    onCycleLines: () -> Unit,
    onStepBet: (Int) -> Unit,
    onMaxBet: () -> Unit,
    onSpin: () -> Unit,
    onToggleAutoSpin: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CabinetSurface,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("lines_selector_button")
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !state.isSpinning, onClick = onCycleLines),
                    shape = RoundedCornerShape(12.dp),
                    color = CabinetElevated,
                    border = BorderStroke(1.dp, DeepBronze)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("LINES", fontSize = 10.sp, color = PewterText)
                        Text(
                            text = "${state.activeLines}/5",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = BrushedGold
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { onStepBet(-1) },
                        enabled = !state.isSpinning,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("bet_decrease_button")
                            .clip(CircleShape)
                            .background(CabinetElevated)
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease bet per line", tint = IvoryText)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("BET / LINE", fontSize = 10.sp, color = PewterText)
                        Text(
                            text = "${state.betPerLine}",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = IvoryText
                        )
                    }

                    IconButton(
                        onClick = { onStepBet(1) },
                        enabled = !state.isSpinning,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("bet_increase_button")
                            .clip(CircleShape)
                            .background(CabinetElevated)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase bet per line", tint = IvoryText)
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("TOTAL BET", fontSize = 10.sp, color = PewterText)
                    Text(
                        text = "${state.totalBet} $unit",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = ChampagneGold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onMaxBet,
                    enabled = !state.isSpinning,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("max_bet_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DeepBronze)
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = BrushedGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("MAX", color = BrushedGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onToggleAutoSpin,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("auto_spin_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, if (state.autoSpinEnabled) EmeraldAccent else SubtleBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (state.autoSpinEnabled) EmeraldDeep.copy(alpha = 0.65f) else Color.Transparent
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoMode,
                        contentDescription = null,
                        tint = if (state.autoSpinEnabled) EmeraldAccent else PewterText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (state.autoSpinEnabled) "STOP" else "AUTO",
                        color = if (state.autoSpinEnabled) Color.White else PewterText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = onSpin,
                    enabled = !state.isSpinning,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 54.dp)
                        .testTag("spin_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RubyAccent,
                        contentColor = IvoryText,
                        disabledContainerColor = CrimsonVelvet.copy(alpha = 0.6f),
                        disabledContentColor = PewterText
                    ),
                    border = BorderStroke(1.5.dp, BrushedGold)
                ) {
                    Text(
                        text = if (state.isSpinning) "SPINNING..." else "SPIN",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
    }
}
