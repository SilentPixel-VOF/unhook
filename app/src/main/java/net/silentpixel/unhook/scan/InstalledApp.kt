package net.silentpixel.unhook.scan

import kotlinx.serialization.Serializable

/**
 * What the scan records about one installed package: only facts Android itself reports, so every
 * finding can show where it came from (CLAUDE.md, "Show the evidence for every finding").
 */
@Serializable
data class InstalledApp(
    val packageName: String,
    val label: String,
    /** Preinstalled on the system image (it may since have been updated). */
    val isSystem: Boolean,
    val isEnabled: Boolean,
    /** False for resource-only packages such as overlays, which run no code of their own. */
    val hasCode: Boolean,
    /** Listed by Android as one of its own updatable modules ("Mainline"), or kept inside one. */
    val isAndroidModule: Boolean,
    /**
     * The signing certificates Android holds for the app: the current one and, where the key was
     * rotated, the ones before it. Which one Android reports as current differs between Android
     * versions, so a match against any of them counts.
     */
    val signers: List<Signer>,
    /** The `com.google.android.gms.version` value the app's manifest declares, if any. */
    val playServicesVersion: String?,
    /** What reading the app's code found; null when the scan did not read it. */
    val code: CodeEvidence? = null,
    /** Which build of the app [code] was read from; null when the code was not read. */
    val codeStamp: CodeStamp? = null,
    /** The default roles Android reports this app as holding (keyboard, browser and so on). */
    val defaultRoles: Set<DefaultRole> = emptySet(),
    /** Whether the app asks for internet access; null when its manifest alone cannot say. */
    val requestsInternet: Boolean? = null,
    /** What the manifest shows the app uses Google for: permissions and declared entries. */
    val manifestUses: List<UseEvidence> = emptyList(),
    /**
     * The phone left this package out of the list of installed apps it gave Unhook, and it was
     * found by its app ID instead ([packagesLeftOut]).
     */
    val leftOutOfAppList: Boolean = false,
    /**
     * The permission ending in `.c2dm.permission.SEND` that the app declares, if any: the one push
     * messages to other apps are sent with. Only Google Play services and its replacements declare
     * one (microG, ReVanced's GmsCore, Vanced microG, on the two test phones); an app that gets
     * push messages asks for Google's, and declares none.
     */
    val declaredPushService: String? = null,
    /**
     * Whether the app has an icon in the app drawer (an activity Android lists under the launcher
     * category); null when the phone would not say. A Google app without one is a part that runs in
     * the background, such as Market Feedback Agent, rather than an app someone opens.
     */
    val hasLauncherIcon: Boolean? = null,
)

/**
 * The end of the name of the permission a push service declares
 * ([InstalledApp.declaredPushService]).
 */
const val PUSH_SERVICE_PERMISSION_SUFFIX = ".c2dm.permission.SEND"

/** The user ids Android gives to packages, within one user of the phone: system ones, then apps. */
val PACKAGE_APP_IDS = 1000..19999

/** Android numbers a user's ids from the user's number times this. */
const val PER_USER_RANGE = 100_000

/**
 * The packages installed for this user that are missing from [listed], the list of installed apps
 * Android gave. Some phones leave apps of their own out of that list (ColorOS 11 on the test phone:
 * its Phone Manager and one more), yet answer when asked which packages run under a user id. So
 * every id a package of this user can have is asked for, through [packagesForUid]; [ownUid] says
 * which user that is. In the order found, each once.
 */
fun packagesLeftOut(
    listed: Set<String>,
    ownUid: Int,
    appIds: IntRange = PACKAGE_APP_IDS,
    packagesForUid: (Int) -> Array<String>?,
): List<String> {
    val userBase = ownUid / PER_USER_RANGE * PER_USER_RANGE
    return appIds
        .asSequence()
        .flatMap { packagesForUid(userBase + it).orEmpty().asSequence() }
        .filter { it !in listed }
        .distinct()
        .toList()
}

const val INTERNET_PERMISSION = "android.permission.INTERNET"

/**
 * Whether an app asks for internet access, from the permissions its manifest requests. Apps that
 * share a user id also share their permissions, so for one of those a manifest without the
 * permission proves nothing: the answer is null, and the card then says nothing either way.
 */
fun requestsInternet(requestedPermissions: List<String>, sharedUserId: String?): Boolean? =
    when {
        INTERNET_PERMISSION in requestedPermissions -> true
        sharedUserId != null -> null
        else -> false
    }

/**
 * Whether an app's APK is kept inside one of Android's updatable modules. Android's own module list
 * names only the module's main package; the apps a module carries (ad privacy, Health Connect, the
 * Wi-Fi dialogs: about twenty on Android 16) are found by where they are installed.
 */
fun isInsideAndroidModule(apkPath: String?): Boolean = apkPath?.startsWith("/apex/") == true

@Serializable
data class Signer(
    /** SHA-256 of the certificate, lowercase hex, as `apksigner verify --print-certs` shows it. */
    val sha256: String,
    /** The certificate's subject, as written by whoever made it. Shown, never trusted. */
    val subject: String,
)
