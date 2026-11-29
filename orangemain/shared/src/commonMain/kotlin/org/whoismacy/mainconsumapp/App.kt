package org.whoismacy.mainconsumapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import orangemain.shared.generated.resources.Res
import orangemain.shared.generated.resources.history
import orangemain.shared.generated.resources.inventory
import orangemain.shared.generated.resources.shopping_cart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import orangemain.shared.generated.resources.bedtime
import orangemain.shared.generated.resources.clear_day
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import org.whoismacy.mainconsumapp.data.repository.SettingsRepository
import org.whoismacy.mainconsumapp.data.sync.SyncService
import org.whoismacy.mainconsumapp.ui.navigation.Route
import org.whoismacy.mainconsumapp.ui.screens.checkout.CheckoutScreen
import org.whoismacy.mainconsumapp.ui.screens.history.HistoryScreen
import org.whoismacy.mainconsumapp.ui.screens.pos.PosScreen
import org.whoismacy.mainconsumapp.ui.screens.products.ProductsScreen
import org.whoismacy.mainconsumapp.ui.screens.setup.SetupScreen
import org.whoismacy.mainconsumapp.ui.theme.AppTheme
import org.whoismacy.mainconsumapp.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val settingsRepository: SettingsRepository = koinInject()
    val themeMode by settingsRepository.observeThemeMode().collectAsState(initial = ThemeMode.LIGHT)
    val appScope = rememberCoroutineScope()

    AppTheme(themeMode = themeMode) {
        Surface(modifier = Modifier.fillMaxSize()) {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            val isTopLevelRoute = currentDestination?.hierarchy?.any {
                it.hasRoute<Route.Pos>() || it.hasRoute<Route.Products>() || it.hasRoute<Route.History>()
            } == true

            val showBottomBar = isTopLevelRoute || currentDestination == null

            // Keep the till in step with the server: push local edits/sales, then
            // pull catalog and server-owned M-Pesa outcomes. Runs on launch and
            // every minute while the app is open. No-ops if not provisioned.
            val syncService: SyncService = koinInject()
            val syncScope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }
            LaunchedEffect(Unit) {
                while (true) {
                    syncService.syncCycle()
                    delay(60_000)
                }
            }

            // A manual Sync reports what happened — useful when sales don't reach
            // the admin dashboard, since push rejections are otherwise silent.
            val runManualSync: () -> Unit = {
                syncScope.launch {
                    val message = try {
                        val push = syncService.pushPending()
                        val pull = syncService.pull()
                        runCatching { syncService.heartbeat() }
                        when {
                            !push.configured -> "This till is not set up — open Device setup."
                            push.failures.isNotEmpty() ->
                                "Pushed ${push.synced}/${push.attempted}, pulled ${pull.products} products. " +
                                    "First failure: ${push.failures.first()}"
                            else ->
                                "Pushed ${push.synced}/${push.attempted}, pulled ${pull.products} products."
                        }
                    } catch (e: Exception) {
                        "Sync failed: ${e.message ?: "network error"}"
                    }
                    snackbarHostState.showSnackbar(message)
                }
            }

            Scaffold(
                topBar = {
                    if (isTopLevelRoute) {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "Orange Main",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            actions = {
                                IconButton(
                                    onClick = {
                                        val nextMode = when (themeMode) {
                                            ThemeMode.LIGHT -> ThemeMode.DARK
                                            ThemeMode.DARK -> ThemeMode.LIGHT
                                        }
                                        appScope.launch {
                                            settingsRepository.setThemeMode(nextMode)
                                        }
                                    }
                                ) {
                                    val icon = when (themeMode) {
                                        ThemeMode.LIGHT -> Res.drawable.clear_day
                                        ThemeMode.DARK -> Res.drawable.bedtime
                                    }
                                    Icon(painter = painterResource(icon), contentDescription = null)
                                }
                                TextButton(onClick = runManualSync) {
                                    Text(
                                        text = "Sync",
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                TextButton(onClick = { navController.navigate(Route.Setup) { launchSingleTop = true } }) {
                                    Text(
                                        text = "Setup",
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        )
                    }
                },
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showBottomBar) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp
                        ) {
                            NavigationBarItem(
                                icon = { Icon(painterResource(Res.drawable.shopping_cart), contentDescription = "POS") },
                                label = { Text("POS", fontWeight = FontWeight.SemiBold) },
                                selected = currentDestination?.hierarchy?.any { it.hasRoute<Route.Pos>() } == true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                onClick = {
                                    navController.navigate(Route.Pos) {
                                        popUpTo(navController.graph.findStartDestination().route ?: "") {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                            NavigationBarItem(
                                icon = { Icon(painterResource(Res.drawable.inventory), contentDescription = "Products") },
                                label = { Text("Products", fontWeight = FontWeight.SemiBold) },
                                selected = currentDestination?.hierarchy?.any { it.hasRoute<Route.Products>() } == true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                onClick = {
                                    navController.navigate(Route.Products) {
                                        popUpTo(navController.graph.findStartDestination().route ?: "") {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                            NavigationBarItem(
                                icon = { Icon(painterResource(Res.drawable.history), contentDescription = "History") },
                                label = { Text("History", fontWeight = FontWeight.SemiBold) },
                                selected = currentDestination?.hierarchy?.any { it.hasRoute<Route.History>() } == true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                onClick = {
                                    navController.navigate(Route.History) {
                                        popUpTo(navController.graph.findStartDestination().route ?: "") {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Route.Pos,
                    modifier = Modifier.padding(innerPadding).fillMaxSize()
                ) {
                    composable<Route.Pos> {
                        PosScreen(
                            onNavigateToCheckout = { totalAmount -> navController.navigate(Route.Checkout(totalAmount)) }
                        )
                    }
                    composable<Route.Checkout> { backStackEntry ->
                        val checkout = backStackEntry.toRoute<Route.Checkout>()
                        CheckoutScreen(
                            totalAmount = checkout.totalAmount,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable<Route.Products> {
                        ProductsScreen()
                    }
                    composable<Route.History> {
                        HistoryScreen()
                    }
                    composable<Route.Setup> {
                        SetupScreen(onNavigateBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
