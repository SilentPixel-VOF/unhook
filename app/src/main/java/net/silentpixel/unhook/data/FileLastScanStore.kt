package net.silentpixel.unhook.data

import android.content.Context
import java.io.File
import java.io.IOException
import net.silentpixel.unhook.scan.LastScanStore
import net.silentpixel.unhook.scan.SavedScan

/**
 * [LastScanStore] as one JSON file in the app's private storage, on the phone only: the app has no
 * network permission and its data is excluded from backups (AndroidManifest.xml). It lists the
 * phone's apps, so it never goes anywhere shared. Blocking: call it off the main thread.
 */
class FileLastScanStore(context: Context) : LastScanStore {

    private val file = File(context.applicationContext.filesDir, FILE)

    override suspend fun load(): SavedScan? =
        if (file.exists()) SavedScan.decode(file.readText()) else null

    override suspend fun save(scan: SavedScan) {
        // Written beside it and renamed over it, so a scan cut off halfway never replaces a whole
        // one.
        val next = File(file.parentFile, "$FILE.new")
        next.writeText(scan.encode())
        if (!next.renameTo(file)) throw IOException("The scan could not be saved")
    }

    private companion object {
        const val FILE = "last-scan.json"
    }
}
