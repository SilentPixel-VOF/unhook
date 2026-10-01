package net.silentpixel.unhook.data

import android.content.Context
import java.io.IOException
import net.silentpixel.unhook.checklist.CannotDisableStore

/**
 * [CannotDisableStore] as one set of package names in the app's own preferences, on the phone only,
 * as the account step's tick is: the app has no network permission and its data is excluded from
 * backups (AndroidManifest.xml). Blocking: call it off the main thread.
 */
class PreferencesCannotDisableStore(context: Context) : CannotDisableStore {

    private val preferences =
        context.applicationContext.getSharedPreferences("cannot_disable", Context.MODE_PRIVATE)

    override suspend fun all(): Set<String> =
        preferences.getStringSet(PACKAGES, null)?.toSet().orEmpty()

    override suspend fun set(packageName: String, cannotDisable: Boolean) {
        // A copy: the set preferences hand out must not be changed in place.
        val packages = all().toMutableSet()
        if (cannotDisable) packages += packageName else packages -= packageName
        // commit, not apply: the screen moves the app only once the mark is on disk.
        val editor = preferences.edit()
        editor.putStringSet(PACKAGES, packages)
        if (!editor.commit()) throw IOException("The mark could not be saved")
    }

    private companion object {
        const val PACKAGES = "packages"
    }
}
