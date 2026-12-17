package com.booker.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.booker.domain.model.AuthState

/**
 * Keeps the screen in sync with the authentication state, in both directions:
 *  - signed out (log out, revoked session) while on a private screen -> Login
 *  - signed in (email, register or Google) while on a login screen -> Home
 * The back stack is cleared each time, so Back can never return to a screen the user shouldn't see.
 */
@Composable
fun AuthNavigationEffect(
    navController: NavHostController,
    authState: AuthState,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route

    LaunchedEffect(authState, route) {
        when {
            authState is AuthState.Unauthenticated && isPrivateRoute(route) -> {
                navController.navigate(Screen.Login.route) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
            authState is AuthState.Authenticated && isAuthRoute(route) -> {
                navController.navigate(Screen.Main.route) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }
}
