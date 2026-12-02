package com.sixteenhalves.orangeadmin.nav

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.sixteenhalves.orangeadmin.components.shared.ErrorScreen
import com.sixteenhalves.orangeadmin.components.shared.LoadingSpinner
import com.sixteenhalves.orangeadmin.domain.ApplicationState
import com.sixteenhalves.orangeadmin.domain.EventManager
import com.sixteenhalves.orangeadmin.viewmodels.AuthViewModel
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel

@Composable
fun AppNav(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel(),
    mainViewModel: MainViewModel = hiltViewModel(),
) {
    val appState by mainViewModel.mainApplicationState.collectAsStateWithLifecycle()
    val authState by authViewModel.authApplicationState.collectAsStateWithLifecycle()
    
    val unifiedState = remember(appState, authState) {
        if (authState is ApplicationState.Authenticated) {
            authState
        } else if (authState is ApplicationState.Loading || authState is ApplicationState.Error) {
            authState
        } else {
            appState
        }
    }
    
    val backStack = remember(unifiedState is ApplicationState.Authenticated) {
        if (unifiedState is ApplicationState.Authenticated) {
            mutableStateListOf<AppRoute>(MainRoutes.HomeRoute)
        } else {
            mutableStateListOf<AppRoute>(AuthRoutes.AuthLandingRoute)
        }
    }
    val snackbarHostState = mainViewModel.snackbarHostState

    LaunchedEffect(unifiedState is ApplicationState.Authenticated) {
        if (unifiedState is ApplicationState.Authenticated) {
            // Reload the account here too: when the app reaches this state from a
            // login, MainViewModel.init already ran without a session, leaving
            // isOwner false until the process restarts.
            mainViewModel.refreshUser()
            mainViewModel.refreshAll()
        }
    }

    LaunchedEffect(Unit) {
        EventManager.channelFlow.collect { event ->
            when (event) {
                is EventManager.AppEvent.ShowEvent -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Long,
                    )
                }
                is EventManager.AppEvent.NavigateToEdit -> {
                    if (backStack.lastOrNull() != AuthRoutes.EditInformation) {
                        backStack.add(AuthRoutes.EditInformation)
                    }
                }
            }
        }
    }

    when (unifiedState) {
        is ApplicationState.Loading -> {
            LoadingSpinner()
        }
        is ApplicationState.Error -> {
            ErrorScreen(
                message = unifiedState.message,
                onRetry = { authViewModel.resetState() }
            )
        }
        else -> {
            // Do nothing
        }
    }
    
    if (unifiedState !is ApplicationState.Loading && unifiedState !is ApplicationState.Error) {
        NavDisplay(
            modifier = modifier,
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider =
                entryProvider {
                    when (unifiedState) {
                        is ApplicationState.Authenticated -> mainGraph(backStack, mainViewModel = mainViewModel)
                        else -> authGraph(backStack, mainViewModel = mainViewModel, authViewModel = authViewModel)
                    }
                },
            transitionSpec = {
            (
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> (fullWidth * 0.10f).toInt() },
                    animationSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing),
                ) + fadeIn(animationSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing))
            ) togetherWith (
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> (-fullWidth * 0.10f).toInt() },
                    animationSpec = tween(durationMillis = 280, easing = FastOutLinearInEasing),
                ) + fadeOut(animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing))
            )
        },
        popTransitionSpec = {
            (
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> (-fullWidth * 0.10f).toInt() },
                    animationSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing),
                ) + fadeIn(animationSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing))
            ) togetherWith (
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> (fullWidth * 0.10f).toInt() },
                    animationSpec = tween(durationMillis = 280, easing = FastOutLinearInEasing),
                ) + fadeOut(animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing))
            )
        },
        predictivePopTransitionSpec = { _ ->
            (
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> (-fullWidth * 0.10f).toInt() },
                    animationSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing),
                ) + fadeIn(animationSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing)) +
                    scaleIn(
                        initialScale = 0.95f,
                        animationSpec = tween(durationMillis = 280, easing = LinearOutSlowInEasing),
                    )
            ) togetherWith (
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> (fullWidth * 0.10f).toInt() },
                    animationSpec = tween(durationMillis = 280, easing = FastOutLinearInEasing),
                ) + fadeOut(animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing)) +
                    scaleOut(
                        targetScale = 0.92f,
                        animationSpec = tween(durationMillis = 280, easing = FastOutLinearInEasing),
                    )
            )
        },
    )
    }
}
