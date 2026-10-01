package net.silentpixel.unhook.checklist

/**
 * The Google apps on the checklist in three groups, so the ones a user can act on are not buried:
 * the apps to deal with, the background parts (no icon in the app drawer), and the apps the user
 * marked because this phone will not let them disable it. Every item stays in exactly one group and
 * keeps its points: the score is the same whichever group an app is in. Pure, so every rule has a
 * test (GroupsTest).
 */
data class ChecklistGroups(
    val toDo: List<ChecklistItem>,
    val background: List<ChecklistItem>,
    val cannotChange: List<ChecklistItem>,
) {
    /** The points held by the apps this phone will not let the user disable. */
    val cannotChangePoints: Int
        get() = cannotChange.sumOf { it.points }
}

/**
 * Splits [Footprint.swaps], keeping their order. An app the user marked goes to
 * [ChecklistGroups.cannotChange] first, whatever else it is. Then a part with no icon in the app
 * drawer goes to [ChecklistGroups.background], unless it is a core service (Play services, the
 * Services Framework) or one of the user's default apps: those are deliberate steps of their own,
 * and a keyboard has no drawer icon on many phones.
 */
fun Footprint.groups(cannotDisable: Set<String>): ChecklistGroups {
    val (marked, rest) = swaps.partition { it.app.packageName in cannotDisable }
    val (background, toDo) = rest.partition { it.isBackgroundPart }
    return ChecklistGroups(toDo, background, marked)
}

/** A Google app with no icon in the app drawer that is not a core service or a default app. */
val ChecklistItem.isBackgroundPart: Boolean
    get() =
        app.hasLauncherIcon == false &&
            reason != Reason.CORE_SERVICE &&
            reason != Reason.DEFAULT_ROLE

/**
 * Where the apps the user marked as "this phone won't let me disable it" are kept. Android does not
 * tell another app whether Settings will grey out Disable (it did for every such app in the Oppo's
 * Test profile, for none on the Motorola), so only the user can say, by hand, as with the account
 * step. An interface so the rules can be tested.
 */
interface CannotDisableStore {
    /** The package names the user marked. */
    suspend fun all(): Set<String>

    /** Marks an app, or clears the mark. Throws when it could not be saved. */
    suspend fun set(packageName: String, cannotDisable: Boolean)
}
