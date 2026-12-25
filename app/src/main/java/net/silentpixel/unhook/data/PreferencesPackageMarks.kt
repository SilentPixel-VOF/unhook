package net.silentpixel.unhook.data

import android.content.Context
import java.io.IOException
import net.silentpixel.unhook.checklist.PackageMarks

/**
 * [PackageMarks] as one set of package names in a preferences file of the app's own, on the phone
 * only, as the account step's tick is: the app has no network permission and its data is excluded
 * from backups (AndroidManifest.xml). One file per kind of mark. Blocking: call it off the main
 * thread.
 */
class PreferencesPackageMarks(context: Context, file: String) : PackageMarks {

    private val preferences =
        context.applicationContext.getSharedPreferences(file, Context.MODE_PRIVATE)

    override suspend fun all(): Set<String> =
        preferences.getStringSet(PACKAGES, null)?.toSet().orEmpty()

    override suspend fun set(packageName: String, marked: Boolean) =
        synchronized(this) {
            // A copy: the set preferences hand out must not be changed in place.
            val packages =
                preferences.getStringSet(PACKAGES, null)?.toMutableSet() ?: mutableSetOf()
            if (marked) packages += packageName else packages -= packageName
            // commit, not apply: the screen shows the mark only once it is on disk.
            val editor = preferences.edit()
            editor.putStringSet(PACKAGES, packages)
            if (!editor.commit()) throw IOException("The mark could not be saved")
        }

    companion object {
        private const val PACKAGES = "packages"

        /** The apps this phone will not let the user disable (a group of their own). */
        const val CANNOT_DISABLE = "cannot_disable"

        /** The apps the user cannot do without, which the switch report leads with. */
        const val MUST_HAVE = "must_have"
    }
}
