package net.silentpixel.unhook.data

import android.content.Context
import java.io.IOException
import net.silentpixel.unhook.checklist.AccountReviewStore

/**
 * [AccountReviewStore] as one number in the app's own preferences, on the phone only: the app has
 * no network permission and its data is excluded from backups (AndroidManifest.xml). Not in the
 * database, where a single value would need a table and a migration. Blocking: call it off the main
 * thread.
 */
class PreferencesAccountReviewStore(context: Context) : AccountReviewStore {

    private val preferences =
        context.applicationContext.getSharedPreferences("account_review", Context.MODE_PRIVATE)

    override suspend fun reviewedAt(): Long? =
        if (preferences.contains(REVIEWED_AT)) preferences.getLong(REVIEWED_AT, 0) else null

    override suspend fun set(reviewedAt: Long?) {
        val editor = preferences.edit()
        if (reviewedAt == null) editor.remove(REVIEWED_AT)
        else editor.putLong(REVIEWED_AT, reviewedAt)
        // commit, not apply: the screen shows the tick only once it is on disk.
        if (!editor.commit()) throw IOException("The account review could not be saved")
    }

    private companion object {
        const val REVIEWED_AT = "reviewedAt"
    }
}
