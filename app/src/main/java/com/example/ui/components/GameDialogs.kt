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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.data.AdBreakState
import com.example.data.CityId
import com.example.data.GameFormat
import com.example.data.GameUiState
import com.example.data.OfflineReport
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitiesBottomSheet(
    state: GameUiState,
    onSelectCity: (CityId) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CreamSurface,
        contentColor = EarthBrownDeep
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "أسواق السودان",
                style = MaterialTheme.typography.headlineMedium,
                color = EarthBrownDeep
            )
            Text(
                text = "اجمع قروش أكتر عشان تفتح مدن جديدة ومواشي أغلى وتصدير بالدولار!",
                style = MaterialTheme.typography.bodyMedium,
                color = EarthBrown
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(CityId.entries, key = { it.key }) { city ->
                    val unlocked = state.isCityUnlocked(city)
                    val isCurrent = state.activeCity == city
                    val progress = if (city.unlockCoins == 0L) 1f else {
                        (state.peakCoins.toFloat() / city.unlockCoins.toFloat()).coerceIn(0f, 1f)
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectCity(city) }
                            .testTag("city_item_${city.key}"),
                        shape = RoundedCornerShape(18.dp),
                        color = when {
                            isCurrent -> Color(0xFFDCEFD9)
                            unlocked -> CreamCard
                            else -> Color(0xFFEEE3D1)
                        },
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (isCurrent) 2.dp else 1.dp,
                            color = when {
                                isCurrent -> PalmGreen
                                unlocked -> AcaciaWood
                                else -> AcaciaWood.copy(alpha = 0.45f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (unlocked) Color(0xFFF5E6C8) else Color(0xFFD8CCB8)),
                                contentAlignment = Alignment.Center
                            ) {
                                val animal = city.specialtyAnimal
                                if (animal != null) {
                                    Image(
                                        painter = painterResource(animal.imageRes),
                                        contentDescription = animal.titleAr,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(48.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.DirectionsBoat,
                                        contentDescription = city.nameAr,
                                        tint = ExportDollarGreen,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = city.nameAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EarthBrownDeep
                                    )
                                    if (isCurrent) {
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "أنت هنا",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PalmGreen,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(Color.White)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = city.taglineAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EarthBrown
                                )
                                if (!unlocked) {
                                    Spacer(Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = PalmGreenBright,
                                        trackColor = Color(0xFFD3C3A8),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = "تفتح عند ${GameFormat.coins(city.unlockCoins)} قروش",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EarthBrown
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                contentDescription = if (unlocked) "مفتوحة" else "مقفولة",
                                tint = if (unlocked) PalmGreen else AcaciaWood,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdBreakDialog(
    adBreak: AdBreakState,
    onCancel: () -> Unit
) {
    val progress = 1f - (adBreak.secondsRemaining.toFloat() / adBreak.totalSeconds.toFloat())
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EarthBrownDeep,
            border = androidx.compose.foundation.BorderStroke(2.dp, CoinGold)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PalmGreen
                ) {
                    Text(
                        text = if (adBreak.stepTotal > 0) {
                            "إعلان ${adBreak.stepIndex} من ${adBreak.stepTotal} • متاح مع الإنترنت"
                        } else {
                            "إعلان تجريبي • متاح مع الإنترنت"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = adBreak.rewardType.titleAr,
                    style = MaterialTheme.typography.headlineMedium,
                    color = CoinGoldBright
                )
                Box(
                    modifier = Modifier.size(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { progress },
                        color = CoinGoldBright,
                        trackColor = Color(0xFF4A311C),
                        strokeWidth = 9.dp,
                        modifier = Modifier.size(110.dp)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${adBreak.secondsRemaining}",
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 34.sp),
                            color = Color.White
                        )
                        Text(
                            text = "ثانية",
                            style = MaterialTheme.typography.labelMedium,
                            color = CoinGold
                        )
                    }
                }
                Text(
                    text = adBreak.rewardType.rewardDescAr,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CreamCard,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "نصيحة سوق: وظّف عامل عشان يجمع ليك القروش وانت قافل اللعبة!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE7CA9B),
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = onCancel,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AcaciaWood),
                    modifier = Modifier.testTag("btn_cancel_ad")
                ) {
                    Text("إلغاء الإعلان", color = Color(0xFFE7CA9B))
                }
            }
        }
    }
}

@Composable
fun OfflineEarningsDialog(
    report: OfflineReport,
    onClaim: () -> Unit
) {
    Dialog(onDismissRequest = onClaim) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CreamCard,
            border = androidx.compose.foundation.BorderStroke(2.dp, PalmGreen)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(PalmGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Engineering,
                        contentDescription = "العامل",
                        tint = CoinGoldBright,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Text(
                    text = "رجعت بالسلامة يا زول!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EarthBrownDeep
                )
                Text(
                    text = "العامل بتاعك (${report.workerCount}) اشتغل ${report.awayMinutes} دقيقة وانت قافل اللعبة وجمع ليك:",
                    style = MaterialTheme.typography.bodyLarge,
                    color = EarthBrown,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "+${GameFormat.coins(report.coinsEarned)} قروش",
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = PalmGreen
                )
                Button(
                    onClick = onClaim,
                    colors = ButtonDefaults.buttonColors(containerColor = PalmGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_claim_offline")
                ) {
                    Text("يا سلام — تمام!", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun NewCityUnlockedDialog(
    city: CityId,
    onGoNow: () -> Unit
) {
    Dialog(onDismissRequest = onGoNow) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CreamCard,
            border = androidx.compose.foundation.BorderStroke(2.dp, CoinGold)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Stars,
                    contentDescription = "مدينة جديدة",
                    tint = CoinGold,
                    modifier = Modifier.size(56.dp)
                )
                Text(
                    text = "مبروك! فتحت ${city.nameAr}!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PalmGreen
                )
                Text(
                    text = city.taglineAr,
                    style = MaterialTheme.typography.bodyLarge,
                    color = EarthBrown,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onGoNow,
                    colors = ButtonDefaults.buttonColors(containerColor = PalmGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_open_new_city")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("شوف المدن", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun AdOfferDialog(
    rewardType: com.example.data.AdRewardType,
    onWatchAd: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CreamCard,
            border = androidx.compose.foundation.BorderStroke(2.dp, CoinGold)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(PalmGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = rewardType.titleAr,
                        tint = CoinGoldBright,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Text(
                    text = "قروشك ما كفاية هسي!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EarthBrownDeep,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "عاوز تحضر إعلان 30 ثانية وتاخد ${rewardType.titleAr}؟",
                    style = MaterialTheme.typography.bodyLarge,
                    color = EarthBrown,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("بعدين")
                    }
                    Button(
                        onClick = onWatchAd,
                        colors = ButtonDefaults.buttonColors(containerColor = PalmGreen),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("btn_confirm_ad_offer")
                    ) {
                        Text("احضر إعلان 30ث")
                    }
                }
            }
        }
    }
}

@Composable
fun PortSudanExportDialog(
    state: GameUiState,
    onSendShipment: () -> Unit,
    onDismiss: () -> Unit
) {
    val cost = 25_000L
    val expectedUsd = 150L + state.totalAnimalCount * 20L
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CreamCard,
            border = androidx.compose.foundation.BorderStroke(2.dp, ExportDollarGreen)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(ExportDollarGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsBoat,
                        contentDescription = "ميناء بورتسودان",
                        tint = CoinGoldBright,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Text(
                    text = "تصدير ميناء بورتسودان",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EarthBrownDeep
                )
                Text(
                    text = "إجمالي الدولار: ${GameFormat.coins(state.usdExport)}$\nالشحنات الصادرة: ${state.exportShipments}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = EarthBrown,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "تجهيز باخرة بـ ${GameFormat.coins(cost)} قروش ← تربح +$expectedUsd$!",
                    style = MaterialTheme.typography.titleMedium,
                    color = ExportDollarGreen,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("قفل")
                    }
                    Button(
                        onClick = onSendShipment,
                        enabled = state.coins >= cost,
                        colors = ButtonDefaults.buttonColors(containerColor = ExportDollarGreen),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("btn_confirm_export")
                    ) {
                        Text("صدّر هسي")
                    }
                }
            }
        }
    }
}
