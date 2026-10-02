package net.silentpixel.unhook.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * The icons the screens draw, from Material's own path data. Drawn here rather than taken from an
 * icon library: a handful of shapes do not earn a dependency, and every new one is a manifest to
 * read back (CLAUDE.md, "Hard constraints"). Each sits beside words that say the same thing, or
 * carries a content description.
 */
internal object UnhookIcons {
    val Back: ImageVector =
        icon(
            "Back",
            "M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z",
            mirrored = true,
        )
    val Open: ImageVector =
        icon("Open", "M10,6L8.59,7.41 13.17,12l-4.58,4.59L10,18l6,-6z", mirrored = true)
    val Expand: ImageVector = icon("Expand", "M16.59,8.59L12,13.17 7.41,8.59 6,10l6,6 6,-6z")
    val Search: ImageVector =
        icon(
            "Search",
            "M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.49,19l-4.99,-5zM9.5,14C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z",
        )
    val Clear: ImageVector =
        icon(
            "Clear",
            "M19,6.41L17.59,5 12,10.59 6.41,5 5,6.41 10.59,12 5,17.59 6.41,19 12,13.41 17.59,19 19,17.59 13.41,12z",
        )
    val Check: ImageVector = icon("Check", "M9,16.17L4.83,12l-1.42,1.41L9,19 21,7l-1.41,-1.41z")

    private fun icon(name: String, path: String, mirrored: Boolean = false): ImageVector =
        ImageVector.Builder(
                name = name,
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = mirrored,
            )
            .addPath(addPathNodes(path), fill = SolidColor(Color.Black))
            .build()
}
