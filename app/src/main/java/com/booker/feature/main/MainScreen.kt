package com.booker.feature.main

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.booker.R
import com.booker.domain.model.Book
import com.booker.feature.home.HomeScreen
import com.booker.feature.library.LibraryScreen
import com.booker.feature.profile.ProfileScreen

/** The tabs of the bottom navigation bar. Explore is added later. */
private enum class MainTab(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    Home("tab_home", R.string.tab_home, Icons.Outlined.Home, Icons.Filled.Home),
    Library("tab_library", R.string.tab_library, Icons.Outlined.Book, Icons.Filled.Book),
    Profile("tab_profile", R.string.tab_profile, Icons.Outlined.Person, Icons.Filled.Person),
}

/** The signed-in app with its bottom navigation. The readers open on top of it, full screen. */
@Composable
fun MainScreen(onOpenBook: (Book) -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    fun openTab(tab: MainTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { openTab(tab) },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.icon,
                                contentDescription = null,
                            )
                        },
                        label = { Text(text = stringResource(tab.label)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainTab.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(MainTab.Home.route) {
                HomeScreen(
                    onOpenBook = onOpenBook,
                    onOpenLibrary = { openTab(MainTab.Library) },
                )
            }
            composable(MainTab.Library.route) {
                LibraryScreen(onOpenBook = onOpenBook)
            }
            composable(MainTab.Profile.route) {
                ProfileScreen()
            }
        }
    }
}
