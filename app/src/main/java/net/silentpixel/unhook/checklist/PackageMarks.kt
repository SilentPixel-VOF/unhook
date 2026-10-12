package net.silentpixel.unhook.checklist

/**
 * Apps the user marked by hand, kept on the phone as the account step's tick is. Two kinds: "this
 * phone won't let me disable it" (Android does not tell another app whether Settings will grey out
 * Disable: it did for every such app in the Oppo's Test profile, for none on the Motorola), and "I
 * can't do without it", which the switch report leads with. Only the user can say either. An
 * interface so the rules can be tested.
 */
interface PackageMarks {
    /** The package names the user marked. */
    suspend fun all(): Set<String>

    /** Marks an app, or clears the mark. Throws when it could not be saved. */
    suspend fun set(packageName: String, marked: Boolean)
}
