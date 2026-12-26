package com.shivansh.settings.core.designsystem

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shivansh.settings.core.model.ThemeModeOption

object SettingsSpacing {
    val ScreenHorizontal = 16.dp
    val GroupGap = 20.dp
    val RowHorizontal = 16.dp
    val RowVertical = 11.dp
    val RowMinHeight = 46.dp
    val IconContainer = 29.dp
    val IconGlyph = 17.dp
    val IconCorner = 7.dp
    val IconToText = 14.dp
    val DividerInsetWithIcon = 59.dp
    val DividerInsetPlain = 16.dp
    val Hairline = 0.5.dp
}

object SettingsRadii {
    val Card = 20.dp
    val Search = 18.dp
    val Button = 14.dp
    val Dialog = 22.dp
    val Pill = 999.dp
}

object SettingsColors {
    // Light palette matching iPhone Settings light mode
    val LightBackground = Color(0xFFF2F2F7)
    val LightSurface = Color(0xFFFFFFFF)
    val LightInsetSurface = Color(0xFFFAFAFC)
    val LightSurfaceVariant = Color(0xFFE5E5EA)
    val LightSearchBackground = Color(0xFFE3E3E8)
    val LightDivider = Color(0xFFC6C6C8)
    val LightCardBorder = Color(0x0A000000)
    val LightPrimary = Color(0xFF007AFF)
    val LightOnSurface = Color(0xFF000000)
    val LightSecondaryText = Color(0xFF8E8E93)
    val LightTertiaryText = Color(0xFFC7C7CC)
    val LightSwitchOff = Color(0xFFE9E9EB)
    val LightGlassButton = Color(0xE6FFFFFF)
    val LightGlassBorder = Color(0x18000000)

    // Dark palette matching reference screenshots (pure OLED black + #1C1C1E cards)
    val DarkBackground = Color(0xFF000000)
    val DarkSurface = Color(0xFF1C1C1E)
    val DarkInsetSurface = Color(0xFF151517)
    val DarkSurfaceVariant = Color(0xFF2C2C2E)
    val DarkSearchBackground = Color(0xFF1C1C1E)
    val DarkDivider = Color(0xFF38383A)
    val DarkCardBorder = Color(0x14FFFFFF)
    val DarkPrimary = Color(0xFF0A84FF)
    val DarkOnSurface = Color(0xFFFFFFFF)
    val DarkSecondaryText = Color(0xFF8E8E93)
    val DarkTertiaryText = Color(0xFF5A5A5E)
    val DarkSwitchOff = Color(0xFF39393D)
    val DarkGlassButton = Color(0xCC242426)
    val DarkGlassBorder = Color(0x28FFFFFF)

    // Authentic solid iOS Settings squircle icon colors (white glyph inside)
    val Blue = Color(0xFF007AFF)
    val Indigo = Color(0xFF5856D6)
    val Purple = Color(0xFFAF52DE)
    val Pink = Color(0xFFFF2D55)
    val Red = Color(0xFFFF3B30)
    val Orange = Color(0xFFFF9500)
    val Amber = Color(0xFFFFCC00)
    val Green = Color(0xFF34C759)
    val SwitchGreen = Color(0xFF34C759)
    val SwitchGreenDark = Color(0xFF30D158)
    val Teal = Color(0xFF30B0C7)
    val Cyan = Color(0xFF32ADE6)
    val Slate = Color(0xFF8E8E93)
    val Graphite = Color(0xFF636366)
    val NeutralIconDark = Color(0xFF2C2C2E)
    val NeutralIconLight = Color(0xFFE5E5EA)
}

data class SettingsExtendedColors(
    val isDark: Boolean,
    val groupedBackground: Color,
    val cardSurface: Color,
    val insetCardSurface: Color,
    val searchBackground: Color,
    val hairlineDivider: Color,
    val cardBorder: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val switchOffTrack: Color,
    val switchOnTrack: Color,
    val glassButtonBg: Color,
    val glassButtonBorder: Color,
    val neutralIconBg: Color,
    val neutralIconFg: Color,
    val warningContainer: Color,
    val warningBorder: Color,
    val warningContent: Color,
    val successContainer: Color,
    val successContent: Color,
    val accentTonalContainer: Color,
)

private val LightExtendedColors = SettingsExtendedColors(
    isDark = false,
    groupedBackground = SettingsColors.LightBackground,
    cardSurface = SettingsColors.LightSurface,
    insetCardSurface = SettingsColors.LightInsetSurface,
    searchBackground = SettingsColors.LightSearchBackground,
    hairlineDivider = SettingsColors.LightDivider,
    cardBorder = SettingsColors.LightCardBorder,
    secondaryLabel = SettingsColors.LightSecondaryText,
    tertiaryLabel = SettingsColors.LightTertiaryText,
    switchOffTrack = SettingsColors.LightSwitchOff,
    switchOnTrack = SettingsColors.SwitchGreen,
    glassButtonBg = SettingsColors.LightGlassButton,
    glassButtonBorder = SettingsColors.LightGlassBorder,
    neutralIconBg = SettingsColors.NeutralIconLight,
    neutralIconFg = Color(0xFF1C1C1E),
    warningContainer = Color(0xFFFFF7E8),
    warningBorder = Color(0x28D97706),
    warningContent = Color(0xFF9A5200),
    successContainer = Color(0xFFE9F8EE),
    successContent = Color(0xFF1A7F37),
    accentTonalContainer = Color(0xFF007AFF),
)

private val DarkExtendedColors = SettingsExtendedColors(
    isDark = true,
    groupedBackground = SettingsColors.DarkBackground,
    cardSurface = SettingsColors.DarkSurface,
    insetCardSurface = SettingsColors.DarkInsetSurface,
    searchBackground = SettingsColors.DarkSearchBackground,
    hairlineDivider = SettingsColors.DarkDivider,
    cardBorder = SettingsColors.DarkCardBorder,
    secondaryLabel = SettingsColors.DarkSecondaryText,
    tertiaryLabel = SettingsColors.DarkTertiaryText,
    switchOffTrack = SettingsColors.DarkSwitchOff,
    switchOnTrack = SettingsColors.SwitchGreenDark,
    glassButtonBg = SettingsColors.DarkGlassButton,
    glassButtonBorder = SettingsColors.DarkGlassBorder,
    neutralIconBg = SettingsColors.NeutralIconDark,
    neutralIconFg = Color(0xFFFFFFFF),
    warningContainer = Color(0xFF261C0E),
    warningBorder = Color(0x38FFB74D),
    warningContent = Color(0xFFFFC166),
    successContainer = Color(0xFF112618),
    successContent = Color(0xFF4CD964),
    accentTonalContainer = Color(0xFF0A84FF),
)

val LocalSettingsExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme: ColorScheme = lightColorScheme(
    primary = SettingsColors.LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF003258),
    secondary = SettingsColors.Indigo,
    onSecondary = Color.White,
    background = SettingsColors.LightBackground,
    onBackground = SettingsColors.LightOnSurface,
    surface = SettingsColors.LightSurface,
    onSurface = SettingsColors.LightOnSurface,
    surfaceVariant = SettingsColors.LightSurfaceVariant,
    onSurfaceVariant = SettingsColors.LightSecondaryText,
    outline = SettingsColors.LightDivider,
    error = SettingsColors.Red,
)

private val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = SettingsColors.DarkPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A325C),
    onPrimaryContainer = Color(0xFFD1E6FF),
    secondary = Color(0xFF7D7AFF),
    onSecondary = Color.White,
    background = SettingsColors.DarkBackground,
    onBackground = SettingsColors.DarkOnSurface,
    surface = SettingsColors.DarkSurface,
    onSurface = SettingsColors.DarkOnSurface,
    surfaceVariant = SettingsColors.DarkSurfaceVariant,
    onSurfaceVariant = SettingsColors.DarkSecondaryText,
    outline = SettingsColors.DarkDivider,
    error = Color(0xFFFF453A),
)

private val SettingsTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.7).sp,
    ),
    headlineLarge = TextStyle(
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.6).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.25).sp,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.5.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.2).sp,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.1).sp,
    ),
    labelLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.15).sp,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.4.sp,
    ),
    labelSmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.05.sp,
    ),
)

@Composable
fun SettingsTheme(
    themeMode: ThemeModeOption = ThemeModeOption.SYSTEM,
    useDynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeModeOption.SYSTEM -> systemDark
        ThemeModeOption.LIGHT -> false
        ThemeModeOption.DARK -> true
    }

    val context = LocalContext.current
    val baseScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val dynamic = if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
            if (darkTheme) {
                dynamic.copy(
                    background = SettingsColors.DarkBackground,
                    surface = SettingsColors.DarkSurface,
                    surfaceVariant = SettingsColors.DarkSurfaceVariant,
                    outline = SettingsColors.DarkDivider,
                )
            } else {
                dynamic.copy(
                    background = SettingsColors.LightBackground,
                    surface = SettingsColors.LightSurface,
                    surfaceVariant = SettingsColors.LightSurfaceVariant,
                    outline = SettingsColors.LightDivider,
                )
            }
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalSettingsExtendedColors provides extended) {
        MaterialTheme(
            colorScheme = baseScheme,
            typography = SettingsTypography,
            content = content,
        )
    }
}
