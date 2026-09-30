package net.silentpixel.unhook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// The two schemes the app draws with, named so ContrastTest can hold every pair on screen to WCAG
// 2.2 AA. Material's baseline values until the app has its own palette; a new palette changes
// these and the test says whether it still passes. No dynamic colour: a wallpaper-derived palette
// could not be tested.
val LightColors: ColorScheme = lightColorScheme()
val DarkColors: ColorScheme = darkColorScheme()

@Composable
fun UnhookTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
