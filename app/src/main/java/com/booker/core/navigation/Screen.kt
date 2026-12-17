package com.booker.core.navigation

/** All top-level navigation destinations. */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object ForgotPassword : Screen("forgot_password")

    /** The signed-in app: bottom navigation with Home, Library and Profile. */
    data object Main : Screen("main")

    data object PdfReader : Screen("reader/pdf/{bookId}") {
        fun createRoute(bookId: String) = "reader/pdf/$bookId"
    }

    data object EpubReader : Screen("reader/epub/{bookId}") {
        fun createRoute(bookId: String) = "reader/epub/$bookId"
    }
}

/** Screens a signed-out user is allowed to see after the splash. */
fun isAuthRoute(route: String?): Boolean =
    route == Screen.Login.route ||
        route == Screen.Register.route ||
        route == Screen.ForgotPassword.route

/** Screens that need a signed-in user: the main app and the readers. */
fun isPrivateRoute(route: String?): Boolean =
    route == Screen.Main.route || route?.startsWith("reader/") == true
