package com.booker

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.booker.core.navigation.AuthNavigationEffect
import com.booker.core.navigation.BookerNavHost
import com.booker.domain.model.AuthState

@Composable
fun BookerApp(authState: AuthState) {
    val navController = rememberNavController()

    AuthNavigationEffect(navController = navController, authState = authState)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        BookerNavHost(navController = navController)
    }
}
