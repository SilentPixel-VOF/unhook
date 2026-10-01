package net.silentpixel.unhook.scan

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The apps the last finished scan read, and when. Kept so the app reopens on its results: Android
 * stops an app in the background whenever it likes, and a scan takes up to half a minute
 * (PROGRESS.md, 2026-10-01). The apps are kept rather than the findings, so a restored scan is
 * sorted and scored with the data this build carries.
 */
@Serializable
data class SavedScan(
    /** When the scan finished, in milliseconds since 1970. */
    val takenAt: Long,
    val apps: List<InstalledApp>,
) {
    fun encode(): String = json.encodeToString(serializer(), this)

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun decode(text: String): SavedScan = json.decodeFromString(serializer(), text)
    }
}

/** Where the last scan is kept. An interface so the rules can be tested. */
interface LastScanStore {
    /** The last scan saved; null when there is none. Throws when it cannot be read. */
    suspend fun load(): SavedScan?

    /** Replaces the last scan. Throws when it could not be saved. */
    suspend fun save(scan: SavedScan)
}
