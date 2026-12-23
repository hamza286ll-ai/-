package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Fence
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdRewardType
import com.example.data.AnimalType
import com.example.data.GameFormat
import com.example.data.GameUiState
import com.example.ui.theme.AcaciaWood
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.CreamCard
import com.example.ui.theme.EarthBrown
import com.example.ui.theme.EarthBrownDark
import com.example.ui.theme.EarthBrownDeep
import com.example.ui.theme.PalmGreen
import com.example.ui.theme.PalmGreenBright
import com.example.ui.theme.SickRed

@Composable
fun BottomControlDeck(
    state: GameUiState,
    onBuyAnimal: (AnimalType) -> Unit,
    onBuyFeed: () -> Unit,
    onHireWorker: () -> Unit,
    onUpgradePen: () -> Unit,
    onCallVet: () -> Unit,
    onWatchAd: (AdRewardType) -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "vet_pulse")
    val vetScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vet_btn_scale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EarthBrownDark, EarthBrownDeep)
                )
            )
            .border(width = 1.dp, color = AcaciaWood.copy(alpha = 0.55f))
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Show Ad Reward Pills ONLY when connected to the internet
        if (state.isOnline) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    AdChip(
                        label = "20K قروش (${state.coinAdProgress}/3)",
                        icon = Icons.Rounded.AutoAwesome,
                        accent = Color(0xFFFFD54F),
                        onClick = { onWatchAd(AdRewardType.COINS_BUNDLE_3_ADS) },
                        modifier = Modifier.testTag("btn_ad_20k_coins")
                    )
                }
                item {
                    AdChip(
                        label = if (state.isDoubleCoinsActive) "×2 (${GameFormat.timer(state.doubleCoinsRemainingSec)})" else "ضاعف القروش ×2",
                        icon = Icons.Rounded.AutoAwesome,
                        accent = CoinGold,
                        onClick = { onWatchAd(AdRewardType.DOUBLE_COINS) },
                        modifier = Modifier.testTag("btn_ad_double_coins")
                    )
                }
                item {
                    AdChip(
                        label = "علف مجاني",
                        icon = Icons.Rounded.PlayCircle,
                        accent = Color(0xFF6DD470),
                        onClick = { onWatchAd(AdRewardType.FREE_FEED) },
                        modifier = Modifier.testTag("btn_ad_free_feed")
                    )
                }
                item {
                    AdChip(
                        label = "غنماية بإعلان",
                        icon = Icons.Rounded.PlayCircle,
                        accent = Color(0xFFFFD180),
                        onClick = { onWatchAd(AdRewardType.FREE_SHEEP) },
                        modifier = Modifier.testTag("btn_ad_free_sheep")
                    )
                }
                item {
                    AdChip(
                        label = "عامل بإعلان",
                        icon = Icons.Rounded.Engineering,
                        accent = Color(0xFF80E27E),
                        onClick = { onWatchAd(AdRewardType.FREE_WORKER) },
                        modifier = Modifier.testTag("btn_ad_free_worker")
                    )
                }
                item {
                    AdChip(
                        label = "وسّع الزريبة",
                        icon = Icons.Rounded.Fence,
                        accent = Color(0xFFE6B87A),
                        onClick = { onWatchAd(AdRewardType.FREE_PEN_UPGRADE) },
                        modifier = Modifier.testTag("btn_ad_free_pen")
                    )
                }
            }
        }

        // Compact 4-species purchase strip (all species available from any city)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(AnimalType.entries, key = { it.key }) { species ->
                val canAfford = state.coins >= species.cost && state.currentPenCount < state.penCapacity
                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onBuyAnimal(species) }
                        .testTag("chip_buy_${species.key}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (canAfford) Color(0xFF284F2D) else Color(0xFF332012),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (canAfford) 1.5.dp else 1.dp,
                        color = if (canAfford) Color(0xFF7FD181) else AcaciaWood.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(species.imageRes),
                            contentDescription = species.titleAr,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Column {
                            Text(
                                text = species.titleAr,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "${GameFormat.coins(species.cost)} • +${GameFormat.coins(species.coinValue)} • +10💎",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                                color = CoinGoldBright,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Single ultra-compact 4-column utility upgrade row (gives huge vertical room to the pen!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            CompactUpgradeTile(
                title = "علف",
                price = GameFormat.coins(state.feedCost),
                badge = if (state.isFeedActive) GameFormat.timer(state.feedRemainingSec) else null,
                icon = Icons.Rounded.Grass,
                canAfford = state.coins >= state.feedCost,
                accentColor = PalmGreenBright,
                alertCount = 0,
                onClick = onBuyFeed,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_buy_feed")
            )
            CompactUpgradeTile(
                title = if (state.workerCount > 0) "عامل (${state.workerCount})" else "عامل",
                price = GameFormat.coins(state.workerHireCost),
                badge = if (state.isOnline) "أو إعلان" else null,
                icon = Icons.Rounded.Engineering,
                canAfford = state.coins >= state.workerHireCost,
                accentColor = Color(0xFFC07A28),
                alertCount = 0,
                onClick = onHireWorker,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_hire_worker")
            )
            CompactUpgradeTile(
                title = "مربع +1",
                price = GameFormat.coins(state.penUpgradeCost),
                badge = if (state.isOnline) "أو إعلان" else null,
                icon = Icons.Rounded.Fence,
                canAfford = state.coins >= state.penUpgradeCost,
                accentColor = EarthBrown,
                alertCount = 0,
                onClick = onUpgradePen,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_upgrade_pen")
            )
            CompactUpgradeTile(
                title = "دكتور",
                price = GameFormat.coins(state.vetCost),
                badge = null,
                icon = Icons.Rounded.LocalHospital,
                canAfford = state.coins >= state.vetCost && state.totalSickCount > 0,
                accentColor = if (state.totalSickCount > 0) SickRed else PalmGreen,
                alertCount = state.totalSickCount,
                onClick = onCallVet,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        if (state.totalSickCount > 0) {
                            scaleX = vetScale
                            scaleY = vetScale
                        }
                    }
                    .testTag("btn_call_vet")
            )
        }
    }
}

@Composable
private fun AdChip(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF3E2813),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CompactUpgradeTile(
    title: String,
    price: String,
    badge: String?,
    icon: ImageVector,
    canAfford: Boolean,
    accentColor: Color,
    alertCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(14.dp),
            color = if (alertCount > 0) SickRed else if (canAfford) CreamCard else Color(0xFF3B2819),
            border = androidx.compose.foundation.BorderStroke(
                width = if (alertCount > 0 || canAfford) 1.6.dp else 1.dp,
                color = if (alertCount > 0) Color.White else if (canAfford) accentColor else AcaciaWood.copy(alpha = 0.45f)
            )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (alertCount > 0) Color.White else if (canAfford) accentColor else Color(0xFFBFA890),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    color = if (alertCount > 0) Color.White else if (canAfford) EarthBrownDeep else Color(0xFFD9C7B2),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = badge ?: price,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = if (alertCount > 0) CoinGoldBright else if (canAfford) PalmGreen else CoinGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (alertCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(CoinGoldBright)
                    .border(1.5.dp, SickRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = alertCount.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = SickRed
                )
            }
        }
    }
}
