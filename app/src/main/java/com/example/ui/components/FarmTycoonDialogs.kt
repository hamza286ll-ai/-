package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Fence
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AdRewardType
import com.example.data.AnimalType
import com.example.data.BuildingId
import com.example.data.FarmStage
import com.example.data.GameFormat
import com.example.data.GameUiState
import com.example.data.QuestId
import com.example.data.ShopTab
import com.example.ui.theme.AcaciaWood
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.EarthBrown
import com.example.ui.theme.EarthBrownDeep
import com.example.ui.theme.ExportDollarGreen
import com.example.ui.theme.PalmGreen
import com.example.ui.theme.PalmGreenBright
import com.example.ui.theme.PalmGreenDark
import com.example.ui.theme.PetrolBlue
import com.example.ui.theme.PetrolBlueDark
import com.example.ui.theme.PetrolBlueSoft
import com.example.ui.theme.SickRed

@Composable
fun AnimalFarmShopSheet(
    state: GameUiState,
    onSelectTab: (ShopTab) -> Unit,
    onBuyAnimal: (AnimalType) -> Unit,
    onBreedAnimal: (AnimalType) -> Unit,
    onUpgradeBuilding: (BuildingId) -> Unit,
    onUpgradeSpeed: () -> Unit,
    onUpgradeQuality: () -> Unit,
    onUpgradeEquipment: () -> Unit,
    onUpgradeWheat: () -> Unit,
    onUpgradeCorn: () -> Unit,
    onUpgradePen: () -> Unit,
    onHireWorker: () -> Unit,
    onBuyFeed: () -> Unit,
    onCallVet: () -> Unit,
    onOpenMarket: () -> Unit,
    onOpenButcher: () -> Unit,
    onWatchAd: (AdRewardType) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 22.dp)
                .testTag("dialog_farm_shop"),
            shape = RoundedCornerShape(26.dp),
            color = CreamSurface,
            border = androidx.compose.foundation.BorderStroke(2.dp, PalmGreenDark)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(PalmGreenDark, PetrolBlueDark)))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Storefront, contentDescription = null, tint = CoinGoldBright, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "متجر وتطوير المزرعة",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 17.sp),
                            color = Color.White
                        )
                        Text(
                            text = "الرصيد: ${GameFormat.coins(state.coins)} • السعة: ${state.currentPenCount}/${state.penCapacity}",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = CoinGoldBright
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("btn_close_shop")) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }

                // Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFEDE4D2))
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShopTab.entries.forEach { tab ->
                        val active = state.activeShopTab == tab
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectTab(tab) }
                                .testTag("shop_tab_${tab.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) PalmGreen else CreamCard,
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, if (active) CoinGoldBright else AcaciaWood.copy(alpha = 0.35f))
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
                                Text(
                                    text = tab.titleAr,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 12.sp),
                                    color = if (active) Color.White else EarthBrownDeep,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Tab Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 430.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (state.activeShopTab) {
                        ShopTab.ANIMALS -> AnimalsTabContent(state, onBuyAnimal, onBreedAnimal)
                        ShopTab.BUILDINGS -> BuildingsTabContent(state, onUpgradeBuilding)
                        ShopTab.UPGRADES -> UpgradesTabContent(
                            state = state,
                            onUpgradeSpeed = onUpgradeSpeed,
                            onUpgradeQuality = onUpgradeQuality,
                            onUpgradeEquipment = onUpgradeEquipment,
                            onUpgradeWheat = onUpgradeWheat,
                            onUpgradeCorn = onUpgradeCorn,
                            onUpgradePen = onUpgradePen,
                            onHireWorker = onHireWorker,
                            onBuyFeed = onBuyFeed,
                            onCallVet = onCallVet,
                            onOpenMarket = onOpenMarket,
                            onOpenButcher = onOpenButcher,
                            onWatchAd = onWatchAd
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimalsTabContent(
    state: GameUiState,
    onBuyAnimal: (AnimalType) -> Unit,
    onBreedAnimal: (AnimalType) -> Unit
) {
    AnimalType.entries.forEach { species ->
        val owned = state.animals.count { it.cityId == state.activeCity && it.type == species }
        val locked = state.farmStage.level < species.unlockStageLevel
        val canAfford = state.coins >= species.cost && state.currentPenCount < state.penCapacity && !locked
        val canBreed = owned >= 2 && state.currentPenCount < state.penCapacity && !locked
        val breedFee = (species.cost / 4L).coerceAtLeast(500L)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = if (locked) Color(0xFFEDE8DC) else CreamCard,
            border = androidx.compose.foundation.BorderStroke(1.2.dp, if (canAfford) PalmGreenBright else AcaciaWood.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (locked) Color(0xFFDCD6C9) else Color(0xFFE7F5E8)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(species.imageRes),
                        contentDescription = species.titleAr,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(50.dp)
                    )
                    if (locked) {
                        Icon(Icons.Rounded.Lock, contentDescription = "مقفل", tint = EarthBrownDeep, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${species.titleAr}  (عندك: $owned)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 14.sp),
                        color = EarthBrownDeep
                    )
                    Text(
                        text = if (locked) "بتفتح في المرحلة ${species.unlockStageLevel}"
                        else "تنتج ${species.productType.titleAr} • +${GameFormat.coins(species.coinValue)} • +10💎",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = if (locked) EarthBrown else PetrolBlue
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.End) {
                    Button(
                        onClick = { onBuyAnimal(species) },
                        enabled = !locked,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canAfford) PalmGreen else EarthBrown,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("shop_buy_${species.key}")
                    ) {
                        Text(GameFormat.coins(species.cost), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    if (canBreed) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onBreedAnimal(species) }
                                .testTag("shop_breed_${species.key}"),
                            color = PetrolBlueSoft,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PetrolBlue)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Favorite, contentDescription = "تكاثر", tint = SickRed, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("تكاثر ${GameFormat.coins(breedFee)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PetrolBlueDark)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuildingsTabContent(
    state: GameUiState,
    onUpgradeBuilding: (BuildingId) -> Unit
) {
    BuildingId.entries.forEach { b ->
        val lvl = state.buildingLevel(b)
        val isMax = lvl >= b.maxLevel
        val locked = state.farmStage.level < b.unlockStageLevel
        val cost = b.upgradeCost(lvl)
        val canAfford = state.coins >= cost && !isMax && !locked

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = if (locked) Color(0xFFEDE8DC) else CreamCard,
            border = androidx.compose.foundation.BorderStroke(1.2.dp, if (canAfford) PetrolBlue else AcaciaWood.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (lvl > 0) PetrolBlueSoft else Color(0xFFEAE3D5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.Fence,
                        contentDescription = b.titleAr,
                        tint = if (locked) EarthBrown else PetrolBlue,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = b.titleAr,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp),
                            color = EarthBrownDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Lv.$lvl/${b.maxLevel}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                            color = PalmGreen
                        )
                    }
                    Text(
                        text = if (locked) "بتفتح في المرحلة ${b.unlockStageLevel}" else b.descAr,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = EarthBrown
                    )
                    // Visual level bar
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(b.maxLevel) { idx ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (idx < lvl) CoinGold else Color(0xFFDDD5C4))
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onUpgradeBuilding(b) },
                    enabled = !locked && !isMax,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isMax) PalmGreen else if (canAfford) PetrolBlue else EarthBrown,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_build_${b.key}")
                ) {
                    Text(
                        text = if (isMax) "كامل" else GameFormat.coins(cost),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun UpgradesTabContent(
    state: GameUiState,
    onUpgradeSpeed: () -> Unit,
    onUpgradeQuality: () -> Unit,
    onUpgradeEquipment: () -> Unit,
    onUpgradeWheat: () -> Unit,
    onUpgradeCorn: () -> Unit,
    onUpgradePen: () -> Unit,
    onHireWorker: () -> Unit,
    onBuyFeed: () -> Unit,
    onCallVet: () -> Unit,
    onOpenMarket: () -> Unit,
    onOpenButcher: () -> Unit,
    onWatchAd: (AdRewardType) -> Unit
) {
    UpgradeRowCard("سرعة الإنتاج (Lv.${state.speedLevel})", "يقلل زمن إنتاج المنتجات والأرباح", state.speedUpgradeCost, Icons.Rounded.Speed, PalmGreen, state.coins >= state.speedUpgradeCost, "btn_up_speed", onUpgradeSpeed)
    if (state.wheatCanUpgrade) {
        UpgradeRowCard("تطوير حقل القمح (${state.wheatSquareCount}□ → ${state.wheatSquareCount + 1}□)", "حوض قمح كبير جديد — يتباع بـ 1K في سوق المحاصيل!", state.wheatUpgradeCost, Icons.Rounded.Grass, Color(0xFFD97706), state.coins >= state.wheatUpgradeCost, "btn_up_wheat", onUpgradeWheat)
    }
    if (state.cornCanUpgrade) {
        UpgradeRowCard("تطوير حقل الذرة (${state.cornSquareCount}□ → ${state.cornSquareCount + 1}□)", "حوض ذرة كبير جديد — يتباع بـ 1.5K في سوق المحاصيل!", state.cornUpgradeCost, Icons.Rounded.Agriculture, Color(0xFF2E7D32), state.coins >= state.cornUpgradeCost, "btn_up_corn", onUpgradeCorn)
    }
    UpgradeRowCard("جودة المنتجات (Lv.${state.qualityLevel})", "يرفع قيمة كل الحليب والبيض والصوف +20%", state.qualityUpgradeCost, Icons.Rounded.Star, CoinGoldDarkCompat, state.coins >= state.qualityUpgradeCost, "btn_up_quality", onUpgradeQuality)
    UpgradeRowCard("المعدات الزراعية (Lv.${state.equipmentLevel})", "يسرّع المزرعة ويرفع سعر الفراء", state.equipmentUpgradeCost, Icons.Rounded.Build, PetrolBlue, state.coins >= state.equipmentUpgradeCost, "btn_up_equipment", onUpgradeEquipment)
    UpgradeRowCard("توسيع المزرعة (${state.farmSquares}□)", "+1 مربع و +4 أماكن حيوانات جديدة", state.penUpgradeCost, Icons.Rounded.Fence, EarthBrown, state.coins >= state.penUpgradeCost, "btn_upgrade_pen", onUpgradePen)
    UpgradeRowCard("توظيف عامل (${state.workerCount})", "يجمع القروش تلقائياً حتى لو قفلت", state.workerHireCost, Icons.Rounded.Engineering, PetrolBlue, state.coins >= state.workerHireCost, "btn_hire_worker", onHireWorker)
    UpgradeRowCard("علف ممتاز ×2 سرعة", "مفعول فوري لمدة 10+ دقايق", state.feedCost, Icons.Rounded.Grass, PalmGreenBright, state.coins >= state.feedCost, "btn_buy_feed", onBuyFeed)
    if (state.totalSickCount > 0) {
        UpgradeRowCard("دكتور بيطري (${state.totalSickCount} عيان)", "علاج فوري لرجوع الإنتاج", state.vetCost, Icons.Rounded.LocalHospital, SickRed, state.coins >= state.vetCost, "btn_call_vet", onCallVet)
    }

    // Shortcuts to Livestock Market & Butcher Shop
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onOpenMarket,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("shop_open_market")
        ) {
            Icon(Icons.Rounded.Storefront, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("سوق البيع", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onOpenButcher,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("shop_open_butcher")
        ) {
            Icon(Icons.Rounded.Restaurant, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("محل اللحم", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
        }
    }

    // Online-only rewarded ads
    if (state.isOnline) {
        Text(
            text = "مكافآت إعلانية مجانية",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = EarthBrownDeep,
            modifier = Modifier.padding(top = 4.dp)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AdActionTile("20K (${state.coinAdProgress}/3)", onClick = { onWatchAd(AdRewardType.COINS_BUNDLE_3_ADS) }, modifier = Modifier.weight(1f))
            AdActionTile("ضاعف ×2", onClick = { onWatchAd(AdRewardType.DOUBLE_COINS) }, modifier = Modifier.weight(1f))
            AdActionTile("عامل مجاني", onClick = { onWatchAd(AdRewardType.FREE_WORKER) }, modifier = Modifier.weight(1f))
        }
    }
}

private val CoinGoldDarkCompat = Color(0xFFB87900)

@Composable
private fun UpgradeRowCard(
    title: String,
    subtitle: String,
    cost: Long,
    icon: ImageVector,
    accent: Color,
    canAfford: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CreamCard,
        border = androidx.compose.foundation.BorderStroke(1.2.dp, if (canAfford) accent else AcaciaWood.copy(alpha = 0.35f))
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold), color = EarthBrownDeep)
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp), color = EarthBrown)
            }
            Spacer(Modifier.width(6.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = if (canAfford) accent else EarthBrown, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag(tag)
            ) {
                Text(GameFormat.coins(cost), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun AdActionTile(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
        color = Color(0xFF3E2813),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CoinGold)
    ) {
        Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(Icons.Rounded.PlayCircle, null, tint = CoinGoldBright, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(3.dp))
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
        }
    }
}

@Composable
fun QuestsDialog(
    state: GameUiState,
    onClaimQuest: (QuestId) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 22.dp)
                .testTag("dialog_quests"),
            shape = RoundedCornerShape(26.dp),
            color = CreamSurface,
            border = androidx.compose.foundation.BorderStroke(2.dp, PetrolBlue)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(PetrolBlueDark, PalmGreenDark)))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.EmojiEvents, null, tint = CoinGoldBright, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("المهام والإنجازات اليومية", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 17.sp), color = Color.White)
                        Text("أنجز المهام واكسب قروش وخبرة وجواهر!", style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp), color = Color(0xFFCDEEFF))
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("btn_close_quests")) {
                        Icon(Icons.Rounded.Close, "إغلاق", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuestId.entries.forEach { quest ->
                        val progress = (state.questProgress[quest] ?: 0).coerceAtMost(quest.target)
                        val claimed = quest in state.claimedQuests
                        val ready = !claimed && progress >= quest.target
                        val frac = (progress.toFloat() / quest.target.toFloat()).coerceIn(0f, 1f)

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (claimed) Color(0xFFE9F2EA) else CreamCard,
                            border = androidx.compose.foundation.BorderStroke(
                                if (ready) 1.8.dp else 1.dp,
                                if (ready) CoinGold else AcaciaWood.copy(alpha = 0.35f)
                            )
                        ) {
                            Row(modifier = Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(quest.titleAr, style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold), color = EarthBrownDeep)
                                    Text(
                                        text = "المكافأة: +${GameFormat.coins(quest.rewardCoins)} • +${quest.rewardXp} XP • +${quest.rewardGems}💎",
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp),
                                        color = PetrolBlue
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Box(
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)).background(Color(0xFFDED6C6))
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxHeight().fillMaxWidth(frac).clip(RoundedCornerShape(50)).background(
                                                if (ready || claimed) PalmGreenBright else PetrolBlue
                                            )
                                        )
                                    }
                                    Text("$progress / ${quest.target}", fontSize = 10.sp, color = EarthBrown)
                                }
                                Spacer(Modifier.width(8.dp))
                                if (claimed) {
                                    Icon(Icons.Rounded.CheckCircle, "مكتملة", tint = PalmGreen, modifier = Modifier.size(30.dp))
                                } else {
                                    Button(
                                        onClick = { onClaimQuest(quest) },
                                        enabled = ready,
                                        colors = ButtonDefaults.buttonColors(containerColor = if (ready) CoinGold else Color(0xFFCBBFA8), contentColor = EarthBrownDeep),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_claim_${quest.key}")
                                    ) {
                                        Text(if (ready) "استلم!" else "جاري", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsPauseDialog(
    state: GameUiState,
    onResume: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleCameraZoom: () -> Unit,
    onOpenCities: () -> Unit,
    onOpenGems: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenPrivacy: () -> Unit
) {
    Dialog(
        onDismissRequest = onResume,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .testTag("dialog_settings_pause"),
            shape = RoundedCornerShape(26.dp),
            color = CreamSurface,
            border = androidx.compose.foundation.BorderStroke(2.dp, PalmGreenDark)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Pause, null, tint = PalmGreen, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("إيقاف مؤقت وإعدادات", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = EarthBrownDeep, modifier = Modifier.weight(1f))
                    IconButton(onClick = onResume, modifier = Modifier.testTag("btn_close_settings")) {
                        Icon(Icons.Rounded.Close, "إغلاق", tint = EarthBrownDeep)
                    }
                }

                // Toggles
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onToggleSound,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_toggle_sound")
                    ) {
                        Icon(if (state.isSoundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (state.isSoundEnabled) "الأصوات: شغالة" else "الأصوات: صامت", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onToggleCameraZoom,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_toggle_zoom")
                    ) {
                        Icon(if (state.cameraZoomed) Icons.Rounded.ZoomOut else Icons.Rounded.ZoomIn, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (state.cameraZoomed) "كاميرا: قريبة" else "كاميرا: واسعة", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Shortcuts
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onResume(); onOpenCities() },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("المدن", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onResume(); onOpenGems() },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Diamond, null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("الجواهر", fontWeight = FontWeight.Bold)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onResume(); onOpenExport() },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.DirectionsBoat, null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("التصدير", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onResume(); onOpenPrivacy() },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.PrivacyTip, null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("الخصوصية", fontWeight = FontWeight.Bold)
                    }
                }

                // 5 Progression Stages Roadmap
                Text("مراحل تقدم المزرعة (5 مراحل)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = EarthBrownDeep)
                FarmStage.entries.forEach { st ->
                    val reached = state.farmStage.level >= st.level
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (reached) Color(0xFFE3F5E4) else Color(0xFFEDE8DC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (reached) PalmGreen else AcaciaWood.copy(alpha = 0.25f))
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (reached) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (reached) PalmGreen else EarthBrown,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${st.level}. ${st.titleAr}", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = EarthBrownDeep)
                                Text(st.subtitleAr, fontSize = 10.5.sp, color = EarthBrown)
                            }
                        }
                    }
                }

                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = PalmGreen, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_resume_game")
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("استمرار اللعب", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
            }
        }
    }
}
