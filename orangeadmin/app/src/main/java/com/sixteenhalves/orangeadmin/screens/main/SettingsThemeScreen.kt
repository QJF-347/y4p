package com.sixteenhalves.orangeadmin.screens.main

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sixteenhalves.orangeadmin.R
import com.sixteenhalves.orangeadmin.domain.ColorSchemePreference
import com.sixteenhalves.orangeadmin.domain.ThemePreference
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel

private data class ThemeOption(
    val value: ThemePreference,
    val subtitle: String? = null,
)

private data class ColorSchemeOption(
    val value: ColorSchemePreference,
    val title: String,
    val subtitle: String,
    val enabled: Boolean = true,
)

@Composable
fun SettingsThemeScreen(
    mainViewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {
    val themePreference by mainViewModel.themePreference.collectAsStateWithLifecycle()
    val colorSchemePreference by mainViewModel.colorSchemePreference.collectAsStateWithLifecycle()

    val themes =
        listOf(
            ThemeOption(ThemePreference.SYSTEM_DEFAULT, stringResource(R.string.sts_follow_system)),
            ThemeOption(ThemePreference.LIGHT),
            ThemeOption(ThemePreference.DARK),
        )

    val dynamicColorsSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorSchemes =
        listOf(
            ColorSchemeOption(
                value = ColorSchemePreference.DYNAMIC,
                title = stringResource(R.string.sts_dynamic),
                subtitle =
                    if (dynamicColorsSupported) {
                        stringResource(R.string.sts_match_wallpaper)
                    } else {
                        stringResource(R.string.sts_android12)
                    },
                enabled = dynamicColorsSupported,
            ),
            ColorSchemeOption(
                value = ColorSchemePreference.DEFAULT,
                title = stringResource(R.string.sts_orange_default),
                subtitle = stringResource(R.string.sts_colorscheme_supporting),
            ),
        )

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        Text(
            text = stringResource(R.string.sts_theme),
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.sts_choose_look_text),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column {
                themes.forEachIndexed { index, theme ->
                    ThemeOptionItem(
                        title = theme.value.readableName(),
                        subtitle = theme.subtitle,
                        isSelected = themePreference == theme.value,
                        onClick = { mainViewModel.updateTheme(theme.value) },
                    )
                    if (index < themes.size - 1) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.sts_color_scheme),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.sts_dynamic_colours),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column {
                colorSchemes.forEachIndexed { index, scheme ->
                    ThemeOptionItem(
                        title = scheme.title,
                        subtitle = scheme.subtitle,
                        isSelected = colorSchemePreference == scheme.value,
                        enabled = scheme.enabled,
                        onClick = { mainViewModel.updateColorScheme(scheme.value) },
                    )
                    if (index < colorSchemes.size - 1) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                    }
                }
            }
        }
    }
}

private fun ThemePreference.readableName(): String =
    name
        .replace("_", " ")
        .lowercase()
        .replaceFirstChar { it.uppercase() }

@Composable
private fun ThemeOptionItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    val contentAlpha = if (enabled) 1f else 0.38f
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { onClick() }
                .padding(24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style =
                    MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                    ),
                color =
                    (if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        .copy(alpha = contentAlpha),
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha),
                )
            }
        }

        if (isSelected) {
            Box(
                modifier =
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = contentAlpha)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.outline_check_24),
                    contentDescription = stringResource(R.string.sts_selected),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
