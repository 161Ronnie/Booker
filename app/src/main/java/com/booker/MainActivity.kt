package com.booker

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.booker.core.ui.theme.BookerTheme
import com.booker.core.ui.theme.isDark
import com.booker.domain.model.ThemeMode
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must run before super.onCreate. Keeps the system splash up until the saved theme is
        // loaded, which avoids a flash of the wrong theme at launch.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { viewModel.themeMode.value == null }

        setContent {
            val savedThemeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val authState by viewModel.authState.collectAsStateWithLifecycle()
            val themeMode = savedThemeMode ?: ThemeMode.SYSTEM
            val isDark = themeMode.isDark(isSystemInDarkTheme())

            // Keep status/navigation bar icon colours readable when the chosen
            // app theme differs from the system theme.
            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT,
                    ) { isDark },
                    navigationBarStyle = SystemBarStyle.auto(
                        LIGHT_NAV_SCRIM,
                        DARK_NAV_SCRIM,
                    ) { isDark },
                )
                onDispose {}
            }

            BookerTheme(themeMode = themeMode) {
                BookerApp(authState = authState)
            }
        }
    }

    private companion object {
        // Only visible with 3-button navigation; gesture navigation stays transparent.
        val LIGHT_NAV_SCRIM = Color.argb(0xE6, 0xFF, 0xFF, 0xFF)
        val DARK_NAV_SCRIM = Color.argb(0x80, 0x1A, 0x1A, 0x1D)
    }
}
