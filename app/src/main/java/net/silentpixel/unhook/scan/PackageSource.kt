package net.silentpixel.unhook.scan

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import java.io.ByteArrayInputStream
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/** Where the scan gets its list of installed apps. An interface so the rules can be tested. */
fun interface PackageSource {
    /**
     * Reads every installed app, calling [onProgress] with (done, total) as it goes. An app's code
     * is read only where [readCode] says so: reading code is the slow part.
     */
    fun load(
        readCode: (InstalledApp) -> Boolean,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<InstalledApp>
}

/** Turns "who holds each role" around: the roles each package holds. */
fun rolesByPackage(holders: Map<DefaultRole, String>): Map<String, Set<DefaultRole>> =
    holders.entries.groupBy({ it.value }, { it.key }).mapValues { it.value.toSet() }

/**
 * Reads the installed apps from Android's PackageManager, and their code through the inspector
 * [codeInspector] makes on first use. Blocking: call it off the main thread.
 */
class AndroidPackageSource(
    private val packageManager: PackageManager,
    /** This app's own package: its code holds no trackers, and reading it would prove nothing. */
    private val ownPackage: String,
    private val defaultApps: DefaultApps,
    codeInspector: () -> CodeInspector,
) : PackageSource {

    private val inspector by lazy(codeInspector)

    override fun load(
        readCode: (InstalledApp) -> Boolean,
        onProgress: (done: Int, total: Int) -> Unit,
    ): List<InstalledApp> {
        // Every package installed for this user, system apps included. Apps a user removed with
        // `pm uninstall --user` are left out: to this user they are gone.
        val packages = packageManager.getInstalledPackages(0)
        val modules = androidModules()
        val roles = rolesByPackage(defaultApps.holders())
        val total = packages.size
        val done = AtomicInteger()

        // Reading code is about 100 ms an app, spread over all of them (measured on the test phone:
        // 193 apps, 19 s one at a time), so a few apps are read at once. Results keep the order
        // PackageManager gave; progress counts finished apps.
        val pool = Executors.newFixedThreadPool(PARALLEL_READS)
        try {
            val results = packages.map { info ->
                pool.submit<InstalledApp?> {
                    try {
                        runCatching { describe(info.packageName, modules, roles) }
                            .getOrNull()
                            ?.let { app ->
                                if (app.packageName != ownPackage && readCode(app)) {
                                    app.copy(code = inspector.inspect(apkPaths(app)))
                                } else {
                                    app
                                }
                            }
                    } finally {
                        onProgress(done.incrementAndGet(), total)
                    }
                }
            }
            return results.mapNotNull { it.get() }
        } finally {
            pool.shutdownNow()
        }
    }

    // The base APK and any split APKs: an app's code can be spread over them.
    private fun apkPaths(app: InstalledApp): List<String> {
        val info = packageManager.getApplicationInfo(app.packageName, 0)
        return listOfNotNull(info.sourceDir) + info.splitSourceDirs.orEmpty()
    }

    private fun describe(
        packageName: String,
        modules: Set<String>,
        roles: Map<String, Set<DefaultRole>>,
    ): InstalledApp? {
        val info =
            packageManager.getPackageInfo(
                packageName,
                PackageManager.GET_META_DATA or PackageManager.GET_PERMISSIONS,
            )
        val appInfo = info.applicationInfo ?: return null
        // Deprecated because new apps may not share a user id; preinstalled ones still do.
        @Suppress("DEPRECATION") val sharedUserId = info.sharedUserId
        val requestedPermissions = info.requestedPermissions.orEmpty().toList()
        return InstalledApp(
            packageName = packageName,
            label = appInfo.loadLabel(packageManager).toString(),
            isSystem = appInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0,
            isEnabled = appInfo.enabled,
            hasCode = appInfo.flags and ApplicationInfo.FLAG_HAS_CODE != 0,
            isAndroidModule = packageName in modules || isInsideAndroidModule(appInfo.sourceDir),
            signers = signers(packageName),
            playServicesVersion = playServicesVersion(appInfo),
            defaultRoles = roles[packageName].orEmpty(),
            requestsInternet = requestsInternet(requestedPermissions, sharedUserId),
            manifestUses =
                GoogleUses.fromManifest(
                    requestedPermissions,
                    appInfo.metaData?.keySet().orEmpty(),
                ),
        )
    }

    // Usually an integer, but some apps write a string: read it untyped. Bundle.get is deprecated
    // only in favour of typed getters, which would miss one of the two forms.
    @Suppress("DEPRECATION")
    private fun playServicesVersion(appInfo: ApplicationInfo): String? =
        appInfo.metaData?.get(PLAY_SERVICES_VERSION_KEY)?.toString()

    private fun signers(packageName: String): List<Signer> {
        // On Android 9 and later this includes the certificates a rotated key replaced.
        val signatures = PackageInfoCompat.getSignatures(packageManager, packageName)
        val factory = CertificateFactory.getInstance("X.509")
        return signatures
            .map { signature ->
                val der = signature.toByteArray()
                val subject = runCatching {
                    (factory.generateCertificate(ByteArrayInputStream(der)) as X509Certificate)
                        .subjectX500Principal
                        .name
                }
                    .getOrDefault("")
                Signer(sha256 = sha256Hex(der), subject = subject)
            }
            .distinctBy { it.sha256 }
    }

    // Android 11 refuses this list to an app running as a secondary user or in a work profile
    // (SecurityException, seen on the test phone), so it is best effort.
    private fun androidModules(): Set<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching { packageManager.getInstalledModules(0).mapNotNull { it.packageName } }
                .getOrDefault(emptyList())
                .toSet()
        } else {
            emptySet()
        }

    // Lowercase hex, whatever the device locale.
    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()

    private companion object {
        const val PLAY_SERVICES_VERSION_KEY = "com.google.android.gms.version"

        // Four at a time: most of the gain, while a phone with fewer cores or little memory (each
        // read holds one DEX file, up to tens of MB) is not swamped.
        val PARALLEL_READS = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)
    }
}
