package com.booker.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.booker.domain.model.BookFormat
import com.booker.feature.auth.forgot.ForgotPasswordScreen
import com.booker.feature.auth.login.LoginScreen
import com.booker.feature.auth.onboarding.OnboardingScreen
import com.booker.feature.auth.register.RegisterScreen
import com.booker.feature.auth.splash.SplashDestination
import com.booker.feature.auth.splash.SplashScreen
import com.booker.feature.main.MainScreen
import com.booker.feature.reader.epub.EpubReaderScreen
import com.booker.feature.reader.pdf.PdfReaderScreen

private val bookIdArgument = listOf(navArgument("bookId") { type = NavType.StringType })

@Composable
fun BookerNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Splash.route,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigate = { destination ->
                    val target = when (destination) {
                        SplashDestination.Onboarding -> Screen.Onboarding.route
                        SplashDestination.Login -> Screen.Login.route
                        SplashDestination.Home -> Screen.Main.route
                    }
                    navController.navigate(target) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onRegisterClick = { navController.navigate(Screen.Register.route) },
                onForgotPasswordClick = { navController.navigate(Screen.ForgotPassword.route) },
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Main.route) {
            MainScreen(
                onOpenBook = { book ->
                    val route = when (book.format) {
                        BookFormat.PDF -> Screen.PdfReader.createRoute(book.id)
                        BookFormat.EPUB -> Screen.EpubReader.createRoute(book.id)
                    }
                    navController.navigate(route)
                },
            )
        }

        composable(Screen.PdfReader.route, arguments = bookIdArgument) {
            PdfReaderScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.EpubReader.route, arguments = bookIdArgument) {
            EpubReaderScreen(onBack = { navController.popBackStack() })
        }
    }
}
