package net.silentpixel.unhook.checklist

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The suggested swaps for Google apps, from `assets/replacements.json`: a first small set, our own
 * data. It supplies the effort the checklist sorts by, and an app listed here weighs more in the
 * score than a Google app that is not.
 */
@Serializable
data class Replacements(val replacements: List<Replacement>) {
    private val byPackage by lazy { replacements.associateBy { it.packageName } }

    fun find(packageName: String): Replacement? = byPackage[packageName]

    companion object {
        const val ASSET = "replacements.json"

        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String): Replacements = json.decodeFromString(serializer(), text)
    }
}

@Serializable
data class Replacement(
    val packageName: String,
    /** The alternatives, by name. Links and migration steps come with the replacement cards. */
    val swaps: List<String>,
    val effort: Effort,
    /** The day a person last checked this entry, as an ISO date. */
    val reviewed: String,
)

/**
 * How long a swap takes, in bands rather than minutes nobody measured. [divisor] is what the
 * checklist divides an item's points by: each band is twice the one before.
 */
@Serializable
enum class Effort(val divisor: Int) {
    FIVE_MINUTES(1),
    FIFTEEN_MINUTES(2),
    ONE_HOUR(4),
    HALF_A_DAY(8),
}
