package com.sixteenhalves.orangeadmin.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sixteenhalves.orangeadmin.R
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel

private val MassiveCardShape = RoundedCornerShape(32.dp)
private val IconBoxShape = RoundedCornerShape(14.dp)

@Composable
fun SettingsScreen(
    onNavigateTheme: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigatePaymentSettings: () -> Unit,
    onNavigateAppDetails: () -> Unit,
    onNavigateAccountDetails: () -> Unit,
    mainViewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val user by mainViewModel.user.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme

    val userName = user?.name ?: stringResource(R.string.set_default_user_name)
    val userEmail = user?.email ?: "admin@company.com"
    val userRole = user?.role?.lowercase()?.replaceFirstChar { it.uppercase() }
    // The v1 backend exposes no profile-update endpoint, so the avatar is display-only.
    val fallbackAvatarUrl = user?.avatar ?: "https://i.pravatar.cc/150?img=11"

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(colors.surface)
                .verticalScroll(scrollState)
                .padding(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 96.dp),
    ) {
        Text(
            text = stringResource(R.string.set_title),
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
            color = colors.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.set_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = colors.outlineVariant.copy(alpha = 0.35f),
                        shape = MassiveCardShape,
                    ),
            shape = MassiveCardShape,
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ProfileHeaderBand(
                    name = userName,
                    email = userEmail,
                    role = userRole,
                    imageUrl = fallbackAvatarUrl,
                )

                SectionDivider()

                SettingsSectionBlock(title = stringResource(R.string.set_section_preferences)) {
                    SettingsListItem(
                        iconResId = R.drawable.outline_format_paint_24,
                        title = stringResource(R.string.sts_theme),
                        subtitle = stringResource(R.string.set_theme_subtitle),
                        onClick = onNavigateTheme,
                        iconContainerColor = colors.primaryContainer,
                        iconContentColor = colors.onPrimaryContainer,
                    )
                    ItemDivider()
                    SettingsListItem(
                        iconResId = R.drawable.outline_add_alert_24,
                        title = stringResource(R.string.common_notifications),
                        subtitle = stringResource(R.string.set_notifications_subtitle),
                        onClick = onNavigateNotifications,
                        iconContainerColor = colors.primaryContainer,
                        iconContentColor = colors.onPrimaryContainer,
                    )
                }

                SectionDivider()

                SettingsSectionBlock(title = stringResource(R.string.set_section_store)) {
                    SettingsListItem(
                        iconResId = R.drawable.outline_attach_money_24,
                        title = stringResource(R.string.common_payment_settings),
                        subtitle = stringResource(R.string.set_payment_subtitle),
                        onClick = onNavigatePaymentSettings,
                        iconContainerColor = colors.secondaryContainer,
                        iconContentColor = colors.onSecondaryContainer,
                    )
                }

                SectionDivider()

                SettingsSectionBlock(title = stringResource(R.string.set_section_account)) {
                    SettingsListItem(
                        iconResId = R.drawable.outline_manage_accounts_24,
                        title = stringResource(R.string.set_manage_account),
                        subtitle = stringResource(R.string.set_manage_account_subtitle),
                        onClick = onNavigateAccountDetails,
                        iconContainerColor = colors.tertiaryContainer,
                        iconContentColor = colors.onTertiaryContainer,
                    )
                    ItemDivider()
                    SettingsListItem(
                        iconResId = R.drawable.baseline_info_24,
                        title = stringResource(R.string.common_app_details),
                        subtitle = stringResource(R.string.set_version),
                        onClick = onNavigateAppDetails,
                        iconContainerColor = colors.tertiaryContainer,
                        iconContentColor = colors.onTertiaryContainer,
                    )
                }

                SectionDivider()

                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceContainer.copy(alpha = 0.55f))
                            .padding(horizontal = 22.dp, vertical = 16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.set_footer_version),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = colors.onSurfaceVariant.copy(alpha = 0.75f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileHeaderBand(
    name: String,
    email: String,
    role: String?,
    imageUrl: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors =
                            listOf(
                                colors.primaryContainer.copy(alpha = 0.35f),
                                colors.surfaceContainerLow,
                            ),
                    ),
                )
                .padding(horizontal = 22.dp, vertical = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(colors.primaryContainer)
                    .border(width = 2.5.dp, color = colors.primary.copy(alpha = 0.35f), shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = stringResource(R.string.set_profile_avatar_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Spacer(modifier = Modifier.width(18.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = email,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (role != null) {
                Spacer(modifier = Modifier.height(4.dp))
                RoleBadge(text = role)
            }
        }
    }
}

@Composable
private fun RoleBadge(text: String) {
    Box(
        modifier =
            Modifier
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun SettingsSectionBlock(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 8.dp),
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
    )
}

@Composable
private fun ItemDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 82.dp, end = 22.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
    )
}

@Composable
private fun SettingsListItem(
    iconResId: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(44.dp)
                    .clip(IconBoxShape)
                    .background(iconContainerColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = null,
                tint = iconContentColor,
                modifier = Modifier.size(21.dp),
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            painter = painterResource(R.drawable.outline_arrow_back_24),
            contentDescription = null,
            tint = colors.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.size(18.dp).rotate(180f),
        )
    }
}
