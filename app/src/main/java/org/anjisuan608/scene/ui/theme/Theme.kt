package org.anjisuan608.scene.ui.theme

import android.app.Activity
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import org.anjisuan608.scene.data.AppPreferences
import org.anjisuan608.scene.data.ColorMode
import org.anjisuan608.scene.data.ThemeMode

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private val MintDarkColorScheme = darkColorScheme(
    primary = MintDarkPrimary,
    onPrimary = MintDarkOnPrimary,
    primaryContainer = MintDarkPrimaryContainer,
    onPrimaryContainer = MintDarkOnPrimaryContainer,
    secondary = MintDarkSecondary,
    onSecondary = MintDarkOnSecondary,
    secondaryContainer = MintDarkSecondaryContainer,
    onSecondaryContainer = MintDarkOnSecondaryContainer,
    tertiary = MintDarkTertiary,
    onTertiary = MintDarkOnTertiary,
    tertiaryContainer = MintDarkTertiaryContainer,
    onTertiaryContainer = MintDarkOnTertiaryContainer,
    background = MintDarkBackground,
    onBackground = MintDarkOnBackground,
    surface = MintDarkSurface,
    onSurface = MintDarkOnSurface,
    surfaceVariant = MintDarkSurfaceVariant,
    onSurfaceVariant = MintDarkOnSurfaceVariant,
    outline = MintDarkOutline,
    outlineVariant = MintDarkOutlineVariant,
    surfaceContainerLowest = MintDarkSurfaceContainerLowest,
    surfaceContainerLow = MintDarkSurfaceContainerLow,
    surfaceContainer = MintDarkSurfaceContainer,
    surfaceContainerHigh = MintDarkSurfaceContainerHigh,
    surfaceContainerHighest = MintDarkSurfaceContainerHighest
)

private val MintLightColorScheme = lightColorScheme(
    primary = MintLightPrimary,
    onPrimary = MintLightOnPrimary,
    primaryContainer = MintLightPrimaryContainer,
    onPrimaryContainer = MintLightOnPrimaryContainer,
    secondary = MintLightSecondary,
    onSecondary = MintLightOnSecondary,
    secondaryContainer = MintLightSecondaryContainer,
    onSecondaryContainer = MintLightOnSecondaryContainer,
    tertiary = MintLightTertiary,
    onTertiary = MintLightOnTertiary,
    tertiaryContainer = MintLightTertiaryContainer,
    onTertiaryContainer = MintLightOnTertiaryContainer,
    background = MintLightBackground,
    onBackground = MintLightOnBackground,
    surface = MintLightSurface,
    onSurface = MintLightOnSurface,
    surfaceVariant = MintLightSurfaceVariant,
    onSurfaceVariant = MintLightOnSurfaceVariant,
    outline = MintLightOutline,
    outlineVariant = MintLightOutlineVariant,
    surfaceContainerLowest = MintLightSurfaceContainerLowest,
    surfaceContainerLow = MintLightSurfaceContainerLow,
    surfaceContainer = MintLightSurfaceContainer,
    surfaceContainerHigh = MintLightSurfaceContainerHigh,
    surfaceContainerHighest = MintLightSurfaceContainerHighest
)

private fun hslColor(hue: Float, sat: Float, light: Float): Color {
    val hsl = floatArrayOf(((hue % 360f) + 360f) % 360f, sat.coerceIn(0f, 1f), light.coerceIn(0f, 1f))
    return Color(ColorUtils.HSLToColor(hsl))
}

private fun contrastOn(bg: Color): Color {
    return if (ColorUtils.calculateLuminance(bg.toArgb()) > 0.4) Color(0xFF171D19) else Color.White
}

private fun buildCustomColorScheme(hex: String, darkTheme: Boolean): ColorScheme {
    val parsed = runCatching { AndroidColor.parseColor(hex) }.getOrNull()
        ?: return if (darkTheme) MintDarkColorScheme else MintLightColorScheme

    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(parsed, hsl)
    val hue = hsl[0]
    val sat = hsl[1].coerceAtLeast(0.25f)

    return if (darkTheme) {
        val primary = hslColor(hue, (sat * 0.9f).coerceAtMost(0.85f), 0.72f)
        val primaryContainer = hslColor(hue, sat, 0.28f)
        val secondary = hslColor(hue, (sat * 0.45f).coerceAtMost(0.45f), 0.76f)
        val secondaryContainer = hslColor(hue, (sat * 0.4f).coerceAtMost(0.4f), 0.26f)
        val tertiary = hslColor(hue + 35f, (sat * 0.5f).coerceAtMost(0.55f), 0.76f)
        val tertiaryContainer = hslColor(hue + 35f, (sat * 0.45f).coerceAtMost(0.5f), 0.26f)
        darkColorScheme(
            primary = primary,
            onPrimary = contrastOn(primary),
            primaryContainer = primaryContainer,
            onPrimaryContainer = contrastOn(primaryContainer),
            secondary = secondary,
            onSecondary = contrastOn(secondary),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = contrastOn(secondaryContainer),
            tertiary = tertiary,
            onTertiary = contrastOn(tertiary),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = contrastOn(tertiaryContainer),
            background = MintDarkBackground,
            onBackground = MintDarkOnBackground,
            surface = MintDarkSurface,
            onSurface = MintDarkOnSurface,
            surfaceVariant = MintDarkSurfaceVariant,
            onSurfaceVariant = MintDarkOnSurfaceVariant,
            outline = MintDarkOutline,
            outlineVariant = MintDarkOutlineVariant,
            surfaceContainerLowest = MintDarkSurfaceContainerLowest,
            surfaceContainerLow = MintDarkSurfaceContainerLow,
            surfaceContainer = MintDarkSurfaceContainer,
            surfaceContainerHigh = MintDarkSurfaceContainerHigh,
            surfaceContainerHighest = MintDarkSurfaceContainerHighest
        )
    } else {
        val primary = hslColor(hue, sat, hsl[2].coerceIn(0.30f, 0.46f))
        val primaryContainer = hslColor(hue, (sat * 0.85f).coerceAtMost(0.85f), 0.88f)
        val secondary = hslColor(hue, (sat * 0.45f).coerceAtMost(0.45f), 0.38f)
        val secondaryContainer = hslColor(hue, (sat * 0.45f).coerceAtMost(0.45f), 0.88f)
        val tertiary = hslColor(hue + 35f, (sat * 0.5f).coerceAtMost(0.55f), 0.40f)
        val tertiaryContainer = hslColor(hue + 35f, (sat * 0.5f).coerceAtMost(0.55f), 0.88f)
        val tintedBg = hslColor(hue, (sat * 0.16f).coerceAtMost(0.14f), 0.955f)
        val tintedContainer = hslColor(hue, (sat * 0.18f).coerceAtMost(0.16f), 0.925f)
        val tintedContainerHigh = hslColor(hue, (sat * 0.18f).coerceAtMost(0.16f), 0.895f)
        val tintedContainerHighest = hslColor(hue, (sat * 0.18f).coerceAtMost(0.16f), 0.865f)
        lightColorScheme(
            primary = primary,
            onPrimary = contrastOn(primary),
            primaryContainer = primaryContainer,
            onPrimaryContainer = contrastOn(primaryContainer),
            secondary = secondary,
            onSecondary = contrastOn(secondary),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = contrastOn(secondaryContainer),
            tertiary = tertiary,
            onTertiary = contrastOn(tertiary),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = contrastOn(tertiaryContainer),
            background = tintedBg,
            onBackground = MintLightOnBackground,
            surface = tintedBg,
            onSurface = MintLightOnSurface,
            surfaceVariant = tintedContainerHighest,
            onSurfaceVariant = MintLightOnSurfaceVariant,
            outline = MintLightOutline,
            outlineVariant = MintLightOutlineVariant,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color.White,
            surfaceContainer = tintedContainer,
            surfaceContainerHigh = tintedContainerHigh,
            surfaceContainerHighest = tintedContainerHighest
        )
    }
}

@Composable
fun SceneManagerTheme(
    content: @Composable () -> Unit
) {
    val themeMode by AppPreferences.themeMode.collectAsState()
    val colorMode by AppPreferences.colorMode.collectAsState()
    val customColorHex by AppPreferences.customColorHex.collectAsState()
    val oledBlack by AppPreferences.oledBlack.collectAsState()

    val systemDark = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        isSystemInDarkTheme()
    } else {
        // Android 8.0-9.0 falls back to light mode when set to follow system
        false
    }

    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val baseScheme = when (colorMode) {
        ColorMode.DEFAULT -> if (darkTheme) MintDarkColorScheme else MintLightColorScheme
        ColorMode.SYSTEM -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (darkTheme) MintDarkColorScheme else MintLightColorScheme
            }
        }
        ColorMode.CUSTOM -> buildCustomColorScheme(customColorHex, darkTheme)
    }

    val colorScheme = if (darkTheme && oledBlack) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0A0A0A),
            surfaceContainer = Color(0xFF101010),
            surfaceContainerHigh = Color(0xFF161616),
            surfaceContainerHighest = Color(0xFF1C1C1C)
        )
    } else {
        baseScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ExpressiveShapes,
        content = content
    )
}
