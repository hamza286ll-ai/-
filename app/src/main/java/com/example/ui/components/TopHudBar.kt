package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CityId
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
import com.example.ui.theme.ExportDollarGreen
import com.example.ui.theme.PalmGreen
import com.example.ui.theme.PalmGreenBright
import com.example.ui.theme.SickRed

@Composable
fun TopHudBar(
    state: GameUiState,
    onCityClick: () -> Unit,
    onExportClick: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EarthBrownDeep, EarthBrownDark)
                )
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Primary HUD Row: Coins | Livestock Count | City
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Coins pill
            Surface(
                modifier = Modifier
                    .weight(1.25f)
                    .heightIn(min = 48.dp)
                    .testTag("hud_coins"),
                shape = RoundedCornerShape(14.dp),
                color = if (state.isDoubleCoinsActive) Color(0xFF4A3300) else Color(0xFF231308),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (state.isDoubleCoinsActive) 2.dp else 1.dp,
                    color = if (state.isDoubleCoinsActive) CoinGoldBright else CoinGoldDark
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(CoinGoldBright, CoinGold, CoinGoldDark)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = "القروش",
                            tint = EarthBrownDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Column {
                        Text(
                            text = if (state.isDoubleCoinsActive) "القروش ×2" else "القروش",
                            style = MaterialTheme.typography.labelMedium,
                            color = CoinGoldBright,
                            maxLines = 1
                        )
                        Text(
                            text = GameFormat.coins(state.coins),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Livestock count pill
            Surface(
                modifier = Modifier
                    .weight(0.85f)
                    .heightIn(min = 50.dp)
                    .testTag("hud_livestock_count"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF231308),
                border = androidx.compose.foundation.BorderStroke(1.dp, AcaciaWood)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pets,
                        contentDescription = "عدد المواشي",
                        tint = CoinGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Column {
                        Text(
                            text = "المواشي",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE7CA9B),
                            maxLines = 1
                        )
                        Text(
                            text = "${state.currentPenCount}/${state.penCapacity}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }

            // Active City Selector Button
            Surface(
                modifier = Modifier
                    .weight(1.0f)
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onCityClick)
                    .testTag("hud_city_button"),
                shape = RoundedCornerShape(16.dp),
                color = PalmGreen,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF6CC070))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = "المدينة",
                        tint = CoinGoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "المدينة",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFCDEFD0),
                            maxLines = 1
                        )
                        Text(
                            text = state.activeCity.nameAr,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "فتح المدن",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Sound toggle (animal & bird sounds only, no music)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (state.isSoundEnabled) Color(0xFF284F2D) else Color(0xFF332012),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (state.isSoundEnabled) Color(0xFF7FD181) else AcaciaWood.copy(alpha = 0.55f)
                )
            ) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("btn_toggle_sound")
                ) {
                    Icon(
                        imageVector = if (state.isSoundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = if (state.isSoundEnabled) "كتم الأصوات" else "تشغيل الأصوات",
                        tint = if (state.isSoundEnabled) CoinGoldBright else Color(0xFFCBB6A0),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Secondary live status chips row
        val hasStatusChip = state.isFeedActive ||
            state.isDoubleCoinsActive ||
            state.workerCount > 0 ||
            state.sickCountInCity > 0 ||
            state.usdExport > 0L ||
            state.isCityUnlocked(CityId.PORT_SUDAN)

        if (hasStatusChip) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.isFeedActive) {
                    item {
                        StatusBadgeChip(
                            icon = Icons.Rounded.Grass,
                            label = "علف ×2 سرعة  ${GameFormat.timer(state.feedRemainingSec)}",
                            bg = PalmGreenBright,
                            fg = Color.White
                        )
                    }
                }
                if (state.isDoubleCoinsActive) {
                    item {
                        StatusBadgeChip(
                            icon = Icons.Rounded.AutoAwesome,
                            label = "قروش ×2  ${GameFormat.timer(state.doubleCoinsRemainingSec)}",
                            bg = CoinGoldDark,
                            fg = Color.White
                        )
                    }
                }
                if (state.workerCount > 0) {
                    item {
                        StatusBadgeChip(
                            icon = Icons.Rounded.Engineering,
                            label = "عامل (${state.workerCount}) تلقائي",
                            bg = EarthBrown,
                            fg = CreamCard
                        )
                    }
                }
                if (state.sickCountInCity > 0) {
                    item {
                        StatusBadgeChip(
                            icon = Icons.Rounded.Warning,
                            label = "${state.sickCountInCity} عيان",
                            bg = SickRed,
                            fg = Color.White
                        )
                    }
                }
                if (state.usdExport > 0L || state.isCityUnlocked(CityId.PORT_SUDAN)) {
                    item {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onExportClick)
                                .testTag("hud_usd_chip"),
                            color = ExportDollarGreen,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AttachMoney,
                                    contentDescription = "دولار التصدير",
                                    tint = CoinGoldBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${GameFormat.coins(state.usdExport)}$ تصدير",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadgeChip(
    icon: ImageVector,
    label: String,
    bg: Color,
    fg: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1
        )
    }
}
