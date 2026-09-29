package net.silentpixel.unhook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Material's baseline schemes until the app's own palette tokens arrive with their contrast test
// (docs/quality-baseline.md, row 4). No dynamic colour: a wallpaper-derived palette could not be
// held to WCAG 2.2 AA by a test.
@Composable
fun UnhookTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme(),
        content = content,
    )
}
