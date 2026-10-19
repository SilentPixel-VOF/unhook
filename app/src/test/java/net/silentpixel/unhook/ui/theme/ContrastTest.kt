package net.silentpixel.unhook.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WCAG 2.2 AA for every colour pair the app draws, in both themes (CLAUDE.md, "House style"): 4.5:1
 * for text (1.4.3), 3:1 for the parts of a control people need to see to use it (1.4.11). As in
 * TailMeds' contrast test, the pairs are the real ones: when a screen starts drawing a new pair, it
 * joins the list.
 */
class ContrastTest {

    private data class ColorPair(
        val what: String,
        val foreground: Color,
        val background: Color,
        val min: Double,
    )

    private fun pairs(s: ColorScheme) =
        listOf(
            // Scaffold draws the background; Text defaults to onBackground/onSurface on it.
            ColorPair("text on background", s.onBackground, s.background, 4.5),
            ColorPair("text on surface", s.onSurface, s.surface, 4.5),
            // Button: its label on its fill, and the fill against the page.
            ColorPair("button label", s.onPrimary, s.primary, 4.5),
            ColorPair("button against the page", s.primary, s.background, 3.0),
            // OutlinedButton: primary label on the page, outline as its edge.
            ColorPair("outlined button label", s.primary, s.background, 4.5),
            ColorPair("outlined button edge", s.outline, s.background, 3.0),
            // LinearProgressIndicator: the bar against its track and the page.
            ColorPair("progress bar on its track", s.primary, s.surfaceContainerHighest, 3.0),
            // Secondary lines (points, package names, notes) on the page and in an outlined card,
            // whose fill is the surface.
            ColorPair("secondary text on surface", s.onSurfaceVariant, s.surface, 4.5),
            // The account card: its text, secondary text, buttons and the checkbox.
            ColorPair("text on a filled card", s.onSurface, s.surfaceContainer, 4.5),
            ColorPair(
                "secondary text on a filled card",
                s.onSurfaceVariant,
                s.surfaceContainer,
                4.5,
            ),
            ColorPair("button against a filled card", s.primary, s.surfaceContainer, 3.0),
            ColorPair(
                "checkbox edge on a filled card",
                s.onSurfaceVariant,
                s.surfaceContainer,
                3.0,
            ),
            ColorPair("checkbox label on a filled card", s.onSurface, s.surfaceContainer, 4.5),
            ColorPair("checked checkbox tick", s.onPrimary, s.primary, 3.0),
            // Tabs and the app bar: the selected tab in primary, the others in onSurfaceVariant,
            // and "Show" and "Hide" on the surface.
            ColorPair("selected tab label", s.primary, s.surface, 4.5),
            ColorPair("other tab label", s.onSurfaceVariant, s.surface, 4.5),
            ColorPair("link text on surface", s.primary, s.surface, 4.5),
            // The search field: its label and icons in onSurfaceVariant (above), its edge in
            // outline.
            ColorPair("search field edge", s.outline, s.surface, 3.0),
            // A selected filter chip: its label and tick on its fill. The tick and the words carry
            // the choice, so the fill against the page is not a pair that has to pass.
            ColorPair(
                "selected filter chip label",
                s.onSecondaryContainer,
                s.secondaryContainer,
                4.5,
            ),
            // A step's number in its circle, the score card's text and a row's points badge.
            ColorPair("step number", s.onPrimaryContainer, s.primaryContainer, 4.5),
            // A row's advice and a report row's verdict, in the brand colour on the row's fill.
            ColorPair("advice on a row", s.primary, s.surfaceContainer, 4.5),
            // The score's comparison, the switch report's count tiles and the chosen setup: text
            // and the radio button on the lightest fill.
            ColorPair("text on a tile", s.onSurface, s.surfaceContainerLowest, 4.5),
            ColorPair(
                "secondary text on a tile",
                s.onSurfaceVariant,
                s.surfaceContainerLowest,
                4.5,
            ),
            ColorPair("radio button on a tile", s.primary, s.surfaceContainerLowest, 3.0),
        )

    private fun ratio(a: Color, b: Color): Double {
        val l1 = a.luminance().toDouble()
        val l2 = b.luminance().toDouble()
        return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
    }

    private fun check(name: String, scheme: ColorScheme) {
        val failures =
            pairs(scheme).mapNotNull { p ->
                val r = ratio(p.foreground, p.background)
                if (r + 1e-9 < p.min)
                    "%s %s: %.2f:1, needs %.1f:1"
                        .format(java.util.Locale.ROOT, name, p.what, r, p.min)
                else null
            }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test fun `light theme meets WCAG AA`() = check("light", LightColors)

    @Test fun `dark theme meets WCAG AA`() = check("dark", DarkColors)

    @Test
    fun `the ratio is computed the WCAG way`() {
        // Black on white is 21:1 by definition; a test of the tool before trusting it.
        val r = ratio(Color.Black, Color.White)
        assertTrue("black on white was $r", r in 20.99..21.01)
    }
}
