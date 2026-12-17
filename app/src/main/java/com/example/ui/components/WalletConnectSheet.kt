package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hedera.HederaNetwork
import com.example.hedera.HederaTokenBalance
import com.example.hedera.WalletProvider
import com.example.ui.SlotsUiState
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.CabinetElevated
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletConnectSheet(
    state: SlotsUiState,
    onDismiss: () -> Unit,
    onSelectNetwork: (HederaNetwork) -> Unit,
    onLaunchWallet: (WalletProvider) -> Unit,
    onVerifyAccount: (String) -> Unit,
    onLookupToken: (String) -> Unit,
    onSelectToken: (HederaTokenBalance) -> Unit,
    onPrepareAndLaunchSpinTx: () -> Unit,
    onDisconnect: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var accountInput by remember(state.connectedAccountId) {
        mutableStateOf(state.connectedAccountId)
    }
    var customTokenInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VelvetSurface,
        contentColor = IvoryText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "HEDERA WALLET HUB",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = BrushedGold
                    )
                    Text(
                        text = "HashPack & Champagne Wallet • Any HTS Token",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PewterText
                    )
                }
                if (state.isWalletConnected) {
                    IconButton(
                        onClick = onDisconnect,
                        modifier = Modifier.testTag("wallet_disconnect_button")
                    ) {
                        Icon(Icons.Filled.LinkOff, contentDescription = "Disconnect wallet", tint = PewterText)
                    }
                }
            }

            // Hedera Network Selector (Testnet / Mainnet)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HederaNetwork.entries.forEach { network ->
                    FilterChip(
                        selected = state.hederaNetwork == network,
                        onClick = { onSelectNetwork(network) },
                        modifier = Modifier.testTag("network_${network.name.lowercase()}"),
                        label = { Text(network.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldDeep,
                            selectedLabelColor = Color.White,
                            containerColor = CabinetSurface,
                            labelColor = PewterText
                        )
                    )
                }
            }

            // HashPack & Champagne Wallet Deep-Link Pairing
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onLaunchWallet(WalletProvider.HASHPACK) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("connect_hashpack_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldAccent,
                        contentColor = ObsidianBg
                    )
                ) {
                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("HashPack", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onLaunchWallet(WalletProvider.CHAMPAGNE) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("connect_champagne_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianBg
                    )
                ) {
                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Champagne", fontWeight = FontWeight.Bold)
                }
            }

            // WalletConnect v2 URI Copy Box
            if (state.lastPairingUri.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CabinetSurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("WalletConnect v2 Pairing URI", fontSize = 10.sp, color = PewterText)
                            Text(
                                text = state.lastPairingUri,
                                fontSize = 11.sp,
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { clipboard.setText(AnnotatedString(state.lastPairingUri)) }
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy WalletConnect URI", tint = BrushedGold)
                        }
                    }
                }
            }

            // Live Mirror Node Account Sync (0.0.x)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CabinetSurface,
                border = BorderStroke(1.dp, DeepBronze.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "VERIFY HEDERA ACCOUNT (MIRROR NODE)",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrushedGold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = accountInput,
                            onValueChange = { accountInput = it },
                            label = { Text("Account ID (e.g. 0.0.1001)") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hedera_account_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrushedGold,
                                unfocusedBorderColor = SubtleBorder,
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText
                            )
                        )
                        Button(
                            onClick = { onVerifyAccount(accountInput) },
                            enabled = !state.walletLoading,
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .testTag("verify_account_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrushedGold,
                                contentColor = ObsidianBg
                            )
                        ) {
                            if (state.walletLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = ObsidianBg
                                )
                            } else {
                                Text("Sync", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Status Message
            if (state.walletStatusMessage != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldDeep.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = state.walletStatusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Wallet HTS Token Portfolio Selector
            if (state.walletTokens.isNotEmpty()) {
                Text(
                    text = "CONNECTED WALLET HTS ASSETS",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrushedGold
                )

                state.walletTokens.forEach { token ->
                    val selected = state.selectedTokenId == token.tokenId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectToken(token) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) EmeraldDeep.copy(alpha = 0.55f) else CabinetElevated,
                        border = BorderStroke(1.dp, if (selected) EmeraldAccent else SubtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${token.symbol} (${token.tokenId})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryText
                                )
                                Text(
                                    text = token.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PewterText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = token.formattedBalance(),
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = BrushedGold
                                )
                                if (selected) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Selected token", tint = EmeraldAccent)
                                }
                            }
                        }
                    }
                }
            }

            // Custom HTS Token Lookup
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customTokenInput,
                    onValueChange = { customTokenInput = it },
                    label = { Text("Add HTS Token ID (0.0.x)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_hts_token_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldAccent,
                        unfocusedBorderColor = SubtleBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText
                    )
                )
                OutlinedButton(
                    onClick = { onLookupToken(customTokenInput) },
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("lookup_hts_token_button"),
                    border = BorderStroke(1.dp, EmeraldAccent)
                ) {
                    Icon(Icons.Filled.Search, contentDescription = "Lookup HTS token", tint = EmeraldAccent)
                }
            }

            // On-Chain AureliaSlotsVault Spin Commitment Builder
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CabinetSurface,
                border = BorderStroke(1.dp, DeepBronze)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "HSCS VAULT COMMIT-SPIN PAYLOAD",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                    Text(
                        text = "Prepare a Keccak-256 commitSpin transaction for ${state.selectedGame.title} using ${state.activeCurrencySymbol} via ${state.walletProvider.displayName}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PewterText
                    )
                    Button(
                        onClick = onPrepareAndLaunchSpinTx,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("dispatch_onchain_tx_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrushedGold,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sign CommitSpin in ${state.walletProvider.displayName}", fontWeight = FontWeight.Bold)
                    }

                    state.lastCommitPayload?.let { payload ->
                        Text(
                            text = "Contract: ${payload.vaultContractAddress}\nCommit: ${payload.clientCommitHashHex.take(20)}...\nCalldata: ${payload.abiCalldataHex.take(26)}...",
                            fontSize = 11.sp,
                            color = EmeraldAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
