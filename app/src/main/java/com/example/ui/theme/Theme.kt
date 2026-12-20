package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = PrimaryNavy,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryContainerSoft,
    onPrimaryContainer = PrimaryNavy,
    secondary = SuccessGreen,
    onSecondary = OnSuccessWhite,
    secondaryContainer = SuccessContainerSoft,
    onSecondaryContainer = SuccessGreen,
    tertiary = PendingAmber,
    onTertiary = OnPendingDark,
    tertiaryContainer = PendingContainerSoft,
    onTertiaryContainer = OnPendingDark,
    error = AlertRed,
    onError = OnAlertWhite,
    errorContainer = AlertContainerSoft,
    onErrorContainer = AlertRed,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceWarmVariant,
    onSurfaceVariant = TextSecondary,
    outline = BorderWarm,
    outlineVariant = BorderWarm
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF0B253D),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkSuccess,
    onSecondary = Color(0xFF09281B),
    secondaryContainer = DarkSuccessContainer,
    onSecondaryContainer = DarkSuccess,
    tertiary = PendingAmber,
    onTertiary = OnPendingDark,
    tertiaryContainer = DarkPendingContainer,
    onTertiaryContainer = DarkPendingText,
    error = DarkAlert,
    onError = Color(0xFF3E0A0A),
    errorContainer = DarkAlertContainer,
    onErrorContainer = DarkAlert,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder
)

val AppShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Immutable
data class ExtendedSaludColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val pending: Color,
    val onPending: Color,
    val pendingContainer: Color,
    val alert: Color,
    val onAlert: Color,
    val alertContainer: Color,
    val morningStart: Color,
    val morningEnd: Color,
    val afternoonStart: Color,
    val afternoonEnd: Color,
    val nightStart: Color,
    val nightEnd: Color,
    val borderStrong: Color
)

private val LightExtendedColors = ExtendedSaludColors(
    success = SuccessGreen,
    onSuccess = OnSuccessWhite,
    successContainer = SuccessContainerSoft,
    pending = PendingAmber,
    onPending = OnPendingDark,
    pendingContainer = PendingContainerSoft,
    alert = AlertRed,
    onAlert = OnAlertWhite,
    alertContainer = AlertContainerSoft,
    morningStart = MorningStart,
    morningEnd = MorningEnd,
    afternoonStart = AfternoonStart,
    afternoonEnd = AfternoonEnd,
    nightStart = NightStart,
    nightEnd = NightEnd,
    borderStrong = BorderWarm
)

private val DarkExtendedColors = ExtendedSaludColors(
    success = DarkSuccess,
    onSuccess = Color(0xFF09281B),
    successContainer = DarkSuccessContainer,
    pending = PendingAmber,
    onPending = OnPendingDark,
    pendingContainer = DarkPendingContainer,
    alert = DarkAlert,
    onAlert = Color(0xFF3E0A0A),
    alertContainer = DarkAlertContainer,
    morningStart = DarkMorningStart,
    morningEnd = DarkMorningEnd,
    afternoonStart = DarkAfternoonStart,
    afternoonEnd = DarkAfternoonEnd,
    nightStart = DarkNightStart,
    nightEnd = DarkNightEnd,
    borderStrong = DarkBorder
)

val LocalSaludColors = staticCompositionLocalOf { LightExtendedColors }

object SaludThemeTokens {
    val ScreenMargin = 20.dp
    val CardRadius = 24.dp
    val BorderWidth = 1.5.dp
    val ButtonHeight = 64.dp
    val PrimaryButtonHeight = 80.dp
    val BottomBarHeight = 80.dp
    val DoseCardMinHeight = 88.dp
}

@Composable
fun MiSaludDiariaTheme(
    darkTheme: Boolean = false,
    userFontScaleMultiplier: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val currentDensity = LocalDensity.current
    val effectiveFontScale = (currentDensity.fontScale * userFontScaleMultiplier).coerceIn(0.85f, 2.2f)
    val adjustedDensity = Density(density = currentDensity.density, fontScale = effectiveFontScale)

    CompositionLocalProvider(
        LocalSaludColors provides extendedColors,
        LocalDensity provides adjustedDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
