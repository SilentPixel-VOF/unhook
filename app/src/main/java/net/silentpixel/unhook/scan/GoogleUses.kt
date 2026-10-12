package net.silentpixel.unhook.scan

import kotlinx.serialization.Serializable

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
@Serializable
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
    /** Passkeys and security keys through Play services (Google's `play-services-fido`). */
    FIDO(Reach.PART),
    LOCATION(Reach.PART),
    /** Purchases and subscriptions through the Play Store. */
    PURCHASES(Reach.PART, playStore = true),
    PAY(Reach.PART),
    CAST(Reach.PART),
    GAMES(Reach.PART),
    /**
     * Google Photos' backup kit, with which a phone maker's gallery shows and switches backup to
     * Google Photos. It talks to the Google Photos app, which does the backing up.
     */
    PHOTOS_BACKUP(Reach.PART),
    /**
     * ML Kit's generative AI (prompts, summaries, proofreading, rewriting, image descriptions),
     * which runs Google's Gemini Nano model through Android AICore, an app of Google's that few
     * phones have. Every one of these libraries binds to AICore's service; none carries a model.
     */
    AI_CORE(Reach.PART),
    /**
     * ML Kit's speech recognition (`genai-speech-recognition`, an alpha), which binds to a service
     * in Google's Speech Services app (`com.google.android.tts`) and checks its signature; it has
     * no network code of its own. Read from the library on Google's Maven, 2026-10-12.
     */
    SPEECH_SERVICES(Reach.PART),
    /**
     * A custom ML Kit model hosted on Firebase (`linkfirebase`). The library downloads it from
     * mlkit.googleapis.com itself, but refuses without a Firebase instance token, which
     * `firebase-iid` gets only from Play services. Read from both libraries, 2026-10-12.
     */
    FIREBASE_MODEL(Reach.PART),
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
     * Any other part of ML Kit (text, faces, image labels, languages, smart replies, document
     * scanning) in the form whose model Play services provides. Not said for a part whose model the
     * app carries too ([ML_KIT_BUNDLED]).
     */
    ML_KIT(Reach.PART),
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
    /**
     * A part of ML Kit with its model inside the app. Like [BARCODES_BUNDLED], such a library may
     * bring the Play services form of the same part along, which then says nothing.
     */
    ML_KIT_BUNDLED(Reach.NOTHING),
    /**
     * ML Kit's translation, entity extraction and digital ink, which download their models from
     * Google's servers themselves (dl.google.com, www.gstatic.com) with their own network code, not
     * through Play services. Read from the libraries on Google's Maven, 2026-10-11.
     */
    ML_KIT_DOWNLOADS(Reach.NOTHING),
}

/** Where a use was seen. Declared in the order a finding lists them: the manifest first. */
@Serializable
enum class EvidenceKind {
    PERMISSION,
    META_DATA,
    CLASS,
}

/** One mark of a [use]: the permission, manifest entry or class that shows it, by [name]. */
@Serializable data class UseEvidence(val use: GoogleUse, val kind: EvidenceKind, val name: String)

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
                "com.google.android.gms.fido." to GoogleUse.FIDO,
                "com.google.android.gms.internal.fido." to GoogleUse.FIDO,
                // Not on Google's Maven: read from the gallery preinstalled on the first test
                // phone, whose kit names the Google Photos app's backup service.
                "com.google.android.gms.internal.photos_backup." to GoogleUse.PHOTOS_BACKUP,
                "com.google.android.libraries.photos.sdk.backup." to GoogleUse.PHOTOS_BACKUP,
                // ML Kit's parts that fetch their own models, its generative AI through AICore,
                // its speech recognition through Google's Speech Services app, and custom models
                // from Firebase, which need a token from Play services.
                "com.google.android.gms.internal.mlkit_translate." to GoogleUse.ML_KIT_DOWNLOADS,
                "com.google.android.gms.internal.mlkit_entity_extraction." to
                    GoogleUse.ML_KIT_DOWNLOADS,
                "com.google.android.gms.internal.mlkit_vision_digital_ink." to
                    GoogleUse.ML_KIT_DOWNLOADS,
                "com.google.android.gms.internal.mlkit_vision_digital_ink_common." to
                    GoogleUse.ML_KIT_DOWNLOADS,
                "com.google.android.gms.internal.mlkit_genai_prompt." to GoogleUse.AI_CORE,
                "com.google.android.gms.internal.mlkit_genai_summarization." to GoogleUse.AI_CORE,
                "com.google.android.gms.internal.mlkit_genai_proofreading." to GoogleUse.AI_CORE,
                "com.google.android.gms.internal.mlkit_genai_rewriting." to GoogleUse.AI_CORE,
                "com.google.android.gms.internal.mlkit_genai_image_description." to
                    GoogleUse.AI_CORE,
                "com.google.android.gms.internal.mlkit_genai_speech." to GoogleUse.SPEECH_SERVICES,
                "com.google.android.gms.internal.mlkit_linkfirebase." to GoogleUse.FIREBASE_MODEL,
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
                "com.google.android.gms.internal.mlkit_vision_label_common." to null,
                "com.google.android.gms.internal.mlkit_vision_label_custom_common." to null,
                "com.google.android.gms.internal.mlkit_vision_pose_common." to null,
                "com.google.android.gms.internal.mlkit_vision_internal_vkp." to null,
                "com.google.android.gms.internal.mlkit_language_id_common." to null,
                "com.google.android.gms.internal.mlkit_smart_reply_common." to null,
                "com.google.android.gms.internal.mlkit_genai_common." to null,
            )
            .plus(ML_KIT_PARTS.flatMap { part -> part.marks.map { it.key to it.value } })
            .sortedByDescending { it.first.length }

    /**
     * The parts of ML Kit other than barcodes, each with the packages of its two forms, checked
     * against the libraries in Google's Maven repository. A part whose model is inside the app
     * needs nothing, even when the Play services form came along with it, as it does for faces and
     * text. AutoML image labels and custom object detection run a model the app gives them; one
     * fetched from Firebase comes through `mlkit_linkfirebase`, [GoogleUse.FIREBASE_MODEL].
     */
    // A getter, as CLASSES above is built from it first.
    private val ML_KIT_PARTS: List<MlKitPart>
        get() =
            listOf(
                MlKitPart(
                    fromPlayServices = listOf("mlkit_vision_face."),
                    inApp = listOf("mlkit_vision_face_bundled."),
                ),
                MlKitPart(
                    // The common text package comes with both forms, so the bundled one is told
                    // apart by its own package or by the descriptor of the module it carries.
                    fromPlayServices = listOf("mlkit_vision_text_common."),
                    inApp =
                        listOf(
                            "mlkit_vision_text_bundled_common.",
                            "dynamite.descriptors.com.google.mlkit.dynamite.text.",
                        ),
                ),
                MlKitPart(listOf("mlkit_vision_label."), listOf("mlkit_vision_label_bundled.")),
                MlKitPart(
                    listOf("mlkit_vision_label_custom."),
                    listOf("mlkit_vision_label_custom_bundled."),
                ),
                MlKitPart(listOf("mlkit_language_id."), listOf("mlkit_language_id_bundled.")),
                MlKitPart(listOf("mlkit_smart_reply."), listOf("mlkit_smart_reply_bundled.")),
                // Only from Play services.
                MlKitPart(listOf("mlkit_vision_document_scanner."), emptyList()),
                MlKitPart(listOf("mlkit_vision_subject_segmentation."), emptyList()),
                // Only inside the app.
                MlKitPart(emptyList(), listOf("mlkit_vision_object_detection_bundled.")),
                MlKitPart(emptyList(), listOf("mlkit_vision_segmentation_bundled.")),
                MlKitPart(emptyList(), listOf("mlkit_vision_pose_bundled.")),
                MlKitPart(emptyList(), listOf("mlkit_vision_pose_bundled_accurate.")),
                MlKitPart(emptyList(), listOf("mlkit_vision_label_automl.")),
                MlKitPart(emptyList(), listOf("mlkit_vision_object_detection_custom.")),
            )

    /** One part of ML Kit: its packages, without `com.google.android.gms.` and `internal.`. */
    private class MlKitPart(fromPlayServices: List<String>, inApp: List<String>) {
        private fun full(name: String) =
            PLAY_SERVICES_PACKAGE + (if (name.startsWith("dynamite.")) "" else "internal.") + name

        val playServices = fromPlayServices.map(::full)
        val bundled = inApp.map(::full)
        val marks: Map<String, GoogleUse> =
            playServices.associateWith { GoogleUse.ML_KIT } +
                bundled.associateWith { GoogleUse.ML_KIT_BUNDLED }
    }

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
        val mlKit = ArrayList<String>()
        for (name in classNames) {
            // Every mark but Cronet's starts with "com.": most classes are passed over at once.
            if (!name.startsWith("com.") && !name.startsWith(CRONET_PACKAGE)) continue
            val rule = CLASSES.firstOrNull { name.startsWith(it.first) }
            when {
                rule?.second == GoogleUse.ML_KIT || rule?.second == GoogleUse.ML_KIT_BUNDLED ->
                    mlKit += name
                rule != null -> rule.second?.let { uses.putIfAbsent(it, name) }
                name.startsWith(PLAY_SERVICES_PACKAGE) ->
                    part(name)?.let { unknown.putIfAbsent(it, name) }
            }
        }
        // With the model inside the app, the classes that download it are only along for the ride.
        if (GoogleUse.BARCODES_BUNDLED in uses) uses.remove(GoogleUse.BARCODES)
        // Part by part: the model inside the app, or else the one from Play services.
        for (part in ML_KIT_PARTS) {
            val inApp = mlKit.firstOrNull { name -> part.bundled.any { name.startsWith(it) } }
            val fromPlay = mlKit.firstOrNull { name ->
                part.playServices.any { name.startsWith(it) }
            }
            when {
                inApp != null -> uses.putIfAbsent(GoogleUse.ML_KIT_BUNDLED, inApp)
                fromPlay != null -> uses.putIfAbsent(GoogleUse.ML_KIT, fromPlay)
            }
        }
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
