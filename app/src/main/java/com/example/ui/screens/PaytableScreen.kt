package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PaylineDef
import com.example.domain.SlotEngine
import com.example.domain.SlotGame
import com.example.domain.SlotSymbol
import com.example.ui.components.SlotSymbolCanvas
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

@Composable
fun PaytableScreen(
    game: SlotGame,
    betPerLine: Int,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(horizontal = 16.dp)
            .testTag("paytable_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                Text(
                    text = "${game.title.uppercase()} PAYTABLE",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color(game.primaryHex)
                )
                Text(
                    text = "${game.copyright} • Multipliers shown for $betPerLine $currencySymbol per line.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PewterText
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = EmeraldDeep.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = EmeraldAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${SlotSymbol.DIAMOND.titleForGame(game).uppercase()} & GRAND JACKPOT",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneGold
                        )
                        Text(
                            text = "${SlotSymbol.DIAMOND.titleForGame(game)} substitutes for any symbol on a payline. Five ${SlotSymbol.SEVEN.titleForGame(game)}s on an active line wins the progressive Grand Jackpot (${game.maxJackpotMultiplier}x + Pool)!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryText
                        )
                    }
                }
            }
        }

        items(SlotSymbol.entries) { symbol ->
            SymbolPayoutRow(game = game, symbol = symbol, betPerLine = betPerLine)
        }

        item {
            Surface(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = VelvetSurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ACTIVE PAYLINE GEOMETRY",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = BrushedGold
                    )
                    SlotEngine.PAYLINES.forEach { payline ->
                        PaylineDiagramRow(payline = payline)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SymbolPayoutRow(
    game: SlotGame,
    symbol: SlotSymbol,
    betPerLine: Int
) {
    Surface(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CabinetSurface,
        border = BorderStroke(
            1.dp,
            if (symbol == SlotSymbol.SEVEN) Color(game.primaryHex).copy(alpha = 0.65f) else SubtleBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(58.dp),
                shape = RoundedCornerShape(12.dp),
                color = ObsidianBg,
                border = BorderStroke(1.dp, DeepBronze.copy(alpha = 0.6f))
            ) {
                SlotSymbolCanvas(
                    symbol = symbol,
                    game = game,
                    isHighlighted = symbol == SlotSymbol.SEVEN || symbol == SlotSymbol.DIAMOND,
                    modifier = Modifier.fillMaxSize().padding(4.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = symbol.titleForGame(game),
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    if (symbol.isWild) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = EmeraldDeep,
                            border = BorderStroke(1.dp, EmeraldAccent)
                        ) {
                            Text(
                                text = "WILD",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PayoutBadge("3x", symbol.multiplierForCount(3, game) * betPerLine)
                    PayoutBadge("4x", symbol.multiplierForCount(4, game) * betPerLine)
                    PayoutBadge("5x", symbol.multiplierForCount(5, game) * betPerLine, highlight = true)
                }
            }
        }
    }
}

@Composable
private fun PayoutBadge(label: String, value: Int, highlight: Boolean = false) {
    Column {
        Text(text = label, fontSize = 10.sp, color = PewterText)
        Text(
            text = "$value",
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (highlight) BrushedGold else IvoryText
        )
    }
}

@Composable
private fun PaylineDiagramRow(payline: PaylineDef) {
    val lineColor = Color(payline.colorHex)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Line ${payline.index}: ${payline.name}",
                style = MaterialTheme.typography.bodyLarge,
                color = IvoryText
            )
            Text(
                text = "Rows ${payline.rows.joinToString("-") { (it + 1).toString() }}",
                style = MaterialTheme.typography.bodyMedium,
                color = PewterText
            )
        }

        Canvas(modifier = Modifier.size(width = 110.dp, height = 52.dp)) {
            val cw = size.width / 5f
            val rh = size.height / 3f
            for (c in 0 until 5) {
                for (r in 0 until 3) {
                    val active = payline.rows[c] == r
                    drawRoundRect(
                        color = if (active) lineColor else CabinetElevated,
                        topLeft = Offset(c * cw + 2f, r * rh + 2f),
                        size = Size(cw - 4f, rh - 4f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }
    }
}
