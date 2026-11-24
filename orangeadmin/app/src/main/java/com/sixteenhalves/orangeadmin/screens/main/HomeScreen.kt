package com.sixteenhalves.orangeadmin.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel,
    onNewBranch: () -> Unit,
) {
    val branches by mainViewModel.branches.collectAsStateWithLifecycle()
    val isLoading by mainViewModel.isLoadingBranches.collectAsStateWithLifecycle()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        if (!isLoading && branches.isEmpty()) {
            EmptyDashboard(onNewBranch = onNewBranch)
        } else {
            PopulatedDashboard(mainViewModel = mainViewModel)
        }
    }
}
