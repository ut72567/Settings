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
import androidx.compose.ui.unit.sp
import com.shivansh.settings.core.model.ThemeModeOption

object SettingsColors {
    val LightBackground = Color(0xFFF2F2F7)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceVariant = Color(0xFFE5E5EA)
    val LightDivider = Color(0xFFD1D1D6)
    val LightPrimary = Color(0xFF007AFF)
    val LightOnSurface = Color(0xFF1C1C1E)
    val LightSecondaryText = Color(0xFF6E6E73)

    val DarkBackground = Color(0xFF000000)
    val DarkSurface = Color(0xFF1C1C1E)
    val DarkSurfaceVariant = Color(0xFF2C2C2E)
    val DarkDivider = Color(0xFF38383A)
    val DarkPrimary = Color(0xFF0A84FF)
    val DarkOnSurface = Color(0xFFFFFFFF)
    val DarkSecondaryText = Color(0xFF98989F)

    // Refined icon badge palette
    val Blue = Color(0xFF007AFF)
    val Indigo = Color(0xFF5856D6)
    val Purple = Color(0xFFAF52DE)
    val Pink = Color(0xFFFF2D55)
    val Red = Color(0xFFFF3B30)
    val Orange = Color(0xFFFF9500)
    val Amber = Color(0xFFFFCC00)
    val Green = Color(0xFF34C759)
    val Teal = Color(0xFF30B0C7)
    val Cyan = Color(0xFF32ADE6)
    val Slate = Color(0xFF8E8E93)
}

data class SettingsExtendedColors(
    val groupedBackground: Color,
    val cardSurface: Color,
    val hairlineDivider: Color,
    val secondaryLabel: Color,
    val warningContainer: Color,
    val warningContent: Color,
    val successContent: Color,
)

private val LightExtendedColors = SettingsExtendedColors(
    groupedBackground = SettingsColors.LightBackground,
    cardSurface = SettingsColors.LightSurface,
    hairlineDivider = SettingsColors.LightDivider,
    secondaryLabel = SettingsColors.LightSecondaryText,
    warningContainer = Color(0xFFFFF4E5),
    warningContent = Color(0xFFB25E09),
    successContent = Color(0xFF1D8348),
)

private val DarkExtendedColors = SettingsExtendedColors(
    groupedBackground = SettingsColors.DarkBackground,
    cardSurface = SettingsColors.DarkSurface,
    hairlineDivider = SettingsColors.DarkDivider,
    secondaryLabel = SettingsColors.DarkSecondaryText,
    warningContainer = Color(0xFF33240F),
    warningContent = Color(0xFFFFB74D),
    successContent = Color(0xFF4CD964),
)

val LocalSettingsExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme: ColorScheme = lightColorScheme(
    primary = SettingsColors.LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E9FF),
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
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD1E4FF),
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
    headlineLarge = TextStyle(
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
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
                )
            } else {
                dynamic.copy(
                    background = SettingsColors.LightBackground,
                    surface = SettingsColors.LightSurface,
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
