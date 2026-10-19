package net.silentpixel.unhook.scan

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * A way of running a phone without Google's own Play services, for the "Ready to switch OS?"
 * report. Without any Play services the verdict itself ([GoogleUses.withoutGoogle]) answers, so
 * only the two replacements are listed.
 */
enum class Setup {
    /** microG: an open reimplementation of parts of Play services (CalyxOS, /e/OS). */
    MICROG,
    /** Google's own Play services as an ordinary app without special rights (GrapheneOS). */
    SANDBOXED_PLAY,
}

/** What one use of Google does in a [Setup], as a source says. */
enum class Support {
    WORKS,
    PARTLY,
    DOES_NOT_WORK,
    /** No source says: an app with this use is "cannot tell" in that setup, never guessed. */
    UNKNOWN,
}

@Serializable
data class SetupSource(val id: String, val title: String, val url: String, val read: String)

@Serializable
data class SetupSupport(
    val use: GoogleUse,
    val setup: Setup,
    val level: Support,
    /** What works and what does not, for [Support.PARTLY] and [Support.DOES_NOT_WORK]. */
    val note: String? = null,
    /** The id of a [SetupSource]. */
    val source: String,
)

/**
 * What a source says about one of Google's own apps in a [Setup]. Apps no source names are left
 * out, and the report says so rather than guessing; the checklist's swaps stay the advice.
 */
@Serializable
data class AppSupport(
    /** The package name. */
    val app: String,
    val setup: Setup,
    val level: Support,
    /** A step it needs, or what does not work; shown after the level. */
    val note: String? = null,
    /** The id of a [SetupSource]. */
    val source: String,
)

/**
 * The support table in `assets/setups.json`, and the rule that turns an app's uses into a
 * prediction per setup. Pure, so every rule has a test (SetupsTest).
 */
@Serializable
data class Setups(
    val sources: List<SetupSource>,
    val support: List<SetupSupport>,
    /** Google's own apps, by package, where a source names them. */
    val apps: List<AppSupport> = emptyList(),
) {
    private val byKey by lazy { support.associateBy { it.use to it.setup } }
    private val appsByKey by lazy { apps.associateBy { it.app to it.setup } }

    fun app(packageName: String, setup: Setup): AppSupport? = appsByKey[packageName to setup]

    /** The sources a setup's rows rest on, for "Where this comes from"; none without a URL. */
    fun sourcesFor(setup: Setup): List<SetupSource> {
        val ids =
            support.filter { it.setup == setup }.map { it.source }.toSet() +
                apps.filter { it.setup == setup }.map { it.source }
        return sources.filter { it.id in ids && it.url.isNotEmpty() }
    }

    /** A use that reaches nothing works everywhere; one without a row is unknown. */
    fun support(use: GoogleUse, setup: Setup): Support =
        if (use.reach == Reach.NOTHING) Support.WORKS
        else byKey[use to setup]?.level ?: Support.UNKNOWN

    fun row(use: GoogleUse, setup: Setup): SetupSupport? = byKey[use to setup]

    /**
     * The prediction for one app in [setup], in the verdict's words. A use that may fail there
     * counts with its reach, as in the verdict; a use nobody could source makes the app "cannot
     * tell", unless something already says it may not work. Code that could not be read, or a part
     * of Play services that is not on the list, cannot be predicted either.
     */
    fun predict(uses: List<UseEvidence>, code: CodeEvidence?, setup: Setup): WithoutGoogle {
        val levels = uses.map { it.use to support(it.use, setup) }
        val failing = levels.filter { (_, level) ->
            level == Support.PARTLY || level == Support.DOES_NOT_WORK
        }
        val unknown = levels.filter { (_, level) -> level == Support.UNKNOWN }
        return when {
            failing.any { (use, _) -> use.reach == Reach.WHOLE_APP } -> WithoutGoogle.MAY_NOT_WORK
            unknown.any { (use, _) -> use.reach == Reach.WHOLE_APP } -> WithoutGoogle.CANNOT_TELL
            failing.isNotEmpty() -> WithoutGoogle.PARTS_MAY_NOT_WORK
            unknown.isNotEmpty() -> WithoutGoogle.CANNOT_TELL
            // The same as the verdict when nothing was found: all code read, every part known.
            GoogleUses.withoutGoogle(emptyList(), code) == WithoutGoogle.CANNOT_TELL ->
                WithoutGoogle.CANNOT_TELL
            else -> WithoutGoogle.NO_SIGN
        }
    }

    companion object {
        const val ASSET = "setups.json"

        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String): Setups = json.decodeFromString(serializer(), text)
    }
}
