package com.sixteenhalves.orangeadmin.screens.main

import androidx.compose.runtime.Composable
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel

@Composable
fun InventoryScreen(
    onNewBranch: () -> Unit,
    onNavigateAddNewItem: () -> Unit,
    onNavigateBranch: () -> Unit,
    mainViewModel: MainViewModel,
) {
    PopulatedInventory(
        onNavigateAddNewItem = onNavigateAddNewItem,
        onNavigateBranches = onNavigateBranch,
        mainViewModel = mainViewModel,
    )
}
