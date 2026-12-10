package com.sixteenhalves.orangeadmin.screens.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sixteenhalves.orangeadmin.R
import com.sixteenhalves.orangeadmin.components.shared.SharedTextField

@Composable
fun BranchLocationScreen(
    onComplete: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var county by remember { mutableStateOf("") }
    var constituency by remember { mutableStateOf("") }
    var ward by remember { mutableStateOf("") }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.bls_title),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.bls_subtitle),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(modifier = Modifier.height(32.dp))

        SharedTextField(
            value = county,
            onValueChange = { county = it },
            label = stringResource(R.string.bls_county_label),
            placeHolderText = stringResource(R.string.bls_county_placeholder),
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        SharedTextField(
            value = constituency,
            onValueChange = { constituency = it },
            label = stringResource(R.string.bls_constituency_label),
            placeHolderText = stringResource(R.string.bls_constituency_placeholder),
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        SharedTextField(
            value = ward,
            onValueChange = { ward = it },
            label = stringResource(R.string.bls_ward_label),
            placeHolderText = stringResource(R.string.bls_ward_placeholder),
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                onComplete(listOf(ward, constituency, county).joinToString(", ") { it.trim() })
            },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            enabled = county.isNotBlank() && constituency.isNotBlank() && ward.isNotBlank()
        ) {
            Text(stringResource(R.string.bls_save_branch), style = MaterialTheme.typography.titleMedium)
        }
    }
}

