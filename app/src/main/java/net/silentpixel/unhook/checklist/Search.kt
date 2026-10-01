package net.silentpixel.unhook.checklist

import java.text.Normalizer
import java.util.Locale

/**
 * The filters above the checklist, one at a time. Each says in words which apps it keeps, so the
 * question "which apps carry trackers?" has an answer on the screen, not only in the export.
 */
enum class ChecklistFilter {
    ALL,
    /** Google apps with a suggested swap. */
    SWAP,
    /** Google apps to disable, the ones to do last included. */
    DISABLE,
    /** Other companies' apps with Google trackers in their code. */
    TRACKERS,
    /** Other companies' apps that use Google Play services or the Play Store. */
    PLAY_SERVICES,
    /**
     * Apps whose manifest asks for internet access: the ones that can send what they collect. An
     * app that shares its user id is left out, as its manifest alone cannot say (see
     * requestsInternet).
     */
    INTERNET;

    fun matches(item: ChecklistItem): Boolean =
        when (this) {
            ALL -> true
            SWAP -> item.replacement?.verdict == Verdict.SWAP
            DISABLE ->
                item.replacement?.verdict == Verdict.DISABLE ||
                    item.replacement?.verdict == Verdict.LAST
            TRACKERS -> item.trackers.isNotEmpty()
            PLAY_SERVICES -> item.withoutGoogle != null
            INTERNET -> item.app.requestsInternet == true
        }
}

/** What the user typed and the filter they chose. Pure, so every rule has a test (SearchTest). */
data class ChecklistSearch(
    val query: String = "",
    val filter: ChecklistFilter = ChecklistFilter.ALL,
) {
    /** True when something narrows the list; the screen then shows only what matches. */
    val active: Boolean
        get() = query.isNotBlank() || filter != ChecklistFilter.ALL

    /**
     * Whether an app's name holds what was typed, ignoring case and accents, so "kalender" finds
     * "Kalender" and "creme" finds "Crème". The package name is searched only when what was typed
     * has a dot in it, as a package name does: nearly every Google app's package name holds
     * "google", so "goo" would otherwise find them all. An empty query matches everything.
     */
    fun matchesName(label: String, packageName: String): Boolean {
        val typed = fold(query.trim())
        return typed.isEmpty() ||
            typed in fold(label) ||
            ('.' in typed && typed in fold(packageName))
    }

    fun matches(item: ChecklistItem): Boolean =
        filter.matches(item) && matchesName(item.app.label, item.app.packageName)

    /**
     * The checklist narrowed to what matches, in the same order. Apps outside the checklist
     * (disabled, replacements, done) are found by name only, and only without a filter: a filter
     * asks about what is on the list.
     */
    fun apply(footprint: Footprint): SearchResult =
        SearchResult(
            swaps = footprint.swaps.filter(::matches),
            otherApps = footprint.otherApps.filter(::matches),
        )

    private fun fold(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD).replace(MARKS, "").lowercase(Locale.ROOT)

    private companion object {
        val MARKS = Regex("\\p{M}+")
    }
}

data class SearchResult(val swaps: List<ChecklistItem>, val otherApps: List<ChecklistItem>) {
    val size: Int
        get() = swaps.size + otherApps.size
}
