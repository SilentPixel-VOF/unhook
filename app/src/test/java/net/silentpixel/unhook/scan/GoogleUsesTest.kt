package net.silentpixel.unhook.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The marks of each use, and the rule that turns them into a verdict. */
class GoogleUsesTest {

    private fun classes(vararg names: String) = GoogleUses.fromClasses(names.asSequence())

    private fun code(
        vararg names: String,
        status: CodeStatus = CodeStatus.READ,
        playServicesClass: String? = "com.google.android.gms.common.GoogleApiAvailability",
    ): CodeEvidence {
        val found = classes(*names)
        return CodeEvidence(status, emptyList(), playServicesClass, found.uses, found.unknownParts)
    }

    private fun verdict(code: CodeEvidence?, manifest: List<UseEvidence> = emptyList()) =
        GoogleUses.withoutGoogle(manifest + code?.uses.orEmpty(), code)

    // The marks.

    @Test
    fun `a permission or a manifest entry on the list is a use, with its name as evidence`() {
        val uses =
            GoogleUses.fromManifest(
                permissions =
                    listOf(
                        "android.permission.INTERNET",
                        "com.google.android.c2dm.permission.RECEIVE",
                        "com.android.vending.CHECK_LICENSE",
                    ),
                metaDataKeys = listOf("com.google.android.geo.API_KEY", "com.example.other"),
            )

        // Most serious first.
        assertEquals(
            listOf(
                UseEvidence(
                    GoogleUse.LICENCE_CHECK,
                    EvidenceKind.PERMISSION,
                    "com.android.vending.CHECK_LICENSE",
                ),
                UseEvidence(
                    GoogleUse.PUSH,
                    EvidenceKind.PERMISSION,
                    "com.google.android.c2dm.permission.RECEIVE",
                ),
                UseEvidence(
                    GoogleUse.MAPS,
                    EvidenceKind.META_DATA,
                    "com.google.android.geo.API_KEY",
                ),
            ),
            uses,
        )
    }

    @Test
    fun `a manifest without a mark shows no use`() {
        assertTrue(
            GoogleUses.fromManifest(listOf("android.permission.CAMERA"), emptyList()).isEmpty()
        )
    }

    @Test
    fun `code shows each use once, with the first class that matched`() {
        val found =
            classes(
                "com.example.app.Main",
                "com.google.android.gms.maps.GoogleMap",
                "com.google.android.gms.maps.MapView",
                "com.google.firebase.messaging.FirebaseMessagingService",
            )

        assertEquals(
            listOf(
                UseEvidence(
                    GoogleUse.PUSH,
                    EvidenceKind.CLASS,
                    "com.google.firebase.messaging.FirebaseMessagingService",
                ),
                UseEvidence(
                    GoogleUse.MAPS,
                    EvidenceKind.CLASS,
                    "com.google.android.gms.maps.GoogleMap",
                ),
            ),
            found.uses,
        )
        assertTrue(found.unknownParts.isEmpty())
    }

    @Test
    fun `only the sign-in screen shows Google sign-in, not the classes every app carries`() {
        val base = classes("com.google.android.gms.auth.api.signin.GoogleSignInAccount")
        val screen = classes("com.google.android.gms.auth.api.signin.internal.SignInHubActivity")

        assertTrue(base.uses.isEmpty())
        assertTrue(base.unknownParts.isEmpty())
        assertEquals(listOf(GoogleUse.SIGN_IN), screen.uses.map { it.use })
    }

    @Test
    fun `the base of Play services is neither a use nor unknown`() {
        val found =
            classes(
                "com.google.android.gms.common.GoogleApiAvailability",
                "com.google.android.gms.internal.common.zzi",
                "com.google.android.gms.tasks.Task",
                "com.google.android.gms.dynamite.DynamiteModule",
                "com.google.android.gms.security.ProviderInstaller",
            )

        assertTrue(found.uses.isEmpty())
        assertTrue(found.unknownParts.isEmpty())
    }

    @Test
    fun `the app set ID is a use that the app does not need, so it leaves no sign`() {
        // What the first test phone's Lock Screen Magazine contains besides its ads.
        val names =
            arrayOf(
                "com.google.android.gms.ads.mediation.MediationExtrasReceiver",
                "com.google.android.gms.internal.measurement.zza",
                "com.google.android.gms.appset.AppSet",
                "com.google.android.gms.internal.appset.zza",
            )
        val found = classes(*names)

        assertEquals(
            listOf(GoogleUse.ADS, GoogleUse.MEASUREMENT, GoogleUse.APP_SET_ID),
            found.uses.map { it.use },
        )
        assertEquals("com.google.android.gms.appset.AppSet", found.uses.last().name)
        assertTrue(found.unknownParts.isEmpty())
        assertEquals(WithoutGoogle.NO_SIGN, verdict(code(*names)))
    }

    @Test
    fun `barcode scanning with the model inside the app needs nothing, and hides the download`() {
        // What the second test phone's camera app contains: the bundled library brings the one
        // that downloads the model along, and ML Kit's base.
        val names =
            arrayOf(
                "com.google.android.gms.internal.mlkit_common.zzan",
                "com.google.android.gms.internal.mlkit_vision_barcode.zzai",
                "com.google.android.gms.internal.mlkit_vision_barcode_bundled.zzan",
                "com.google.android.gms.internal.mlkit_vision_common.zzaf",
            )
        val found = classes(*names)

        assertEquals(listOf(GoogleUse.BARCODES_BUNDLED), found.uses.map { it.use })
        assertTrue(found.unknownParts.isEmpty())
        assertEquals(WithoutGoogle.NO_SIGN, verdict(code(*names)))
    }

    @Test
    fun `barcode scanning with the model from Play services is a part that may not work`() {
        val names =
            arrayOf(
                "com.google.android.gms.internal.mlkit_common.zza",
                "com.google.android.gms.internal.mlkit_vision_barcode.zza",
            )

        assertEquals(listOf(GoogleUse.BARCODES), classes(*names).uses.map { it.use })
        assertEquals(WithoutGoogle.PARTS_MAY_NOT_WORK, verdict(code(*names)))
    }

    @Test
    fun `Mobile Vision is a part that may not work, whichever of its packages is seen`() {
        assertEquals(
            listOf(GoogleUse.VISION),
            classes("com.google.android.gms.internal.vision.o2").uses.map { it.use },
        )
        assertEquals(
            listOf(GoogleUse.VISION),
            classes("com.google.android.gms.vision.barcode.BarcodeDetector").uses.map { it.use },
        )
    }

    @Test
    fun `another part of ML Kit from Play services is a part that may not work`() {
        val names =
            arrayOf(
                "com.google.android.gms.internal.mlkit_common.zza",
                "com.google.android.gms.internal.mlkit_vision_document_scanner.zzb",
            )

        assertEquals(listOf(GoogleUse.ML_KIT), classes(*names).uses.map { it.use })
        assertTrue(classes(*names).unknownParts.isEmpty())
        assertEquals(WithoutGoogle.PARTS_MAY_NOT_WORK, verdict(code(*names)))
    }

    @Test
    fun `a part of ML Kit with its model inside the app needs nothing, and hides the download`() {
        // The bundled face and text libraries bring their Play services form along; text is told
        // apart by the descriptor of the module it carries.
        val face =
            arrayOf(
                "com.google.android.gms.internal.mlkit_vision_face.zza",
                "com.google.android.gms.internal.mlkit_vision_face_bundled.zzb",
            )
        val text =
            arrayOf(
                "com.google.android.gms.internal.mlkit_vision_text_common.zza",
                "com.google.android.gms.dynamite.descriptors.com.google.mlkit.dynamite.text.latin" +
                    ".ModuleDescriptor",
            )

        assertEquals(listOf(GoogleUse.ML_KIT_BUNDLED), classes(*face).uses.map { it.use })
        assertEquals(WithoutGoogle.NO_SIGN, verdict(code(*face)))
        assertEquals(listOf(GoogleUse.ML_KIT_BUNDLED), classes(*text).uses.map { it.use })
        assertEquals(
            listOf(GoogleUse.ML_KIT),
            classes("com.google.android.gms.internal.mlkit_vision_text_common.zza").uses.map {
                it.use
            },
        )
    }

    @Test
    fun `each part of ML Kit is judged on its own`() {
        // Faces inside the app, image labels from Play services: the labels may not work.
        val found =
            classes(
                "com.google.android.gms.internal.mlkit_vision_face_bundled.zzb",
                "com.google.android.gms.internal.mlkit_vision_label.zzc",
            )

        assertEquals(
            listOf(GoogleUse.ML_KIT, GoogleUse.ML_KIT_BUNDLED),
            found.uses.map { it.use },
        )
        assertEquals(
            "com.google.android.gms.internal.mlkit_vision_label.zzc",
            found.uses.first().name,
        )
    }

    @Test
    fun `ML Kit's parts that download their own models need no Play services`() {
        // Translation, entity extraction and digital ink fetch their models from Google's servers
        // with their own network code (their libraries on Google's Maven, 2026-10-11).
        for (name in
            listOf(
                "com.google.android.gms.internal.mlkit_translate.zza",
                "com.google.android.gms.internal.mlkit_entity_extraction.zzb",
                "com.google.android.gms.internal.mlkit_vision_digital_ink.zzc",
                "com.google.android.gms.internal.mlkit_vision_digital_ink_common.zzd",
            )) {
            val names = arrayOf("com.google.android.gms.internal.mlkit_common.zza", name)
            assertEquals(
                name,
                listOf(GoogleUse.ML_KIT_DOWNLOADS),
                classes(*names).uses.map { it.use },
            )
            assertTrue(name, classes(*names).unknownParts.isEmpty())
            assertEquals(name, WithoutGoogle.NO_SIGN, verdict(code(*names)))
        }
    }

    @Test
    fun `AutoML labels and custom object detection carry their model`() {
        for (name in
            listOf(
                "com.google.android.gms.internal.mlkit_vision_label_automl.zza",
                "com.google.android.gms.internal.mlkit_vision_object_detection_custom.zzb",
            )) {
            assertEquals(name, listOf(GoogleUse.ML_KIT_BUNDLED), classes(name).uses.map { it.use })
            assertEquals(name, WithoutGoogle.NO_SIGN, verdict(code(name)))
        }
        // A custom model fetched from Firebase needs a token from Play services.
        val firebase = "com.google.android.gms.internal.mlkit_linkfirebase.zza"
        assertEquals(listOf(GoogleUse.FIREBASE_MODEL), classes(firebase).uses.map { it.use })
        assertEquals(WithoutGoogle.PARTS_MAY_NOT_WORK, verdict(code(firebase)))
    }

    @Test
    fun `ML Kit's generative AI through AICore and its speech recognition are parts`() {
        val prompt =
            arrayOf(
                "com.google.android.gms.internal.mlkit_genai_common.zza",
                "com.google.android.gms.internal.mlkit_genai_prompt.zzb",
            )

        assertEquals(listOf(GoogleUse.AI_CORE), classes(*prompt).uses.map { it.use })
        assertEquals(WithoutGoogle.PARTS_MAY_NOT_WORK, verdict(code(*prompt)))
        for (part in listOf("summarization", "proofreading", "rewriting", "image_description")) {
            assertEquals(
                part,
                listOf(GoogleUse.AI_CORE),
                classes("com.google.android.gms.internal.mlkit_genai_$part.zza").uses.map {
                    it.use
                },
            )
        }
        val speech = "com.google.android.gms.internal.mlkit_genai_speech.zza"
        assertEquals(listOf(GoogleUse.SPEECH_SERVICES), classes(speech).uses.map { it.use })
        assertEquals(WithoutGoogle.PARTS_MAY_NOT_WORK, verdict(code(speech)))
    }

    @Test
    fun `passkeys and security keys through Play services are a part`() {
        assertEquals(
            listOf(GoogleUse.FIDO),
            classes("com.google.android.gms.fido.fido2.Fido2ApiClient").uses.map { it.use },
        )
        assertEquals(
            listOf(GoogleUse.FIDO),
            classes("com.google.android.gms.internal.fido.zzd").uses.map { it.use },
        )
    }

    @Test
    fun `Google Photos' backup kit is a part, by either of its packages`() {
        // What the first test phone's gallery contains.
        val names =
            arrayOf(
                "com.google.android.gms.internal.photos_backup.zza",
                "com.google.android.libraries.photos.sdk.backup.GooglePhotosBackupApi",
            )

        assertEquals(listOf(GoogleUse.PHOTOS_BACKUP), classes(*names).uses.map { it.use })
        assertTrue(classes(*names).unknownParts.isEmpty())
        assertEquals(
            listOf(GoogleUse.PHOTOS_BACKUP),
            classes(names[1]).uses.map { it.use },
        )
        assertEquals(WithoutGoogle.PARTS_MAY_NOT_WORK, verdict(code(*names)))
    }

    @Test
    fun `Cronet from Play services is a part, unless the app has its own to fall back on`() {
        // What the second test phone's Live lock screen showed as unknown.
        val fromPlayServices = arrayOf("com.google.android.gms.net.PlayServicesCronetProvider")
        val withOwn = fromPlayServices + "org.chromium.net.impl.JavaCronetProvider"

        assertEquals(listOf(GoogleUse.NETWORK), classes(*fromPlayServices).uses.map { it.use })
        assertEquals(WithoutGoogle.PARTS_MAY_NOT_WORK, verdict(code(*fromPlayServices)))
        assertEquals(listOf(GoogleUse.NETWORK_OWN), classes(*withOwn).uses.map { it.use })
        assertEquals(WithoutGoogle.NO_SIGN, verdict(code(*withOwn)))
        // Cronet of its own, without Play services' one, has nothing to do with Google.
        assertTrue(classes("org.chromium.net.impl.NativeCronetProvider").uses.isEmpty())
    }

    @Test
    fun `Google account tokens from Play services are signing in with a Google account`() {
        // What the second test phone's Setup showed as unknown.
        val found = classes("com.google.android.gms.auth.AccountChangeEvent")

        assertEquals(listOf(GoogleUse.SIGN_IN), found.uses.map { it.use })
        assertTrue(found.unknownParts.isEmpty())
    }

    @Test
    fun `Google's own logging is measurement`() {
        assertEquals(
            listOf(GoogleUse.MEASUREMENT),
            classes("com.google.android.gms.internal.clearcut.c0").uses.map { it.use },
        )
    }

    @Test
    fun `a part that is not on the list is kept as unknown, once, with its first class`() {
        val found =
            classes(
                "com.google.android.gms.fitness.Fitness",
                "com.google.android.gms.fitness.data.DataSet",
                "com.google.android.gms.internal.fitness.zza",
                "com.google.android.gms.internal.wearable.zzb",
            )

        // A part and its inside under "internal" are one part: it is said once.
        assertEquals(
            listOf(
                "com.google.android.gms.fitness.Fitness",
                "com.google.android.gms.internal.wearable.zzb",
            ),
            found.unknownParts,
        )
    }

    @Test
    fun `renamed packages are one unknown, however many there are`() {
        // What the first test phone's OplusExSystemService contains.
        val found =
            classes(
                "com.google.android.gms.a.a.a\$a",
                "com.google.android.gms.b.a",
                "com.google.android.gms.c.a.a",
                "com.google.android.gms.internal.ab.c",
            )

        assertEquals(listOf("com.google.android.gms.a.a.a\$a"), found.unknownParts)
        assertEquals(
            WithoutGoogle.CANNOT_TELL,
            GoogleUses.withoutGoogle(
                emptyList(),
                code("com.google.android.gms.a.a.a\$a"),
            ),
        )
    }

    @Test
    fun `a package of one or two letters is renamed, a part's own name is not`() {
        assertTrue(GoogleUses.isRenamed("com.google.android.gms.a.a\$a"))
        assertTrue(GoogleUses.isRenamed("com.google.android.gms.internal.zz.a"))
        // Three letters is the shortest name Google gives a part.
        assertFalse(GoogleUses.isRenamed("com.google.android.gms.iid.InstanceID"))
        assertFalse(GoogleUses.isRenamed("com.google.android.gms.appset.AppSet"))
        assertFalse(GoogleUses.isRenamed("com.google.android.gms.R"))
        assertFalse(GoogleUses.isRenamed("com.example.a.B"))
    }

    @Test
    fun `a class directly in a package belongs to no part`() {
        val found = classes("com.google.android.gms.R", "com.google.android.gms.internal.zzabc")

        assertTrue(found.unknownParts.isEmpty())
    }

    @Test
    fun `a mark counts only at the start of a class name`() {
        val found =
            classes(
                "shaded.com.google.android.gms.maps.GoogleMap",
                "com.example.com.android.billingclient.Fake",
            )

        assertTrue(found.uses.isEmpty())
        assertTrue(found.unknownParts.isEmpty())
    }

    @Test
    fun `every use has a mark, or it could never be found`() {
        val marked =
            (GoogleUses.PERMISSIONS.values +
                    GoogleUses.META_DATA.values +
                    GoogleUses.CLASSES.mapNotNull { it.second })
                .toSet()

        assertEquals(GoogleUse.entries.toSet(), marked)
    }

    @Test
    fun `every class mark is inside one package, never a bare word`() {
        // A mark without its closing dot would also match a sibling package ("maps" and
        // "mapsplatform"). A whole class name, its last part capitalised, is the exception.
        val loose =
            GoogleUses.CLASSES.map { it.first }
                .filterNot { it.endsWith(".") || it.substringAfterLast('.').first().isUpperCase() }

        assertEquals(emptyList<String>(), loose)
    }

    // The rule.

    @Test
    fun `a licence check means the app may not work, whatever else is found`() {
        val manifest =
            GoogleUses.fromManifest(listOf("com.android.vending.CHECK_LICENSE"), emptyList())

        assertEquals(
            WithoutGoogle.MAY_NOT_WORK,
            verdict(code("com.google.android.gms.maps.GoogleMap"), manifest),
        )
        assertEquals(
            WithoutGoogle.MAY_NOT_WORK,
            verdict(code("com.pairip.licensecheck.LicenseClient")),
        )
    }

    @Test
    fun `a use that carries one function means parts may not work`() {
        assertEquals(
            WithoutGoogle.PARTS_MAY_NOT_WORK,
            verdict(code("com.google.android.gms.location.LocationRequest")),
        )
    }

    @Test
    fun `Play Integrity in the code is a part, not the whole app`() {
        assertEquals(
            WithoutGoogle.PARTS_MAY_NOT_WORK,
            verdict(code("com.google.android.play.core.integrity.IntegrityManager")),
        )
    }

    @Test
    fun `a use seen in the manifest counts when the code could not be read`() {
        val manifest =
            GoogleUses.fromManifest(listOf("com.google.android.c2dm.permission.RECEIVE"), listOf())

        assertEquals(WithoutGoogle.PARTS_MAY_NOT_WORK, verdict(null, manifest))
        assertEquals(
            WithoutGoogle.PARTS_MAY_NOT_WORK,
            verdict(code(status = CodeStatus.NO_DEX, playServicesClass = null), manifest),
        )
    }

    @Test
    fun `only ads and measurement, all of it read and known, is no sign`() {
        val manifest =
            GoogleUses.fromManifest(listOf("com.google.android.gms.permission.AD_ID"), emptyList())

        assertEquals(
            WithoutGoogle.NO_SIGN,
            verdict(
                code(
                    "com.google.android.gms.ads.AdView",
                    "com.google.android.gms.measurement.AppMeasurement",
                    "com.google.android.gms.common.api.Api",
                ),
                manifest,
            ),
        )
        assertEquals(WithoutGoogle.NO_SIGN, verdict(code("com.google.android.gms.common.api.Api")))
    }

    @Test
    fun `a part that is not on the list means it cannot be told`() {
        assertEquals(
            WithoutGoogle.CANNOT_TELL,
            verdict(
                code("com.google.android.gms.ads.AdView", "com.google.android.gms.fitness.Fitness")
            ),
        )
    }

    @Test
    fun `code that was not read, or not all of it, means it cannot be told`() {
        assertEquals(WithoutGoogle.CANNOT_TELL, verdict(null))
        assertEquals(
            WithoutGoogle.CANNOT_TELL,
            verdict(code(status = CodeStatus.NO_DEX, playServicesClass = null)),
        )
        assertEquals(
            WithoutGoogle.CANNOT_TELL,
            verdict(code("com.google.android.gms.ads.AdView", status = CodeStatus.UNREADABLE)),
        )
    }

    @Test
    fun `an app that declares Play services but shows none of it in its code cannot be told`() {
        // Its code is renamed, so nothing in it can be recognised: that is not "no sign".
        assertEquals(WithoutGoogle.CANNOT_TELL, verdict(code(playServicesClass = null)))
    }
}
