package com.sixteenhalves.orangeadmin.ui.theme

import android.graphics.Color
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.sixteenhalves.orangeadmin.domain.ColorSchemePreference
import com.sixteenhalves.orangeadmin.domain.ThemePreference

/**
 * The app's own palette, mirrored from orangemain's `OrangeTheme.kt`.
 * Used whenever the user has not opted into [ColorSchemePreference.DYNAMIC]
 * (and as the fallback on devices older than Android 12).
 */
private val DefaultLightColorScheme =
    lightColorScheme(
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

private val DefaultDarkColorScheme =
    darkColorScheme(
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
fun OrangeAdminTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM_DEFAULT,
    colorSchemePreference: ColorSchemePreference = ColorSchemePreference.DEFAULT,
    content: @Composable () -> Unit,
) {
    val isSystemDark = isSystemInDarkTheme()
    val darkTheme =
        when (themePreference) {
            ThemePreference.SYSTEM_DEFAULT -> isSystemDark
            ThemePreference.LIGHT -> false
            ThemePreference.DARK -> true
        }

    val useDynamicColor =
        colorSchemePreference == ColorSchemePreference.DYNAMIC &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme =
        when {
            useDynamicColor -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            darkTheme -> DefaultDarkColorScheme

            else -> DefaultLightColorScheme
        }

    // Never tint system bars with a wallpaper accent; keep them transparent/auto.
    val context = LocalContext.current
    DisposableEffect(darkTheme) {
        val activity = context as? ComponentActivity
        activity?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
        )
        onDispose {}
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = getTypography(),
        content = content,
    )
}
