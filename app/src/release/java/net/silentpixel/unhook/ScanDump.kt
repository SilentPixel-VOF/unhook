package net.silentpixel.unhook

import android.content.Context
import net.silentpixel.unhook.scan.ScanState

/** The release twin of the debug build's dump: a release build writes no list of apps anywhere. */
object ScanDump {
    @Suppress("UNUSED_PARAMETER") fun write(context: Context, done: ScanState.Done) = Unit
}
