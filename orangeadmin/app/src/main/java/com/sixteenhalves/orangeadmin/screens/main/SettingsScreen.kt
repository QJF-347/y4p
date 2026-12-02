package com.sixteenhalves.orangeadmin.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sixteenhalves.orangeadmin.R
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel

private val SectionShape = RoundedCornerShape(24.dp)
private val IconBoxShape = RoundedCornerShape(14.dp)

@Composable
fun SettingsScreen(
    onNavigateTheme: () -> Unit,
    onNavigateBiometrics: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigatePaymentSettings: () -> Unit,
    onNavigateAppDetails: () -> Unit,
    onNavigateAccountDetails: () -> Unit,
    mainViewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val user by mainViewModel.user.collectAsStateWithLifecycle()

    val userName = user?.name ?: "Admin User"
    val userEmail = user?.email ?: "admin@company.com"
    val userRole = user?.role?.lowercase()?.replaceFirstChar { it.uppercase() }
    // The v1 backend exposes no profile-update endpoint, so the avatar is display-only.
    val fallbackAvatarUrl = user?.avatar ?: "https://i.pravatar.cc/150?img=11"

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(scrollState)
                .padding(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 96.dp),
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Manage your preferences, payments and account.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(24.dp))

        ProfileCard(
            name = userName,
            email = userEmail,
            role = userRole,
            imageUrl = fallbackAvatarUrl,
        )

        Spacer(modifier = Modifier.height(28.dp))

        SettingsSection(title = "Preferences") {
            SettingsListItem(
                iconResId = R.drawable.outline_format_paint_24,
                title = "Theme",
                subtitle = "Light / Dark / System Default",
                onClick = onNavigateTheme,
            )
            SettingsDivider()
            SettingsListItem(
                iconResId = R.drawable.outline_add_alert_24,
                title = "Notifications",
                subtitle = "Alerts for important store events",
                onClick = onNavigateNotifications,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SettingsSection(title = "Store") {
            SettingsListItem(
                iconResId = R.drawable.baseline_storefront_24,
                title = "Payment Settings",
                subtitle = "M-Pesa / Daraja details (stored on this device)",
                onClick = onNavigatePaymentSettings,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SettingsSection(title = "Account") {
            SettingsListItem(
                iconResId = R.drawable.outline_manage_accounts_24,
                title = "Manage your Account",
                subtitle = "Delete / log out from your account",
                onClick = onNavigateAccountDetails,
            )
            SettingsDivider()
            SettingsListItem(
                iconResId = R.drawable.baseline_info_24,
                title = "App Details",
                subtitle = "Version 1.0.0",
                onClick = onNavigateAppDetails,
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Orange Admin · Version 1.0.0",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
        )
    }
}

@Composable
private fun ProfileCard(
    name: String,
    email: String,
    role: String?,
    imageUrl: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = SectionShape,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer)
                        .border(width = 2.dp, color = colors.surfaceContainerLow, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Profile Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.onSurface,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                if (role != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    RoleBadge(text = role)
                }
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
                .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp, bottom = 10.dp),
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = SectionShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 78.dp, end = 20.dp),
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(42.dp)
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
