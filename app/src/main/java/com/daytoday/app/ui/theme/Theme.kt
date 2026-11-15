package com.daytoday.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object DayTodayColors {
    val ObsidianBg = Color(0xFF0A0B10)
    val CryptSurface = Color(0xFF131520)
    val StonePanel = Color(0xFF1A1E2E)
    val StonePanelAlt = Color(0xFF22283C)
    val GoldTrim = Color(0xFFCFA85E)
    val GoldDim = Color(0xFF7D6538)
    val SlateBorder = Color(0xFF343B54)

    // SotN Blueprint palette
    val BlueprintBg = Color(0xFF091432)
    val BlueprintGrid = Color(0xFF1D3B82)
    val BlueprintRoom = Color(0xFF2857B8)
    val BlueprintHighlight = Color(0xFF5CE1E6)

    // Modality & Biome accents
    val IceAccent = Color(0xFF6CC0E5)
    val FireAccent = Color(0xFFE07346)
    val CenteredAccent = Color(0xFF54B37B)

    // Behavior Categories
    val SelfCareAccent = Color(0xFF59B886)
    val ExecutionAccent = Color(0xFF5C9AE6)
    val PlayAccent = Color(0xFFC78BF0)
    val ViceAccent = Color(0xFFC94B5C)

    val BoneText = Color(0xFFECE6D8)
    val MutedSlate = Color(0xFF8C94AB)
    val WarmAmber = Color(0xFFF3B552)
}

private val DarkColorScheme = darkColorScheme(
    primary = DayTodayColors.GoldTrim,
    onPrimary = DayTodayColors.ObsidianBg,
    secondary = DayTodayColors.BlueprintHighlight,
    onSecondary = DayTodayColors.ObsidianBg,
    tertiary = DayTodayColors.CenteredAccent,
    background = DayTodayColors.ObsidianBg,
    onBackground = DayTodayColors.BoneText,
    surface = DayTodayColors.CryptSurface,
    onSurface = DayTodayColors.BoneText,
    surfaceVariant = DayTodayColors.StonePanel,
    onSurfaceVariant = DayTodayColors.MutedSlate,
    outline = DayTodayColors.SlateBorder,
    error = DayTodayColors.ViceAccent
)

private val DayTodayTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = 0.6.sp,
        color = DayTodayColors.BoneText
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        letterSpacing = 0.4.sp,
        color = DayTodayColors.BoneText
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = DayTodayColors.BoneText
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.8.sp,
        color = DayTodayColors.GoldTrim
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 0.5.sp,
        color = DayTodayColors.MutedSlate
    )
)

@Composable
fun DayTodayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = DayTodayTypography,
        content = content
    )
}
