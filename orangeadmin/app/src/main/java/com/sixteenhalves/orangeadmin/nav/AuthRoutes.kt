package com.sixteenhalves.orangeadmin.nav

import androidx.navigation3.runtime.EntryProviderScope
import com.sixteenhalves.orangeadmin.screens.onboarding.AuthLandingScreen
import com.sixteenhalves.orangeadmin.screens.onboarding.ForgotPasswordScreen
import com.sixteenhalves.orangeadmin.screens.onboarding.LoginScreen
import com.sixteenhalves.orangeadmin.viewmodels.AuthViewModel
import com.sixteenhalves.orangeadmin.viewmodels.MainViewModel
import kotlinx.serialization.Serializable

@Serializable
sealed interface AuthRoutes : AppRoute {
    @Serializable
    data object AuthLandingRoute : AuthRoutes

    @Serializable
    data object ForgotPassword : AuthRoutes

    @Serializable
    data object LoginScreenRoute : AuthRoutes


    fun EntryProviderScope<AppRoute>.authGraph(
        backStack: MutableList<AppRoute>,
        mainViewModel: MainViewModel,
        authViewModel: AuthViewModel,
    ) {
        entry<AuthLandingRoute> {
            AuthShell(mainViewModel = mainViewModel) {
                AuthLandingScreen(
                    onLogin = { backStack.add(LoginScreenRoute) },
                )
            }
        }
        entry<LoginScreenRoute> {
            AuthShell(mainViewModel = mainViewModel) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onForgot = { backStack.add(ForgotPassword) },
                )
            }
        }
        entry<ForgotPassword> {
            AuthShell(mainViewModel = mainViewModel) {
                ForgotPasswordScreen(onClick = {
                    backStack.add(LoginScreenRoute)
                })
            }
        }
    }
}
