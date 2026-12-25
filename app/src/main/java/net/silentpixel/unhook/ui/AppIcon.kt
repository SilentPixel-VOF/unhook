package net.silentpixel.unhook.ui

import android.content.pm.PackageManager
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * An app's own icon, beside its name, so a row can be found by sight in a long list. Read from
 * Android when the row is first drawn (it needs no permission beyond the one the scan has), off the
 * main thread, and kept in a small cache. It is decorative: the name beside it says which app it
 * is, so a screen reader skips it. An app Android gives no icon for (one removed since the scan, or
 * hidden from other apps) keeps a plain circle, so the names stay in line.
 */
@Composable
internal fun AppIcon(packageName: String, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val context = LocalContext.current
    val px = with(LocalDensity.current) { size.roundToPx() }
    val icon by
        produceState(AppIcons.cached(packageName, px), packageName, px) {
            if (value == null) {
                value =
                    withContext(Dispatchers.IO) {
                        AppIcons.load(context.packageManager, packageName, px)
                    }
            }
        }
    Box(modifier.size(size)) {
        val loaded = icon
        if (loaded != null) {
            Image(loaded, contentDescription = null, modifier = Modifier.fillMaxSize())
        } else {
            Box(
                Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
            )
        }
    }
}

private object AppIcons {
    /**
     * An eighth of the app's memory, the usual share for a bitmap cache: on a phone with a 256 MB
     * heap that is some 550 icons at 40 dp on a 3x screen (58 KB each), a phone's worth of rows.
     */
    private val cache =
        object :
            LruCache<String, ImageBitmap>(
                (Runtime.getRuntime().maxMemory() / 8)
                    .coerceIn(4L * 1024 * 1024, 32L * 1024 * 1024)
                    .toInt()
            ) {
            override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4
        }

    fun cached(packageName: String, px: Int): ImageBitmap? = cache.get("$packageName@$px")

    fun load(packageManager: PackageManager, packageName: String, px: Int): ImageBitmap? =
        try {
            packageManager.getApplicationIcon(packageName).toBitmap(px, px).asImageBitmap().also {
                cache.put("$packageName@$px", it)
            }
        } catch (e: Exception) {
            null
        }
}
