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
import androidx.compose.foundation.layout.height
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
import com.example.ui.theme.CoinGoldDark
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
    val primaryAnimal = state.activeCity.specialtyAnimal ?: AnimalType.CAMEL
    val unlockedSpecies = AnimalType.entries

    val pulseTransition = rememberInfiniteTransition(label = "vet_pulse")
    val vetScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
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
            .border(width = 1.dp, color = AcaciaWood.copy(alpha = 0.6f))
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Rewarded Ad Buttons Row (all 4 offline reward breaks!)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                AdRewardButton(
                    title = "ضاعف القروش ×2",
                    subtitle = if (state.isDoubleCoinsActive) "شغال ${GameFormat.timer(state.doubleCoinsRemainingSec)}" else "إعلان 30ث • 5 دقايق",
                    icon = Icons.Rounded.AutoAwesome,
                    accent = CoinGold,
                    onClick = { onWatchAd(AdRewardType.DOUBLE_COINS) },
                    modifier = Modifier
                        .width(152.dp)
                        .testTag("btn_ad_double_coins")
                )
            }
            item {
                AdRewardButton(
                    title = "علف مجاني",
                    subtitle = "إعلان 30ث • 10 دقايق",
                    icon = Icons.Rounded.PlayCircle,
                    accent = Color(0xFF6DD470),
                    onClick = { onWatchAd(AdRewardType.FREE_FEED) },
                    modifier = Modifier
                        .width(138.dp)
                        .testTag("btn_ad_free_feed")
                )
            }
            item {
                AdRewardButton(
                    title = "غنماية بإعلان",
                    subtitle = if (state.currentPenCount >= state.penCapacity) "الزريبة مليانة" else "إعلان 30ث • مجاناً",
                    icon = Icons.Rounded.PlayCircle,
                    accent = Color(0xFFFFD180),
                    onClick = { onWatchAd(AdRewardType.FREE_SHEEP) },
                    modifier = Modifier
                        .width(138.dp)
                        .testTag("btn_ad_free_sheep")
                )
            }
            item {
                AdRewardButton(
                    title = "عامل بإعلان",
                    subtitle = "إعلان 30ث • تلقائي",
                    icon = Icons.Rounded.Engineering,
                    accent = Color(0xFF80E27E),
                    onClick = { onWatchAd(AdRewardType.FREE_WORKER) },
                    modifier = Modifier
                        .width(138.dp)
                        .testTag("btn_ad_free_worker")
                )
            }
            item {
                AdRewardButton(
                    title = "وسّع الزريبة",
                    subtitle = "إعلان 30ث • +4 أماكن",
                    icon = Icons.Rounded.Fence,
                    accent = Color(0xFFE6B87A),
                    onClick = { onWatchAd(AdRewardType.FREE_PEN_UPGRADE) },
                    modifier = Modifier
                        .width(142.dp)
                        .testTag("btn_ad_free_pen")
                )
            }
        }

        // Species selector strip when multiple animal species are unlocked
        if (unlockedSpecies.size > 1) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(unlockedSpecies, key = { it.key }) { species ->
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
                            1.dp,
                            if (canAfford) Color(0xFF7FD181) else AcaciaWood.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(species.imageRes),
                                contentDescription = species.titleAr,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = species.buyLabelAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = GameFormat.coins(species.cost),
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                    color = CoinGoldBright
                                )
                            }
                        }
                    }
                }
            }
        }

        // Row 1 of Core Upgrades: Buy Animal | Buy Feed | Hire Worker
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            UpgradeCardButton(
                title = primaryAnimal.buyLabelAr,
                price = GameFormat.coins(primaryAnimal.cost),
                sub = if (primaryAnimal == AnimalType.SHEEP) "أو بإعلان 30ث" else "+${GameFormat.coins(primaryAnimal.coinValue)} / 5ث",
                drawableRes = primaryAnimal.imageRes,
                icon = null,
                canAfford = state.coins >= primaryAnimal.cost && state.currentPenCount < state.penCapacity,
                accentColor = PalmGreenBright,
                onClick = { onBuyAnimal(primaryAnimal) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_buy_animal")
            )
            UpgradeCardButton(
                title = "اشتري علف",
                price = GameFormat.coins(state.feedCost),
                sub = if (state.isFeedActive) GameFormat.timer(state.feedRemainingSec) else "ضعف السرعة 10د",
                drawableRes = null,
                icon = Icons.Rounded.Grass,
                canAfford = state.coins >= state.feedCost,
                accentColor = Color(0xFF4CA64E),
                onClick = onBuyFeed,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_buy_feed")
            )
            UpgradeCardButton(
                title = "وظف عامل",
                price = GameFormat.coins(state.workerHireCost),
                sub = if (state.workerCount > 0) "(${state.workerCount}) • أو بإعلان" else "تلقائي • أو بإعلان",
                drawableRes = null,
                icon = Icons.Rounded.Engineering,
                canAfford = state.coins >= state.workerHireCost,
                accentColor = Color(0xFFC07A28),
                onClick = onHireWorker,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_hire_worker")
            )
        }

        // Row 2 of Core Upgrades: Upgrade Pen | Call Vet
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            WideUpgradeButton(
                title = "طور الزريبة",
                price = GameFormat.coins(state.penUpgradeCost),
                sub = "${state.penCapacity} ← ${state.penCapacity + 4} • أو بإعلان",
                icon = Icons.Rounded.Fence,
                canAfford = state.coins >= state.penUpgradeCost,
                accentColor = EarthBrown,
                alertBadgeCount = 0,
                onClick = onUpgradePen,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_upgrade_pen")
            )
            WideUpgradeButton(
                title = "اطلب دكتور بيطري",
                price = GameFormat.coins(state.vetCost),
                sub = if (state.totalSickCount > 0) "${state.totalSickCount} حيوان عيان!" else "كل المواشي تمام",
                icon = Icons.Rounded.LocalHospital,
                canAfford = state.coins >= state.vetCost && state.totalSickCount > 0,
                accentColor = if (state.totalSickCount > 0) SickRed else PalmGreen,
                alertBadgeCount = state.totalSickCount,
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
private fun AdRewardButton(
    title: String,
    subtitle: String,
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
        border = androidx.compose.foundation.BorderStroke(1.2.dp, accent)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(6.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun UpgradeCardButton(
    title: String,
    price: String,
    sub: String,
    drawableRes: Int?,
    icon: ImageVector?,
    canAfford: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 96.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (canAfford) CreamCard else Color(0xFF3B2819),
        border = androidx.compose.foundation.BorderStroke(
            width = if (canAfford) 2.dp else 1.dp,
            color = if (canAfford) accentColor else AcaciaWood.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (drawableRes != null) {
                Image(
                    painter = painterResource(drawableRes),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(34.dp)
                )
            } else if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (canAfford) accentColor else Color(0xFF5A402A)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = if (canAfford) EarthBrownDeep else Color(0xFFD9C7B2),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                color = if (canAfford) accentColor else Color(0xFFA89078),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (canAfford) CoinGold else Color(0xFF28190D))
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = price,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = if (canAfford) EarthBrownDeep else Color(0xFFBFA890),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun WideUpgradeButton(
    title: String,
    price: String,
    sub: String,
    icon: ImageVector,
    canAfford: Boolean,
    accentColor: Color,
    alertBadgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(16.dp),
            color = if (alertBadgeCount > 0) SickRed else if (canAfford) accentColor else Color(0xFF3B2819),
            border = androidx.compose.foundation.BorderStroke(
                width = if (alertBadgeCount > 0 || canAfford) 2.dp else 1.dp,
                color = if (alertBadgeCount > 0) Color.White else if (canAfford) CoinGoldBright else AcaciaWood.copy(alpha = 0.45f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.24f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(7.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$sub • $price",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = if (alertBadgeCount > 0 || canAfford) CoinGoldBright else Color(0xFFCBB6A0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (alertBadgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(CoinGoldBright)
                    .border(1.5.dp, SickRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = alertBadgeCount.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = SickRed
                )
            }
        }
    }
}
