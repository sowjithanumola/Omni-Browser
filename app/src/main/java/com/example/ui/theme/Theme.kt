package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.unit.dp
import com.example.data.AppThemeMode
import com.example.data.BrowserMode

@Immutable
data class EdgeChromeColors(
    val isDark: Boolean,
    val chromeFrame: Color,
    val toolbar: Color,
    val addressBar: Color,
    val pageCanvas: Color,
    val surfaceElevated: Color,
    val hoverNeutral: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentTint: Color,
    val safeGreen: Color,
    val warningAmber: Color,
    val dangerRed: Color
)

val LocalEdgeColors = staticCompositionLocalOf {
    EdgeChromeColors(
        isDark = false,
        chromeFrame = EdgeLightFrame,
        toolbar = EdgeLightToolbar,
        addressBar = EdgeLightAddressBar,
        pageCanvas = EdgeLightPageCanvas,
        surfaceElevated = EdgeLightSurfaceElevated,
        hoverNeutral = EdgeLightSurfaceHover,
        divider = EdgeLightDivider,
        textPrimary = EdgeLightTextPrimary,
        textSecondary = EdgeLightTextSecondary,
        textTertiary = EdgeLightTextTertiary,
        accent = EdgeLightAccent,
        accentTint = EdgeLightAccentTint,
        safeGreen = EdgeSafeGreen,
        warningAmber = EdgeWarningAmber,
        dangerRed = EdgeDangerRed
    )
}

val EdgeShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(12.dp)
)

@Composable
fun OmniBrowserTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    activeMode: BrowserMode = BrowserMode.EDGE,
    isPrivateSession: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = isPrivateSession || when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> systemDark
    }

    // Keep neutral Edge chrome calm; only use subtle accent shift for non-default modes
    val resolvedAccent = when {
        isPrivateSession -> EdgePrivateAccent
        activeMode == BrowserMode.EDGE -> if (useDark) EdgeDarkAccent else EdgeLightAccent
        else -> activeMode.accentColor
    }

    val chromeColors = if (isPrivateSession) {
        EdgeChromeColors(
            isDark = true,
            chromeFrame = EdgePrivateFrame,
            toolbar = EdgePrivateToolbar,
            addressBar = EdgePrivateAddressBar,
            pageCanvas = EdgePrivateAddressBar,
            surfaceElevated = Color(0xFF31353C),
            hoverNeutral = Color(0xFF3A3F47),
            divider = Color(0xFF404650),
            textPrimary = EdgeDarkTextPrimary,
            textSecondary = EdgeDarkTextSecondary,
            textTertiary = EdgeDarkTextTertiary,
            accent = resolvedAccent,
            accentTint = Color(0xFF203044),
            safeGreen = EdgeSafeGreenDark,
            warningAmber = EdgeWarningAmberDark,
            dangerRed = EdgeDangerRedDark
        )
    } else if (useDark) {
        EdgeChromeColors(
            isDark = true,
            chromeFrame = EdgeDarkFrame,
            toolbar = EdgeDarkToolbar,
            addressBar = EdgeDarkAddressBar,
            pageCanvas = EdgeDarkPageCanvas,
            surfaceElevated = EdgeDarkSurfaceElevated,
            hoverNeutral = EdgeDarkSurfaceHover,
            divider = EdgeDarkDivider,
            textPrimary = EdgeDarkTextPrimary,
            textSecondary = EdgeDarkTextSecondary,
            textTertiary = EdgeDarkTextTertiary,
            accent = resolvedAccent,
            accentTint = resolvedAccent.copy(alpha = 0.16f),
            safeGreen = EdgeSafeGreenDark,
            warningAmber = EdgeWarningAmberDark,
            dangerRed = EdgeDangerRedDark
        )
    } else {
        EdgeChromeColors(
            isDark = false,
            chromeFrame = EdgeLightFrame,
            toolbar = EdgeLightToolbar,
            addressBar = EdgeLightAddressBar,
            pageCanvas = EdgeLightPageCanvas,
            surfaceElevated = EdgeLightSurfaceElevated,
            hoverNeutral = EdgeLightSurfaceHover,
            divider = EdgeLightDivider,
            textPrimary = EdgeLightTextPrimary,
            textSecondary = EdgeLightTextSecondary,
            textTertiary = EdgeLightTextTertiary,
            accent = resolvedAccent,
            accentTint = resolvedAccent.copy(alpha = 0.10f),
            safeGreen = EdgeSafeGreen,
            warningAmber = EdgeWarningAmber,
            dangerRed = EdgeDangerRed
        )
    }

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = chromeColors.accent,
            onPrimary = Color(0xFF0E1419),
            primaryContainer = chromeColors.accentTint,
            onPrimaryContainer = chromeColors.textPrimary,
            secondary = chromeColors.textSecondary,
            onSecondary = chromeColors.toolbar,
            background = chromeColors.pageCanvas,
            onBackground = chromeColors.textPrimary,
            surface = chromeColors.toolbar,
            onSurface = chromeColors.textPrimary,
            surfaceVariant = chromeColors.chromeFrame,
            onSurfaceVariant = chromeColors.textSecondary,
            surfaceContainerLowest = chromeColors.pageCanvas,
            surfaceContainerLow = chromeColors.toolbar,
            surfaceContainer = chromeColors.surfaceElevated,
            surfaceContainerHigh = chromeColors.surfaceElevated,
            surfaceContainerHighest = chromeColors.hoverNeutral,
            outline = chromeColors.divider,
            outlineVariant = chromeColors.divider.copy(alpha = 0.6f),
            error = chromeColors.dangerRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = chromeColors.accent,
            onPrimary = Color.White,
            primaryContainer = chromeColors.accentTint,
            onPrimaryContainer = chromeColors.textPrimary,
            secondary = chromeColors.textSecondary,
            onSecondary = Color.White,
            background = chromeColors.pageCanvas,
            onBackground = chromeColors.textPrimary,
            surface = chromeColors.toolbar,
            onSurface = chromeColors.textPrimary,
            surfaceVariant = chromeColors.chromeFrame,
            onSurfaceVariant = chromeColors.textSecondary,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = chromeColors.pageCanvas,
            surfaceContainer = chromeColors.toolbar,
            surfaceContainerHigh = chromeColors.surfaceElevated,
            surfaceContainerHighest = chromeColors.hoverNeutral,
            outline = chromeColors.divider,
            outlineVariant = chromeColors.divider.copy(alpha = 0.6f),
            error = chromeColors.dangerRed,
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalEdgeColors provides chromeColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = OmniTypography,
            shapes = EdgeShapes,
            content = content
        )
    }
}
