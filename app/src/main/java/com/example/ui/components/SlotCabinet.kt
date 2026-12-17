package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.SlotEngine
import com.example.domain.SpinOutcome
import com.example.domain.SpinSpeed
import com.example.domain.WinTier
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.CabinetElevated
import com.example.ui.theme.CabinetSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PewterText
import com.example.ui.theme.RubyAccent
import com.example.ui.theme.WarmAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun SlotCabinet(
    spinId: Long,
    stopIndices: List<Int>,
    isSpinning: Boolean,
    spinSpeed: SpinSpeed,
    activeLines: Int,
    pendingOutcome: SpinOutcome?,
    settledOutcome: SpinOutcome?,
    teaseActive: Boolean,
    showSideLever: Boolean,
    onPullLever: () -> Unit,
    onReelTick: () -> Unit,
    onTeaseStarted: (Long) -> Unit,
    onReelSettled: (Long, Int) -> Unit,
    onDisposeWhileSpinning: () -> Unit,
    modifier: Modifier = Modifier
) {
    // One continuous strip Animatable per reel column
    val reelAnimatables = remember {
        List(SlotEngine.REEL_COUNT) { idx ->
            Animatable(stopIndices.getOrElse(idx) { 10 }.toFloat())
        }
    }
    val reelVelocities = remember {
        List(SlotEngine.REEL_COUNT) { mutableFloatStateOf(0f) }
    }
    val leverAnim = remember { Animatable(0f) }

    DisposableEffect(Unit) {
        onDispose {
            onDisposeWhileSpinning()
        }
    }

    // Animate pull lever recoil whenever a spin triggers
    LaunchedEffect(spinId) {
        if (spinId == 0L) return@LaunchedEffect
        launch {
            leverAnim.animateTo(1f, tween(160, easing = FastOutSlowInEasing))
            leverAnim.animateTo(0f, spring(dampingRatio = 0.48f, stiffness = 300f))
        }
    }

    // Staggered 5-reel physics loop
    LaunchedEffect(spinId) {
        if (spinId == 0L) return@LaunchedEffect
        val isTease = pendingOutcome?.isNearMissTease == true

        for (reelIdx in 0 until SlotEngine.REEL_COUNT) {
            launch {
                val anim = reelAnimatables[reelIdx]
                val stripSize = SlotEngine.REEL_STRIPS[reelIdx].size
                val targetStop = ((stopIndices[reelIdx] % stripSize) + stripSize) % stripSize

                val curInt = floor(anim.value).toInt()
                val curMod = ((curInt % stripSize) + stripSize) % stripSize
                val stepsDown = ((curMod - targetStop) % stripSize + stripSize) % stripSize
                val extraSteps = if (stepsDown == 0) stripSize else stepsDown
                val rotations = 2 + reelIdx / 2
                val targetPos = (curInt - extraSteps - rotations * stripSize).toFloat()

                // Phase 1: Anticipation recoil upward
                delay(reelIdx * 32L)
                anim.animateTo(
                    targetValue = anim.value + 0.26f,
                    animationSpec = tween(durationMillis = 85, easing = FastOutSlowInEasing)
                )

                // Phase 2: High-speed spin + staggered deceleration
                val extraTeaseMs = if (isTease && reelIdx == SlotEngine.REEL_COUNT - 1) 920 else 0
                val spinDuration = spinSpeed.reelBaseMs + reelIdx * spinSpeed.reelStaggerMs + extraTeaseMs

                if (isTease && reelIdx == SlotEngine.REEL_COUNT - 1) {
                    delay(120L)
                    onTeaseStarted(spinId)
                }

                var lastTickInt = floor(anim.value).toInt()
                var prevValue = anim.value
                val startPos = anim.value
                val totalDistance = abs(targetPos - startPos)

                anim.animateTo(
                    targetValue = targetPos - 0.16f,
                    animationSpec = tween(
                        durationMillis = spinDuration,
                        easing = CubicBezierEasing(0.14f, 0.86f, 0.24f, 1.0f)
                    )
                ) {
                    val delta = abs(value - prevValue)
                    prevValue = value
                    reelVelocities[reelIdx].floatValue = (delta * 2.8f).coerceIn(0f, 1f)

                    val curFloor = floor(value).toInt()
                    val remainingDist = abs(value - targetPos)
                    if (curFloor != lastTickInt && remainingDist < stripSize * 0.7f && remainingDist > 0.35f) {
                        lastTickInt = curFloor
                        onReelTick()
                    }
                    // Normalize if totalDistance is huge
                    if (totalDistance <= 0f) Unit
                }

                reelVelocities[reelIdx].floatValue = 0f

                // Phase 3: Mechanical bounce settle
                anim.animateTo(
                    targetValue = targetPos,
                    animationSpec = spring(dampingRatio = 0.54f, stiffness = 420f)
                )
                onReelSettled(spinId, reelIdx)
            }
        }
    }

    // Winning cell glow pulse
    val infiniteTransition = rememberInfiniteTransition(label = "win_glow")
    val winPulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "win_cell_pulse"
    )

    val cabinetBorderColor by animateColorAsState(
        targetValue = when {
            teaseActive -> WarmAmber
            settledOutcome?.winTier == WinTier.JACKPOT -> ChampagneGold
            settledOutcome?.winTier == WinTier.BIG_WIN -> EmeraldAccent
            settledOutcome?.winTier == WinTier.WIN -> BrushedGold
            else -> DeepBronze
        },
        animationSpec = tween(300),
        label = "cabinet_border"
    )

    val winningCells = remember(settledOutcome) {
        val set = mutableSetOf<Pair<Int, Int>>()
        settledOutcome?.winningLines?.forEach { win ->
            for (col in 0 until win.matchCount) {
                set.add(col to win.payline.rows[col])
            }
        }
        set
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Main Brass & Obsidian Slot Cabinet
        Surface(
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1.42f),
            shape = RoundedCornerShape(22.dp),
            color = CabinetSurface,
            border = BorderStroke(2.5.dp, cabinetBorderColor),
            shadowElevation = 14.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1F283B), Color(0xFF0E131D), Color(0xFF1B2334))
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Payline Indicator Rail
                    PaylineIndicatorRail(activeLines = activeLines)

                    Spacer(modifier = Modifier.width(6.dp))

                    // 5x3 Recessed Reel Window
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianBg)
                            .border(1.5.dp, DeepBronze.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (reelIdx in 0 until SlotEngine.REEL_COUNT) {
                                val isTeaseReel = teaseActive && reelIdx == SlotEngine.REEL_COUNT - 1
                                ReelColumnCanvas(
                                    reelIndex = reelIdx,
                                    stripPosition = reelAnimatables[reelIdx].value,
                                    velocity = reelVelocities[reelIdx].floatValue,
                                    isTeaseHighlight = isTeaseReel,
                                    winningRows = winningCells.filter { it.first == reelIdx }.map { it.second }.toSet(),
                                    winPulse = winPulse,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }

                        // Glowing animated paylines overlay
                        if (!isSpinning && settledOutcome != null && settledOutcome.winningLines.isNotEmpty()) {
                            PaylineOverlayCanvas(winningLines = settledOutcome.winningLines)
                        }

                        // Cylindrical drum shadow overlay (top & bottom curved reel depth)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color(0xC805070C),
                                        0.16f to Color(0x2805070C),
                                        0.50f to Color.Transparent,
                                        0.84f to Color(0x2805070C),
                                        1.0f to Color(0xC805070C)
                                    )
                                )
                        )

                        // Coin Shower Particle Burst for Big Win / Jackpot
                        if (!isSpinning && settledOutcome != null) {
                            CoinShowerOverlay(
                                winTier = settledOutcome.winTier,
                                triggerKey = spinId
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Right Payline Indicator Rail
                    PaylineIndicatorRail(activeLines = activeLines)
                }
            }
        }

        // Tactile Mechanical Pull Lever on wider screens
        if (showSideLever) {
            Spacer(modifier = Modifier.width(10.dp))
            MechanicalPullLever(
                pullProgress = leverAnim.value,
                enabled = !isSpinning,
                onPull = onPullLever
            )
        }
    }
}

@Composable
private fun ReelColumnCanvas(
    reelIndex: Int,
    stripPosition: Float,
    velocity: Float,
    isTeaseHighlight: Boolean,
    winningRows: Set<Int>,
    winPulse: Float,
    modifier: Modifier = Modifier
) {
    val strip = SlotEngine.REEL_STRIPS[reelIndex]
    val n = strip.size

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF0B0F18), Color(0xFF151C2B), Color(0xFF0B0F18))
                )
            )
    ) {
        val cellHeight = size.height / 3f
        val baseIdx = floor(stripPosition).toInt()
        val frac = stripPosition - baseIdx

        clipRect {
            // Subtle motion-blur vertical streaks while spinning fast
            if (velocity > 0.25f) {
                val streakAlpha = (velocity * 0.16f).coerceAtMost(0.18f)
                drawLine(
                    color = ChampagneGold.copy(alpha = streakAlpha),
                    start = Offset(size.width * 0.25f, 0f),
                    end = Offset(size.width * 0.25f, size.height),
                    strokeWidth = 3f
                )
                drawLine(
                    color = Color.White.copy(alpha = streakAlpha * 0.7f),
                    start = Offset(size.width * 0.75f, 0f),
                    end = Offset(size.width * 0.75f, size.height),
                    strokeWidth = 2f
                )
            }

            // Draw symbols for visible window (-1..3 covers smooth scroll wrap)
            for (k in -1..3) {
                val symIdx = ((baseIdx + k) % n + n) % n
                val symbol = strip[symIdx]
                val centerY = (k + 0.5f - frac) * cellHeight
                val center = Offset(size.width / 2f, centerY)
                val symRadius = min(size.width, cellHeight) * 0.36f

                // Winning cell golden aura
                if (velocity == 0f && k in winningRows) {
                    drawRoundRect(
                        color = BrushedGold.copy(alpha = 0.22f * winPulse),
                        topLeft = Offset(3f, k * cellHeight + 3f),
                        size = Size(size.width - 6f, cellHeight - 6f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = ChampagneGold.copy(alpha = 0.85f * winPulse),
                        topLeft = Offset(3f, k * cellHeight + 3f),
                        size = Size(size.width - 6f, cellHeight - 6f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 3f)
                    )
                }

                val scaleBoost = if (velocity == 0f && k in winningRows) 1.0f + 0.08f * winPulse else 1.0f
                drawSlotSymbol(symbol, center, symRadius * scaleBoost)
            }

            // Horizontal divider hairlines between rows
            drawLine(
                color = Color(0x18FFFFFF),
                start = Offset(0f, cellHeight),
                end = Offset(size.width, cellHeight),
                strokeWidth = 1f
            )
            drawLine(
                color = Color(0x18FFFFFF),
                start = Offset(0f, cellHeight * 2f),
                end = Offset(size.width, cellHeight * 2f),
                strokeWidth = 1f
            )
        }

        // Near-miss tension rim glow on Reel 5
        if (isTeaseHighlight) {
            drawRoundRect(
                color = WarmAmber.copy(alpha = 0.75f),
                topLeft = Offset(2f, 2f),
                size = Size(size.width - 4f, size.height - 4f),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 5f)
            )
        }
    }
}

@Composable
private fun PaylineIndicatorRail(activeLines: Int) {
    Column(
        modifier = Modifier.fillMaxHeight().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SlotEngine.PAYLINES.forEach { payline ->
            val enabled = payline.index <= activeLines
            val color = if (enabled) Color(payline.colorHex) else PewterText.copy(alpha = 0.25f)
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (enabled) color.copy(alpha = 0.20f) else Color.Transparent)
                    .border(1.dp, color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = payline.index.toString(),
                    color = color,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OrbitronFontFamily
                )
            }
        }
    }
}

@Composable
private fun MechanicalPullLever(
    pullProgress: Float,
    enabled: Boolean,
    onPull: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(44.dp)
            .height(170.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(CabinetElevated)
            .border(1.5.dp, DeepBronze, RoundedCornerShape(22.dp))
            .clickable(enabled = enabled, onClick = onPull)
            .semantics { contentDescription = "Pull slot lever to spin" }
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pivotY = size.height * 0.78f
            val topY = size.height * 0.14f
            val knobY = topY + pullProgress * (pivotY - topY) * 0.88f

            // Slot channel
            drawLine(
                color = ObsidianBg,
                start = Offset(size.width / 2f, topY),
                end = Offset(size.width / 2f, pivotY),
                strokeWidth = 10f
            )
            // Chrome shaft
            drawLine(
                brush = Brush.horizontalGradient(listOf(Color(0xFF9EA7B8), Color.White, Color(0xFF6B7280))),
                start = Offset(size.width / 2f, pivotY),
                end = Offset(size.width / 2f, knobY),
                strokeWidth = 8f
            )
            // Ruby Ball Handle
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF8787), RubyAccent, Color(0xFF680B0B)),
                    center = Offset(size.width / 2f - 4f, knobY - 4f),
                    radius = 18f
                ),
                radius = 16f,
                center = Offset(size.width / 2f, knobY)
            )
        }
    }
}
