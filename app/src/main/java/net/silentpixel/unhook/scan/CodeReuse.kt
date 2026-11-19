package net.silentpixel.unhook.scan

import kotlinx.serialization.Serializable

/**
 * Which build of an app the scan read the code of, and which build of Unhook read it. Reading code
 * is the slow part of a scan (about 100 ms an app on the test phone), and an app that has not
 * changed since the last scan holds the same code: its result is taken over rather than read again
 * ([CodeReuse]).
 */
@Serializable
data class CodeStamp(
    val versionCode: Long,
    /** When the app was last installed or updated, in milliseconds since 1970. */
    val lastUpdateTime: Long,
    /** The base APK and any split APKs. An update installs them under a new path. */
    val apkPaths: List<String>,
    /**
     * The build of Unhook that read the code. The tracker signatures and the list of Google's
     * libraries ship inside Unhook, so a new build reads every app again.
     */
    val reader: String,
)

/**
 * The code results of an earlier scan that still hold: those of apps whose [CodeStamp] is the same
 * now. A result that could not be read in full is read again, since what kept it from being read
 * may have passed.
 */
class CodeReuse(earlier: List<InstalledApp>) {

    private val byPackage =
        earlier
            .filter { it.codeStamp != null && it.code?.status in REUSABLE }
            .associateBy { it.packageName }

    /** The earlier result for [packageName] when it was read from [stamp]; null otherwise. */
    fun evidenceFor(packageName: String, stamp: CodeStamp): CodeEvidence? =
        byPackage[packageName]?.takeIf { it.codeStamp == stamp }?.code

    companion object {
        /** Nothing to take over: every app is read. */
        val NONE = CodeReuse(emptyList())

        private val REUSABLE = setOf(CodeStatus.READ, CodeStatus.NO_DEX)
    }
}
