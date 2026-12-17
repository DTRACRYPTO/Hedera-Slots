package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.domain.SlotGame
import com.example.domain.SlotSymbol
import com.example.domain.WinTier
import com.example.domain.WinningLine
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SlotSymbolCanvas(
    symbol: SlotSymbol,
    modifier: Modifier = Modifier,
    game: SlotGame = SlotGame.AURELIA_777,
    isHighlighted: Boolean = false
) {
    Canvas(modifier = modifier) {
        if (isHighlighted) {
            val glowColor = Color(game.primaryHex).copy(alpha = 0.42f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = center,
                    radius = min(size.width, size.height) * 0.56f
                ),
                radius = min(size.width, size.height) * 0.56f,
                center = center
            )
        }
        drawSlotSymbol(symbol, center, min(size.width, size.height) * 0.38f, game)
    }
}

fun DrawScope.drawSlotSymbol(
    symbol: SlotSymbol,
    center: Offset,
    radius: Float,
    game: SlotGame = SlotGame.AURELIA_777
) {
    when (game) {
        SlotGame.AURELIA_777 -> drawClassicSymbol(symbol, center, radius)
        SlotGame.SAFETH_TEMPLE -> drawTempleSymbol(symbol, center, radius)
        SlotGame.HEDERA_NEON -> drawHederaCyberSymbol(symbol, center, radius)
    }
}

private fun DrawScope.drawClassicSymbol(symbol: SlotSymbol, center: Offset, r: Float) {
    when (symbol) {
        SlotSymbol.SEVEN -> drawTripleSeven(center, r, Color(0xFFFFF3B0), Color(0xFFF0C451), Color(0xFFB57B10))
        SlotSymbol.DIAMOND -> drawEmeraldDiamond(center, r, Color(0xFF6FFFE9), Color(0xFF14B885), Color(0xFF064E3B))
        SlotSymbol.CROWN -> drawRoyalCrown(center, r)
        SlotSymbol.BELL -> drawLibertyBell(center, r)
        SlotSymbol.BAR -> drawGoldBar(center, r, Color(0xFFFFF3B0), Color(0xFFF0C451), Color(0xFF9A6708))
        SlotSymbol.CHERRY -> drawRubyCherries(center, r)
        SlotSymbol.CLOVER -> drawLuckyClover(center, r)
    }
}

private fun DrawScope.drawTempleSymbol(symbol: SlotSymbol, center: Offset, r: Float) {
    when (symbol) {
        SlotSymbol.SEVEN -> drawGoldenArk(center, r)
        SlotSymbol.DIAMOND -> drawSacredAnkh(center, r)
        SlotSymbol.CROWN -> drawScarabMedallion(center, r)
        SlotSymbol.BELL -> drawChalice(center, r)
        SlotSymbol.BAR -> drawGoldBar(center, r, Color(0xFFFDE68A), Color(0xFFD97706), Color(0xFF78350F))
        SlotSymbol.CHERRY -> drawRubyLotus(center, r)
        SlotSymbol.CLOVER -> drawTempleSun(center, r)
    }
}

private fun DrawScope.drawHederaCyberSymbol(symbol: SlotSymbol, center: Offset, r: Float) {
    when (symbol) {
        SlotSymbol.SEVEN -> drawHederaCore(center, r)
        SlotSymbol.DIAMOND -> drawEmeraldDiamond(center, r, Color(0xFFA5F3FC), Color(0xFF06B6D4), Color(0xFF164E63))
        SlotSymbol.CROWN -> drawTripleSeven(center, r, Color(0xFFE9D5FF), Color(0xFFA855F7), Color(0xFF581C87))
        SlotSymbol.BELL -> drawHexNode(center, r, Color(0xFF34D399))
        SlotSymbol.BAR -> drawGoldBar(center, r, Color(0xFFBAE6FD), Color(0xFF38BDF8), Color(0xFF0C4A6E))
        SlotSymbol.CHERRY -> drawPulseBolt(center, r)
        SlotSymbol.CLOVER -> drawHexNode(center, r, Color(0xFFA855F7))
    }
}

private fun DrawScope.drawTripleSeven(center: Offset, r: Float, light: Color, mid: Color, dark: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(mid.copy(alpha = 0.35f), Color.Transparent),
            center = center,
            radius = r * 1.15f
        ),
        radius = r * 1.15f,
        center = center
    )

    val goldBrush = Brush.linearGradient(
        colors = listOf(light, mid, dark),
        start = Offset(center.x - r, center.y - r),
        end = Offset(center.x + r, center.y + r)
    )
    val rimColor = Color(0xFF2E1B00)

    val offsets = listOf(
        Triple(Offset(-r * 0.42f, r * 0.06f), 0.72f, -6f),
        Triple(Offset(r * 0.42f, r * 0.06f), 0.72f, 6f),
        Triple(Offset(0f, -r * 0.04f), 0.94f, 0f)
    )

    for ((off, scale, deg) in offsets) {
        val sr = r * scale
        val c = center + off
        rotate(degrees = deg, pivot = c) {
            val path = Path().apply {
                moveTo(c.x - sr * 0.56f, c.y - sr * 0.62f)
                lineTo(c.x + sr * 0.58f, c.y - sr * 0.62f)
                lineTo(c.x + sr * 0.58f, c.y - sr * 0.32f)
                lineTo(c.x - sr * 0.02f, c.y + sr * 0.68f)
                lineTo(c.x - sr * 0.36f, c.y + sr * 0.68f)
                lineTo(c.x + sr * 0.20f, c.y - sr * 0.32f)
                lineTo(c.x - sr * 0.56f, c.y - sr * 0.32f)
                close()
            }
            drawPath(path, color = rimColor, style = Stroke(width = sr * 0.14f, join = StrokeJoin.Round))
            drawPath(path, brush = goldBrush)
            drawLine(
                color = Color(0xCCFFFFFF),
                start = Offset(c.x - sr * 0.45f, c.y - sr * 0.50f),
                end = Offset(c.x + sr * 0.42f, c.y - sr * 0.50f),
                strokeWidth = sr * 0.08f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawEmeraldDiamond(center: Offset, r: Float, light: Color, mid: Color, dark: Color) {
    val topY = center.y - r * 0.72f
    val midY = center.y - r * 0.22f
    val botY = center.y + r * 0.85f

    val outer = Path().apply {
        moveTo(center.x - r * 0.54f, topY)
        lineTo(center.x + r * 0.54f, topY)
        lineTo(center.x + r * 0.92f, midY)
        lineTo(center.x, botY)
        lineTo(center.x - r * 0.92f, midY)
        close()
    }
    drawPath(
        outer,
        brush = Brush.linearGradient(
            colors = listOf(light, mid, dark),
            start = Offset(center.x - r, topY),
            end = Offset(center.x + r, botY)
        )
    )
    val table = Path().apply {
        moveTo(center.x - r * 0.44f, topY + r * 0.08f)
        lineTo(center.x + r * 0.44f, topY + r * 0.08f)
        lineTo(center.x + r * 0.58f, midY)
        lineTo(center.x - r * 0.58f, midY)
        close()
    }
    drawPath(table, color = Color(0x55FFFFFF))
    drawPath(outer, color = light, style = Stroke(width = r * 0.06f, join = StrokeJoin.Round))
}

private fun DrawScope.drawRoyalCrown(center: Offset, r: Float) {
    val baseY = center.y + r * 0.54f
    val bandTopY = center.y + r * 0.24f
    val crownPath = Path().apply {
        moveTo(center.x - r * 0.78f, bandTopY)
        lineTo(center.x - r * 0.88f, center.y - r * 0.42f)
        lineTo(center.x - r * 0.38f, center.y - r * 0.02f)
        lineTo(center.x, center.y - r * 0.65f)
        lineTo(center.x + r * 0.38f, center.y - r * 0.02f)
        lineTo(center.x + r * 0.88f, center.y - r * 0.42f)
        lineTo(center.x + r * 0.78f, bandTopY)
        close()
    }
    drawPath(
        crownPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFF0A8), Color(0xFFF0C451), Color(0xFF9A6708)),
            startY = center.y - r * 0.7f,
            endY = baseY
        )
    )
    drawPath(crownPath, color = Color(0xFF5C3D02), style = Stroke(width = r * 0.06f, join = StrokeJoin.Round))
    drawRoundRect(
        color = Color(0xFFB91C1C),
        topLeft = Offset(center.x - r * 0.78f, bandTopY),
        size = Size(r * 1.56f, r * 0.30f),
        cornerRadius = CornerRadius(r * 0.1f, r * 0.1f)
    )
    drawRoundRect(
        color = Color(0xFFF0C451),
        topLeft = Offset(center.x - r * 0.78f, bandTopY),
        size = Size(r * 1.56f, r * 0.30f),
        cornerRadius = CornerRadius(r * 0.1f, r * 0.1f),
        style = Stroke(width = r * 0.05f)
    )
    drawCircle(Color(0xFF14B885), radius = r * 0.11f, center = Offset(center.x, center.y - r * 0.67f))
    drawCircle(Color(0xFFE03131), radius = r * 0.09f, center = Offset(center.x - r * 0.86f, center.y - r * 0.43f))
    drawCircle(Color(0xFFE03131), radius = r * 0.09f, center = Offset(center.x + r * 0.86f, center.y - r * 0.43f))
}

private fun DrawScope.drawLibertyBell(center: Offset, r: Float) {
    drawCircle(color = Color(0xFF8D6515), radius = r * 0.19f, center = Offset(center.x, center.y + r * 0.62f))
    drawCircle(
        color = Color(0xFFF0C451),
        radius = r * 0.14f,
        center = Offset(center.x, center.y - r * 0.66f),
        style = Stroke(width = r * 0.09f)
    )
    val bellPath = Path().apply {
        moveTo(center.x - r * 0.46f, center.y - r * 0.25f)
        cubicTo(
            center.x - r * 0.44f, center.y - r * 0.68f,
            center.x + r * 0.44f, center.y - r * 0.68f,
            center.x + r * 0.46f, center.y - r * 0.25f
        )
        lineTo(center.x + r * 0.68f, center.y + r * 0.38f)
        quadraticTo(center.x + r * 0.82f, center.y + r * 0.56f, center.x + r * 0.58f, center.y + r * 0.56f)
        lineTo(center.x - r * 0.58f, center.y + r * 0.56f)
        quadraticTo(center.x - r * 0.82f, center.y + r * 0.56f, center.x - r * 0.68f, center.y + r * 0.38f)
        close()
    }
    drawPath(
        bellPath,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFB57B10), Color(0xFFFFF3B0), Color(0xFFF0C451), Color(0xFF8D6515)),
            startX = center.x - r * 0.7f,
            endX = center.x + r * 0.7f
        )
    )
    drawPath(bellPath, color = Color(0xFF5C3D02), style = Stroke(width = r * 0.055f, join = StrokeJoin.Round))
}

private fun DrawScope.drawGoldBar(center: Offset, r: Float, light: Color, mid: Color, dark: Color) {
    for (layer in listOf(0, 1)) {
        val yShift = if (layer == 0) r * 0.26f else -r * 0.24f
        val xShift = if (layer == 0) 0f else -r * 0.04f
        val w = r * 1.56f
        val h = r * 0.46f
        val topLeft = Offset(center.x - w / 2f + xShift, center.y - h / 2f + yShift)
        drawRoundRect(
            brush = Brush.linearGradient(colors = listOf(light, mid, dark), start = topLeft, end = topLeft + Offset(w, h)),
            topLeft = topLeft,
            size = Size(w, h),
            cornerRadius = CornerRadius(r * 0.12f, r * 0.12f)
        )
        drawRoundRect(
            color = Color(0xFF2E1B00),
            topLeft = topLeft,
            size = Size(w, h),
            cornerRadius = CornerRadius(r * 0.12f, r * 0.12f),
            style = Stroke(width = r * 0.055f)
        )
        drawLine(
            color = Color(0xAA2E1B00),
            start = Offset(topLeft.x + r * 0.22f, topLeft.y + h * 0.5f),
            end = Offset(topLeft.x + w - r * 0.22f, topLeft.y + h * 0.5f),
            strokeWidth = r * 0.10f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawRubyCherries(center: Offset, r: Float) {
    val stemTop = Offset(center.x + r * 0.08f, center.y - r * 0.72f)
    val leftCenter = Offset(center.x - r * 0.36f, center.y + r * 0.30f)
    val rightCenter = Offset(center.x + r * 0.38f, center.y + r * 0.20f)
    val stemPath = Path().apply {
        moveTo(leftCenter.x, leftCenter.y - r * 0.24f)
        quadraticTo(center.x - r * 0.24f, center.y - r * 0.35f, stemTop.x, stemTop.y)
        moveTo(rightCenter.x, rightCenter.y - r * 0.24f)
        quadraticTo(center.x + r * 0.28f, center.y - r * 0.30f, stemTop.x, stemTop.y)
    }
    drawPath(stemPath, color = Color(0xFF22C55E), style = Stroke(width = r * 0.09f, cap = StrokeCap.Round))
    val leaf = Path().apply {
        moveTo(stemTop.x, stemTop.y)
        quadraticTo(stemTop.x + r * 0.45f, stemTop.y - r * 0.12f, stemTop.x + r * 0.52f, stemTop.y + r * 0.18f)
        quadraticTo(stemTop.x + r * 0.22f, stemTop.y + r * 0.22f, stemTop.x, stemTop.y)
    }
    drawPath(leaf, color = Color(0xFF14B885))
    for (c in listOf(leftCenter, rightCenter)) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF6B6B), Color(0xFFE03131), Color(0xFF7F1D1D)),
                center = Offset(c.x - r * 0.10f, c.y - r * 0.10f),
                radius = r * 0.44f
            ),
            radius = r * 0.36f,
            center = c
        )
        drawCircle(color = Color(0xCCFFFFFF), radius = r * 0.08f, center = Offset(c.x - r * 0.13f, c.y - r * 0.13f))
    }
}

private fun DrawScope.drawLuckyClover(center: Offset, r: Float) {
    val stem = Path().apply {
        moveTo(center.x, center.y + r * 0.08f)
        quadraticTo(center.x + r * 0.06f, center.y + r * 0.52f, center.x - r * 0.14f, center.y + r * 0.80f)
    }
    drawPath(stem, color = Color(0xFF0E8A63), style = Stroke(width = r * 0.11f, cap = StrokeCap.Round))
    val leafBrush = Brush.radialGradient(
        colors = listOf(Color(0xFF4ADE80), Color(0xFF14B885), Color(0xFF065F46)),
        center = center,
        radius = r * 0.85f
    )
    for (deg in listOf(-45f, 45f, 135f, 225f)) {
        val rad = deg * (PI / 180.0)
        val lobeCenter = Offset(
            center.x + (cos(rad) * r * 0.34f).toFloat(),
            center.y + (sin(rad) * r * 0.34f).toFloat()
        )
        drawCircle(brush = leafBrush, radius = r * 0.32f, center = lobeCenter)
        drawCircle(color = Color(0xFFA7F3D0), radius = r * 0.32f, center = lobeCenter, style = Stroke(width = r * 0.03f))
    }
    drawCircle(color = Color(0xFFF0C451), radius = r * 0.11f, center = center)
}

// --- Safeth Temple Treasures Symbols ---
private fun DrawScope.drawGoldenArk(center: Offset, r: Float) {
    val goldBrush = Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFF59E0B), Color(0xFF92400E)))
    // Carrying poles
    drawLine(Color(0xFFD97706), Offset(center.x - r * 0.92f, center.y + r * 0.34f), Offset(center.x + r * 0.92f, center.y + r * 0.34f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)
    // Chest body
    drawRoundRect(
        brush = goldBrush,
        topLeft = Offset(center.x - r * 0.65f, center.y - r * 0.15f),
        size = Size(r * 1.30f, r * 0.68f),
        cornerRadius = CornerRadius(r * 0.10f, r * 0.10f)
    )
    // Winged mercy lid
    val lid = Path().apply {
        moveTo(center.x - r * 0.72f, center.y - r * 0.18f)
        lineTo(center.x - r * 0.44f, center.y - r * 0.68f)
        lineTo(center.x, center.y - r * 0.32f)
        lineTo(center.x + r * 0.44f, center.y - r * 0.68f)
        lineTo(center.x + r * 0.72f, center.y - r * 0.18f)
        close()
    }
    drawPath(lid, brush = goldBrush)
    drawCircle(Color(0xFF06B6D4), radius = r * 0.13f, center = Offset(center.x, center.y + r * 0.18f))
}

private fun DrawScope.drawSacredAnkh(center: Offset, r: Float) {
    val brush = Brush.linearGradient(listOf(Color(0xFF67E8F9), Color(0xFF06B6D4), Color(0xFF0E7490)))
    drawCircle(brush = brush, radius = r * 0.28f, center = Offset(center.x, center.y - r * 0.38f), style = Stroke(width = r * 0.16f))
    drawLine(brush = brush, start = Offset(center.x, center.y - r * 0.10f), end = Offset(center.x, center.y + r * 0.76f), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
    drawLine(brush = brush, start = Offset(center.x - r * 0.56f, center.y + r * 0.14f), end = Offset(center.x + r * 0.56f, center.y + r * 0.14f), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
}

private fun DrawScope.drawScarabMedallion(center: Offset, r: Float) {
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF38BDF8), Color(0xFF1E3A8A))),
        radius = r * 0.70f,
        center = center
    )
    drawCircle(color = Color(0xFFF59E0B), radius = r * 0.70f, center = center, style = Stroke(width = r * 0.10f))
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFDE68A), Color(0xFFD97706))),
        topLeft = Offset(center.x - r * 0.28f, center.y - r * 0.40f),
        size = Size(r * 0.56f, r * 0.80f)
    )
}

private fun DrawScope.drawChalice(center: Offset, r: Float) {
    val cup = Path().apply {
        moveTo(center.x - r * 0.55f, center.y - r * 0.58f)
        lineTo(center.x + r * 0.55f, center.y - r * 0.58f)
        quadraticTo(center.x + r * 0.45f, center.y + r * 0.10f, center.x, center.y + r * 0.18f)
        quadraticTo(center.x - r * 0.45f, center.y + r * 0.10f, center.x - r * 0.55f, center.y - r * 0.58f)
        close()
    }
    drawPath(cup, brush = Brush.horizontalGradient(listOf(Color(0xFFB45309), Color(0xFFFDE68A), Color(0xFFD97706))))
    drawLine(Color(0xFFF59E0B), Offset(center.x, center.y + r * 0.16f), Offset(center.x, center.y + r * 0.64f), strokeWidth = r * 0.14f)
    drawLine(Color(0xFFF59E0B), Offset(center.x - r * 0.36f, center.y + r * 0.66f), Offset(center.x + r * 0.36f, center.y + r * 0.66f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF14B885), radius = r * 0.12f, center = Offset(center.x, center.y - r * 0.28f))
}

private fun DrawScope.drawRubyLotus(center: Offset, r: Float) {
    val petalBrush = Brush.verticalGradient(listOf(Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFF881337)))
    for (deg in listOf(-38f, 0f, 38f)) {
        rotate(deg, pivot = Offset(center.x, center.y + r * 0.55f)) {
            drawOval(
                brush = petalBrush,
                topLeft = Offset(center.x - r * 0.24f, center.y - r * 0.62f),
                size = Size(r * 0.48f, r * 1.15f)
            )
        }
    }
    drawCircle(Color(0xFFFDE68A), radius = r * 0.14f, center = Offset(center.x, center.y + r * 0.25f))
}

private fun DrawScope.drawTempleSun(center: Offset, r: Float) {
    for (i in 0 until 8) {
        val ang = i * (PI / 4.0)
        val p1 = Offset(center.x + (cos(ang) * r * 0.50f).toFloat(), center.y + (sin(ang) * r * 0.50f).toFloat())
        val p2 = Offset(center.x + (cos(ang) * r * 0.85f).toFloat(), center.y + (sin(ang) * r * 0.85f).toFloat())
        drawLine(Color(0xFFFBBF24), p1, p2, strokeWidth = r * 0.10f, cap = StrokeCap.Round)
    }
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))),
        radius = r * 0.44f,
        center = center
    )
}

// --- Hedera Neon Matrix Symbols ---
private fun DrawScope.drawHederaCore(center: Offset, r: Float) {
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0x5514B885), Color.Transparent)),
        radius = r * 1.1f,
        center = center
    )
    drawCircle(color = Color(0xFF14B885), radius = r * 0.74f, center = center, style = Stroke(width = r * 0.12f))
    // Stylized "H" Hashgraph pillars & dual crossbars
    drawLine(Color(0xFFA7F3D0), Offset(center.x - r * 0.28f, center.y - r * 0.44f), Offset(center.x - r * 0.28f, center.y + r * 0.44f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    drawLine(Color(0xFFA7F3D0), Offset(center.x + r * 0.28f, center.y - r * 0.44f), Offset(center.x + r * 0.28f, center.y + r * 0.44f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    drawLine(Color(0xFF34D399), Offset(center.x - r * 0.28f, center.y - r * 0.12f), Offset(center.x + r * 0.28f, center.y - r * 0.12f), strokeWidth = r * 0.10f)
    drawLine(Color(0xFF34D399), Offset(center.x - r * 0.28f, center.y + r * 0.12f), Offset(center.x + r * 0.28f, center.y + r * 0.12f), strokeWidth = r * 0.10f)
}

private fun DrawScope.drawHexNode(center: Offset, r: Float, accent: Color) {
    val hex = Path()
    for (i in 0 until 6) {
        val ang = (i * 60.0 - 30.0) * (PI / 180.0)
        val pt = Offset(center.x + (cos(ang) * r * 0.74f).toFloat(), center.y + (sin(ang) * r * 0.74f).toFloat())
        if (i == 0) hex.moveTo(pt.x, pt.y) else hex.lineTo(pt.x, pt.y)
    }
    hex.close()
    drawPath(hex, color = accent.copy(alpha = 0.25f))
    drawPath(hex, color = accent, style = Stroke(width = r * 0.10f, join = StrokeJoin.Round))
    drawCircle(Color.White, radius = r * 0.16f, center = center)
}

private fun DrawScope.drawPulseBolt(center: Offset, r: Float) {
    val bolt = Path().apply {
        moveTo(center.x + r * 0.15f, center.y - r * 0.78f)
        lineTo(center.x - r * 0.42f, center.y + r * 0.06f)
        lineTo(center.x + r * 0.02f, center.y + r * 0.06f)
        lineTo(center.x - r * 0.18f, center.y + r * 0.78f)
        lineTo(center.x + r * 0.46f, center.y - r * 0.08f)
        lineTo(center.x + r * 0.04f, center.y - r * 0.08f)
        close()
    }
    drawPath(bolt, brush = Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFA855F7))))
}

@Composable
fun PaylineOverlayCanvas(
    winningLines: List<WinningLine>,
    modifier: Modifier = Modifier
) {
    if (winningLines.isEmpty()) return

    val infiniteTransition = rememberInfiniteTransition(label = "payline_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "payline_alpha"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val colWidth = size.width / 5f
        val rowHeight = size.height / 3f

        for (win in winningLines) {
            val lineColor = Color(win.payline.colorHex)
            val path = Path()
            for (col in 0 until 5) {
                val row = win.payline.rows[col]
                val pt = Offset(
                    x = col * colWidth + colWidth / 2f,
                    y = row * rowHeight + rowHeight / 2f
                )
                if (col == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
            }
            drawPath(
                path = path,
                color = lineColor.copy(alpha = 0.28f * pulseAlpha),
                style = Stroke(width = 18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = path,
                color = lineColor.copy(alpha = pulseAlpha),
                style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            for (col in 0 until win.matchCount) {
                val row = win.payline.rows[col]
                val pt = Offset(
                    x = col * colWidth + colWidth / 2f,
                    y = row * rowHeight + rowHeight / 2f
                )
                drawCircle(color = Color.White.copy(alpha = pulseAlpha), radius = 6f, center = pt)
            }
        }
    }
}

private data class CoinParticle(
    val xFrac: Float,
    val startYFrac: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val phaseOffset: Float,
    val isEmerald: Boolean
)

@Composable
fun CoinShowerOverlay(
    winTier: WinTier,
    triggerKey: Long,
    modifier: Modifier = Modifier
) {
    if (winTier != WinTier.BIG_WIN && winTier != WinTier.JACKPOT) return

    val count = if (winTier == WinTier.JACKPOT) 48 else 26
    val particles = remember(triggerKey, count) {
        val rng = Random(triggerKey)
        List(count) {
            CoinParticle(
                xFrac = rng.nextFloat() * 0.9f + 0.05f,
                startYFrac = -0.05f - rng.nextFloat() * 0.25f,
                vx = (rng.nextFloat() - 0.5f) * 145f,
                vy = 320f + rng.nextFloat() * 350f,
                radius = if (rng.nextFloat() > 0.25f) 12f + rng.nextFloat() * 6f else 6f,
                phaseOffset = rng.nextFloat() * 6.28f,
                isEmerald = rng.nextFloat() < 0.22f
            )
        }
    }

    var elapsedMs by remember(triggerKey) { mutableLongStateOf(0L) }
    LaunchedEffect(triggerKey) {
        val startNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            elapsedMs = (now - startNanos) / 1_000_000L
            if (elapsedMs > 2800L) break
        }
    }

    val t = (elapsedMs / 1000f).coerceIn(0f, 2.8f)
    val fadeOut = if (t > 2.0f) ((2.8f - t) / 0.8f).coerceIn(0f, 1f) else 1f
    if (fadeOut <= 0f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        for (p in particles) {
            val px = p.xFrac * size.width + p.vx * t
            val py = p.startYFrac * size.height + p.vy * t + 110f * t * t
            if (py < -40f || py > size.height + 40f) continue

            val spinScaleX = cos(t * 9f + p.phaseOffset).coerceIn(-1f, 1f)
            val widthFactor = kotlin.math.abs(spinScaleX).coerceAtLeast(0.22f)

            if (p.isEmerald) {
                drawCircle(
                    color = Color(0xFF14B885).copy(alpha = fadeOut * 0.9f),
                    radius = p.radius,
                    center = Offset(px, py)
                )
            } else {
                // 3D beveled spinning gold coin
                drawOval(
                    color = Color(0xFFB57B10).copy(alpha = fadeOut),
                    topLeft = Offset(px - p.radius * widthFactor + 2f, py - p.radius + 2f),
                    size = Size(p.radius * 2f * widthFactor, p.radius * 2f)
                )
                drawOval(
                    color = Color(0xFFF0C451).copy(alpha = fadeOut),
                    topLeft = Offset(px - p.radius * widthFactor, py - p.radius),
                    size = Size(p.radius * 2f * widthFactor, p.radius * 2f)
                )
                drawOval(
                    color = Color(0xFFFFF3B0).copy(alpha = fadeOut * 0.90f),
                    topLeft = Offset(px - p.radius * widthFactor * 0.65f, py - p.radius * 0.65f),
                    size = Size(p.radius * 1.3f * widthFactor, p.radius * 1.3f),
                    style = Stroke(width = 2.2f)
                )
            }
        }
    }
}
