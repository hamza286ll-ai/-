package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AnimalType
import com.example.data.GameFormat
import com.example.data.GameUiState
import com.example.data.PendingGemPurchase
import com.example.ui.theme.AcaciaWood
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.CreamCard
import com.example.ui.theme.EarthBrown
import com.example.ui.theme.EarthBrownDeep
import com.example.ui.theme.ExportDollarGreen
import com.example.ui.theme.PalmGreen
import com.example.ui.theme.PalmGreenBright
import com.example.ui.theme.SickRed

@Composable
fun LivestockMarketDialog(
    state: GameUiState,
    onSellAnimal: (AnimalType) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("dialog_livestock_market"),
            shape = RoundedCornerShape(24.dp),
            color = CreamCard,
            border = androidx.compose.foundation.BorderStroke(2.dp, AcaciaWood)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = "سوق بيع المواشي",
                        tint = PalmGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "سوق بيع المواشي",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = EarthBrownDeep
                        )
                        Text(
                            text = "بيع الحيوان حي بسعر السوق (70% من سعر الشراء)",
                            style = MaterialTheme.typography.bodySmall,
                            color = EarthBrown
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_market")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = EarthBrownDeep)
                    }
                }

                AnimalType.entries.forEach { species ->
                    val count = state.animals.count { it.cityId == state.activeCity && it.type == species }
                        .takeIf { it > 0 }
                        ?: state.animals.count { it.type == species }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, AcaciaWood.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(species.imageRes),
                                contentDescription = species.titleAr,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFEFF7E8))
                                    .padding(4.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${species.titleAr}  (عندك: $count)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = EarthBrownDeep
                                )
                                Text(
                                    text = "سعر البيع: ${GameFormat.coins(species.sellValue)} قروش",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PalmGreen
                                )
                            }
                            Button(
                                onClick = { onSellAnimal(species) },
                                enabled = count > 0,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PalmGreen,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_sell_animal_${species.key}")
                            ) {
                                Text("بيع 1", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ButcherShopDialog(
    state: GameUiState,
    onHarvestMeat: (AnimalType) -> Unit,
    onSellMeat: (AnimalType, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .testTag("dialog_butcher_shop"),
            shape = RoundedCornerShape(24.dp),
            color = CreamCard,
            border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFA23B2A))
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restaurant,
                        contentDescription = "محل اللحم",
                        tint = SickRed,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "محل اللحم (الجزارة)",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = EarthBrownDeep
                        )
                        Text(
                            text = "كل حيوان بيدي ${GameUiState.MEAT_CUTS_PER_ANIMAL} قطع لحم — القطعة بضعف (×2) ربحه!",
                            style = MaterialTheme.typography.bodySmall,
                            color = EarthBrown
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_butcher")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = EarthBrownDeep)
                    }
                }

                AnimalType.entries.filter { it.isArticulatedRig }.forEach { species ->
                    val liveCount = state.animals.count { it.cityId == state.activeCity && it.type == species }
                        .takeIf { it > 0 }
                        ?: state.animals.count { it.type == species }
                    val meatCount = state.meatCountFor(species)
                    val totalValue = meatCount * species.meatSellValue

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0B4AC))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(species.imageRes),
                                    contentDescription = species.meatNameAr,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFFFF1ED))
                                        .padding(4.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = species.meatNameAr,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = EarthBrownDeep
                                    )
                                    Text(
                                        text = "القطعة: ${GameFormat.coins(species.meatSellValue)} قروش (ضعف ربح ${GameFormat.coins(species.coinValue)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PalmGreen
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFFFE4DF))
                                        .border(1.dp, SickRed.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "$meatCount قطعة",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = SickRed
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onHarvestMeat(species) },
                                    enabled = liveCount > 0,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_harvest_${species.key}")
                                ) {
                                    Text(
                                        text = "خد لحم (+10)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                                Button(
                                    onClick = { onSellMeat(species, false) },
                                    enabled = meatCount > 0,
                                    colors = ButtonDefaults.buttonColors(containerColor = PalmGreenBright),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_sell_meat_one_${species.key}")
                                ) {
                                    Text(
                                        text = "بيع 1",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Button(
                                    onClick = { onSellMeat(species, true) },
                                    enabled = meatCount > 0,
                                    colors = ButtonDefaults.buttonColors(containerColor = SickRed),
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_sell_meat_all_${species.key}")
                                ) {
                                    Text(
                                        text = if (meatCount > 0) "الكل ${GameFormat.coins(totalValue)}" else "بيع الكل",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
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
fun GemPurchaseDialog(
    pending: PendingGemPurchase,
    availableGems: Long,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val shortfall = (pending.totalCost - pending.currentCoins).coerceAtLeast(0L)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dialog_gem_purchase"),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF102B3F),
            border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF56CCF2))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Diamond,
                    contentDescription = "إكمال بالجواهر",
                    tint = Color(0xFF6CE5FF),
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = "كمّل الشراء بالجواهر",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "القروش ناقصة ${GameFormat.coins(shortfall)} لشراء «${pending.titleAr}».\nكل جوهرة بتعادل 1K$ (1000 دولار).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCDEEFF),
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF19425F)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("المطلوب", color = Color(0xFF9ADDF7), fontSize = 11.sp)
                            Text("${pending.gemsNeeded}💎", color = CoinGoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("رصيدك", color = Color(0xFF9ADDF7), fontSize = 11.sp)
                            Text("${GameFormat.coins(availableGems)}💎", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_cancel_gem_purchase")
                    ) {
                        Text("لأ", color = Color.White)
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF28B5E8),
                            contentColor = Color(0xFF071A26)
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_confirm_gem_purchase")
                    ) {
                        Text("كمّل بـ ${pending.gemsNeeded}💎", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun GemWalletDialog(
    state: GameUiState,
    onConvertToCoins: (Long) -> Unit,
    onConvertToUsd: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dialog_gem_wallet"),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF102B3F),
            border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF56CCF2))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Diamond,
                        contentDescription = "محفظة الجواهر",
                        tint = Color(0xFF6CE5FF),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "محفظة الجواهر",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_gem_wallet")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF19425F)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${GameFormat.coins(state.gems)} 💎",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = CoinGoldBright
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "كل حيوان جديد تشتريه يديك +10 جواهر • كل 1💎 = 1K$",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCDEEFF),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Text(
                    text = "تستعمل الجواهر تلقائي لو بتلعب بدون نت والقروش ناقصة، أو تقدر تحولها هسي:",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB5EEFF),
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onConvertToCoins(1L) },
                        enabled = state.gems >= 1L,
                        colors = ButtonDefaults.buttonColors(containerColor = CoinGold, contentColor = EarthBrownDeep),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_gem_to_1k_coins")
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("1💎 → 1K", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { onConvertToCoins(10L) },
                        enabled = state.gems >= 10L,
                        colors = ButtonDefaults.buttonColors(containerColor = CoinGoldBright, contentColor = EarthBrownDeep),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_gem_to_10k_coins")
                    ) {
                        Text("10💎 → 10K", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }

                Button(
                    onClick = { onConvertToUsd(1L) },
                    enabled = state.gems >= 1L,
                    colors = ButtonDefaults.buttonColors(containerColor = ExportDollarGreen, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_gem_to_usd")
                ) {
                    Text("حوّل 1💎 إلى 1K$ دولار تصدير", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
