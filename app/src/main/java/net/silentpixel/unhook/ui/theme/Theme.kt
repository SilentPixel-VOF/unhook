package net.silentpixel.unhook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// The two schemes the app draws with, named so ContrastTest can hold every pair on screen to WCAG
// 2.2 AA. A green family around the launcher icon's tile (#1B4332, which is the dark theme's
// primary container), with neutrals tinted towards it; a change here is checked by that test. No
// dynamic colour: a wallpaper-derived palette could not be tested.
val LightColors: ColorScheme =
    lightColorScheme(
        primary = Color(0xFF2D6A4F),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFB7E4C7),
        onPrimaryContainer = Color(0xFF0B2A1C),
        inversePrimary = Color(0xFF95D5B2),
        secondary = Color(0xFF4E6356),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD0E8D8),
        onSecondaryContainer = Color(0xFF0B1F14),
        tertiary = Color(0xFF3B6470),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFBFE9F7),
        onTertiaryContainer = Color(0xFF001F27),
        background = Color(0xFFF7FAF7),
        onBackground = Color(0xFF181D1A),
        surface = Color(0xFFF7FAF7),
        onSurface = Color(0xFF181D1A),
        surfaceVariant = Color(0xFFDCE5DD),
        onSurfaceVariant = Color(0xFF414943),
        surfaceTint = Color(0xFF2D6A4F),
        inverseSurface = Color(0xFF2D322E),
        inverseOnSurface = Color(0xFFEEF2ED),
        outline = Color(0xFF717973),
        outlineVariant = Color(0xFFC0C9C1),
        surfaceBright = Color(0xFFF7FAF7),
        surfaceDim = Color(0xFFD7DBD7),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF1F5F1),
        surfaceContainer = Color(0xFFEBEFEB),
        surfaceContainerHigh = Color(0xFFE5EAE5),
        surfaceContainerHighest = Color(0xFFE0E4E0),
    )

val DarkColors: ColorScheme =
    darkColorScheme(
        primary = Color(0xFF95D5B2),
        onPrimary = Color(0xFF003822),
        primaryContainer = Color(0xFF1B4332),
        onPrimaryContainer = Color(0xFFB7E4C7),
        inversePrimary = Color(0xFF2D6A4F),
        secondary = Color(0xFFB4CCBC),
        onSecondary = Color(0xFF1F352A),
        secondaryContainer = Color(0xFF364B3F),
        onSecondaryContainer = Color(0xFFD0E8D8),
        tertiary = Color(0xFFA3CDDB),
        onTertiary = Color(0xFF033541),
        tertiaryContainer = Color(0xFF224C58),
        onTertiaryContainer = Color(0xFFBFE9F7),
        background = Color(0xFF101411),
        onBackground = Color(0xFFDFE4DF),
        surface = Color(0xFF101411),
        onSurface = Color(0xFFDFE4DF),
        surfaceVariant = Color(0xFF414943),
        onSurfaceVariant = Color(0xFFC0C9C1),
        surfaceTint = Color(0xFF95D5B2),
        inverseSurface = Color(0xFFDFE4DF),
        inverseOnSurface = Color(0xFF2D322E),
        outline = Color(0xFF8A938C),
        outlineVariant = Color(0xFF414943),
        surfaceBright = Color(0xFF353A36),
        surfaceDim = Color(0xFF101411),
        surfaceContainerLowest = Color(0xFF0B0F0C),
        surfaceContainerLow = Color(0xFF181D1A),
        surfaceContainer = Color(0xFF1C211E),
        surfaceContainerHigh = Color(0xFF262B28),
        surfaceContainerHighest = Color(0xFF313632),
    )

@Composable
fun UnhookTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
