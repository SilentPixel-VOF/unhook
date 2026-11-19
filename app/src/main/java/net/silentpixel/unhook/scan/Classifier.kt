package net.silentpixel.unhook.scan

/** The scan's answer, grouped the way the results screen shows it. */
data class ScanResult(
    val appCount: Int,
    /** Signed with a certificate Google signs its apps with. */
    val googleApps: List<GoogleAppFinding>,
    /** Not Google's own, but its manifest declares Play services or its code contains them. */
    val playServicesApps: List<PlayServicesFinding>,
    /** Not Google's own, but its code contains one or more of Google's trackers. */
    val trackerApps: List<TrackerFinding>,
    /**
     * Google-signed parts of Android itself (network stack, permission controller and the like).
     * Not something to swap: they go only with a different operating system.
     */
    val androidModules: List<InstalledApp>,
    /**
     * An app under the package name of Play services, the Services Framework or the Play Store, not
     * signed by Google: a replacement such as microG.
     */
    val googleReplacements: List<InstalledApp>,
    /** Apps whose code was looked for but not there: compiled into the system image. */
    val codeNotInApk: Int,
    /** Apps whose code could only partly be read, or not at all. */
    val codeUnreadable: Int,
    /**
     * False when this build carries no tracker data: then an empty [trackerApps] means "not
     * checked", never "none found".
     */
    val trackersChecked: Boolean,
    /**
     * Apps the phone left out of the list of installed apps it gave, found by their app ID. They
     * are counted in [appCount] and sorted into the findings like any other.
     */
    val leftOutOfAppList: List<InstalledApp> = emptyList(),
    /**
     * Every app the scan checked, by package name. The export lists them all with their signers, so
     * a Google app signed with a certificate not yet on the list can be found afterwards.
     */
    val apps: List<InstalledApp> = emptyList(),
)

data class GoogleAppFinding(val app: InstalledApp, val certificate: GoogleCertificate)

/**
 * An app that declares or contains Play services (at least one of [declaredVersion], from the
 * manifest, and [className], from the code, is set), or that uses the Play Store without them: a
 * licence check, Play Integrity or purchases, found in [uses].
 */
data class PlayServicesFinding(
    val app: InstalledApp,
    val declaredVersion: String?,
    val className: String?,
    /** What may happen to the app without Google: the rule is [GoogleUses.withoutGoogle]. */
    val withoutGoogle: WithoutGoogle,
    /** What the app uses Google for, each with the mark that shows it; most serious first. */
    val uses: List<UseEvidence> = emptyList(),
    /**
     * The first class of each part of Play services in the app that is not on the list. Set only
     * where they are why [withoutGoogle] is "cannot tell": under any other verdict they are not
     * evidence for it, and a large app has dozens.
     */
    val unknownParts: List<String> = emptyList(),
) {
    /** False for an app listed only for what it uses the Play Store for. */
    val containsPlayServices: Boolean
        get() = declaredVersion != null || className != null
}

data class TrackerFinding(val app: InstalledApp, val trackers: List<TrackerMatch>)

/**
 * Sorts installed apps into findings. Pure: everything it knows arrives as arguments, so every rule
 * has a test (ClassifierTest).
 */
class Classifier(
    private val certificates: GoogleCertificates,
    private val trackersChecked: Boolean,
) {

    fun classify(apps: List<InstalledApp>): ScanResult {
        val googleApps = mutableListOf<GoogleAppFinding>()
        val playServicesApps = mutableListOf<PlayServicesFinding>()
        val androidModules = mutableListOf<InstalledApp>()
        val replacements = mutableListOf<InstalledApp>()
        val trackerApps = mutableListOf<TrackerFinding>()

        for (app in apps) {
            val certificate = googleCertificate(app)
            when {
                certificate != null && isAndroidModule(app) -> androidModules += app
                // The rule [isGoogleApp] states, so the count during a scan is this list's size.
                certificate != null -> googleApps += GoogleAppFinding(app, certificate)
                app.packageName in GOOGLE_CORE_PACKAGES -> replacements += app
                // Under a name of its own, such as ReVanced's GmsCore. Its code is Play services'
                // API from the inside, so its classes say nothing about trackers or uses.
                app.declaredPushService != null -> replacements += app
                else -> {
                    // Someone else's app: it can both use Play services and carry trackers.
                    val playServicesClass = app.code?.playServicesClass
                    val uses =
                        (app.manifestUses + app.code?.uses.orEmpty()).sortedWith(GoogleUses.ORDER)
                    if (
                        app.playServicesVersion != null ||
                            playServicesClass != null ||
                            uses.any { it.use.playStore }
                    ) {
                        val withoutGoogle = GoogleUses.withoutGoogle(uses, app.code)
                        playServicesApps +=
                            PlayServicesFinding(
                                app,
                                app.playServicesVersion,
                                playServicesClass,
                                withoutGoogle,
                                uses,
                                if (withoutGoogle == WithoutGoogle.CANNOT_TELL) {
                                    app.code?.unknownParts.orEmpty()
                                } else {
                                    emptyList()
                                },
                            )
                    }
                    val trackers = app.code?.trackers.orEmpty()
                    if (trackers.isNotEmpty()) trackerApps += TrackerFinding(app, trackers)
                }
            }
        }

        return ScanResult(
            appCount = apps.size,
            googleApps = googleApps.sortedBy { it.app.label.lowercase() },
            // The apps that may not work first: the ones to know about before Play services go.
            playServicesApps =
                playServicesApps.sortedWith(
                    compareBy<PlayServicesFinding> { it.withoutGoogle }
                        .thenBy { it.app.label.lowercase() }
                ),
            androidModules = androidModules.sortedBy { it.packageName },
            googleReplacements = replacements.sortedBy { it.packageName },
            trackerApps = trackerApps.sortedBy { it.app.label.lowercase() },
            codeNotInApk = apps.count { it.code?.status == CodeStatus.NO_DEX },
            codeUnreadable = apps.count { it.code?.status == CodeStatus.UNREADABLE },
            trackersChecked = trackersChecked,
            leftOutOfAppList =
                apps.filter { it.leftOutOfAppList }.sortedBy { it.label.lowercase() },
            apps = apps.sortedBy { it.packageName },
        )
    }

    /**
     * Whether the scan should read this app's code for trackers. Not for Google's own apps, which
     * are listed as Google apps already (and whose code is the largest on the phone), nor for
     * packages without code.
     */
    fun shouldReadCode(app: InstalledApp): Boolean = app.hasCode && googleCertificate(app) == null

    /**
     * Whether [classify] lists this app among [ScanResult.googleApps]: signed by Google and not a
     * part of Android. Known from the certificate alone, so it can be counted while the scan is
     * still reading other apps' code.
     */
    fun isGoogleApp(app: InstalledApp): Boolean =
        googleCertificate(app) != null && !isAndroidModule(app)

    private fun googleCertificate(app: InstalledApp): GoogleCertificate? =
        app.signers.firstNotNullOfOrNull { certificates.find(it.sha256) }

    // Android names its modules when asked, but refuses a secondary user or a work profile on
    // Android 11 (seen on the test phone). The name list is the fallback, and it only ever applies
    // to a package that is also Google-signed, so a name alone never decides.
    private fun isAndroidModule(app: InstalledApp): Boolean =
        app.isAndroidModule || app.packageName in KNOWN_ANDROID_MODULES

    companion object {
        /** The packages microG and similar projects replace under the same name. */
        val GOOGLE_CORE_PACKAGES =
            setOf("com.google.android.gms", "com.google.android.gsf", "com.android.vending")

        /**
         * Google's builds of Android's updatable modules and their companion packages, as found on
         * the test phone (Android 11). Android 12 and later add more; `isAndroidModule` covers them
         * wherever Android answers or the app is installed from inside a module.
         */
        val KNOWN_ANDROID_MODULES =
            setOf(
                "com.google.android.captiveportallogin",
                "com.google.android.cellbroadcastreceiver",
                "com.google.android.cellbroadcastservice",
                "com.google.android.connectivity.resources",
                "com.google.android.documentsui",
                "com.google.android.ext.services",
                "com.google.android.ext.shared",
                "com.google.android.modulemetadata",
                "com.google.android.networkstack",
                "com.google.android.networkstack.permissionconfig",
                "com.google.android.networkstack.tethering",
                "com.google.android.permissioncontroller",
                "com.google.android.photopicker",
                "com.google.android.providers.media.module",
                "com.google.android.safetycenter.resources",
                "com.google.mainline.telemetry",
            )
    }
}
