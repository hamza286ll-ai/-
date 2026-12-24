package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Settings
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
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.CreamCard
import com.example.ui.theme.EarthBrown
import com.example.ui.theme.EarthBrownDeep
import com.example.ui.theme.ExportDollarGreen
import com.example.ui.theme.PalmGreenBright
import com.example.ui.theme.PalmGreenDark
import com.example.ui.theme.PetrolBlue
import com.example.ui.theme.PetrolBlueDark
import com.example.ui.theme.SickRed

@Composable
fun TopHudBar(
    state: GameUiState,
    onGemsClick: () -> Unit,
    onQuestsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val claimableQuests = state.claimableQuestsCount

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PalmGreenDark, Color(0xFF1A4F24))
                )
            )
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        val isWideLandscape = maxWidth >= 560.dp
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (isWideLandscape) 0.dp else 5.dp)
        ) {
            // Row 1: Coins | Gems | Level + XP Bar | (Stage + Status on Landscape) | Quests | Pause/Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
            // Coins Pill
            Surface(
                modifier = Modifier
                    .weight(1.05f)
                    .heightIn(min = 48.dp)
                    .testTag("hud_coins"),
                shape = RoundedCornerShape(15.dp),
                color = if (state.isDoubleCoinsActive) Color(0xFF4A3300) else Color(0xFF23160A),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (state.isDoubleCoinsActive) 2.dp else 1.3.dp,
                    color = if (state.isDoubleCoinsActive) CoinGoldBright else CoinGoldDark
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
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
                            contentDescription = "رصيد الأموال",
                            tint = EarthBrownDeep,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(Modifier.width(5.dp))
                    Column {
                        Text(
                            text = if (state.isDoubleCoinsActive) "×2" else "الأموال",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.5.sp),
                            color = CoinGoldBright,
                            maxLines = 1
                        )
                        Text(
                            text = GameFormat.coins(state.coins),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Gems Pill
            Surface(
                modifier = Modifier
                    .weight(0.70f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .clickable(onClick = onGemsClick)
                    .testTag("hud_gems"),
                shape = RoundedCornerShape(15.dp),
                color = PetrolBlueDark,
                border = androidx.compose.foundation.BorderStroke(1.3.dp, Color(0xFF56CCF2))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Diamond,
                        contentDescription = "الجواهر",
                        tint = Color(0xFF6CE5FF),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = GameFormat.coins(state.gems),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }

            // Level + XP Bar Pill
            Surface(
                modifier = Modifier
                    .weight(1.18f)
                    .heightIn(min = 48.dp)
                    .testTag("hud_level_xp"),
                shape = RoundedCornerShape(15.dp),
                color = PetrolBlueDark,
                border = androidx.compose.foundation.BorderStroke(1.3.dp, PetrolBlue.copy(alpha = 0.9f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "المستوى ${state.playerLevel}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = CoinGoldBright,
                            maxLines = 1
                        )
                        Text(
                            text = "${state.xp}/${state.xpForNextLevel}",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp),
                            color = Color(0xFFCDEEFF),
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF0A2A36))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(state.xpProgress.coerceAtLeast(0.05f))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(CoinGold, CoinGoldBright, Color(0xFF7BF1A8))
                                    )
                                )
                        )
                    }
                }
            }

            if (isWideLandscape) {
                StatusBadgeChip(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "م${state.farmStage.level}: ${state.farmStage.titleAr}",
                    bg = PetrolBlue,
                    fg = Color.White
                )
                if (state.isFeedActive) {
                    StatusBadgeChip(
                        icon = Icons.Rounded.Grass,
                        label = "علف ${GameFormat.timer(state.feedRemainingSec)}",
                        bg = PalmGreenBright,
                        fg = Color.White
                    )
                }
                if (state.sickCountInCity > 0) {
                    StatusBadgeChip(
                        icon = Icons.Rounded.Warning,
                        label = "${state.sickCountInCity} عيان",
                        bg = SickRed,
                        fg = Color.White
                    )
                }
                if (state.usdExport > 0L || state.isCityUnlocked(CityId.PORT_SUDAN)) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onExportClick)
                            .testTag("hud_usd_chip"),
                        color = ExportDollarGreen,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${GameFormat.coins(state.usdExport)}$",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Quests button with live claimable badge
            Box {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (claimableQuests > 0) Color(0xFF5D3A00) else PetrolBlue,
                    border = androidx.compose.foundation.BorderStroke(
                        1.4.dp,
                        if (claimableQuests > 0) CoinGoldBright else Color(0xFF73CAE3)
                    )
                ) {
                    IconButton(
                        onClick = onQuestsClick,
                        modifier = Modifier.testTag("btn_open_quests")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "المهام والإنجازات",
                            tint = CoinGoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                if (claimableQuests > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 3.dp, y = (-3).dp)
                            .size(19.dp)
                            .clip(CircleShape)
                            .background(SickRed)
                            .border(1.2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = claimableQuests.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = Color.White
                        )
                    }
                }
            }

            // Settings & Pause button
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF284F2D),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF81C784))
            ) {
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("btn_open_settings")
                ) {
                    Icon(
                        imageVector = if (state.isPaused) Icons.Rounded.Pause else Icons.Rounded.Settings,
                        contentDescription = "الإعدادات والإيقاف المؤقت",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        if (!isWideLandscape) {
        // Row 2: Live stage & compact status chips (portrait only)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                StatusBadgeChip(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "مرحلة ${state.farmStage.level}: ${state.farmStage.titleAr}",
                    bg = PetrolBlue,
                    fg = Color.White
                )
            }
            if (state.isFeedActive) {
                item {
                    StatusBadgeChip(
                        icon = Icons.Rounded.Grass,
                        label = "علف ×2  ${GameFormat.timer(state.feedRemainingSec)}",
                        bg = PalmGreenBright,
                        fg = Color.White
                    )
                }
            }
            if (state.workerCount > 0) {
                item {
                    StatusBadgeChip(
                        icon = Icons.Rounded.Engineering,
                        label = "عمال: ${state.workerCount}",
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
                        Text(
                            text = "${GameFormat.coins(state.usdExport)}$ تصدير",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
            .padding(horizontal = 9.dp, vertical = 3.5.dp),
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
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
            color = fg,
            maxLines = 1
        )
    }
}
