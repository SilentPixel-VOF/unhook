package net.silentpixel.unhook.scan

/** How much of an app stands on one use of Google's services. */
enum class Reach {
    /** The app can refuse to start or to go on. */
    WHOLE_APP,
    /** One function of the app. */
    PART,
    /** Nothing the person using the app would miss. */
    NOTHING,
}

/**
 * What an app uses Google Play services or the Play Store for, as far as its manifest and code
 * show. Each is a claim the screen makes about the app, so the list holds only uses with a mark
 * that cannot be mistaken (PROGRESS.md, 2026-09-30); anything else is "not known", never guessed.
 * Declared most serious first: a finding lists its evidence in this order.
 */
enum class GoogleUse(
    val reach: Reach,
    /**
     * Served by the Play Store rather than Play services: an app can use it without containing any
     * of Play services, and is then listed for it alone.
     */
    val playStore: Boolean = false,
) {
    /** Asks the Play Store whether the app was bought or installed there. */
    LICENCE_CHECK(Reach.WHOLE_APP, playStore = true),
    /**
     * Play Integrity: asks Google whether the phone and the app are unmodified. A part, not the
     * whole app: the library is in a third of the apps on the second test phone, among them apps
     * known to run without Google, so its presence does not show that an app insists on the answer.
     */
    INTEGRITY(Reach.PART, playStore = true),
    /** Push messages through Firebase Cloud Messaging. */
    PUSH(Reach.PART),
    MAPS(Reach.PART),
    SIGN_IN(Reach.PART),
    LOCATION(Reach.PART),
    /** Purchases and subscriptions through the Play Store. */
    PURCHASES(Reach.PART, playStore = true),
    PAY(Reach.PART),
    CAST(Reach.PART),
    GAMES(Reach.PART),
    /**
     * Barcode scanning through ML Kit with the model Play services downloads (Google's
     * `play-services-mlkit-barcode-scanning`). Not said when [BARCODES_BUNDLED] is there too.
     */
    BARCODES(Reach.PART),
    /**
     * Mobile Vision, ML Kit's predecessor: its barcode, text and face detectors are loaded from
     * Play services, and the library carries no model of its own.
     */
    VISION(Reach.PART),
    /**
     * Cronet, Chrome's network code, loaded from Play services (`play-services-cronet`). Not said
     * when [NETWORK_OWN] is there too.
     */
    NETWORK(Reach.PART),
    ADS(Reach.NOTHING),
    MEASUREMENT(Reach.NOTHING),
    /**
     * The app set ID: a number Play services gives all the apps of one company on a phone, for
     * their analytics and fraud checks. Google's ads and measurement libraries bring it along.
     */
    APP_SET_ID(Reach.NOTHING),
    /**
     * Barcode scanning through ML Kit with the model inside the app (Google's `barcode-scanning`,
     * about 10 MB with the model). That library always brings the one of [BARCODES] along, so its
     * classes are there too and say nothing on their own.
     */
    BARCODES_BUNDLED(Reach.NOTHING),
    /**
     * Cronet's own providers inside the app, which Cronet falls back on when Play services has none
     * to give. Said only beside [NETWORK]: on its own it has nothing to do with Google.
     */
    NETWORK_OWN(Reach.NOTHING),
}

/** Where a use was seen. Declared in the order a finding lists them: the manifest first. */
enum class EvidenceKind {
    PERMISSION,
    META_DATA,
    CLASS,
}

/** One mark of a [use]: the permission, manifest entry or class that shows it, by [name]. */
data class UseEvidence(val use: GoogleUse, val kind: EvidenceKind, val name: String)

/**
 * What may happen to an app when Google Play services and the Play Store are gone or disabled. Read
 * from what the app contains, never from running it, so every answer is a "may".
 */
enum class WithoutGoogle {
    MAY_NOT_WORK,
    PARTS_MAY_NOT_WORK,
    /** Everything found is accounted for, and none of it is something the app needs to work. */
    NO_SIGN,
    /** Code that could not be read, or a part of Play services that is not on the list. */
    CANNOT_TELL,
}

/** What an app's code shows of its uses. */
data class CodeUses(
    /** One entry per use, with the first class that showed it. */
    val uses: List<UseEvidence>,
    /**
     * The first class of each part of Play services that [GoogleUses] does not know, and the first
     * class of any renamed code ([GoogleUses.isRenamed]), which counts as one.
     */
    val unknownParts: List<String>,
)

/**
 * The marks of each [GoogleUse], and the rule that turns them into a [WithoutGoogle]. Pure, so
 * every rule has a test (GoogleUsesTest).
 */
object GoogleUses {

    const val PLAY_SERVICES_PACKAGE = "com.google.android.gms."

    private const val CRONET_PACKAGE = "org.chromium.net.impl."

    /** Permissions an app's manifest asks for. A manifest is never renamed, so these are exact. */
    val PERMISSIONS =
        mapOf(
            "com.android.vending.CHECK_LICENSE" to GoogleUse.LICENCE_CHECK,
            "com.google.android.c2dm.permission.RECEIVE" to GoogleUse.PUSH,
            "com.android.vending.BILLING" to GoogleUse.PURCHASES,
            "com.google.android.gms.permission.AD_ID" to GoogleUse.ADS,
        )

    /** Names of `meta-data` entries in an app's manifest: the keys Google's libraries ask for. */
    val META_DATA =
        mapOf(
            "com.google.android.geo.API_KEY" to GoogleUse.MAPS,
            "com.google.android.maps.v2.API_KEY" to GoogleUse.MAPS,
            "com.google.android.play.billingclient.version" to GoogleUse.PURCHASES,
            "com.google.android.gms.wallet.api.enabled" to GoogleUse.PAY,
            "com.google.android.gms.cast.framework.OPTIONS_PROVIDER_CLASS_NAME" to GoogleUse.CAST,
            "com.google.android.gms.games.APP_ID" to GoogleUse.GAMES,
            "com.google.android.gms.ads.APPLICATION_ID" to GoogleUse.ADS,
        )

    /**
     * Code, by the start of a class name; where several fit, the longest decides. A null use is a
     * part of Play services that comes with every app that has any of it: known, and no reason for
     * a verdict.
     */
    val CLASSES: List<Pair<String, GoogleUse?>> =
        listOf(
                "com.pairip.licensecheck." to GoogleUse.LICENCE_CHECK,
                "com.google.android.vending.licensing." to GoogleUse.LICENCE_CHECK,
                "com.android.vending.licensing." to GoogleUse.LICENCE_CHECK,
                "com.google.android.play.core.integrity." to GoogleUse.INTEGRITY,
                "com.google.firebase.messaging." to GoogleUse.PUSH,
                "com.google.android.gms.cloudmessaging." to GoogleUse.PUSH,
                "com.google.android.gms.internal.cloudmessaging." to GoogleUse.PUSH,
                "com.google.android.gms.gcm." to GoogleUse.PUSH,
                "com.google.android.gms.internal.gcm." to GoogleUse.PUSH,
                "com.google.android.gms.internal.firebase_messaging." to GoogleUse.PUSH,
                "com.google.android.gms.maps." to GoogleUse.MAPS,
                "com.google.android.gms.internal.maps." to GoogleUse.MAPS,
                // The sign-in screen itself, which only the sign-in library carries. The classes
                // around it (accounts, options) are in the base library of every app.
                "com.google.android.gms.auth.api.signin.internal.SignInHubActivity" to
                    GoogleUse.SIGN_IN,
                "com.google.android.libraries.identity.googleid." to GoogleUse.SIGN_IN,
                "com.google.android.gms.location." to GoogleUse.LOCATION,
                "com.google.android.gms.internal.location." to GoogleUse.LOCATION,
                "com.android.billingclient." to GoogleUse.PURCHASES,
                "com.android.vending.billing." to GoogleUse.PURCHASES,
                "com.google.android.gms.internal.play_billing." to GoogleUse.PURCHASES,
                "com.google.android.gms.wallet." to GoogleUse.PAY,
                "com.google.android.gms.internal.wallet." to GoogleUse.PAY,
                "com.google.android.gms.tapandpay." to GoogleUse.PAY,
                "com.google.android.gms.internal.tapandpay." to GoogleUse.PAY,
                "com.google.android.gms.cast." to GoogleUse.CAST,
                "com.google.android.gms.internal.cast." to GoogleUse.CAST,
                "com.google.android.gms.games." to GoogleUse.GAMES,
                "com.google.android.gms.internal.games_v2." to GoogleUse.GAMES,
                "com.google.android.gms.ads." to GoogleUse.ADS,
                "com.google.android.gms.internal.ads." to GoogleUse.ADS,
                "com.google.android.gms.ads_identifier." to GoogleUse.ADS,
                "com.google.android.gms.internal.ads_identifier." to GoogleUse.ADS,
                "com.google.android.gms.internal.consent_sdk." to GoogleUse.ADS,
                "com.google.android.gms.ads_base." to GoogleUse.ADS,
                "com.google.android.gms.measurement." to GoogleUse.MEASUREMENT,
                "com.google.android.gms.measurement_base." to GoogleUse.MEASUREMENT,
                "com.google.android.gms.internal.measurement." to GoogleUse.MEASUREMENT,
                "com.google.android.gms.analytics." to GoogleUse.MEASUREMENT,
                "com.google.android.gms.tagmanager." to GoogleUse.MEASUREMENT,
                "com.google.android.gms.internal.gtm." to GoogleUse.MEASUREMENT,
                "com.google.android.gms.appset." to GoogleUse.APP_SET_ID,
                "com.google.android.gms.internal.appset." to GoogleUse.APP_SET_ID,
                // Package names checked against the libraries in Google's Maven repository.
                "com.google.android.gms.internal.mlkit_vision_barcode." to GoogleUse.BARCODES,
                "com.google.android.gms.internal.mlkit_vision_barcode_bundled." to
                    GoogleUse.BARCODES_BUNDLED,
                "com.google.android.gms.vision." to GoogleUse.VISION,
                "com.google.android.gms.net." to GoogleUse.NETWORK,
                "com.google.android.gms.internal.cronet." to GoogleUse.NETWORK,
                "org.chromium.net.impl.JavaCronetProvider" to GoogleUse.NETWORK_OWN,
                "org.chromium.net.impl.NativeCronetProvider" to GoogleUse.NETWORK_OWN,
                // `play-services-auth-base`: tokens for the phone's Google accounts. Of Google's
                // common libraries only the sign-in one brings it along.
                "com.google.android.gms.auth.GoogleAuthUtil" to GoogleUse.SIGN_IN,
                "com.google.android.gms.auth.GoogleAuthException" to GoogleUse.SIGN_IN,
                "com.google.android.gms.auth.AccountChangeEvent" to GoogleUse.SIGN_IN,
                "com.google.android.gms.auth.TokenData" to GoogleUse.SIGN_IN,
                "com.google.android.gms.auth.UserRecoverableAuthException" to GoogleUse.SIGN_IN,
                "com.google.android.gms.auth.account." to GoogleUse.SIGN_IN,
                "com.google.android.gms.internal.auth." to GoogleUse.SIGN_IN,
                // Clearcut: Google's own logging of how its libraries are used.
                "com.google.android.gms.clearcut." to GoogleUse.MEASUREMENT,
                "com.google.android.gms.internal.clearcut." to GoogleUse.MEASUREMENT,
                "com.google.android.gms.internal.vision." to GoogleUse.VISION,
                // What the base libraries bring into every app that has any of Play services.
                "com.google.android.gms.auth.api.signin." to null,
                "com.google.android.gms.common." to null,
                "com.google.android.gms.internal.common." to null,
                "com.google.android.gms.base." to null,
                "com.google.android.gms.internal.base." to null,
                "com.google.android.gms.tasks." to null,
                "com.google.android.gms.internal.tasks." to null,
                "com.google.android.gms.dynamic." to null,
                "com.google.android.gms.dynamite." to null,
                "com.google.android.gms.signin." to null,
                "com.google.android.gms.security." to null,
                "com.google.android.gms.actions." to null,
                "com.google.android.gms.stats." to null,
                "com.google.android.gms.internal.stats." to null,
                "com.google.android.gms.flags." to null,
                "com.google.android.gms.internal.flags." to null,
                // ML Kit's base, which comes with every part of it.
                "com.google.android.gms.internal.mlkit_common." to null,
                "com.google.android.gms.internal.mlkit_vision_common." to null,
            )
            .sortedByDescending { it.first.length }

    /** What the manifest shows: the permissions it asks for and the entries it declares. */
    fun fromManifest(permissions: Collection<String>, metaDataKeys: Collection<String>) =
        (permissions.mapNotNull { name ->
                PERMISSIONS[name]?.let { UseEvidence(it, EvidenceKind.PERMISSION, name) }
            } +
                metaDataKeys.mapNotNull { name ->
                    META_DATA[name]?.let { UseEvidence(it, EvidenceKind.META_DATA, name) }
                })
            .sortedWith(ORDER)

    /** What the code shows, from the names of the classes it defines. */
    fun fromClasses(classNames: Sequence<String>): CodeUses {
        val uses = LinkedHashMap<GoogleUse, String>()
        val unknown = LinkedHashMap<String, String>()
        for (name in classNames) {
            // Every mark but Cronet's starts with "com.": most classes are passed over at once.
            if (!name.startsWith("com.") && !name.startsWith(CRONET_PACKAGE)) continue
            val rule = CLASSES.firstOrNull { name.startsWith(it.first) }
            when {
                rule != null -> rule.second?.let { uses.putIfAbsent(it, name) }
                name.startsWith(PLAY_SERVICES_PACKAGE) ->
                    part(name)?.let { unknown.putIfAbsent(it, name) }
            }
        }
        // With the model inside the app, the classes that download it are only along for the ride.
        if (GoogleUse.BARCODES_BUNDLED in uses) uses.remove(GoogleUse.BARCODES)
        // Cronet's own code matters only as the fallback for the one from Play services.
        if (GoogleUse.NETWORK_OWN in uses) {
            if (GoogleUse.NETWORK in uses) uses.remove(GoogleUse.NETWORK)
            else uses.remove(GoogleUse.NETWORK_OWN)
        }
        return CodeUses(
            uses = uses.map { UseEvidence(it.key, EvidenceKind.CLASS, it.value) }.sortedWith(ORDER),
            unknownParts = unknown.values.toList(),
        )
    }

    /**
     * The part of Play services a class belongs to: the package under `com.google.android.gms`, or
     * the one under `internal`, where Google keeps the inside of every part (`appset` and
     * `internal.appset` are one part). Null for a class directly in the package, which belongs to
     * none. A package name of one or two letters is no part but a renamed one: all of those are
     * [RENAMED], because their names say nothing about how many parts they were.
     */
    private fun part(className: String): String? {
        val rest = className.substring(PLAY_SERVICES_PACKAGE.length)
        val first = rest.indexOf('.')
        if (first < 0) return null
        val name =
            if (rest.startsWith("internal.")) {
                val second = rest.indexOf('.', first + 1)
                if (second < 0) return null
                rest.substring(first + 1, second)
            } else {
                rest.substring(0, first)
            }
        return if (name.length <= RENAMED_PACKAGE_LENGTH) RENAMED else name
    }

    /**
     * Whether a class of Play services sits in a package whose name a build tool shortened
     * (`com.google.android.gms.a.a`, seen in apps preinstalled on the first test phone). What such
     * code does cannot be read from its name.
     */
    fun isRenamed(className: String): Boolean =
        className.startsWith(PLAY_SERVICES_PACKAGE) && part(className) == RENAMED

    // No package can be called this.
    private const val RENAMED = "?"

    // The shortest names Google gives a part have three letters (ads, gcm, iid, pay).
    private const val RENAMED_PACKAGE_LENGTH = 2

    /**
     * The rule. The most serious use decides. Without one, "no sign" is said only when all of the
     * app's code was read, Play services was seen in it and every part of it is on the list: an app
     * that declares Play services but shows none of it has its code renamed, and says nothing.
     */
    fun withoutGoogle(uses: List<UseEvidence>, code: CodeEvidence?): WithoutGoogle =
        when {
            uses.any { it.use.reach == Reach.WHOLE_APP } -> WithoutGoogle.MAY_NOT_WORK
            uses.any { it.use.reach == Reach.PART } -> WithoutGoogle.PARTS_MAY_NOT_WORK
            code == null ||
                code.status != CodeStatus.READ ||
                code.playServicesClass == null ||
                code.unknownParts.isNotEmpty() -> WithoutGoogle.CANNOT_TELL
            else -> WithoutGoogle.NO_SIGN
        }

    /** Most serious use first, and within a use the manifest before the code. */
    val ORDER: Comparator<UseEvidence> = compareBy<UseEvidence> { it.use }.thenBy { it.kind }

    /** The evidence use by use, in [ORDER]: a finding says each use once, with all its marks. */
    fun byUse(uses: List<UseEvidence>): List<Pair<GoogleUse, List<UseEvidence>>> =
        uses.sortedWith(ORDER).groupBy { it.use }.toList()
}
