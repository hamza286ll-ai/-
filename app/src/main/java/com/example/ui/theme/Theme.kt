package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SudaneseColorScheme = lightColorScheme(
    primary = PalmGreen,
    onPrimary = Color.White,
    primaryContainer = PalmGreenContainer,
    onPrimaryContainer = OnPalmGreenContainer,
    secondary = EarthBrown,
    onSecondary = CreamCard,
    secondaryContainer = SandGroundLight,
    onSecondaryContainer = EarthBrownDeep,
    tertiary = CoinGold,
    onTertiary = EarthBrownDeep,
    tertiaryContainer = Color(0xFFFFF0C2),
    onTertiaryContainer = EarthBrownDark,
    background = CreamSurface,
    onBackground = EarthBrownDeep,
    surface = CreamCard,
    onSurface = EarthBrownDeep,
    surfaceVariant = SandGroundLight,
    onSurfaceVariant = EarthBrown,
    error = SickRed,
    onError = Color.White,
    errorContainer = SickRedLight,
    onErrorContainer = Color(0xFF7A1414),
    outline = AcaciaWood
)

private val GameShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SouqAlMawashiTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = SudaneseColorScheme,
            typography = AppTypography,
            shapes = GameShapes,
            content = content
        )
    }
}
