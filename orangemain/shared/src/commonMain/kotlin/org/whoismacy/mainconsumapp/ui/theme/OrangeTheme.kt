package org.whoismacy.mainconsumapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Coral40,
    onPrimary = Neutral99,
    primaryContainer = Coral90,
    onPrimaryContainer = Coral10,
    secondary = Slate40,
    onSecondary = Neutral99,
    secondaryContainer = Slate90,
    onSecondaryContainer = Slate10,
    tertiary = Teal40,
    onTertiary = Neutral99,
    tertiaryContainer = Teal90,
    onTertiaryContainer = Teal10,
    error = Red40,
    onError = Neutral99,
    errorContainer = Red90,
    onErrorContainer = Red10,
    background = Neutral95,
    onBackground = Neutral10,
    surface = Neutral99,
    onSurface = Neutral10,
    surfaceVariant = Neutral90,
    onSurfaceVariant = Neutral40,
    outline = NeutralVariant80,
    outlineVariant = NeutralVariant90,
    inverseSurface = Neutral20,
    inverseOnSurface = Neutral95,
    inversePrimary = Coral80,
    surfaceTint = SurfaceTint,
)

private val DarkColorScheme = darkColorScheme(
    primary = Coral80,
    onPrimary = Coral20,
    primaryContainer = Coral30,
    onPrimaryContainer = Coral90,
    secondary = Slate80,
    onSecondary = Slate20,
    secondaryContainer = Slate30,
    onSecondaryContainer = Slate90,
    tertiary = Teal80,
    onTertiary = Teal20,
    tertiaryContainer = Teal30,
    onTertiaryContainer = Teal90,
    error = Red80,
    onError = Red20,
    errorContainer = Red30,
    onErrorContainer = Red90,
    background = PureBlack,
    onBackground = Neutral90,
    surface = DarkSurface,
    onSurface = Neutral90,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = NeutralVariant80,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    inverseSurface = Neutral90,
    inverseOnSurface = PureBlack,
    inversePrimary = Coral40,
    surfaceTint = SurfaceTint,
)

@Composable
fun AppTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = themeMode == ThemeMode.DARK
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = getAppTypography(),
        content = content
    )
}

@Composable
fun OrangeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    AppTheme(
        themeMode = if (darkTheme) ThemeMode.DARK else ThemeMode.LIGHT,
        content = content
    )
}
