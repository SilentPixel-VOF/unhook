package net.silentpixel.unhook.checklist

/**
 * Where the account step's tick is kept. The step is the one item a scan cannot see: Android shows
 * an app the accounts on the phone only with a permission Unhook does not ask for, so the user
 * ticks it by hand and it carries no points (PROGRESS.md, 2026-09-30). An interface so the rules
 * can be tested.
 */
interface AccountReviewStore {
    /** When the user ticked the step, in milliseconds since 1970; null while it is open. */
    suspend fun reviewedAt(): Long?

    /** Saves the tick, or clears it with null. Throws when it could not be saved. */
    suspend fun set(reviewedAt: Long?)
}
