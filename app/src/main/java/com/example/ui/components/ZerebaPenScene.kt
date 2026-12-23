package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.AnimalType
import com.example.data.CityId
import com.example.data.FloatingPopup
import com.example.data.GameUiState
import com.example.ui.theme.AcaciaWood
import com.example.ui.theme.ClayWood
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.EarthBrownDark
import com.example.ui.theme.EarthBrownDeep
import com.example.ui.theme.ExportDollarGreen
import com.example.ui.theme.NileBlue
import com.example.ui.theme.PalmGreen
import com.example.ui.theme.PalmGreenBright
import com.example.ui.theme.RedSeaTeal
import com.example.ui.theme.SandGround
import com.example.ui.theme.SandGroundDark
import com.example.ui.theme.SandGroundLight
import com.example.ui.theme.SickRed
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class MotionMode { IDLE, WALKING, GRAZING }

private class AnimalMotionState(
    var x: Float,
    var y: Float,
    var targetX: Float,
    var targetY: Float,
    var facingRight: Boolean,
    var mode: MotionMode,
    var modeTimerSec: Float,
    var stepPhase: Float,
    var walkBlend: Float,
    var grazeBlend: Float
)

private fun pickPenTarget(rng: Random): Pair<Float, Float> {
    val roll = rng.nextFloat()
    return when {
        // Near feeding trough
        roll < 0.35f -> Pair(
            0.14f + rng.nextFloat() * 0.18f,
            0.44f + rng.nextFloat() * 0.14f
        )
        // Near water basin
        roll < 0.50f -> Pair(
            0.64f + rng.nextFloat() * 0.18f,
            0.44f + rng.nextFloat() * 0.14f
        )
        // Roaming freely across the zereba pen
        else -> Pair(
            0.14f + rng.nextFloat() * 0.72f,
            0.36f + rng.nextFloat() * 0.42f
        )
    }
}

private fun AnimalType.walkSpeedPerSec(): Float = when (this) {
    AnimalType.GOAT -> 0.072f
    AnimalType.SHEEP -> 0.064f
    AnimalType.COW -> 0.048f
    AnimalType.CAMEL -> 0.042f
}

private fun AnimalType.strideRadPerSec(): Float = when (this) {
    AnimalType.GOAT -> 7.6f
    AnimalType.SHEEP -> 7.0f
    AnimalType.COW -> 5.4f
    AnimalType.CAMEL -> 4.6f
}

@Composable
fun ZerebaPenScene(
    state: GameUiState,
    onCollectCoin: (Long) -> Unit,
    onCollectAll: () -> Unit,
    onExportClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val infinite = rememberInfiniteTransition(label = "pen_motion")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "animal_phase"
    )
    val coinBounce by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "coin_bounce"
    )
    val sickPulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sick_pulse"
    )

    val cityAnimals = remember(state.animals, state.activeCity) {
        state.animals.filter { it.cityId == state.activeCity }
    }
    val currentCityAnimals by rememberUpdatedState(cityAnimals)
    val animalIdsKey = remember(cityAnimals) { cityAnimals.map { it.id } }
    val motionMap = remember(state.activeCity) { mutableStateMapOf<Long, AnimalMotionState>() }
    var motionTick by remember { mutableIntStateOf(0) }
    val rng = remember { Random(System.currentTimeMillis()) }

    // Keep motion state map synchronized only when animals are added or removed
    LaunchedEffect(state.activeCity, animalIdsKey) {
        val activeAnimals = currentCityAnimals
        val activeIds = activeAnimals.mapTo(mutableSetOf()) { it.id }
        val staleIds = motionMap.keys.filter { it !in activeIds }
        staleIds.forEach { motionMap.remove(it) }

        activeAnimals.forEachIndexed { idx, animal ->
            if (animal.id !in motionMap) {
                val (tx, ty) = pickPenTarget(rng)
                val initialMode = when (idx % 3) {
                    0 -> MotionMode.WALKING
                    1 -> MotionMode.GRAZING
                    else -> MotionMode.IDLE
                }
                val initialTimer = when (initialMode) {
                    MotionMode.WALKING -> 2.5f + rng.nextFloat() * 4.0f
                    MotionMode.GRAZING -> 2.6f + rng.nextFloat() * 3.6f
                    MotionMode.IDLE -> 1.4f + rng.nextFloat() * 2.4f
                }
                motionMap[animal.id] = AnimalMotionState(
                    x = animal.normX.coerceIn(0.12f, 0.88f),
                    y = animal.normY.coerceIn(0.35f, 0.80f),
                    targetX = tx,
                    targetY = ty,
                    facingRight = if (initialMode == MotionMode.WALKING) tx >= animal.normX else animal.facingRight,
                    mode = initialMode,
                    modeTimerSec = initialTimer,
                    stepPhase = rng.nextFloat() * (2f * PI).toFloat(),
                    walkBlend = if (initialMode == MotionMode.WALKING) 1f else 0f,
                    grazeBlend = if (initialMode == MotionMode.GRAZING) 0.8f else 0f
                )
            }
        }
    }

    // Lightweight UI-only animation loop for smooth natural walking & grazing
    LaunchedEffect(state.activeCity) {
        while (true) {
            delay(33L)
            val dt = 0.033f
            currentCityAnimals.forEach { animal ->
                val m = motionMap[animal.id] ?: return@forEach
                if (animal.isSick) {
                    m.mode = MotionMode.IDLE
                    m.walkBlend = (m.walkBlend - dt * 3.5f).coerceAtLeast(0f)
                    m.grazeBlend = (m.grazeBlend - dt * 2.8f).coerceAtLeast(0f)
                    m.stepPhase += dt * 1.4f
                    return@forEach
                }

                m.modeTimerSec -= dt
                when (m.mode) {
                    MotionMode.WALKING -> {
                        m.grazeBlend = (m.grazeBlend - dt * 3.2f).coerceAtLeast(0f)
                        m.walkBlend = (m.walkBlend + dt * 4.2f).coerceAtMost(1f)
                        val dx = m.targetX - m.x
                        val dy = m.targetY - m.y
                        val dist = hypot(dx, dy)
                        if (dist > 0.015f && m.modeTimerSec > 0f) {
                            // Scale speed subtly with walkBlend so animal accelerates smoothly out of rest
                            val step = animal.type.walkSpeedPerSec() * (0.25f + 0.75f * m.walkBlend) * dt
                            val ratio = (step / dist).coerceAtMost(1f)
                            m.x = (m.x + dx * ratio).coerceIn(0.12f, 0.88f)
                            m.y = (m.y + dy * ratio).coerceIn(0.35f, 0.80f)
                            if (abs(dx) > 0.002f) {
                                m.facingRight = dx >= 0f
                            }
                            m.stepPhase += dt * animal.type.strideRadPerSec()
                        } else {
                            if (rng.nextFloat() < 0.65f) {
                                m.mode = MotionMode.GRAZING
                                m.modeTimerSec = 3.2f + rng.nextFloat() * 3.4f
                            } else {
                                m.mode = MotionMode.IDLE
                                m.modeTimerSec = 1.8f + rng.nextFloat() * 2.0f
                            }
                        }
                    }

                    MotionMode.GRAZING -> {
                        m.walkBlend = (m.walkBlend - dt * 4.2f).coerceAtLeast(0f)
                        m.grazeBlend = (m.grazeBlend + dt * 2.0f).coerceAtMost(1f)
                        m.stepPhase += dt * 4.4f
                        if (m.modeTimerSec <= 0f) {
                            if (rng.nextFloat() < 0.72f) {
                                val (tx, ty) = pickPenTarget(rng)
                                m.targetX = tx
                                m.targetY = ty
                                m.mode = MotionMode.WALKING
                                m.modeTimerSec = 4.5f + rng.nextFloat() * 4.0f
                            } else {
                                m.mode = MotionMode.IDLE
                                m.modeTimerSec = 1.6f + rng.nextFloat() * 1.8f
                            }
                        }
                    }

                    MotionMode.IDLE -> {
                        m.walkBlend = (m.walkBlend - dt * 4.2f).coerceAtLeast(0f)
                        m.grazeBlend = (m.grazeBlend - dt * 2.2f).coerceAtLeast(0f)
                        m.stepPhase += dt * 1.8f
                        if (m.modeTimerSec <= 0f) {
                            if (rng.nextFloat() < 0.80f) {
                                val (tx, ty) = pickPenTarget(rng)
                                m.targetX = tx
                                m.targetY = ty
                                m.mode = MotionMode.WALKING
                                m.modeTimerSec = 4.5f + rng.nextFloat() * 4.0f
                            } else {
                                m.mode = MotionMode.GRAZING
                                m.modeTimerSec = 2.8f + rng.nextFloat() * 2.7f
                            }
                        }
                    }
                }
            }
            motionTick++
        }
    }

    // Read motionTick so depth sorting and sprite positions update every frame smoothly
    val sortedAnimals = remember(cityAnimals, motionTick) {
        cityAnimals.sortedBy { motionMap[it.id]?.y ?: it.normY }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("zereba_pen_scene")
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        // 2.5D Sudanese Horizon & Zereba Enclosure Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawSudaneseHorizon(state.activeCity, phase)
            drawZerebaGround(state.activeCity, state.isFeedActive, state.penLevel, phase)
        }

        // Depth-sorted articulated livestock sprites with real leg-striding & neck grazing
        sortedAnimals.forEach { animal ->
            val motion = motionMap[animal.id]
            val liveX = motion?.x ?: animal.normX
            val liveY = motion?.y ?: animal.normY
            val facingRight = motion?.facingRight ?: animal.facingRight
            val stepPhase = motion?.stepPhase ?: (phase + animal.id)
            val walkBlend = motion?.walkBlend ?: 0f
            val grazeBlend = motion?.grazeBlend ?: 0f

            val baseDp = (118f * animal.type.scaleFactor).coerceIn(104f, 160f)
            val centerX = liveX * widthPx
            val groundY = liveY * heightPx

            Box(
                modifier = Modifier
                    .zIndex(liveY * 100f)
                    .offset {
                        IntOffset(
                            x = (centerX - (baseDp.dp.toPx() / 2f)).roundToInt(),
                            y = (groundY - (baseDp.dp.toPx() * 0.92f)).roundToInt()
                        )
                    }
                    .size(width = baseDp.dp, height = (baseDp * 1.18f).dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                // Ground contact shadow (widens very slightly while striding)
                Canvas(
                    modifier = Modifier
                        .size(width = (baseDp * (0.72f + 0.08f * walkBlend)).dp, height = 18.dp)
                        .offset(y = (-4).dp)
                ) {
                    drawOval(
                        color = Color(0x552E1808),
                        topLeft = Offset.Zero,
                        size = size
                    )
                }

                // Grass / hay tuft right beneath the lowered muzzle while grazing
                if (grazeBlend > 0.25f && !animal.isSick) {
                    val tuftOffsetX = if (facingRight) (baseDp * 0.44f).dp else (-baseDp * 0.44f).dp
                    val tuftColor = if (state.isFeedActive) PalmGreenBright else Color(0xFF6B9E36)
                    val sway = sin(stepPhase * 3f) * 2.2f
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(x = tuftOffsetX, y = (-6).dp)
                            .size(24.dp)
                            .graphicsLayer { alpha = ((grazeBlend - 0.2f) / 0.8f).coerceIn(0f, 1f) }
                    ) {
                        val cx = size.width / 2f
                        val by = size.height - 2f
                        drawLine(tuftColor, Offset(cx, by), Offset(cx - 6f + sway, by - 12f), strokeWidth = 3.2f, cap = StrokeCap.Round)
                        drawLine(tuftColor, Offset(cx, by), Offset(cx + sway * 0.6f, by - 15f), strokeWidth = 3.2f, cap = StrokeCap.Round)
                        drawLine(Color(0xFFC9A641), Offset(cx, by), Offset(cx + 6f + sway, by - 11f), strokeWidth = 2.8f, cap = StrokeCap.Round)
                    }
                }

                // Articulated 6-layer sprite: legs stride independently & neck bends down to eat
                val interactionSource = remember { MutableInteractionSource() }
                ArticulatedAnimalSprite(
                    type = animal.type,
                    facingRight = facingRight,
                    walkBlend = walkBlend,
                    grazeBlend = grazeBlend,
                    stepPhase = stepPhase,
                    isSick = animal.isSick,
                    modifier = Modifier
                        .size(baseDp.dp)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCollectCoin(animal.id)
                        }
                        .testTag("animal_${animal.id}")
                )

                // Progress ring right under the animal when generating next coin
                if (!animal.hasReadyCoin && !animal.isSick) {
                    val progress = (animal.coinProgressSec / state.coinIntervalSec).coerceIn(0f, 1f)
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = 14.dp)
                            .size(22.dp)
                    ) {
                        drawCircle(
                            color = Color(0x662A180A),
                            radius = size.minDimension / 2f
                        )
                        drawArc(
                            color = if (state.isFeedActive) Color(0xFF7BFF6B) else CoinGoldBright,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                // Ready golden coin bubble above head (>=48dp touch target)
                if (animal.hasReadyCoin && !animal.isSick) {
                    val coinShiftY = (-10f * coinBounce).dp
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = coinShiftY - 8.dp)
                            .size(52.dp)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCollectCoin(animal.id)
                            }
                            .testTag("coin_bubble_${animal.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color(0xFFFFF5B0), CoinGoldBright, CoinGold, CoinGoldDark)
                                    )
                                )
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = "دوس عشان تجمع القروش",
                                tint = EarthBrownDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // Pulsing red sick alert badge above head
                if (animal.isSick) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-6).dp)
                            .size(50.dp)
                            .graphicsLayer {
                                scaleX = sickPulse
                                scaleY = sickPulse
                            }
                            .clickable {
                                onCollectCoin(animal.id)
                            }
                            .testTag("sick_badge_${animal.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .shadow(5.dp, CircleShape)
                                .clip(CircleShape)
                                .background(SickRed)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalHospital,
                                contentDescription = "حيوان عيان",
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }

        // Foreground low fence posts to anchor the 2.5D pen depth
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(150f)
        ) {
            drawFrontFenceRails(state.penLevel)
        }

        // Floating coin/alert popups
        state.floatingPopups.forEach { popup ->
            FloatingPopupTag(
                popup = popup,
                widthPx = widthPx,
                heightPx = heightPx,
                modifier = Modifier.zIndex(200f)
            )
        }

        // Top-right Pen Info Badge (subtle city subtitle)
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .zIndex(210f),
            shape = RoundedCornerShape(14.dp),
            color = EarthBrownDeep.copy(alpha = 0.72f),
            border = androidx.compose.foundation.BorderStroke(1.dp, CoinGold.copy(alpha = 0.55f))
        ) {
            Text(
                text = "${state.activeCity.taglineAr}  •  مستوى الزريبة ${state.penLevel}",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFFF0C8),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        // Quick Collect-All pill when 2+ coins are ready
        if (state.readyCoinsCount >= 2) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .zIndex(220f)
                    .shadow(6.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCollectAll()
                    }
                    .testTag("btn_collect_all"),
                shape = RoundedCornerShape(50),
                color = CoinGold,
                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = "جمع كل القروش",
                        tint = EarthBrownDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "جمع الكل (${state.readyCoinsCount})",
                        style = MaterialTheme.typography.labelLarge,
                        color = EarthBrownDeep
                    )
                }
            }
        }

        // Port Sudan Maritime Export button right inside the harbor pen!
        if (state.activeCity == CityId.PORT_SUDAN) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 12.dp, vertical = 14.dp)
                    .zIndex(220f)
                    .shadow(6.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onExportClick)
                    .testTag("btn_export_shipment"),
                shape = RoundedCornerShape(18.dp),
                color = ExportDollarGreen,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, CoinGoldBright)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsBoat,
                        contentDescription = "تصدير بالدولار",
                        tint = CoinGoldBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "صدّر شحنة ($)",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }

        // Subtle Privacy Policy button (48dp touch target) in bottom-right corner of pen
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(horizontal = 10.dp, vertical = 12.dp)
                .zIndex(225f),
            shape = CircleShape,
            color = EarthBrownDeep.copy(alpha = 0.72f),
            border = androidx.compose.foundation.BorderStroke(1.dp, CoinGold.copy(alpha = 0.45f))
        ) {
            IconButton(
                onClick = onPrivacyClick,
                modifier = Modifier.testTag("btn_privacy_policy")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PrivacyTip,
                    contentDescription = "سياسة الخصوصية",
                    tint = Color(0xFFFFF0C8),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Live feed / tip banner at bottom of pen
        val banner = state.bannerMessage
        if (banner != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .zIndex(240f),
                shape = RoundedCornerShape(16.dp),
                color = EarthBrownDeep.copy(alpha = 0.90f),
                border = androidx.compose.foundation.BorderStroke(1.dp, CoinGoldBright)
            ) {
                Text(
                    text = banner,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = Color(0xFFFFF5D4),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
    }
}

@Composable
private fun FloatingPopupTag(
    popup: FloatingPopup,
    widthPx: Float,
    heightPx: Float,
    modifier: Modifier = Modifier
) {
    val bg = when {
        popup.isAlert -> SickRed
        popup.isUsd -> ExportDollarGreen
        else -> CoinGold
    }
    val fg = if (popup.isAlert || popup.isUsd) Color.White else EarthBrownDeep

    Surface(
        modifier = modifier.offset {
            IntOffset(
                x = (popup.normX * widthPx - 46.dp.toPx()).roundToInt(),
                y = (popup.normY * heightPx - 28.dp.toPx()).roundToInt()
            )
        },
        shape = RoundedCornerShape(50),
        color = bg,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White)
    ) {
        Text(
            text = popup.text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

private fun DrawScope.drawSudaneseHorizon(city: CityId, phase: Float) {
    val horizonY = size.height * 0.22f

    val skyColors = when (city) {
        CityId.OMDURMAN -> listOf(Color(0xFF4C80A8), Color(0xFFE7B878), Color(0xFFF6D9A5))
        CityId.KHARTOUM -> listOf(Color(0xFF2875A8), Color(0xFF83C2D6), Color(0xFFF0E4C8))
        CityId.KOSTI -> listOf(Color(0xFF2D8C78), Color(0xFF8DD1AA), Color(0xFFE8EAC3))
        CityId.EL_OBEID -> listOf(Color(0xFFB85C32), Color(0xFFE89B54), Color(0xFFF7D59C))
        CityId.PORT_SUDAN -> listOf(Color(0xFF0A6682), Color(0xFF39A9BE), Color(0xFFCDEEF2))
    }

    drawRect(
        brush = Brush.verticalGradient(
            colors = skyColors,
            startY = 0f,
            endY = horizonY + 40f
        ),
        size = Size(size.width, horizonY + 40f)
    )

    // Warm golden sun
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF7C2), Color(0xAAFFD05C), Color.Transparent),
            center = Offset(size.width * 0.80f, horizonY * 0.42f),
            radius = 90f
        ),
        radius = 90f,
        center = Offset(size.width * 0.80f, horizonY * 0.42f)
    )

    // Distant city silhouette landmarks
    when (city) {
        CityId.OMDURMAN -> {
            // Iconic Mahdi-inspired mud dome & distant warm houses
            drawCircle(Color(0xFF9E6B40), radius = 34f, center = Offset(size.width * 0.24f, horizonY))
            drawRect(Color(0xFF8A5933), Offset(size.width * 0.12f, horizonY - 22f), Size(42f, 28f))
            drawRect(Color(0xFFB07B4E), Offset(size.width * 0.62f, horizonY - 30f), Size(54f, 36f))
            // Acacia tree silhouette
            drawRect(Color(0xFF5A371A), Offset(size.width * 0.84f, horizonY - 32f), Size(7f, 36f))
            drawOval(Color(0xFF2E6B30), Offset(size.width * 0.77f, horizonY - 46f), Size(68f, 22f))
        }
        CityId.KHARTOUM -> {
            // Nile water strip & arched bridge silhouette
            drawRect(NileBlue, Offset(0f, horizonY - 18f), Size(size.width, 28f))
            drawRect(Color(0xFF4F5D66), Offset(0f, horizonY - 24f), Size(size.width, 6f))
            for (i in 0..5) {
                drawLine(
                    color = Color(0xFF4F5D66),
                    start = Offset(i * size.width / 5f, horizonY - 24f),
                    end = Offset(i * size.width / 5f, horizonY + 2f),
                    strokeWidth = 6f
                )
            }
            // Distant palm trees
            drawRect(Color(0xFF5D3A1A), Offset(size.width * 0.14f, horizonY - 42f), Size(7f, 44f))
            drawCircle(PalmGreen, radius = 20f, center = Offset(size.width * 0.14f + 3f, horizonY - 44f))
        }
        CityId.KOSTI -> {
            // Lush green hills and White Nile ribbon
            val hills = Path().apply {
                moveTo(0f, horizonY)
                quadraticTo(size.width * 0.25f, horizonY - 44f, size.width * 0.55f, horizonY - 10f)
                quadraticTo(size.width * 0.80f, horizonY - 38f, size.width, horizonY - 6f)
                lineTo(size.width, horizonY + 20f)
                lineTo(0f, horizonY + 20f)
                close()
            }
            drawPath(hills, color = Color(0xFF3E8E4C))
            drawRect(Color(0xFF2C98A8), Offset(0f, horizonY - 8f), Size(size.width, 18f))
        }
        CityId.EL_OBEID -> {
            // Warm Kordofan red dunes & Tebaldi (baobab) tree
            val dune = Path().apply {
                moveTo(0f, horizonY)
                quadraticTo(size.width * 0.35f, horizonY - 36f, size.width * 0.7f, horizonY - 6f)
                quadraticTo(size.width * 0.88f, horizonY - 28f, size.width, horizonY - 2f)
                lineTo(size.width, horizonY + 20f)
                lineTo(0f, horizonY + 20f)
                close()
            }
            drawPath(dune, color = Color(0xFFD98E4A))
            // Iconic wide-trunk Tebaldi baobab
            drawRoundRect(
                color = Color(0xFF754728),
                topLeft = Offset(size.width * 0.20f, horizonY - 56f),
                size = Size(24f, 58f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawOval(Color(0xFF426E2A), Offset(size.width * 0.14f, horizonY - 76f), Size(74f, 28f))
        }
        CityId.PORT_SUDAN -> {
            // Sparkling Red Sea & white export cargo ship gently bobbing
            val seaWave = sin(phase) * 3f
            drawRect(RedSeaTeal, Offset(0f, horizonY - 26f), Size(size.width, 38f))
            // Cargo ship hull
            val shipX = size.width * 0.32f
            val shipY = horizonY - 22f + seaWave
            val hull = Path().apply {
                moveTo(shipX, shipY)
                lineTo(shipX + 120f, shipY)
                lineTo(shipX + 106f, shipY + 18f)
                lineTo(shipX + 10f, shipY + 18f)
                close()
            }
            drawPath(hull, color = Color(0xFFB52D22))
            drawRect(Color.White, Offset(shipX + 20f, shipY - 16f), Size(26f, 16f))
            drawRect(Color(0xFFFFB300), Offset(shipX + 54f, shipY - 12f), Size(22f, 12f))
            drawRect(Color(0xFF1E88E5), Offset(shipX + 78f, shipY - 12f), Size(24f, 12f))
        }
    }
}

private fun DrawScope.drawZerebaGround(
    city: CityId,
    isFeedActive: Boolean,
    penLevel: Int,
    phase: Float
) {
    val horizonY = size.height * 0.22f
    val groundStart = horizonY - 4f

    // Warm Sudanese earth gradient (slight green tint in Kosti, reddish sand in El Obeid)
    val groundTop = when (city) {
        CityId.KOSTI -> Color(0xFFC9CF8E)
        CityId.EL_OBEID -> Color(0xFFE6B67C)
        CityId.PORT_SUDAN -> Color(0xFFE8D5AD)
        else -> SandGroundLight
    }
    val groundBottom = when (city) {
        CityId.KOSTI -> Color(0xFFA7B56A)
        CityId.EL_OBEID -> Color(0xFFCC9152)
        else -> SandGroundDark
    }

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(groundTop, SandGround, groundBottom),
            startY = groundStart,
            endY = size.height
        ),
        topLeft = Offset(0f, groundStart),
        size = Size(size.width, size.height - groundStart)
    )

    // Soft organic earth tufts & footprints for depth
    val patchColor = Color(0x285D3A1A)
    drawOval(patchColor, Offset(size.width * 0.14f, size.height * 0.44f), Size(140f, 38f))
    drawOval(patchColor, Offset(size.width * 0.56f, size.height * 0.58f), Size(180f, 44f))
    drawOval(patchColor, Offset(size.width * 0.26f, size.height * 0.74f), Size(130f, 32f))

    // Back zereba grass tufts (lush green when Kosti or feed active!)
    val grassColor = if (isFeedActive) PalmGreenBright else Color(0xFF6B8E3A)
    val tufts = listOf(0.09f to 0.36f, 0.90f to 0.38f, 0.12f to 0.78f, 0.88f to 0.72f)
    tufts.forEach { (tx, ty) ->
        val cx = size.width * tx
        val cy = size.height * ty
        drawLine(grassColor, Offset(cx, cy), Offset(cx - 8f, cy - 16f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawLine(grassColor, Offset(cx, cy), Offset(cx, cy - 20f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawLine(grassColor, Offset(cx, cy), Offset(cx + 8f, cy - 15f), strokeWidth = 5f, cap = StrokeCap.Round)
    }

    // Back wooden acacia fence (2.5D perimeter)
    val backFenceY = horizonY + 14f
    val postColor = if (penLevel >= 3) Color(0xFF6A3E18) else ClayWood
    val railColor = if (penLevel >= 3) Color(0xFF9E642C) else AcaciaWood

    // Horizontal rails
    drawRect(railColor, Offset(size.width * 0.04f, backFenceY - 34f), Size(size.width * 0.92f, 10f))
    drawRect(railColor, Offset(size.width * 0.04f, backFenceY - 14f), Size(size.width * 0.92f, 10f))

    // Vertical posts
    val postCount = 9
    for (i in 0 until postCount) {
        val px = size.width * (0.05f + i * (0.90f / (postCount - 1)))
        drawRoundRect(
            color = postColor,
            topLeft = Offset(px - 7f, backFenceY - 46f),
            size = Size(14f, 56f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }

    // Left mud-brick & acacia rakuba shade awning
    val awningPath = Path().apply {
        moveTo(size.width * 0.04f, horizonY - 18f)
        lineTo(size.width * 0.34f, horizonY - 18f)
        lineTo(size.width * 0.28f, horizonY + 26f)
        lineTo(size.width * 0.02f, horizonY + 26f)
        close()
    }
    drawPath(awningPath, color = Color(0xFF8C5D32))
    drawPath(awningPath, color = Color(0xFF5A371A), style = Stroke(width = 3f))

    // Feeding trough (glows bright green when feed boost is active!)
    val troughX = size.width * 0.10f
    val troughY = size.height * 0.42f
    drawRoundRect(
        color = Color(0xFF5D3A1A),
        topLeft = Offset(troughX, troughY),
        size = Size(126f, 36f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawOval(
        color = if (isFeedActive) Color(0xFF4CAF50) else Color(0xFFD9A641),
        topLeft = Offset(troughX + 8f, troughY - 8f),
        size = Size(110f, 22f)
    )
    if (isFeedActive) {
        drawOval(
            color = Color(0x88A5FF7A),
            topLeft = Offset(troughX + 20f, troughY - 10f + sin(phase * 2f) * 2f),
            size = Size(86f, 14f)
        )
    }

    // Water basin on top-right side of pen with subtle shimmer
    val basinX = size.width * 0.72f
    val basinY = size.height * 0.41f
    drawOval(Color(0xFF6B533E), Offset(basinX, basinY), Size(98f, 38f))
    drawOval(Color(0xFF39A2B8), Offset(basinX + 8f, basinY + 6f), Size(82f, 26f))
    drawOval(
        color = Color(0x99CCF6FF),
        topLeft = Offset(basinX + 22f + sin(phase) * 4f, basinY + 12f),
        size = Size(32f, 8f)
    )
}

private fun DrawScope.drawFrontFenceRails(penLevel: Int) {
    val railColor = if (penLevel >= 3) Color(0xFF8C5422) else AcaciaWood
    val postColor = if (penLevel >= 3) Color(0xFF542E10) else ClayWood
    val y = size.height - 26f

    // Low corner wooden rails so foreground feels framed in 2.5D without blocking taps
    drawRect(railColor, Offset(0f, y - 10f), Size(size.width * 0.24f, 9f))
    drawRect(railColor, Offset(size.width * 0.76f, y - 10f), Size(size.width * 0.24f, 9f))

    listOf(0.03f, 0.22f, 0.78f, 0.97f).forEach { rx ->
        drawRoundRect(
            color = postColor,
            topLeft = Offset(size.width * rx - 8f, y - 24f),
            size = Size(16f, 36f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}
