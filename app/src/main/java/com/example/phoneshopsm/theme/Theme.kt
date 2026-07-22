package com.example.phoneshopsm.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.phoneshopsm.data.local.datastore.SessionManager

/**
 * Main application theme.
 * Supports system default, forced light, and forced dark mode.
 *
 * @param darkTheme Whether to use dark theme. Defaults to system preference.
 * @param content The composable content inside the theme.
 */
@Composable
fun PhoneShopSMTheme(
    sessionManager: SessionManager? = null,
    content: @Composable () -> Unit
) {
    val themeMode by sessionManager?.themeModeFlow?.collectAsState(initial = "System") ?: remember { mutableStateOf("System") }
    
    val darkTheme = when (themeMode) {
        "Light" -> false
        "Dark" -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography
    ) {
        ThemeBackground {
            content()
        }
    }
}
