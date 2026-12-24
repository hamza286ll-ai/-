package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.AnimalType
import com.example.data.BuildingId
import com.example.data.FloatingPopup
import com.example.data.GameFormat
import com.example.data.GameUiState
import com.example.data.WheatPlotState
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.EarthBrownDeep
import com.example.ui.theme.PalmGreen
import com.example.ui.theme.PalmGreenDark
import com.example.ui.theme.PetrolBlue
import com.example.ui.theme.SickRed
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

private enum class FarmZoneType {
    FARM_CASH_PAD,
    PRODUCT_STORAGE_PAD,
    MEAT_CUT_PEN,
    MEAT_PICKUP_PAD,
    MEAT_SELL_PEN,
    MEAT_CASH_PAD,
    LIVESTOCK_MARKET_PEN,
    CROP_MARKET_PEN
}

private const val MAP_H_RATIO = 0.68f

private data class ArtWorldAnchors(
    val width: Float,
    val height: Float,
    val mapBottomY: Float,
    val speciesPens: Map<AnimalType, IsoQuad>,
    val speciesRoamQuads: Map<AnimalType, IsoQuad>,
    val dividerFences: List<Pair<Offset, Offset>>,
    val farmCashCenter: Offset,
    val productPadCenter: Offset,
    val meatCutCenter: Offset,
    val meatPickupCenter: Offset,
    val meatSellCenter: Offset,
    val meatCashCenter: Offset,
    val livestockMarketCenter: Offset,
    val cropMarketCenter: Offset,
    val cropMarketPad: Offset,
    val boksiCenter: Offset,
    val meatCutZone: IsoQuad,
    val meatSellZone: IsoQuad,
    val livestockMarketZone: IsoQuad,
    val wheatFieldQuad: IsoQuad,
    val cornFieldQuad: IsoQuad,
    val allBlockers: List<IsoQuad>
)

private fun buildArtAnchors(w: Float, h: Float): ArtWorldAnchors {
    val mapBottomY = h * MAP_H_RATIO
    // Upper animal diorama coordinates (100% pixel-aligned to img_farm_world_iso_3d.jpg)
    fun pt(x: Float, y: Float) = Offset(w * x, mapBottomY * y)
    // Southern farming valley coordinates (full world height y = 0.68..1.00)
    fun vpt(x: Float, y: Float) = Offset(w * x, h * y)

    // 1. Exterior diagonal 3D isometric compound blockers scanned directly from img_farm_world_iso_3d.jpg
    val topCompound = IsoQuad(pt(0.555f, 0.028f), pt(0.835f, 0.145f), pt(0.285f, 0.375f), pt(0.005f, 0.215f))
    val coopCompound = IsoQuad(pt(0.855f, 0.185f), pt(0.985f, 0.265f), pt(0.805f, 0.345f), pt(0.640f, 0.255f))
    val midLeftCompound = IsoQuad(pt(0.215f, 0.425f), pt(0.435f, 0.545f), pt(0.210f, 0.675f), pt(0.015f, 0.545f))
    val centerCompound = IsoQuad(pt(0.555f, 0.295f), pt(0.745f, 0.405f), pt(0.555f, 0.510f), pt(0.360f, 0.400f))
    val butcherSellCompound = IsoQuad(pt(0.840f, 0.410f), pt(0.990f, 0.505f), pt(0.835f, 0.642f), pt(0.610f, 0.525f))
    val marketStallBlocker = IsoQuad(pt(0.625f, 0.665f), pt(0.720f, 0.725f), pt(0.640f, 0.790f), pt(0.545f, 0.725f))
    val boksiBlocker = IsoQuad(pt(0.845f, 0.625f), pt(0.955f, 0.672f), pt(0.880f, 0.728f), pt(0.770f, 0.680f))

    // 2. Three matching 3D diagonal wooden divider fences splitting each double yard into its own private pen!
    val dividerCowSheep = pt(0.390f, 0.125f) to pt(0.585f, 0.242f)
    val dividerGoatDuck = pt(0.095f, 0.592f) to pt(0.335f, 0.490f)
    val dividerCamelRabbit = pt(0.455f, 0.455f) to pt(0.652f, 0.352f)

    // 3. Dedicated logical pen quads for each of the 7 species (used for nameplate anchors)
    val speciesPens = mapOf(
        AnimalType.COW to IsoQuad(pt(0.34f, 0.11f), pt(0.56f, 0.23f), pt(0.28f, 0.36f), pt(0.07f, 0.22f)),
        AnimalType.SHEEP to IsoQuad(pt(0.56f, 0.03f), pt(0.82f, 0.14f), pt(0.58f, 0.24f), pt(0.39f, 0.12f)),
        AnimalType.GOAT to IsoQuad(pt(0.21f, 0.43f), pt(0.33f, 0.49f), pt(0.10f, 0.59f), pt(0.02f, 0.54f)),
        AnimalType.DUCK to IsoQuad(pt(0.33f, 0.49f), pt(0.43f, 0.55f), pt(0.21f, 0.67f), pt(0.10f, 0.59f)),
        AnimalType.CAMEL to IsoQuad(pt(0.55f, 0.30f), pt(0.65f, 0.35f), pt(0.46f, 0.45f), pt(0.36f, 0.40f)),
        AnimalType.RABBIT to IsoQuad(pt(0.65f, 0.35f), pt(0.74f, 0.41f), pt(0.56f, 0.51f), pt(0.46f, 0.45f)),
        AnimalType.CHICKEN to coopCompound
    )

    // 4. Safe interior diagonal roam quads keeping every animal strictly clear of barn roof, windmill, coop, pond & fences!
    val roamQuads = mapOf(
        AnimalType.COW to IsoQuad(pt(0.320f, 0.205f), pt(0.465f, 0.235f), pt(0.305f, 0.312f), pt(0.195f, 0.265f)),
        AnimalType.SHEEP to IsoQuad(pt(0.565f, 0.095f), pt(0.725f, 0.150f), pt(0.595f, 0.205f), pt(0.465f, 0.135f)),
        AnimalType.GOAT to IsoQuad(pt(0.195f, 0.478f), pt(0.265f, 0.502f), pt(0.145f, 0.558f), pt(0.088f, 0.532f)),
        AnimalType.DUCK to IsoQuad(pt(0.262f, 0.552f), pt(0.335f, 0.585f), pt(0.228f, 0.635f), pt(0.155f, 0.602f)),
        AnimalType.CAMEL to IsoQuad(pt(0.535f, 0.340f), pt(0.605f, 0.368f), pt(0.495f, 0.422f), pt(0.430f, 0.395f)),
        AnimalType.RABBIT to IsoQuad(pt(0.625f, 0.388f), pt(0.688f, 0.415f), pt(0.575f, 0.470f), pt(0.515f, 0.440f)),
        AnimalType.CHICKEN to IsoQuad(pt(0.768f, 0.245f), pt(0.875f, 0.285f), pt(0.798f, 0.315f), pt(0.700f, 0.278f))
    )

    // 5. Southern Farming Valley: TWO MASSIVE full pen-sized fenced plowed 3D fields + central Crop Market!
    val wheatFieldQuad = IsoQuad(
        top = vpt(0.245f, 0.778f),
        right = vpt(0.460f, 0.853f),
        bottom = vpt(0.245f, 0.928f),
        left = vpt(0.030f, 0.853f)
    )
    val cornFieldQuad = IsoQuad(
        top = vpt(0.755f, 0.778f),
        right = vpt(0.970f, 0.853f),
        bottom = vpt(0.755f, 0.928f),
        left = vpt(0.540f, 0.853f)
    )
    val cropMarketCenter = vpt(0.50f, 0.728f)
    val cropMarketPad = vpt(0.50f, 0.785f)
    val cropMarketBlocker = IsoQuad(
        vpt(0.468f, 0.710f),
        vpt(0.532f, 0.710f),
        vpt(0.532f, 0.746f),
        vpt(0.468f, 0.746f)
    )

    val blockers = listOf(
        topCompound,
        coopCompound,
        midLeftCompound,
        centerCompound,
        butcherSellCompound,
        marketStallBlocker,
        boksiBlocker,
        cropMarketBlocker,
        wheatFieldQuad,
        cornFieldQuad
    )

    val meatCutZone = IsoQuad(pt(0.70f, 0.49f), pt(0.81f, 0.54f), pt(0.73f, 0.61f), pt(0.61f, 0.54f))
    val meatSellZone = IsoQuad(pt(0.82f, 0.42f), pt(0.95f, 0.48f), pt(0.87f, 0.54f), pt(0.75f, 0.48f))
    val marketZone = IsoQuad(pt(0.58f, 0.66f), pt(0.74f, 0.73f), pt(0.65f, 0.80f), pt(0.51f, 0.73f))

    return ArtWorldAnchors(
        width = w,
        height = h,
        mapBottomY = mapBottomY,
        speciesPens = speciesPens,
        speciesRoamQuads = roamQuads,
        dividerFences = listOf(dividerCowSheep, dividerGoatDuck, dividerCamelRabbit),
        farmCashCenter = pt(0.492f, 0.578f),
        productPadCenter = pt(0.325f, 0.428f),
        meatCutCenter = pt(0.705f, 0.548f),
        meatPickupCenter = pt(0.605f, 0.582f),
        meatSellCenter = pt(0.865f, 0.468f),
        meatCashCenter = pt(0.562f, 0.625f),
        livestockMarketCenter = pt(0.635f, 0.728f),
        cropMarketCenter = cropMarketCenter,
        cropMarketPad = cropMarketPad,
        boksiCenter = pt(0.865f, 0.695f),
        meatCutZone = meatCutZone,
        meatSellZone = meatSellZone,
        livestockMarketZone = marketZone,
        wheatFieldQuad = wheatFieldQuad,
        cornFieldQuad = cornFieldQuad,
        allBlockers = blockers
    )
}

private fun pickSpotInsideQuad(quad: IsoQuad, w: Float, h: Float, rng: Random): Pair<Float, Float> {
    val u = 0.14f + rng.nextFloat() * 0.72f
    val v = 0.14f + rng.nextFloat() * 0.72f
    val p = quad.pointAt(u, v)
    return (p.x / w) to (p.y / h)
}

@Composable
fun ZerebaPenScene(
    state: GameUiState,
    onCollectCoin: (Long) -> Unit,
    onCollectAll: () -> Unit,
    onCollectFarmCash: () -> Unit,
    onCollectProducts: () -> Unit,
    onSellCarriedProducts: () -> Unit,
    onFeedAndWater: () -> Unit,
    onPickupMeat: () -> Unit,
    onSellCarriedMeat: () -> Unit,
    onCollectMeatCash: () -> Unit,
    onStartLeading: () -> Unit,
    onCancelLeading: () -> Unit,
    onDeliverLeadToMarket: () -> Unit,
    onDeliverLeadToButcher: () -> Unit,
    onPlantWheat: () -> Unit,
    onSellWheat: () -> Unit,
    onUpgradeWheat: () -> Unit,
    onWheatPlotTap: (Int) -> Unit,
    onPlantCorn: () -> Unit,
    onHarvestCorn: () -> Unit,
    onUpgradeCorn: () -> Unit,
    onCornPlotTap: (Int) -> Unit,
    onOpenCropMarket: () -> Unit,
    onSellAllCrops: () -> Unit,
    onWatchAd10k: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenMarket: () -> Unit,
    onOpenButcher: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val animalsInCity = remember(state.animals, state.activeCity) {
        state.animals.filter { it.cityId == state.activeCity }
    }
    val currentAnimals by rememberUpdatedState(animalsInCity)
    val currentState by rememberUpdatedState(state)
    val isFeedActive by rememberUpdatedState(state.isFeedActive)

    // Spawn player comfortably in the sunny diagonal central plaza of the upper farm!
    var playerNormX by remember { mutableFloatStateOf(0.475f) }
    var playerNormY by remember { mutableFloatStateOf(0.56f * MAP_H_RATIO) }
    var camFocusX by remember { mutableFloatStateOf(0.475f) }
    var camFocusY by remember { mutableFloatStateOf(0.56f * MAP_H_RATIO) }
    var autoTarget by remember { mutableStateOf<Offset?>(null) }
    var joystickVec by remember { mutableStateOf(Offset.Zero) }
    var floatingJoyOrigin by remember { mutableStateOf<Offset?>(null) }
    var floatingJoyKnob by remember { mutableStateOf(Offset.Zero) }
    var playerFacingRight by remember { mutableStateOf(true) }
    var playerMoving by remember { mutableStateOf(false) }
    var playerWalkPhase by remember { mutableFloatStateOf(0f) }
    var playerVelX by remember { mutableFloatStateOf(0f) }
    var playerVelY by remember { mutableFloatStateOf(0f) }
    var leadNormX by remember { mutableFloatStateOf(0.45f) }
    var leadNormY by remember { mutableFloatStateOf(0.49f * MAP_H_RATIO) }
    var actionAnimTimer by remember { mutableFloatStateOf(0f) }
    var pendingAutoZone by remember { mutableStateOf<FarmZoneType?>(null) }
    var zoneCooldown by remember { mutableFloatStateOf(0f) }
    var ambientTime by remember { mutableFloatStateOf(0f) }

    val motionMap = remember(state.activeCity) { mutableStateMapOf<Long, AnimalMotionState>() }
    var motionFrame by remember { mutableIntStateOf(0) }
    var latestAnchors by remember { mutableStateOf<ArtWorldAnchors?>(null) }
    val pxPerDpTop = with(density) { 1.dp.toPx() }.coerceAtLeast(1f)
    val currentPxPerDp by rememberUpdatedState(pxPerDpTop)

    val zoomScale by animateFloatAsState(
        targetValue = if (state.cameraZoomed) 1.24f else 1.0f,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "cam_zoom"
    )

    // Hoist bitmaps & scratch objects once outside the frame loop for crisp 60 FPS rendering
    val farmWorldBitmap = ImageBitmap.imageResource(id = R.drawable.img_farm_world_iso_3d)
    val boksiBitmap = ImageBitmap.imageResource(id = R.drawable.img_boksi_truck)
    val wheatScratchPath = remember { Path() }

    // Weighty, grounded 60 FPS loop with zero per-frame collection allocations
    LaunchedEffect(state.activeCity, state.isPaused) {
        if (state.isPaused) return@LaunchedEffect
        val rng = Random(System.currentTimeMillis())
        val activeIds = HashSet<Long>(32)
        val staleIds = ArrayList<Long>(8)
        var lastFrameNanos = 0L
        while (true) {
            val frameNanos = withFrameNanos { it }
            val dt = if (lastFrameNanos == 0L) 0.016f
            else ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0.004f, 0.05f)
            lastFrameNanos = frameNanos
            ambientTime += dt

            if (zoneCooldown > 0f) zoneCooldown = (zoneCooldown - dt).coerceAtLeast(0f)
            if (actionAnimTimer > 0f) actionAnimTimer = (actionAnimTimer - dt).coerceAtLeast(0f)

            val a = latestAnchors
            val dpx = currentPxPerDp
            val jLen = hypot(joystickVec.x, joystickVec.y)
            var desiredVx = 0f
            var desiredVy = 0f
            if (a != null && jLen > 0.06f) {
                autoTarget = null
                pendingAutoZone = null
                // Heavy, calm, realistic walking speed (~138 dp/s uniform in all 360° directions!)
                val targetSpeedPx = (138f * dpx) * jLen.coerceIn(0f, 1f)
                val dirX = joystickVec.x / jLen
                val dirY = joystickVec.y / jLen
                desiredVx = (dirX * targetSpeedPx) / a.width
                desiredVy = (dirY * targetSpeedPx) / a.height
                if (abs(joystickVec.x) > 0.05f) playerFacingRight = joystickVec.x > 0f
            } else if (a != null && autoTarget != null) {
                val t = autoTarget!!
                val dxPx = (t.x - playerNormX) * a.width
                val dyPx = (t.y - playerNormY) * a.height
                val distPx = hypot(dxPx, dyPx)
                if (distPx > 14f * dpx) {
                    val spdPx = minOf(148f * dpx, distPx * 3.8f)
                    desiredVx = ((dxPx / distPx) * spdPx) / a.width
                    desiredVy = ((dyPx / distPx) * spdPx) / a.height
                    if (abs(dxPx) > 4f) playerFacingRight = dxPx > 0f
                } else {
                    autoTarget = null
                }
            }

            // Grounded inertia: smooth weighty ramp-up and calm natural stop
            val hasInput = hypot(desiredVx, desiredVy) > 0.005f
            val blend = (dt * if (hasInput) 5.8f else 8.4f).coerceIn(0f, 1f)
            playerVelX += (desiredVx - playerVelX) * blend
            playerVelY += (desiredVy - playerVelY) * blend

            val speedPx = if (a != null) hypot(playerVelX * a.width, playerVelY * a.height) else 0f
            playerMoving = speedPx > 12f * dpx
            playerWalkPhase += dt * if (playerMoving) 5.2f + (speedPx / dpx) * 0.024f else 1.5f

            if (a != null) {
                val nextPx = playerNormX * a.width + playerVelX * a.width * dt
                val nextPy = playerNormY * a.height + playerVelY * a.height * dt
                val playerRadius = (a.width * 0.017f).coerceIn(7f, 11f)
                val resolved = resolveIsoQuadCollision(Offset(nextPx, nextPy), playerRadius, a.allBlockers, a.width, a.height)
                playerNormX = resolved.x / a.width
                playerNormY = resolved.y / a.height

                val camFollow = (dt * 4.4f).coerceIn(0f, 1f)
                camFocusX += (playerNormX - camFocusX) * camFollow
                camFocusY += (playerNormY - camFocusY) * camFollow

                val followDir = if (playerFacingRight) -1f else 1f
                val targetLeadX = (playerNormX + followDir * 0.068f).coerceIn(0.05f, 0.95f)
                val targetLeadY = (playerNormY + 0.008f).coerceIn(0.08f, 0.90f)
                val leadLerp = (dt * 6.0f).coerceIn(0f, 1f)
                leadNormX += (targetLeadX - leadNormX) * leadLerp
                leadNormY += (targetLeadY - leadNormY) * leadLerp

                val pPx = Offset(playerNormX * a.width, playerNormY * a.height)
                val padHitR = (a.width * 0.10f).coerceAtLeast(34f)

                if (pPx.distanceTo(a.farmCashCenter) < padHitR && currentState.pendingFarmCash > 0L) {
                    onCollectFarmCash()
                }
                if (pPx.distanceTo(a.productPadCenter) < padHitR && currentState.totalStoredProducts > 0) {
                    actionAnimTimer = 0.45f
                    onCollectProducts()
                }
                if (pPx.distanceTo(a.meatPickupCenter) < padHitR * 0.9f && currentState.totalMeatCount > 0) {
                    onPickupMeat()
                }
                if (pPx.distanceTo(a.meatSellCenter) < padHitR * 1.15f) {
                    if (currentState.carriedProductsTotal > 0) {
                        actionAnimTimer = 0.45f
                        onSellCarriedProducts()
                    } else if (currentState.carriedMeatTotal > 0) {
                        onSellCarriedMeat()
                    }
                }
                if (pPx.distanceTo(a.meatCashCenter) < padHitR * 0.9f && currentState.pendingMeatCash > 0L) {
                    onCollectMeatCash()
                }

                // Auto-harvest ripe wheat or corn when walking alongside any fence edge of the giant fields!
                if (currentState.readyWheatCount > 0 && a.wheatFieldQuad.subQuad(-0.18f, -0.18f, 1.18f, 1.18f).contains(pPx) && zoneCooldown <= 0f) {
                    zoneCooldown = 0.65f
                    actionAnimTimer = 0.45f
                    onSellWheat()
                }
                if (currentState.readyCornCount > 0 && a.cornFieldQuad.subQuad(-0.18f, -0.18f, 1.18f, 1.18f).contains(pPx) && zoneCooldown <= 0f) {
                    zoneCooldown = 0.65f
                    actionAnimTimer = 0.45f
                    onHarvestCorn()
                }
                // Auto-sell harvested wheat & corn right in front of the dedicated Crop Market stall!
                if (currentState.totalStoredCrops > 0 && pPx.distanceTo(a.cropMarketPad) < padHitR * 1.15f && zoneCooldown <= 0f) {
                    zoneCooldown = 0.7f
                    actionAnimTimer = 0.45f
                    onSellAllCrops()
                }

                val isLeading = currentState.leadingAnimal != null
                if (isLeading && zoneCooldown <= 0f) {
                    if (pPx.distanceTo(a.meatCutCenter) < padHitR * 1.15f) {
                        zoneCooldown = 0.7f; pendingAutoZone = null; autoTarget = null
                        onDeliverLeadToButcher()
                    } else if (pPx.distanceTo(a.livestockMarketCenter) < padHitR * 1.15f) {
                        zoneCooldown = 0.7f; pendingAutoZone = null; autoTarget = null
                        onDeliverLeadToMarket()
                    }
                }

                val pz = pendingAutoZone
                if (pz != null && autoTarget == null && zoneCooldown <= 0f) {
                    pendingAutoZone = null
                    zoneCooldown = 0.6f
                    when (pz) {
                        FarmZoneType.MEAT_CUT_PEN -> if (isLeading) onDeliverLeadToButcher() else onOpenButcher()
                        FarmZoneType.LIVESTOCK_MARKET_PEN -> if (isLeading) onDeliverLeadToMarket() else onOpenMarket()
                        FarmZoneType.CROP_MARKET_PEN -> onOpenCropMarket()
                        FarmZoneType.FARM_CASH_PAD -> onCollectFarmCash()
                        FarmZoneType.PRODUCT_STORAGE_PAD -> onCollectProducts()
                        FarmZoneType.MEAT_PICKUP_PAD -> onPickupMeat()
                        FarmZoneType.MEAT_SELL_PEN -> if (currentState.carriedProductsTotal > 0) onSellCarriedProducts() else onSellCarriedMeat()
                        FarmZoneType.MEAT_CASH_PAD -> onCollectMeatCash()
                    }
                }

                // Animate each animal strictly INSIDE its own dedicated diagonal 3D pen!
                activeIds.clear()
                for (i in currentAnimals.indices) activeIds.add(currentAnimals[i].id)
                staleIds.clear()
                for (id in motionMap.keys) if (id !in activeIds) staleIds.add(id)
                for (i in staleIds.indices) motionMap.remove(staleIds[i])
                currentAnimals.forEach { animal ->
                    val roam = a.speciesRoamQuads[animal.type] ?: return@forEach

                    val ms = motionMap.getOrPut(animal.id) {
                        val (sx, sy) = pickSpotInsideQuad(roam, a.width, a.height, rng)
                        val (tx, ty) = pickSpotInsideQuad(roam, a.width, a.height, rng)
                        AnimalMotionState(
                            x = sx, y = sy, targetX = tx, targetY = ty,
                            facingRight = animal.facingRight,
                            mode = if (rng.nextFloat() < 0.45f) MotionMode.GRAZING else MotionMode.WALKING,
                            modeTimerSec = 1.6f + rng.nextFloat() * 2.5f,
                            stepPhase = rng.nextFloat() * (2f * PI.toFloat()),
                            walkBlend = 0f, grazeBlend = 0f
                        )
                    }

                    // Keep existing animals strictly inside their diagonal roam quad
                    val curPx = Offset(ms.x * a.width, ms.y * a.height)
                    if (!roam.contains(curPx)) {
                        val (sx, sy) = pickSpotInsideQuad(roam, a.width, a.height, rng)
                        ms.x = sx; ms.y = sy
                        val (tx, ty) = pickSpotInsideQuad(roam, a.width, a.height, rng)
                        ms.targetX = tx; ms.targetY = ty
                    }

                    if (animal.isSick || animal.isSleeping) {
                        ms.mode = MotionMode.IDLE
                        ms.stepPhase += dt * 1.4f
                        ms.walkBlend += (0f - ms.walkBlend) * (dt * 6f).coerceIn(0f, 1f)
                        ms.grazeBlend += (0f - ms.grazeBlend) * (dt * 5f).coerceIn(0f, 1f)
                        return@forEach
                    }

                    val feedBoost = if (isFeedActive) 1.2f else 1f
                    ms.modeTimerSec -= dt
                    when (ms.mode) {
                        MotionMode.IDLE -> {
                            ms.stepPhase += dt * 1.6f
                            if (ms.modeTimerSec <= 0f) {
                                if (rng.nextFloat() < 0.55f) {
                                    val (tx, ty) = pickSpotInsideQuad(roam, a.width, a.height, rng)
                                    ms.targetX = tx; ms.targetY = ty
                                    ms.mode = MotionMode.WALKING; ms.modeTimerSec = 2.6f + rng.nextFloat() * 3.0f
                                } else {
                                    ms.mode = MotionMode.GRAZING; ms.modeTimerSec = 2.2f + rng.nextFloat() * 3.0f
                                }
                            }
                        }
                        MotionMode.GRAZING -> {
                            ms.stepPhase += dt * 2.2f
                            if (ms.modeTimerSec <= 0f) {
                                val (tx, ty) = pickSpotInsideQuad(roam, a.width, a.height, rng)
                                ms.targetX = tx; ms.targetY = ty
                                ms.mode = MotionMode.WALKING; ms.modeTimerSec = 2.8f + rng.nextFloat() * 3.2f
                            }
                        }
                        MotionMode.WALKING -> {
                            val dx = ms.targetX - ms.x
                            val dy = ms.targetY - ms.y
                            val dist = hypot(dx, dy)
                            val baseSpeed = when (animal.type) {
                                AnimalType.CHICKEN -> 0.042f
                                AnimalType.DUCK -> 0.036f
                                AnimalType.RABBIT -> 0.048f
                                AnimalType.SHEEP -> 0.038f
                                AnimalType.GOAT -> 0.046f
                                AnimalType.COW -> 0.032f
                                AnimalType.CAMEL -> 0.028f
                            } * feedBoost
                            val cycleSpeed = when (animal.type) {
                                AnimalType.CHICKEN -> 8.2f
                                AnimalType.DUCK -> 6.8f
                                AnimalType.RABBIT -> 9.0f
                                AnimalType.SHEEP -> 6.8f
                                AnimalType.GOAT -> 7.6f
                                AnimalType.COW -> 5.6f
                                AnimalType.CAMEL -> 5.2f
                            } * feedBoost

                            if (dist < 0.010f || ms.modeTimerSec <= 0f) {
                                ms.mode = if (rng.nextFloat() < 0.65f) MotionMode.GRAZING else MotionMode.IDLE
                                ms.modeTimerSec = 2.0f + rng.nextFloat() * 2.8f
                            } else {
                                if (abs(dx) > 0.002f) ms.facingRight = dx > 0f
                                val step = minOf(dist, baseSpeed * dt)
                                val nx = ms.x + (dx / dist) * step
                                val ny = ms.y + (dy / dist) * step
                                if (roam.contains(Offset(nx * a.width, ny * a.height))) {
                                    ms.x = nx
                                    ms.y = ny
                                } else {
                                    ms.mode = MotionMode.IDLE
                                    ms.modeTimerSec = 0.8f
                                }
                                ms.stepPhase += dt * cycleSpeed
                            }
                        }
                    }
                    val targetWalk = if (ms.mode == MotionMode.WALKING) 1f else 0f
                    val targetGraze = if (ms.mode == MotionMode.GRAZING) 1f else 0f
                    ms.walkBlend += (targetWalk - ms.walkBlend) * (dt * 7f).coerceIn(0f, 1f)
                    ms.grazeBlend += (targetGraze - ms.grazeBlend) * (dt * 4.5f).coerceIn(0f, 1f)
                }
            }

            motionFrame++
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "art_3d_idle")
    val customerBob by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(tween(720, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "customer_bob"
    )
    val padPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(820, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pad_pulse"
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier
                .clipToBounds()
                .testTag("zereba_pen_scene"),
            contentAlignment = Alignment.Center
        ) {
            val viewportW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val viewportH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
            val pxPerDp = with(density) { 1.dp.toPx() }.coerceAtLeast(1f)

            // Preserve native 896:1200 aspect ratio in the upper 68%, adding a lush southern farming valley below!
            val imgAspect = 896f / 1200f
            val isLandscape = viewportW > viewportH
            val baseCoverZoom = if (isLandscape) 1.04f else 1.12f
            val widthPx: Float
            val mapH: Float
            if (viewportW / viewportH < imgAspect) {
                mapH = viewportH * baseCoverZoom
                widthPx = mapH * imgAspect
            } else {
                widthPx = viewportW * baseCoverZoom
                mapH = widthPx / imgAspect
            }
            val heightPx = mapH / MAP_H_RATIO
            val worldWDp = (widthPx / pxPerDp).dp
            val worldHDp = (heightPx / pxPerDp).dp
            val mapHDp = (mapH / pxPerDp).dp
            val anchors = remember(widthPx, heightPx) { buildArtAnchors(widthPx, heightPx) }
            latestAnchors = anchors

            // Smooth hardware-accelerated camera follow with ZERO black margins and ZERO tilt blur!
            val scaledW = widthPx * zoomScale
            val scaledH = heightPx * zoomScale
            val maxPanX = ((scaledW - viewportW) * 0.5f).coerceAtLeast(0f)
            val maxPanY = ((scaledH - viewportH) * 0.5f).coerceAtLeast(0f)
            val camTx = ((0.5f - camFocusX) * scaledW).coerceIn(-maxPanX, maxPanX)
            val camTy = ((0.5f - camFocusY) * scaledH).coerceIn(-maxPanY, maxPanY)

            Box(
                modifier = Modifier
                    .requiredSize(worldWDp, worldHDp)
                    .graphicsLayer {
                        scaleX = zoomScale
                        scaleY = zoomScale
                        translationX = camTx
                        translationY = camTy
                    }
            ) {
                // 1. TRUE diagonal 45-degree 3D isometric farm diorama kept undistorted in the upper 68%!
                Image(
                    bitmap = farmWorldBitmap,
                    contentDescription = "مزرعة Animal Farm Tycoon بمنظور ثلاثي الأبعاد",
                    contentScale = ContentScale.FillBounds,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .requiredSize(worldWDp, mapHDp)
                        .zIndex(0f)
                )

                // 1b. Decorative 3D White Sudanese Boksi Pickup Truck parked beside the Livestock Market!
                val boksiSizeDp = (widthPx * 0.165f / pxPerDp).coerceIn(96f, 148f).dp
                val boksiHalfPx = (boksiSizeDp.value * pxPerDp) / 2f
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (anchors.boksiCenter.x - boksiHalfPx).roundToInt(),
                                (anchors.boksiCenter.y - boksiHalfPx * 1.05f).roundToInt()
                            )
                        }
                        .zIndex(12f + (anchors.boksiCenter.y / anchors.mapBottomY) * 10f)
                        .size(boksiSizeDp)
                        .testTag("decor_boksi_truck"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawOval(
                            color = Color(0x52281A06),
                            topLeft = Offset(size.width * 0.14f, size.height * 0.62f),
                            size = androidx.compose.ui.geometry.Size(size.width * 0.76f, size.height * 0.28f)
                        )
                    }
                    Image(
                        bitmap = boksiBitmap,
                        contentDescription = "سيارة بوكسي سودانية",
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // 2. Seamless southern farming valley meadow, divider fences, giant fenced 3D plowed fields & stalls!
                Canvas(modifier = Modifier.fillMaxSize().zIndex(4f)) {
                    // Seamless sunlit green meadow & warm sandy diagonal roads below the upper farm diorama
                    drawFarmingValleyMeadow(
                        mapBottomY = anchors.mapBottomY,
                        worldW = anchors.width,
                        worldH = anchors.height
                    )

                    // Render chunky 3D wooden divider fences so EVERY ONE of the 7 species has its own private corral!
                    anchors.dividerFences.forEach { (start, end) ->
                        drawIsoWoodFenceSegment(start, end, postCount = 4)
                    }

                    // Aggregate Wheat Field state across active plots so Room v7 saves stay 100% intact
                    val activeWheat = state.wheatPlots.take(state.wheatSquareCount)
                    val wheatAggState = when {
                        state.readyWheatCount > 0 -> WheatPlotState.READY
                        state.growingWheatCount > 0 -> WheatPlotState.GROWING
                        else -> WheatPlotState.EMPTY
                    }
                    val wheatAggProg = activeWheat
                        .filter { it.state == WheatPlotState.GROWING }
                        .maxOfOrNull { it.progress } ?: 0f

                    // Aggregate Corn Field state across active plots
                    val activeCorn = state.cornPlots.take(state.cornSquareCount)
                    val cornAggState = when {
                        state.readyCornCount > 0 -> WheatPlotState.READY
                        state.growingCornCount > 0 -> WheatPlotState.GROWING
                        else -> WheatPlotState.EMPTY
                    }
                    val cornAggProg = activeCorn
                        .filter { it.state == WheatPlotState.GROWING }
                        .maxOfOrNull { it.progress } ?: 0f

                    // GIANT Pen-Sized 3D Fenced Plowed Wheat Field (left side of the valley!)
                    drawGiantFencedCropField3D(
                        quad = anchors.wheatFieldQuad,
                        isCorn = false,
                        state = wheatAggState,
                        progress = wheatAggProg,
                        swayTime = ambientTime,
                        level = state.wheatFieldLevel,
                        scratchPath = wheatScratchPath
                    )

                    // GIANT Pen-Sized 3D Fenced Plowed Corn Field (right side of the valley!)
                    drawGiantFencedCropField3D(
                        quad = anchors.cornFieldQuad,
                        isCorn = true,
                        state = cornAggState,
                        progress = cornAggProg,
                        swayTime = ambientTime,
                        level = state.cornFieldLevel,
                        scratchPath = wheatScratchPath
                    )

                    // Dedicated 3D Crop Market Stall (سوق المحاصيل) at the sunny crossroads between BOTH giant fields!
                    val stallScale = (anchors.width / 760f).coerceIn(1.05f, 1.75f)
                    drawIsoCropMarketStall3D(
                        center = anchors.cropMarketCenter,
                        scale = stallScale,
                        hasCropsToSell = state.totalStoredCrops > 0,
                        pulse = padPulse,
                        scratchPath = wheatScratchPath
                    )

                    // Pulsing pickup rings & glowing stacks
                    if (state.pendingFarmCash > 0L) {
                        drawCircle(Color(0x99FFF04D), (anchors.width * 0.068f) * padPulse, anchors.farmCashCenter, style = Stroke(2.6f))
                    }
                    if (state.totalStoredProducts > 0) {
                        drawCircle(Color(0xAA7CE8FF), (anchors.width * 0.068f) * padPulse, anchors.productPadCenter, style = Stroke(2.6f))
                    }
                    drawGlowingCashBundle(anchors.farmCashCenter, 28f, 20f, state.pendingFarmCash)
                    drawGlowingProductCrates(anchors.productPadCenter, 28f, 20f, state.storedMilk, state.storedEggs, state.storedWool, state.storedFur)
                    drawGlowingMeatStack(anchors.meatPickupCenter, 22f, 15f, state.totalMeatCount)
                    drawGlowingCashBundle(anchors.meatCashCenter, 22f, 15f, state.pendingMeatCash)

                    // Tiny waiting customers standing beside the orange Sales Counter & Livestock Market
                    drawGlossyCustomer(Offset(anchors.meatSellCenter.x - 18f, anchors.meatSellCenter.y + 44f), Color(0xFF56B0FF), Color(0xFF1F74CF), customerBob)
                    drawGlossyCustomer(Offset(anchors.livestockMarketCenter.x - 42f, anchors.livestockMarketCenter.y + 22f), Color(0xFFFF8854), Color(0xFFD94C1A), -customerBob * 0.7f)

                    // Lightweight sunlit sparkles
                    for (i in 0..4) {
                        val sx = ((ambientTime * (12f + i * 2.4f) + i * 119f) % (size.width + 24f)) - 12f
                        val sy = ((i * 115f + sin(ambientTime * 1.1f + i) * 18f) % size.height)
                        val alpha = (0.28f + 0.22f * sin(ambientTime * 2.1f + i)).coerceIn(0.1f, 0.5f)
                        drawCircle(Color.White.copy(alpha = alpha), radius = 2.0f + (i % 2) * 1.0f, center = Offset(sx, sy))
                    }

                    if (playerMoving) {
                        val dir = if (playerFacingRight) -1f else 1f
                        drawCircle(Color(0x44F7E6BE), 6f, Offset(playerNormX * size.width + dir * 8f, playerNormY * size.height + 5f))
                    }

                    // Flying cash bill particles swooping into the player!
                    state.flyingCash.forEach { p ->
                        val t = p.progress
                        val sx = p.startX * size.width
                        val sy = p.startY * size.height
                        val tx = playerNormX * size.width
                        val ty = playerNormY * size.height - 18f
                        val cx = sx + (tx - sx) * t
                        val cy = sy + (ty - sy) * t - sin(t * PI.toFloat()) * 42f
                        drawGlowingCashBundle(Offset(cx, cy), 16f, 11f, 100L)
                    }
                }

                // 3a. ONE giant clickable hit target covering the full pen-sized 3D Wheat Field
                val wheatC = anchors.wheatFieldQuad.center
                val fieldHitW = (widthPx * 0.34f).coerceAtLeast(110f)
                val fieldHitH = (heightPx * 0.12f).coerceAtLeast(72f)
                Box(
                    modifier = Modifier
                        .offset { IntOffset((wheatC.x - fieldHitW / 2f).roundToInt(), (wheatC.y - fieldHitH / 2f).roundToInt()) }
                        .size((fieldHitW / pxPerDp).dp, (fieldHitH / pxPerDp).dp)
                        .zIndex(7f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onWheatPlotTap(0)
                        }
                        .testTag("wheat_plot_0")
                )

                // 3b. ONE giant clickable hit target covering the full pen-sized 3D Corn Field
                val cornC = anchors.cornFieldQuad.center
                Box(
                    modifier = Modifier
                        .offset { IntOffset((cornC.x - fieldHitW / 2f).roundToInt(), (cornC.y - fieldHitH / 2f).roundToInt()) }
                        .size((fieldHitW / pxPerDp).dp, (fieldHitH / pxPerDp).dp)
                        .zIndex(7f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCornPlotTap(0)
                        }
                        .testTag("corn_plot_0")
                )

                // 4. Crisp Pen Nameplates cleanly anchored over each of the 7 diagonal 3D pens!
                anchors.speciesPens.forEach { (species, quad) ->
                    val count = animalsInCity.count { it.type == species }
                    val labelColor = when (species) {
                        AnimalType.COW -> Color(0xE89B2226)
                        AnimalType.SHEEP -> Color(0xE82D6A4F)
                        AnimalType.GOAT -> Color(0xE87F4F24)
                        AnimalType.CAMEL -> Color(0xE8B07D20)
                        AnimalType.CHICKEN -> Color(0xE8C84B31)
                        AnimalType.DUCK -> Color(0xE80F5C73)
                        AnimalType.RABBIT -> Color(0xE86A994E)
                    }
                    TinyPenSign(
                        centerX = quad.center.x,
                        topY = quad.top.y - 4f * pxPerDp,
                        pxPerDp = pxPerDp,
                        text = "${species.titleAr} ($count)",
                        bg = labelColor
                    )
                }

                // Compact service zone badges aligned to the diagonal 3D stalls
                val salesLvl = state.buildingLevel(BuildingId.SALES_CENTER)
                val dairyLvl = state.buildingLevel(BuildingId.DAIRY_FACTORY)
                WorldLabelBadge(Offset(anchors.farmCashCenter.x, anchors.farmCashCenter.y + 18f), pxPerDp, if (state.pendingFarmCash > 0L) "أرباح ${GameFormat.coins(state.pendingFarmCash)}" else "أرباح", Color(0xE81C6B28), "zone_farm_cash", onCollectFarmCash)
                WorldLabelBadge(Offset(anchors.productPadCenter.x, anchors.productPadCenter.y + 18f), pxPerDp, "منتجات ${state.totalStoredProducts}", Color(0xE80F5C73), "zone_product_pad", onCollectProducts)
                WorldLabelBadge(Offset(anchors.meatCutCenter.x, anchors.meatCutCenter.y + 26f), pxPerDp, if (dairyLvl > 0) "تقطيع ★$dairyLvl" else "تقطيع اللحم", Color(0xE8A82B20), "btn_open_butcher") {
                    if (state.leadingAnimal != null) onDeliverLeadToButcher() else onOpenButcher()
                }
                WorldLabelBadge(Offset(anchors.meatSellCenter.x, anchors.meatSellCenter.y - 26f), pxPerDp, if (salesLvl > 0) "بيع ★$salesLvl" else "بيع منتجات", Color(0xE8D46514), "zone_meat_sell") {
                    if (state.carriedProductsTotal > 0) onSellCarriedProducts() else onSellCarriedMeat()
                }
                WorldLabelBadge(Offset(anchors.livestockMarketCenter.x, anchors.livestockMarketCenter.y - 30f), pxPerDp, "سوق المواشي", Color(0xE81E6E2B), "btn_open_market") {
                    if (state.leadingAnimal != null) onDeliverLeadToMarket() else onOpenMarket()
                }
                val cropLabel = if (state.totalStoredCrops > 0) "سوق المحاصيل (${state.totalStoredCrops})" else "سوق المحاصيل"
                WorldLabelBadge(Offset(anchors.cropMarketCenter.x, anchors.cropMarketCenter.y - 46f * (widthPx / 760f).coerceIn(1.05f, 1.75f)), pxPerDp, cropLabel, if (state.totalStoredCrops > 0) Color(0xFFE68A00) else Color(0xE81F7A38), "btn_open_crop_market", onOpenCropMarket)

                // Giant Wheat Field compact header bar cleanly centered above its top fence corner
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (anchors.wheatFieldQuad.top.x - 62f * pxPerDp).roundToInt(),
                                    (anchors.wheatFieldQuad.top.y - 26f * pxPerDp).roundToInt()
                                )
                            }
                            .zIndex(26f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xEA7A4900),
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, CoinGoldBright)
                        ) {
                            Text(
                                text = "حقل القمح Lv.${state.wheatFieldLevel} • 1K",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CoinGoldBright,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                        if (state.wheatCanUpgrade) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onUpgradeWheat()
                                    }
                                    .testTag("btn_upgrade_wheat_inline"),
                                shape = RoundedCornerShape(50),
                                color = if (state.coins >= state.wheatUpgradeCost) PalmGreen else Color(0xD94A2E14),
                                border = androidx.compose.foundation.BorderStroke(1.1.dp, CoinGoldBright)
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Add, "تطوير القمح", tint = CoinGoldBright, modifier = Modifier.size(11.dp))
                                    Text(GameFormat.coins(state.wheatUpgradeCost), fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Giant Corn Field compact header bar cleanly centered above its top fence corner
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (anchors.cornFieldQuad.top.x - 62f * pxPerDp).roundToInt(),
                                    (anchors.cornFieldQuad.top.y - 26f * pxPerDp).roundToInt()
                                )
                            }
                            .zIndex(26f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xEA1B5E20),
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, CoinGoldBright)
                        ) {
                            Text(
                                text = "حقل الذرة Lv.${state.cornFieldLevel} • 1.5K",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CoinGoldBright,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                        if (state.cornCanUpgrade) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onUpgradeCorn()
                                    }
                                    .testTag("btn_upgrade_corn_inline"),
                                shape = RoundedCornerShape(50),
                                color = if (state.coins >= state.cornUpgradeCost) PalmGreen else Color(0xD91A3B1E),
                                border = androidx.compose.foundation.BorderStroke(1.1.dp, CoinGoldBright)
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Add, "تطوير الذرة", tint = CoinGoldBright, modifier = Modifier.size(11.dp))
                                    Text(GameFormat.coins(state.cornUpgradeCost), fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                        }
                    }
                }

                // 5. Render each animal cleanly INSIDE its own dedicated pen!
                val leadingId = state.leadingAnimalId
                val penAnimals = remember(animalsInCity, leadingId) {
                    animalsInCity.filter { it.id != leadingId }
                }
                val tickRead = motionFrame
                val sortedAnimals = remember(penAnimals, tickRead / 6) {
                    penAnimals.sortedBy { motionMap[it.id]?.y ?: it.normY }
                }

                sortedAnimals.forEach { animal ->
                    val roam = anchors.speciesRoamQuads[animal.type] ?: return@forEach
                    val countInPen = penAnimals.count { it.type == animal.type }.coerceAtLeast(1)
                    val ms = motionMap[animal.id]
                    val ax = (ms?.x ?: ((roam.center.x) / widthPx)) * widthPx
                    val ay = (ms?.y ?: ((roam.center.y) / heightPx)) * heightPx
                    // True 3D perspective depth scaling normalized against the upper diorama height
                    val animalMapNormY = (ay / anchors.mapBottomY).coerceIn(0f, 1.05f)
                    val depthScale = (0.82f + animalMapNormY * 0.36f).coerceIn(0.80f, 1.18f)
                    val baseDp = when {
                        animal.type == AnimalType.COW || animal.type == AnimalType.SHEEP -> (widthPx * 0.068f / pxPerDp).coerceIn(42f, 56f)
                        else -> (widthPx * 0.058f / pxPerDp).coerceIn(36f, 48f)
                    }
                    val scaledDp = ((baseDp / (1f + countInPen * 0.08f)) * animal.type.scaleFactor * depthScale).coerceIn(24f, 64f).dp
                    val halfPx = (scaledDp.value * pxPerDp) / 2f

                    Box(
                        modifier = Modifier
                            .offset { IntOffset((ax - halfPx).roundToInt(), (ay - halfPx * 1.25f).roundToInt()) }
                            .zIndex(8f + animalMapNormY * 8f)
                            .size(scaledDp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCollectCoin(animal.id)
                            }
                            .testTag("animal_${animal.type.key}_${animal.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .size(width = (scaledDp.value * 0.58f).dp, height = (scaledDp.value * 0.14f).dp)
                                .clip(CircleShape)
                                .background(Color(0x402A1B08))
                        )
                        ArticulatedAnimalSprite(
                            type = animal.type,
                            facingRight = ms?.facingRight ?: animal.facingRight,
                            walkBlend = ms?.walkBlend ?: 0f,
                            grazeBlend = ms?.grazeBlend ?: 0f,
                            stepPhase = ms?.stepPhase ?: 0f,
                            isSick = animal.isSick,
                            isSleeping = animal.isSleeping,
                            modifier = Modifier.fillMaxSize()
                        )
                        when {
                            animal.isSick -> AnimalStatusBubble(Icons.Rounded.LocalHospital, SickRed, "عيان", Modifier.align(Alignment.TopCenter).offset(y = (-6).dp))
                            animal.water < 45f -> AnimalStatusBubble(Icons.Rounded.WaterDrop, Color(0xFF1E88E5), "عطشان", Modifier.align(Alignment.TopCenter).offset(y = (-6).dp))
                            animal.hunger < 45f -> AnimalStatusBubble(Icons.Rounded.Grass, Color(0xFFE68A00), "جائع", Modifier.align(Alignment.TopCenter).offset(y = (-6).dp))
                            animal.isSleeping -> AnimalStatusBubble(Icons.Rounded.Bedtime, PetrolBlue, "نائم", Modifier.align(Alignment.TopCenter).offset(y = (-6).dp))
                        }
                    }
                }

                // 6. Player character with real 3D perspective depth scaling + optional rope-led animal!
                val playerX = playerNormX * widthPx
                val playerY = playerNormY * heightPx
                val playerMapNormY = (playerY / anchors.mapBottomY).coerceIn(0f, 1.08f)
                val playerDepthScale = (0.85f + playerMapNormY * 0.32f).coerceIn(0.84f, 1.20f)
                val playerBaseDp = (widthPx * 0.078f / pxPerDp).coerceIn(48f, 64f)
                val playerSizeDp = (playerBaseDp * playerDepthScale).dp
                val playerHalfPx = (playerSizeDp.value * pxPerDp) / 2f
                val ledAnimal = state.leadingAnimal

                if (ledAnimal != null) {
                    val leadX = (leadNormX * widthPx).coerceIn(22f, widthPx - 22f)
                    val leadY = (leadNormY * heightPx).coerceIn(30f, heightPx - 22f)
                    val leadDp = (38f * ledAnimal.type.scaleFactor).coerceIn(30f, 48f).dp
                    val leadHalfPx = (leadDp.value * pxPerDp) / 2f
                    Canvas(modifier = Modifier.fillMaxSize().zIndex(12.5f + playerMapNormY * 12f)) {
                        drawLine(Color(0xFF8A5423), Offset(playerX, playerY - 14f * pxPerDp), Offset(leadX, leadY - 14f * pxPerDp), 3.0f, cap = StrokeCap.Round)
                    }
                    Box(
                        modifier = Modifier
                            .offset { IntOffset((leadX - leadHalfPx).roundToInt(), (leadY - leadHalfPx * 1.3f).roundToInt()) }
                            .zIndex(12.8f + playerMapNormY * 12f)
                            .size(leadDp)
                            .testTag("led_animal")
                    ) {
                        ArticulatedAnimalSprite(
                            type = ledAnimal.type,
                            facingRight = playerFacingRight,
                            walkBlend = if (playerMoving) 1f else 0f,
                            grazeBlend = 0f,
                            stepPhase = playerWalkPhase * 0.85f,
                            isSick = ledAnimal.isSick,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                SimplePlayerSprite(
                    isMoving = playerMoving,
                    facingRight = playerFacingRight,
                    walkPhase = playerWalkPhase,
                    carriedMeatCount = state.carriedMeatTotal,
                    carriedProductCount = state.carriedProductsTotal,
                    isActionActive = actionAnimTimer > 0f,
                    sizeDp = playerSizeDp,
                    modifier = Modifier
                        .offset { IntOffset((playerX - playerHalfPx).roundToInt(), (playerY - playerHalfPx * 1.45f).roundToInt()) }
                        .zIndex(13f + playerMapNormY * 12f)
                        .testTag("player_character")
                )

                state.floatingPopups.forEach { popup ->
                    FloatingArtPopup(popup = popup, widthPx = widthPx, heightPx = heightPx)
                }
            }

            // HIDDEN DYNAMIC FLOATING JOYSTICK LAYER (appears wherever player presses on the farm!)
            val joySizeDp = 104.dp
            val joyHalfPx = (joySizeDp.value * pxPerDp) / 2f
            val joyMaxRadius = joySizeDp.value * pxPerDp * 0.34f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(30f)
                    .testTag("floating_joystick_layer")
                    .pointerInput(pxPerDp) {
                        val slopPx = viewConfiguration.touchSlop.coerceAtMost(9f * pxPerDp)
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = true, pass = PointerEventPass.Main)
                            val origin = down.position
                            val pointerId = down.id
                            var dragging = false
                            floatingJoyOrigin = origin
                            floatingJoyKnob = Offset.Zero

                            while (true) {
                                val event = awaitPointerEvent(pass = PointerEventPass.Main)
                                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                if (!change.pressed) {
                                    if (dragging) change.consume()
                                    break
                                }
                                val rel = change.position - origin
                                val dist = hypot(rel.x, rel.y)
                                if (!dragging && dist > slopPx) {
                                    dragging = true
                                }
                                if (dragging) {
                                    change.consume()
                                    val clamped = if (dist > joyMaxRadius) {
                                        Offset(rel.x / dist * joyMaxRadius, rel.y / dist * joyMaxRadius)
                                    } else rel
                                    floatingJoyKnob = clamped
                                    joystickVec = Offset(clamped.x / joyMaxRadius, clamped.y / joyMaxRadius)
                                }
                            }
                            floatingJoyOrigin = null
                            floatingJoyKnob = Offset.Zero
                            joystickVec = Offset.Zero
                        }
                    }
            )

            // Draw floating joystick strictly where the user pressed (completely hidden when idle!)
            floatingJoyOrigin?.let { origin ->
                FloatingJoystickOverlay(
                    knobOffset = floatingJoyKnob,
                    sizeDp = joySizeDp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset {
                            IntOffset(
                                (origin.x - joyHalfPx).roundToInt(),
                                (origin.y - joyHalfPx).roundToInt()
                            )
                        }
                        .zIndex(32f)
                )
            }

            // SCREEN-FIXED OVERLAY HUD (safe from landscape cutouts & navigation bars!)
            val ledAnimal = state.leadingAnimal

            // Top-left online-only Watch Ad & Win 10,000 button
            if (state.isOnline) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .displayCutoutPadding()
                            .padding(top = 6.dp, start = 10.dp)
                            .heightIn(min = 48.dp)
                            .zIndex(34f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onWatchAd10k()
                            }
                            .testTag("btn_watch_ad_10k"),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF3E2813),
                        border = androidx.compose.foundation.BorderStroke(1.8.dp, CoinGoldBright),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = "شاهد إعلان واربح 10000",
                                tint = CoinGoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "شاهد إعلان واربح 10000",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Top quick-collect cash pill
            if (state.pendingTotalCash > 0L) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .displayCutoutPadding()
                            .padding(top = 6.dp, end = 10.dp)
                            .heightIn(min = 48.dp)
                            .zIndex(34f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCollectAll()
                            }
                            .testTag("btn_collect_all"),
                        shape = RoundedCornerShape(14.dp),
                        color = CoinGoldBright,
                        border = androidx.compose.foundation.BorderStroke(1.6.dp, EarthBrownDeep)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Savings, "جمع الكل", tint = EarthBrownDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(GameFormat.coins(state.pendingTotalCash), fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp, color = EarthBrownDeep)
                        }
                    }
                }
            }

            // Bottom Control Bar (no fixed joystick — touch anywhere on the farm to steer!)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .zIndex(36f)
            ) {
                Box(modifier = Modifier.align(Alignment.BottomCenter)) {

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        // Direct Crop Field Buttons: Wheat, Corn, and dedicated Crop Market!
                        if (ledAnimal == null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                when {
                                    state.readyWheatCount > 0 -> {
                                        InteractPillButton(
                                            label = "حصاد قمح (${state.readyWheatCount})",
                                            icon = Icons.Rounded.Agriculture,
                                            bg = CoinGold,
                                            fg = EarthBrownDeep,
                                            tag = "btn_sell_wheat",
                                            onClick = {
                                                actionAnimTimer = 0.5f
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onSellWheat()
                                            }
                                        )
                                    }
                                    state.emptyWheatCount > 0 -> {
                                        InteractPillButton(
                                            label = "قمح (${state.emptyWheatCount})",
                                            icon = Icons.Rounded.Agriculture,
                                            bg = Color(0xFFD97706),
                                            tag = "btn_plant_wheat",
                                            onClick = {
                                                actionAnimTimer = 0.5f
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onPlantWheat()
                                            }
                                        )
                                    }
                                }
                                when {
                                    state.readyCornCount > 0 -> {
                                        InteractPillButton(
                                            label = "حصاد ذرة (${state.readyCornCount})",
                                            icon = Icons.Rounded.Grass,
                                            bg = CoinGoldBright,
                                            fg = EarthBrownDeep,
                                            tag = "btn_harvest_corn",
                                            onClick = {
                                                actionAnimTimer = 0.5f
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onHarvestCorn()
                                            }
                                        )
                                    }
                                    state.emptyCornCount > 0 -> {
                                        InteractPillButton(
                                            label = "ذرة (${state.emptyCornCount})",
                                            icon = Icons.Rounded.Grass,
                                            bg = Color(0xFF2E7D32),
                                            tag = "btn_plant_corn",
                                            onClick = {
                                                actionAnimTimer = 0.5f
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onPlantCorn()
                                            }
                                        )
                                    }
                                }
                                if (state.totalStoredCrops > 0) {
                                    InteractPillButton(
                                        label = "سوق المحاصيل (${state.totalStoredCrops})",
                                        icon = Icons.Rounded.Storefront,
                                        bg = Color(0xFF1F7A38),
                                        tag = "btn_ctx_crop_market",
                                        onClick = onOpenCropMarket
                                    )
                                }
                            }
                        }

                        // Contextual livestock / care / products button
                        AnimatedVisibility(visible = ledAnimal != null, enter = fadeIn(), exit = fadeOut()) {
                            if (ledAnimal != null) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Button(
                                        onClick = {
                                            val gateX = anchors.livestockMarketCenter.x - (anchors.width * 0.08f)
                                            val gateY = anchors.livestockMarketCenter.y
                                            autoTarget = Offset((gateX / anchors.width).coerceIn(0.06f, 0.94f), (gateY / anchors.height).coerceIn(0.08f, 0.90f))
                                            pendingAutoZone = FarmZoneType.LIVESTOCK_MARKET_PEN
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PalmGreen, contentColor = Color.White),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_lead_to_sell")
                                    ) {
                                        Text("بيع", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    if (ledAnimal.type.isArticulatedRig) {
                                        Button(
                                            onClick = {
                                                val gateX = anchors.meatPickupCenter.x
                                                val gateY = anchors.meatPickupCenter.y
                                                autoTarget = Offset((gateX / anchors.width).coerceIn(0.06f, 0.94f), (gateY / anchors.height).coerceIn(0.08f, 0.90f))
                                                pendingAutoZone = FarmZoneType.MEAT_CUT_PEN
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SickRed, contentColor = Color.White),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_lead_to_cut")
                                        ) {
                                            Text("تقطيع", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    IconButton(
                                        onClick = onCancelLeading,
                                        modifier = Modifier.clip(CircleShape).background(EarthBrownDeep).testTag("btn_cancel_lead")
                                    ) {
                                        Icon(Icons.Rounded.Close, "إلغاء", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        if (ledAnimal == null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                when {
                                    state.carriedProductsTotal > 0 -> InteractPillButton("بيع (${state.carriedProductsTotal})", Icons.Rounded.Storefront, Color(0xFFD96914), tag = "btn_ctx_sell_products", onClick = onSellCarriedProducts)
                                    state.totalStoredProducts > 0 -> InteractPillButton("جمع (${state.totalStoredProducts})", Icons.Rounded.Inventory2, PetrolBlue, tag = "btn_ctx_collect_products") {
                                        actionAnimTimer = 0.45f
                                        onCollectProducts()
                                    }
                                    else -> InteractPillButton("إطعام", Icons.Rounded.Grass, PalmGreen, tag = "btn_feed_water") {
                                        actionAnimTimer = 0.55f
                                        onFeedAndWater()
                                    }
                                }
                                if (animalsInCity.isNotEmpty()) {
                                    InteractPillButton("سوق", Icons.Rounded.Pets, Color(0xFF2B6CB0), tag = "btn_lead_animal", onClick = onStartLeading)
                                }
                            }
                        }
                    }
                }
                }

                // RIGHT: Glossy Shop Button
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenShop()
                            }
                            .testTag("btn_open_shop"),
                        shape = RoundedCornerShape(18.dp),
                        color = PalmGreenDark,
                        border = androidx.compose.foundation.BorderStroke(2.2.dp, CoinGoldBright),
                        shadowElevation = 6.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(PalmGreen, PalmGreenDark))),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.ShoppingCart, "المتجر", tint = CoinGoldBright, modifier = Modifier.size(26.dp))
                            Text("المتجر", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp)
                        }
                    }
                }
            }

            state.bannerMessage?.let { message ->
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 34.dp, start = 18.dp, end = 18.dp)
                            .zIndex(38f),
                        shape = RoundedCornerShape(14.dp),
                        color = EarthBrownDeep.copy(alpha = 0.92f),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, CoinGold)
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.5.sp),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TinyPenSign(
    centerX: Float,
    topY: Float,
    pxPerDp: Float,
    text: String,
    bg: Color
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            modifier = Modifier
                .offset { IntOffset((centerX - 34f * pxPerDp).roundToInt(), topY.roundToInt()) }
                .zIndex(24f),
            shape = RoundedCornerShape(50),
            color = bg,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
        ) {
            Text(
                text = text,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
            )
        }
    }
}

@Composable
private fun AnimalStatusBubble(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    desc: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.95f))
            .border(1.2.dp, tint, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(10.dp))
    }
}

@Composable
private fun InteractPillButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bg: Color,
    fg: Color = Color.White,
    tag: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
        border = androidx.compose.foundation.BorderStroke(1.4.dp, Color.White.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(50),
        modifier = Modifier.heightIn(min = 48.dp).testTag(tag)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(3.dp))
        Text(label, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, maxLines = 1)
    }
}

@Composable
private fun WorldLabelBadge(
    center: Offset,
    pxPerDp: Float,
    label: String,
    bg: Color,
    tag: String,
    onClick: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            modifier = Modifier
                .offset { IntOffset((center.x - 38f * pxPerDp).roundToInt(), (center.y - 10f * pxPerDp).roundToInt()) }
                .zIndex(24f)
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onClick)
                .testTag(tag),
            shape = RoundedCornerShape(50),
            color = bg,
            border = androidx.compose.foundation.BorderStroke(1.1.dp, Color.White.copy(alpha = 0.85f))
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
            )
        }
    }
}

@Composable
private fun FloatingArtPopup(
    popup: FloatingPopup,
    widthPx: Float,
    heightPx: Float
) {
    val pxPerDp = with(LocalDensity.current) { 1.dp.toPx() }.coerceAtLeast(1f)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (popup.normX * widthPx - 44f * pxPerDp).roundToInt(),
                        (popup.normY * heightPx - 16f * pxPerDp).roundToInt()
                    )
                }
                .zIndex(40f),
            shape = RoundedCornerShape(50),
            color = when {
                popup.isAlert -> SickRed
                popup.isUsd -> Color(0xFF0E7C47)
                else -> CoinGoldBright
            },
            border = androidx.compose.foundation.BorderStroke(1.4.dp, Color.White)
        ) {
            Text(
                text = popup.text,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold),
                color = if (popup.isAlert || popup.isUsd) Color.White else EarthBrownDeep,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
            )
        }
    }
}
