package net.silentpixel.unhook.scan

/** The scan's answer, grouped the way the results screen shows it. */
data class ScanResult(
    val appCount: Int,
    /** Signed with a certificate Google signs its apps with. */
    val googleApps: List<GoogleAppFinding>,
    /** Not Google's own, but the manifest declares a Google Play services version. */
    val playServicesApps: List<PlayServicesFinding>,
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
)

data class GoogleAppFinding(val app: InstalledApp, val certificate: GoogleCertificate)

data class PlayServicesFinding(val app: InstalledApp, val declaredVersion: String)

/**
 * Sorts installed apps into findings. Pure: everything it knows arrives as arguments, so every rule
 * has a test (ClassifierTest).
 */
class Classifier(private val certificates: GoogleCertificates) {

    fun classify(apps: List<InstalledApp>): ScanResult {
        val googleApps = mutableListOf<GoogleAppFinding>()
        val playServicesApps = mutableListOf<PlayServicesFinding>()
        val androidModules = mutableListOf<InstalledApp>()
        val replacements = mutableListOf<InstalledApp>()

        for (app in apps) {
            val certificate = app.signers.firstNotNullOfOrNull { certificates.find(it.sha256) }
            when {
                certificate != null && isAndroidModule(app) -> androidModules += app
                certificate != null -> googleApps += GoogleAppFinding(app, certificate)
                app.packageName in GOOGLE_CORE_PACKAGES -> replacements += app
                app.playServicesVersion != null ->
                    playServicesApps += PlayServicesFinding(app, app.playServicesVersion)
            }
        }

        return ScanResult(
            appCount = apps.size,
            googleApps = googleApps.sortedBy { it.app.label.lowercase() },
            playServicesApps = playServicesApps.sortedBy { it.app.label.lowercase() },
            androidModules = androidModules.sortedBy { it.packageName },
            googleReplacements = replacements.sortedBy { it.packageName },
        )
    }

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
         * wherever Android answers.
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
