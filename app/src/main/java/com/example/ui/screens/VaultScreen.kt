package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PlayMode
import com.example.domain.SpinRecord
import com.example.domain.WinTier
import com.example.ui.SlotsUiState
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.CabinetSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PewterText
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VelvetSurface
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VaultScreen(
    state: SlotsUiState,
    onOpenWalletSheet: () -> Unit,
    onClaimVaultRefill: () -> Unit,
    onTopUpTestChips: () -> Unit,
    onResetTestSandbox: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    val unit = state.activeCurrencySymbol

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(horizontal = 16.dp)
            .testTag("vault_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                Text(
                    text = "HEDERA & CHIP VAULT",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = BrushedGold
                )
                Text(
                    text = "Manage HashPack / Champagne Wallet HTS assets, Full Play & Test Mode bankrolls, and telemetry.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PewterText
                )
            }
        }

        // Hedera Wallet Summary Card
        item {
            Surface(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = EmeraldDeep.copy(alpha = 0.45f),
                border = BorderStroke(1.5.dp, EmeraldAccent.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.isWalletConnected) {
                                "${state.walletProvider.displayName.uppercase()} • ${state.hederaNetwork.label.uppercase()}"
                            } else {
                                "HASHPACK & CHAMPAGNE WALLET"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent
                        )
                        Text(
                            text = if (state.isWalletConnected) {
                                "${state.connectedAccountId} • ${state.selectedToken?.formattedBalance() ?: "0"} ${state.selectedToken?.symbol ?: "HBAR"}"
                            } else {
                                "Not connected — tap to pair or sync 0.0.x"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = onOpenWalletSheet,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("vault_open_wallet_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Text(if (state.isWalletConnected) "Manage" else "Connect", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Bankroll Cards
        item {
            Surface(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CabinetSurface,
                border = BorderStroke(1.5.dp, DeepBronze)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("FULL PLAY BANKROLL", style = MaterialTheme.typography.labelSmall, color = PewterText)
                            Text(
                                text = "${formatter.format(state.fullPlayChips)} $unit",
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = BrushedGold
                            )
                        }
                        Button(
                            onClick = onClaimVaultRefill,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("vault_claim_refill_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrushedGold,
                                contentColor = ObsidianBg
                            )
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Claim +2,500", fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TEST MODE SANDBOX", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                            Text(
                                text = "${formatter.format(state.testModeChips)} VC",
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = IvoryText
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onTopUpTestChips,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("vault_test_topup_button"),
                                border = BorderStroke(1.dp, EmeraldAccent)
                            ) {
                                Icon(Icons.Filled.Science, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+10K", color = EmeraldAccent)
                            }
                            OutlinedButton(
                                onClick = onResetTestSandbox,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("vault_reset_sandbox_button"),
                                border = BorderStroke(1.dp, SubtleBorder)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Reset sandbox", tint = PewterText, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Session Telemetry Grid
        item {
            Surface(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = VelvetSurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("CABINET TELEMETRY", fontFamily = CinzelFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrushedGold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCell("TOTAL SPINS", state.totalSpins.toString(), Modifier.weight(1f))
                        StatCell("WIN RATE", "${"%.1f".format(state.winRatePercent)}%", Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCell("BIGGEST WIN", "${formatter.format(state.biggestWin)} $unit", Modifier.weight(1f))
                        StatCell("TOTAL WON", "${formatter.format(state.totalWon)} $unit", Modifier.weight(1f))
                    }
                }
            }
        }

        // Sensory Settings
        item {
            Surface(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CabinetSurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SENSORY SETTINGS", fontFamily = CinzelFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrushedGold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Casino Sound Effects", color = IvoryText, style = MaterialTheme.typography.titleMedium)
                            Text("Mechanical reel ticks, chimes & fanfares", color = PewterText, style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = state.soundEnabled,
                            onCheckedChange = { onToggleSound() },
                            modifier = Modifier.testTag("vault_sound_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = BrushedGold)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Cabinet Haptic Thuds", color = IvoryText, style = MaterialTheme.typography.titleMedium)
                            Text("Tactile vibration on reel stops and big wins", color = PewterText, style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = state.hapticsEnabled,
                            onCheckedChange = { onToggleHaptics() },
                            modifier = Modifier.testTag("vault_haptics_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = EmeraldAccent)
                        )
                    }
                }
            }
        }

        // Copyright & Contract Notice
        item {
            Surface(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = VelvetSurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = BrushedGold, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Copyright © 2016 Safeth Ministries. All rights reserved. Supports Hedera Smart Contract Service (AureliaSlotsVault) and HTS tokenized assets via HashPack and Champagne Wallet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PewterText
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                Text("RECENT SPIN LEDGER", fontFamily = CinzelFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrushedGold)
            }
        }

        if (state.recentHistory.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = CabinetSurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Text(
                        text = "Spin the reels on the Slots floor to record live session telemetry here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PewterText,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(state.recentHistory, key = { it.id }) { record ->
                SpinHistoryRow(record = record, formatter = formatter)
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = CabinetSurface,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 10.sp, color = PewterText)
            Text(
                text = value,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = ChampagneGold
            )
        }
    }
}

@Composable
private fun SpinHistoryRow(record: SpinRecord, formatter: NumberFormat) {
    val timeText = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(record.timestampMillis))
    val winColor = when (record.winTier) {
        WinTier.JACKPOT -> ChampagneGold
        WinTier.BIG_WIN -> EmeraldAccent
        WinTier.WIN -> BrushedGold
        WinTier.NONE -> PewterText
    }

    Surface(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = CabinetSurface,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${record.game.title} (${if (record.mode == PlayMode.TEST_MODE) "Test" else "Full"}) • Bet ${record.totalBet} ${record.currencySymbol}",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 13.sp,
                    color = IvoryText
                )
                Text(
                    text = "$timeText${record.topSymbol?.let { " • ${it.titleForGame(record.game)}" } ?: ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PewterText
                )
            }
            Text(
                text = if (record.totalPayout > 0) "+${formatter.format(record.totalPayout)} ${record.currencySymbol}" else "0",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = winColor
            )
        }
    }
}
