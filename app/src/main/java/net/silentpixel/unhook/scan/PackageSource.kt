package net.silentpixel.unhook.scan

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import androidx.core.content.pm.PackageInfoCompat
import java.io.ByteArrayInputStream
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/** Where the scan gets its list of installed apps. An interface so the rules can be tested. */
fun interface PackageSource {
    /**
     * Reads every installed app, calling [onProgress] with (done, total, the app just finished) as
     * it goes; the app is null when it could not be read. Calls may come from several threads. An
     * app's code is read only where [readCode] says so: reading code is the slow part. An app whose
     * code [earlier] still holds a result for is not read again.
     */
    fun load(
        readCode: (InstalledApp) -> Boolean,
        earlier: CodeReuse,
        onProgress: (done: Int, total: Int, app: InstalledApp?) -> Unit,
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
        earlier: CodeReuse,
        onProgress: (done: Int, total: Int, app: InstalledApp?) -> Unit,
    ): List<InstalledApp> {
        // Every package installed for this user, system apps included. Apps a user removed with
        // `pm uninstall --user` are left out: to this user they are gone.
        val listed = packageManager.getInstalledPackages(0).map { it.packageName }
        val modules = androidModules()
        val roles = rolesByPackage(defaultApps.holders())
        val launchable = launchable()
        val done = AtomicInteger()

        // Reading code is about 100 ms an app, spread over all of them (measured on the test phone:
        // 193 apps, 19 s one at a time), so a few apps are read at once. Results keep the order
        // PackageManager gave; progress counts finished apps.
        val pool = Executors.newFixedThreadPool(PARALLEL_READS)
        try {
            // Then the apps the phone kept out of that list.
            val leftOut = leftOut(listed.toSet(), pool)
            val packages = listed + leftOut
            val total = packages.size
            val results = packages.map { packageName ->
                pool.submit<InstalledApp?> {
                    var finished: InstalledApp? = null
                    try {
                        val described =
                            try {
                                describe(packageName, modules, roles, launchable)
                                    ?.copy(leftOutOfAppList = packageName in leftOut)
                            } catch (e: InterruptedException) {
                                throw e
                            } catch (e: Exception) {
                                null
                            }
                        described
                            ?.let { app ->
                                if (app.packageName != ownPackage && readCode(app)) {
                                    try {
                                        val stamp = codeStamp(app.packageName)
                                        val code =
                                            earlier.evidenceFor(app.packageName, stamp)
                                                ?: inspector.inspect(stamp.apkPaths)
                                        app.copy(code = code, codeStamp = stamp)
                                    } catch (e: InterruptedException) {
                                        throw e
                                    } catch (e: Exception) {
                                        app.copy(
                                            code =
                                                CodeEvidence(
                                                    CodeStatus.UNREADABLE,
                                                    emptyList(),
                                                    null,
                                                )
                                        )
                                    }
                                } else {
                                    app
                                }
                            }
                            .also { finished = it }
                    } finally {
                        onProgress(done.incrementAndGet(), total, finished)
                    }
                }
            }
            return results.mapNotNull { it.get() }
        } finally {
            pool.shutdownNow()
        }
    }

    // A library another app installs beside itself (Chrome's, on the test phones) has a user id
    // too, and is no app: Android gives no application for its name, and it is passed over.
    // Asking for some nineteen thousand ids takes two seconds one at a time on the older test
    // phone, so the ids are shared out over the pool.
    private fun leftOut(listed: Set<String>, pool: ExecutorService): Set<String> {
        val ownUid = Process.myUid()
        val share = (PACKAGE_APP_IDS.count() + PARALLEL_READS - 1) / PARALLEL_READS
        return PACKAGE_APP_IDS.chunked(share)
            .map { ids ->
                pool.submit<List<String>> {
                    packagesLeftOut(listed, ownUid, ids.first()..ids.last()) { uid ->
                        try {
                            packageManager.getPackagesForUid(uid)
                        } catch (e: InterruptedException) {
                            throw e
                        } catch (e: Exception) {
                            null
                        }
                    }
                }
            }
            .flatMap { it.get() }
            .filter { name ->
                try {
                    packageManager.getApplicationInfo(name, 0)
                    true
                } catch (e: Exception) {
                    false
                }
            }
            .toSet()
    }

    // The packages with an icon in the app drawer, asked once for all of them. Null when the phone
    // refuses: then no app is called a background part.
    private fun launchable(): Set<String>? =
        try {
            packageManager
                .queryIntentActivities(
                    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
                    PackageManager.MATCH_ALL,
                )
                .map { it.activityInfo.packageName }
                .toSet()
        } catch (e: Exception) {
            null
        }

    // The build of the app whose code is about to be read. Its APKs are the base one and any
    // splits: an app's code can be spread over them.
    private fun codeStamp(packageName: String): CodeStamp {
        val info = packageManager.getPackageInfo(packageName, 0)
        val appInfo = info.applicationInfo
        return CodeStamp(
            versionCode = PackageInfoCompat.getLongVersionCode(info),
            lastUpdateTime = info.lastUpdateTime,
            apkPaths = listOfNotNull(appInfo?.sourceDir) + appInfo?.splitSourceDirs.orEmpty(),
            reader = reader,
        )
    }

    // This build of Unhook: a reinstall of the same version (a debug build) counts as a new one.
    private val reader by lazy {
        val own = packageManager.getPackageInfo(ownPackage, 0)
        "${PackageInfoCompat.getLongVersionCode(own)}@${own.lastUpdateTime}"
    }

    private fun describe(
        packageName: String,
        modules: Set<String>,
        roles: Map<String, Set<DefaultRole>>,
        launchable: Set<String>?,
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
            hasLauncherIcon = launchable?.let { packageName in it },
            requestsInternet = requestsInternet(requestedPermissions, sharedUserId),
            declaredPushService =
                info.permissions
                    ?.map { it.name }
                    ?.firstOrNull {
                        it.endsWith(PUSH_SERVICE_PERMISSION_SUFFIX)
                    },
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
                val subject =
                    try {
                        (factory.generateCertificate(ByteArrayInputStream(der)) as X509Certificate)
                            .subjectX500Principal
                            .name
                    } catch (e: Exception) {
                        ""
                    }
                Signer(sha256 = sha256Hex(der), subject = subject)
            }
            .distinctBy { it.sha256 }
    }

    // Android 11 refuses this list to an app running as a secondary user or in a work profile
    // (SecurityException, seen on the test phone), so it is best effort.
    private fun androidModules(): Set<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                packageManager.getInstalledModules(0).mapNotNull { it.packageName }.toSet()
            } catch (e: Exception) {
                emptySet()
            }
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
