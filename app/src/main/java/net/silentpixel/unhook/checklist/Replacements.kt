package net.silentpixel.unhook.checklist

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * What Unhook advises for a Google app, from `assets/replacements.json`: our own data, and every
 * entry a published claim that a person reviewed (PROGRESS.md, 2026-09-30). An entry supplies the
 * text of the app's card, the effort the checklist sorts by, and through its [Verdict] what the app
 * weighs in the score.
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

/** What the advice comes down to. An app without an entry has no verdict: "No advice yet". */
@Serializable
enum class Verdict {
    /** Another app does the job: the entry names it and how to move over. */
    SWAP,
    /** Nothing to move: the app can be disabled, and the entry says what is lost. */
    DISABLE,
    /** Better left in place, and the entry says why. It weighs [Weights.LEFT_IN_PLACE]. */
    LEAVE,
    /** Play services and what belongs to it: other apps lean on it, so it goes after the rest. */
    LAST,
}

@Serializable
data class Replacement(
    val packageName: String,
    val verdict: Verdict,
    /** How long moving over takes. Set for a [Verdict.SWAP], and only for one. */
    val effort: Effort? = null,
    /**
     * What takes longer than [effort], in a sentence the card shows after it. Only with [effort].
     */
    val effortNote: String? = null,
    /**
     * The job belongs to the phone (a keyboard, an app store), so "Only on Android" tells nothing
     * and the card leaves that line out. Only a [Verdict.SWAP] sets it.
     */
    val phoneOnly: Boolean = false,
    /** Why to swap it, to leave it, or to do it last. Not set for a [Verdict.DISABLE]. */
    val why: String? = null,
    /**
     * The Google app keeps the user's data (mail, photos, places, history) in the Google account,
     * as [why] says. Only a [Verdict.SWAP] sets it, and only then does it weigh
     * [Weights.LISTED_GOOGLE_APP]; a swap that holds nothing weighs as any other Google app.
     */
    val holdsData: Boolean = false,
    /** One to five for a [Verdict.SWAP], none otherwise. */
    val alternatives: List<Alternative> = emptyList(),
    /** Moving your data over, in order. Empty until the steps have been checked on a phone. */
    val steps: List<String> = emptyList(),
    /** What stops working once the Google app is disabled. */
    val whenDisabled: String? = null,
    /**
     * For a [Verdict.LAST]: the features built into it that go with it, each with what replaces it,
     * so disabling it does not cost something the user never knew it held.
     */
    val loses: List<Loss> = emptyList(),
    /** The day a person last checked this entry, as an ISO date. */
    val reviewed: String,
) {
    /**
     * The alternatives as the card, the row and the export list them: the ones that replace the
     * most first, in the data file's order within a rating, so the best fit is read first.
     */
    val ranked: List<Alternative>
        get() = alternatives.byCoverage()

    /** The alternatives by name, in [ranked] order, as the checklist row lists them. */
    val swaps: List<String>
        get() = ranked.map { it.name }
}

@Serializable
data class Alternative(
    val name: String,
    /** One or two sentences: what it is, and what it does not do. */
    val note: String,
    val links: List<Link>,
    /**
     * Where else it runs besides Android; empty for Android only. Required in the data file
     * (ReplacementsTest), so "only on Android" is a claim someone checked, not a field left out.
     */
    val platforms: List<Platform>? = null,
    /**
     * What the Google app does that this one does not, when that is worth knowing before the swap;
     * null when nothing stood out. A published claim like the rest, with its footing.
     */
    val missing: String? = null,
    /**
     * How much of the Google app's job it takes over, so a user sees at a glance which one fits.
     * Required in the data file (ReplacementsTest), and anything short of [Coverage.FULL] says in
     * [missing] what it leaves out.
     */
    val covers: Coverage? = null,
)

/** How much of a Google app's job an alternative takes over, read as text on the card. */
@Serializable
enum class Coverage {
    /** Everything most people use the Google app for. */
    FULL,
    /** The main job, with something left out that [Alternative.missing] names. */
    MOST,
    /** One part of the job, or only with another app or service beside it. */
    PART,
}

/**
 * A feature built into a core Google service: its [name] as a row's title, [what] it does in a
 * sentence, and what takes its place; null when nothing does. Where an app to install takes its
 * place, [alternatives] names it in the same form as a swap, and the row opens a page of its own.
 */
@Serializable
data class Loss(
    val name: String,
    val what: String,
    val instead: String? = null,
    val alternatives: List<Alternative> = emptyList(),
) {
    /** As a card lists alternatives: see [Replacement.ranked]. */
    val ranked: List<Alternative>
        get() = alternatives.byCoverage()
}

/** The ones that replace the most first, in the given order within a rating. */
internal fun List<Alternative>.byCoverage(): List<Alternative> = sortedBy {
    it.covers?.ordinal ?: Coverage.entries.size
}

/** Somewhere an alternative runs besides Android, in the order the card lists them. */
@Serializable
enum class Platform {
    WINDOWS,
    MAC,
    LINUX,
    IPHONE,
    WEB,
}

/** Where to get an alternative. Always `https`; the card opens it in the phone's browser. */
@Serializable data class Link(val kind: LinkKind, val url: String)

@Serializable
enum class LinkKind {
    FDROID,
    /** The project's own site, for an app that is not on F-Droid or to read more. */
    SITE,
    /**
     * The project's page on GitHub, where its code and often its releases are. A kind of its own,
     * so an app with a site and a GitHub page does not show two buttons with the same words.
     */
    GITHUB,
}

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
