package me.bmax.apatch.ui.theme

import android.content.SharedPreferences
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import me.bmax.apatch.ui.webui.MonetColorsProvider.UpdateCss
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/**
 * Miuix-only application theme.
 *
 * The UI style is no longer selectable: every screen is rendered with the
 * Miuix (HyperOS-like) design language, so this composable is the single
 * theme entry point of the app.
 */
@Composable
fun APatchTheme(
    colorMode: Int = 0,
    keyColor: Color? = null,
    content: @Composable () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val controller = when (colorMode) {
        1 -> ThemeController(ColorSchemeMode.Light)
        2 -> ThemeController(ColorSchemeMode.Dark)
        3 -> ThemeController(ColorSchemeMode.MonetSystem, keyColor = keyColor, isDark = isDark)
        4 -> ThemeController(ColorSchemeMode.MonetLight, keyColor = keyColor)
        5 -> ThemeController(ColorSchemeMode.MonetDark, keyColor = keyColor)
        else -> ThemeController(ColorSchemeMode.System)
    }
    MiuixTheme(
        controller = controller,
        content = {
            UpdateCss()
            content()
        }
    )
}

data class AppThemeSettings(
    val colorMode: Int,
    val keyColor: Color?,
)

fun readAppThemeSettings(prefs: SharedPreferences): AppThemeSettings = AppThemeSettings(
    colorMode = prefs.getInt("color_mode", 0),
    keyColor = prefs.getInt("key_color", 0).takeIf { it != 0 }?.let { Color(it) },
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun APatchAppTheme(
    settings: AppThemeSettings,
    content: @Composable () -> Unit
) {
    val darkTheme = isInDarkTheme(settings.colorMode)

    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
    ) {
        APatchTheme(
            colorMode = settings.colorMode,
            keyColor = settings.keyColor,
            content = content,
        )
    }
}

@Composable
@ReadOnlyComposable
fun isInDarkTheme(themeMode: Int): Boolean {
    return when (themeMode) {
        1, 4 -> false  // Force light mode
        2, 5 -> true   // Force dark mode
        else -> isSystemInDarkTheme()  // Follow system (0 or default)
    }
}
