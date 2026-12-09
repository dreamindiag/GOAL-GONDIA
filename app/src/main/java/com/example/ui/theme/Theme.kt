package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GoalGondiaLightScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = BrandIndigo,
    secondary = BrandYellow,
    onSecondary = LightTextMain,
    secondaryContainer = Color(0xFFFEF9C3),
    onSecondaryContainer = Color(0xFF713F12),
    tertiary = CashbackEmerald,
    onTertiary = Color.White,
    tertiaryContainer = CashbackEmeraldContainerLight,
    onTertiaryContainer = CashbackEmeraldTextLight,
    background = LightAppBg,
    onBackground = LightTextMain,
    surface = LightCardSurface,
    onSurface = LightTextMain,
    surfaceVariant = LightSubtleSurface,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = AlertRose,
    onError = Color.White
)

private val GoalGondiaDarkScheme = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = BrandYellowDark,
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF422006),
    onSecondaryContainer = Color(0xFFFEF08A),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = CashbackEmeraldContainerDark,
    onTertiaryContainer = CashbackEmeraldTextDark,
    background = DarkAppBg,
    onBackground = DarkTextMain,
    surface = DarkCardSurface,
    onSurface = DarkTextMain,
    surfaceVariant = DarkSubtleSurface,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519)
)

@Composable
fun GoalGondiaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDevanagari: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GoalGondiaDarkScheme else GoalGondiaLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildGoalGondiaTypography(useDevanagari = useDevanagari),
        content = content
    )
}
