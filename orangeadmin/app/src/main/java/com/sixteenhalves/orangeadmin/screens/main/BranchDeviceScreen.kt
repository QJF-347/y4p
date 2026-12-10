package com.sixteenhalves.orangeadmin.screens.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sixteenhalves.orangeadmin.R
import com.sixteenhalves.orangeadmin.components.shared.QrCodeImage
import com.sixteenhalves.orangeadmin.components.shared.SharedTextField
import com.sixteenhalves.orangeadmin.repository.DeviceRegistration
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel

@Composable
fun BranchDeviceScreen(
    mainViewModel: MainViewModel,
    branchId: String,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    canManage: Boolean = true,
) {
    var deviceName by remember { mutableStateOf("") }
    var registration by remember { mutableStateOf<DeviceRegistration?>(null) }
    val context = LocalContext.current

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.bds_add_pos_device),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.bdv_subtitle),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(modifier = Modifier.height(32.dp))

        SharedTextField(
            value = deviceName,
            onValueChange = { deviceName = it },
            label = stringResource(R.string.bdv_device_name_label),
            placeHolderText = stringResource(R.string.bdv_device_name_placeholder),
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (canManage) {
            Button(
                onClick = {
                    mainViewModel.registerDevice(
                        branchId = branchId,
                        name = deviceName.trim(),
                        onRegistered = { registration = it },
                    )
                },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                enabled = deviceName.isNotBlank() && registration == null,
            ) {
                Text(stringResource(R.string.bdv_register_device), style = MaterialTheme.typography.titleMedium)
            }
        } else {
            Text(
                text = stringResource(R.string.bdv_read_only),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }

    registration?.let { device ->
        AlertDialog(
            onDismissRequest = {
                registration = null
                onSave()
            },
            title = {
                Text(
                    text = stringResource(R.string.bdv_device_registered),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                val shareText = device.shareText()
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.bdv_registered_instructions),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    QrCodeImage(
                        content = shareText,
                        modifier =
                            Modifier
                                .size(200.dp)
                                .align(Alignment.CenterHorizontally),
                    )
                    Text(
                        text =
                            stringResource(
                                R.string.bdv_device_details,
                                device.code,
                                device.token,
                                device.deviceId,
                                device.branchId,
                            ),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText(context.getString(R.string.bdv_clipboard_label), shareText))
                                Toast.makeText(context, context.getString(R.string.bdv_credentials_copied), Toast.LENGTH_SHORT).show()
                            },
                        ) {
                            Text(stringResource(R.string.bdv_copy_details))
                        }
                        TextButton(onClick = { context.shareDeviceDetails(shareText) }) {
                            Text(stringResource(R.string.bdv_share))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        registration = null
                        onSave()
                    },
                ) {
                    Text(stringResource(R.string.bdv_done))
                }
            },
        )
    }
}

private const val BACKEND_URL = "https://y4p.onrender.com"

/**
 * The block POS setup understands: it is copied to the clipboard, sent through
 * the share sheet and encoded in the QR code, and parsed by the POS app.
 */
internal fun DeviceRegistration.shareText(): String =
    "Backend URL: $BACKEND_URL\n" +
        "Device token: $token\n" +
        "Device id: $deviceId\n" +
        "Branch id: $branchId"

private fun Context.shareDeviceDetails(text: String) {
    val send =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.bdv_share_subject))
            putExtra(Intent.EXTRA_TEXT, text)
        }
    startActivity(Intent.createChooser(send, getString(R.string.bdv_share_chooser)))
}
