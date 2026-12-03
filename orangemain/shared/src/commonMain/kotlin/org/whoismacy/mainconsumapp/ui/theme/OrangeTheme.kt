package org.whoismacy.mainconsumapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Pumpkin40,
    onPrimary = LightSurface,
    primaryContainer = Pumpkin90,
    onPrimaryContainer = Pumpkin10,
    secondary = Sage40,
    onSecondary = LightSurface,
    secondaryContainer = Sage90,
    onSecondaryContainer = Sage10,
    tertiary = Mint40,
    onTertiary = LightSurface,
    tertiaryContainer = Mint90,
    onTertiaryContainer = Mint10,
    error = Red40,
    onError = LightSurface,
    errorContainer = Red90,
    onErrorContainer = Red10,
    background = MintCream,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightInkVariant,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    inverseSurface = DarkSurface,
    inverseOnSurface = MintCream,
    inversePrimary = Pumpkin60,
    surfaceTint = Pumpkin40,
)

private val DarkColorScheme = darkColorScheme(
    primary = Pumpkin60,
    onPrimary = Pumpkin20,
    primaryContainer = Pumpkin30,
    onPrimaryContainer = Pumpkin90,
    secondary = Sage80,
    onSecondary = Sage20,
    secondaryContainer = Sage30,
    onSecondaryContainer = Sage90,
    tertiary = Mint80,
    onTertiary = Mint20,
    tertiaryContainer = Mint30,
    onTertiaryContainer = Mint90,
    error = Red80,
    onError = Red20,
    errorContainer = Red30,
    onErrorContainer = Red90,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    inverseSurface = DarkInk,
    inverseOnSurface = DarkBackground,
    inversePrimary = Pumpkin40,
    surfaceTint = Pumpkin60,
)

@Composable
fun AppTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit,
) {
    val isDark = themeMode == ThemeMode.DARK
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = getAppTypography(),
        content = content,
    )
}

@Composable
fun OrangeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    AppTheme(
        themeMode = if (darkTheme) ThemeMode.DARK else ThemeMode.LIGHT,
        content = content,
    )
}
