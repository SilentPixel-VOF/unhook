package net.silentpixel.unhook.scan

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Google's trackers from the Exodus Privacy tracker list, from `assets/google-trackers.json`. That
 * file is a filtered copy of Exodus' database, so it stays under the Open Database License with its
 * attribution (its `_licence`); the app shows the attribution wherever tracker results appear.
 */
@Serializable
data class GoogleTrackers(val trackers: List<Tracker>) {
    companion object {
        const val ASSET = "google-trackers.json"

        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String): GoogleTrackers = json.decodeFromString(serializer(), text)
    }
}

@Serializable
data class Tracker(
    /** Exodus' id, so an entry can be traced to its source. */
    val id: Int,
    val name: String,
    /** Exodus' code signature: alternatives separated by `|`, searched for in class names. */
    val codeSignature: String,
    val website: String,
    /** Why the tracker counts as Google's, in words a reader can check. */
    val ownerEvidence: String,
)
