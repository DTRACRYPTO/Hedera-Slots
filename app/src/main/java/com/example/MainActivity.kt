package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.SlotsViewModel
import com.example.ui.components.WalletConnectSheet
import com.example.ui.screens.PaytableScreen
import com.example.ui.screens.SlotFloorScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.AureliaSlotsTheme
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PewterText
import com.example.ui.theme.VelvetSurface

const val ROUTE_SLOTS = "slots"
const val ROUTE_PAYTABLE = "paytable"
const val ROUTE_VAULT = "vault"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val Destinations = listOf(
    NavDestination(
        route = ROUTE_SLOTS,
        labelRes = R.string.nav_slots,
        selectedIcon = Icons.Filled.Casino,
        unselectedIcon = Icons.Outlined.Casino,
        testTag = "nav_slots_tab"
    ),
    NavDestination(
        route = ROUTE_PAYTABLE,
        labelRes = R.string.nav_paytable,
        selectedIcon = Icons.Filled.GridOn,
        unselectedIcon = Icons.Outlined.GridOn,
        testTag = "nav_paytable_tab"
    ),
    NavDestination(
        route = ROUTE_VAULT,
        labelRes = R.string.nav_vault,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_vault_tab"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AureliaSlotsTheme {
                AureliaSlotsApp()
            }
        }
    }
}

@Composable
fun AureliaSlotsApp(
    viewModel: SlotsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_SLOTS
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current

    LaunchedEffect(state.hapticPulseId) {
        if (state.hapticPulseId > 0L && state.hapticsEnabled) {
            haptics.performHapticFeedback(
                if (state.hapticStrong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
            )
        }
    }

    fun navigateTo(route: String) {
        viewModel.soundEngine.playUiClick()
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = VelvetSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        Destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBg,
                                    selectedTextColor = BrushedGold,
                                    indicatorColor = BrushedGold,
                                    unselectedIconColor = PewterText,
                                    unselectedTextColor = PewterText
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = VelvetSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBg,
                                    selectedTextColor = BrushedGold,
                                    indicatorColor = BrushedGold,
                                    unselectedIconColor = PewterText,
                                    unselectedTextColor = PewterText
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_SLOTS
                    ) {
                        composable(ROUTE_SLOTS) {
                            SlotFloorScreen(
                                state = state,
                                onSelectGame = viewModel::selectGame,
                                onOpenWalletSheet = viewModel::openWalletSheet,
                                onSelectMode = viewModel::setPlayMode,
                                onToggleSound = viewModel::toggleSound,
                                onToggleHaptics = viewModel::toggleHaptics,
                                onCycleLines = viewModel::cycleActiveLines,
                                onStepBet = viewModel::stepBetPerLine,
                                onMaxBet = viewModel::setMaxBet,
                                onSpin = viewModel::spin,
                                onToggleAutoSpin = viewModel::toggleAutoSpin,
                                onSelectScenario = viewModel::setTestScenario,
                                onSelectSpeed = viewModel::setSpinSpeed,
                                onTopUpTestChips = viewModel::topUpTestChips,
                                onClaimRefill = viewModel::claimVaultRefill,
                                onReelTick = viewModel::onReelTick,
                                onTeaseStarted = viewModel::onTeaseStarted,
                                onReelSettled = viewModel::onReelSettled,
                                onDisposeWhileSpinning = viewModel::forceSettleActiveSpin,
                                onDismissBanner = viewModel::dismissBanner
                            )
                        }
                        composable(ROUTE_PAYTABLE) {
                            PaytableScreen(
                                game = state.selectedGame,
                                betPerLine = state.betPerLine,
                                currencySymbol = state.activeCurrencySymbol
                            )
                        }
                        composable(ROUTE_VAULT) {
                            VaultScreen(
                                state = state,
                                onOpenWalletSheet = viewModel::openWalletSheet,
                                onClaimVaultRefill = viewModel::claimVaultRefill,
                                onTopUpTestChips = viewModel::topUpTestChips,
                                onResetTestSandbox = viewModel::resetTestTelemetry,
                                onToggleSound = viewModel::toggleSound,
                                onToggleHaptics = viewModel::toggleHaptics
                            )
                        }
                    }
                }
            }
        }

        if (state.showWalletSheet) {
            WalletConnectSheet(
                state = state,
                onDismiss = viewModel::closeWalletSheet,
                onSelectNetwork = viewModel::setHederaNetwork,
                onLaunchWallet = { provider -> viewModel.launchWalletConnection(context, provider) },
                onVerifyAccount = viewModel::verifyAndLoadAccount,
                onLookupToken = viewModel::lookupCustomHtsToken,
                onSelectToken = viewModel::selectToken,
                onPrepareAndLaunchSpinTx = { viewModel.prepareAndLaunchOnChainSpin(context) },
                onDisconnect = viewModel::disconnectWallet
            )
        }
    }
}
