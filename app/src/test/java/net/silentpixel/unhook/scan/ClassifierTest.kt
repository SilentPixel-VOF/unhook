package net.silentpixel.unhook.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassifierTest {

    // Digests from the real data file, so a test cannot pass against made-up certificates.
    private val googleOriginal = "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83"
    private val googleRotated = "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053"
    private val googleModule = "5fa42212ad403e22dd6efe75f3f31184051fef744c0b05be5c73edf60bf62c1e"
    private val microG = "8b1dfe07a73975ea964192555492e1fe1c8cf4f3490063865ebe3f6bdfbe597d"
    private val oem = "51a5f57d548922c625d498ca33ff5ba1457325ea29e64f2be3414c31382847a4"
    private val someDeveloper = "00".repeat(32)

    private val classifier = Classifier(loadCertificates(), trackersChecked = true)

    private fun app(
        packageName: String,
        vararg signers: String,
        playServices: String? = null,
        isAndroidModule: Boolean = false,
    ) =
        InstalledApp(
            packageName = packageName,
            label = packageName.substringAfterLast('.'),
            isSystem = false,
            isEnabled = true,
            hasCode = true,
            isAndroidModule = isAndroidModule,
            signers = signers.map { Signer(it, "CN=test") },
            playServicesVersion = playServices,
        )

    @Test
    fun `an app signed with a Google certificate is a Google app, with that certificate as evidence`() {
        val result = classifier.classify(listOf(app("com.google.android.gm", googleOriginal)))

        assertEquals(listOf("com.google.android.gm"), result.googleApps.map { it.app.packageName })
        assertEquals(googleOriginal, result.googleApps.single().certificate.sha256)
    }

    @Test
    fun `the package name does not matter when the certificate is Google's`() {
        // Chrome's package is com.android.chrome: no "google" in it.
        val result = classifier.classify(listOf(app("com.android.chrome", googleOriginal)))

        assertEquals(1, result.googleApps.size)
    }

    @Test
    fun `a Google certificate anywhere in the signing history counts`() {
        // Key rotation: Android reports the new certificate first on some versions.
        val result =
            classifier.classify(listOf(app("com.google.android.gms", someDeveloper, googleRotated)))

        assertEquals(googleRotated, result.googleApps.single().certificate.sha256)
    }

    @Test
    fun `microG under Play services' package name is a replacement, not a Google app`() {
        val result =
            classifier.classify(
                listOf(app("com.google.android.gms", microG, playServices = "240913000"))
            )

        assertTrue(result.googleApps.isEmpty())
        assertTrue(result.playServicesApps.isEmpty())
        assertEquals(
            listOf("com.google.android.gms"),
            result.googleReplacements.map { it.packageName },
        )
    }

    @Test
    fun `an app offering a push service of its own is a replacement, whatever its code holds`() {
        // ReVanced's GmsCore: microG under a name of its own, full of Play services' API.
        val gmsCore =
            app("app.revanced.android.gms", someDeveloper, playServices = "12451000")
                .copy(
                    declaredPushService = "app.revanced.android.c2dm.permission.SEND",
                    code =
                        CodeEvidence(
                            CodeStatus.READ,
                            listOf(TrackerMatch(Tracker(312, "Google AdMob", "x", "", ""), "x")),
                            "com.google.android.gms.BR",
                        ),
                )

        val result = classifier.classify(listOf(gmsCore))

        assertEquals(listOf(gmsCore), result.googleReplacements)
        assertTrue(result.playServicesApps.isEmpty())
        assertTrue(result.trackerApps.isEmpty())
    }

    @Test
    fun `an OEM overlay with a Google package name is no finding`() {
        val result = classifier.classify(listOf(app("com.google.android.overlay.gms", oem)))

        assertNoFindings(result)
    }

    @Test
    fun `a Google-signed module of Android is set apart, not listed as a Google app`() {
        val result =
            classifier.classify(listOf(app("com.google.android.networkstack", googleModule)))

        assertTrue(result.googleApps.isEmpty())
        assertEquals(1, result.androidModules.size)
    }

    @Test
    fun `Android's own module list counts where the name list does not know the package`() {
        val result =
            classifier.classify(
                listOf(
                    app("com.google.android.adservices.api", googleModule, isAndroidModule = true)
                )
            )

        assertEquals(1, result.androidModules.size)
    }

    @Test
    fun `a module's package name alone, without Google's certificate, is not a module finding`() {
        val result = classifier.classify(listOf(app("com.google.android.networkstack", oem)))

        assertNoFindings(result)
    }

    @Test
    fun `the count shown during a scan is the Google apps the result lists`() {
        val apps =
            listOf(
                app("com.google.android.gm", googleOriginal),
                app("com.google.android.gms", someDeveloper, googleRotated),
                app("com.google.android.networkstack", googleModule),
                app("com.google.android.adservices.api", googleModule, isAndroidModule = true),
                app("com.google.android.gms", microG),
                app("com.google.android.overlay.gms", oem),
                app("org.example.notes", someDeveloper),
            )

        assertEquals(
            classifier.classify(apps).googleApps.map { it.app },
            apps.filter(classifier::isGoogleApp),
        )
        assertEquals(2, apps.count(classifier::isGoogleApp))
    }

    @Test
    fun `an app declaring a Play services version depends on Play services`() {
        val result =
            classifier.classify(
                listOf(app("com.example.bank", someDeveloper, playServices = "12451000"))
            )

        assertEquals("12451000", result.playServicesApps.single().declaredVersion)
        assertTrue(result.googleApps.isEmpty())
    }

    @Test
    fun `a Google app declaring a Play services version is listed once, as a Google app`() {
        val result =
            classifier.classify(
                listOf(app("com.google.android.gm", googleOriginal, playServices = "263780000"))
            )

        assertEquals(1, result.googleApps.size)
        assertTrue(result.playServicesApps.isEmpty())
    }

    @Test
    fun `a clean app produces no finding`() {
        val result = classifier.classify(listOf(app("org.example.notes", someDeveloper)))

        assertNoFindings(result)
        assertEquals(1, result.appCount)
    }

    private fun assertNoFindings(result: ScanResult) {
        assertTrue(result.googleApps.isEmpty())
        assertTrue(result.playServicesApps.isEmpty())
        assertTrue(result.androidModules.isEmpty())
        assertTrue(result.googleReplacements.isEmpty())
        assertTrue(result.trackerApps.isEmpty())
    }

    // Tracker and code rules.

    private val analytics =
        Tracker(49, "Google Firebase Analytics", "com.google.firebase.analytics.", "", "test")

    private fun withCode(
        app: InstalledApp,
        status: CodeStatus = CodeStatus.READ,
        trackers: List<TrackerMatch> = emptyList(),
        playServicesClass: String? = null,
    ) = app.copy(code = CodeEvidence(status, trackers, playServicesClass))

    @Test
    fun `someone else's app with a tracker's code is listed with the class as evidence`() {
        val match = TrackerMatch(analytics, "com.google.firebase.analytics.FirebaseAnalytics")
        val result =
            classifier.classify(
                listOf(withCode(app("com.example.game", someDeveloper), trackers = listOf(match)))
            )

        assertEquals(listOf(match), result.trackerApps.single().trackers)
    }

    @Test
    fun `Play services code alone puts an app in the Play services section, with the class`() {
        val result =
            classifier.classify(
                listOf(
                    withCode(
                        app("com.example.maps", someDeveloper),
                        playServicesClass = "com.google.android.gms.maps.MapView",
                    )
                )
            )

        val finding = result.playServicesApps.single()
        assertEquals("com.google.android.gms.maps.MapView", finding.className)
        assertEquals(null, finding.declaredVersion)
    }

    @Test
    fun `an app can both use Play services and carry trackers`() {
        val match = TrackerMatch(analytics, "com.google.firebase.analytics.FirebaseAnalytics")
        val result =
            classifier.classify(
                listOf(
                    withCode(
                        app("com.example.shop", someDeveloper, playServices = "12451000"),
                        trackers = listOf(match),
                    )
                )
            )

        assertEquals(1, result.playServicesApps.size)
        assertEquals(1, result.trackerApps.size)
    }

    @Test
    fun `an app that uses Play services gets a verdict from its manifest and its code together`() {
        val push =
            UseEvidence(
                GoogleUse.PUSH,
                EvidenceKind.PERMISSION,
                "com.google.android.c2dm.permission.RECEIVE",
            )
        val licence =
            UseEvidence(
                GoogleUse.LICENCE_CHECK,
                EvidenceKind.CLASS,
                "com.pairip.licensecheck.LicenseClient",
            )
        val app =
            app("com.example.paid", someDeveloper, playServices = "12451000")
                .copy(
                    manifestUses = listOf(push),
                    code =
                        CodeEvidence(
                            CodeStatus.READ,
                            emptyList(),
                            "com.google.android.gms.common.Api",
                            uses = listOf(licence),
                            unknownParts = listOf("com.google.android.gms.fitness.Fitness"),
                        ),
                )

        val finding = classifier.classify(listOf(app)).playServicesApps.single()

        assertEquals(WithoutGoogle.MAY_NOT_WORK, finding.withoutGoogle)
        // The most serious use first, whichever of the two it was seen in.
        assertEquals(listOf(licence, push), finding.uses)
        // The verdict does not rest on the part that is not on the list, so it is not listed.
        assertTrue(finding.unknownParts.isEmpty())
    }

    @Test
    fun `an app that uses the Play Store without Play services is listed for that alone`() {
        // The second test phone's Pydroid add-on: a licence check, and nothing of Play services.
        val licence =
            UseEvidence(
                GoogleUse.LICENCE_CHECK,
                EvidenceKind.PERMISSION,
                "com.android.vending.CHECK_LICENSE",
            )
        val app =
            app("com.example.addon", someDeveloper)
                .copy(
                    manifestUses = listOf(licence),
                    code = CodeEvidence(CodeStatus.READ, emptyList(), null),
                )

        val finding = classifier.classify(listOf(app)).playServicesApps.single()

        assertEquals(WithoutGoogle.MAY_NOT_WORK, finding.withoutGoogle)
        assertEquals(listOf(licence), finding.uses)
        assertFalse(finding.containsPlayServices)
    }

    @Test
    fun `a use that is not the Play Store's does not list an app without Play services`() {
        // The advertising ID permission alone says nothing about Play services or the Play Store.
        val adId =
            UseEvidence(
                GoogleUse.ADS,
                EvidenceKind.PERMISSION,
                "com.google.android.gms.permission.AD_ID",
            )
        val app =
            app("com.example.game", someDeveloper)
                .copy(
                    manifestUses = listOf(adId),
                    code = CodeEvidence(CodeStatus.READ, emptyList(), null),
                )

        assertTrue(classifier.classify(listOf(app)).playServicesApps.isEmpty())
    }

    @Test
    fun `the parts that are not on the list are the evidence where that is why it cannot be told`() {
        val app =
            withCode(
                    app("com.example.fit", someDeveloper),
                    playServicesClass = "com.google.android.gms.common.Api",
                )
                .let {
                    it.copy(
                        code =
                            it.code?.copy(
                                unknownParts = listOf("com.google.android.gms.fitness.Fitness")
                            )
                    )
                }

        val finding = classifier.classify(listOf(app)).playServicesApps.single()

        assertEquals(WithoutGoogle.CANNOT_TELL, finding.withoutGoogle)
        assertEquals(listOf("com.google.android.gms.fitness.Fitness"), finding.unknownParts)
    }

    @Test
    fun `an app that only declares Play services cannot be told`() {
        val finding =
            classifier
                .classify(listOf(app("com.example.bank", someDeveloper, playServices = "1")))
                .playServicesApps
                .single()

        assertEquals(WithoutGoogle.CANNOT_TELL, finding.withoutGoogle)
    }

    @Test
    fun `the apps that may not work are listed first, then by name`() {
        fun using(name: String, vararg classes: String) =
            withCode(app(name, someDeveloper), playServicesClass = classes.first()).let {
                it.copy(
                    code = it.code?.copy(uses = GoogleUses.fromClasses(classes.asSequence()).uses)
                )
            }

        val result =
            classifier.classify(
                listOf(
                    using("com.example.alpha", "com.google.android.gms.ads.AdView"),
                    using("com.example.beta", "com.google.android.gms.maps.GoogleMap"),
                    using("com.example.gamma", "com.google.android.vending.licensing.Policy"),
                    using("com.example.delta", "com.google.android.gms.maps.GoogleMap"),
                )
            )

        assertEquals(
            listOf("gamma", "beta", "delta", "alpha"),
            result.playServicesApps.map { it.app.label },
        )
    }

    @Test
    fun `Google's own apps are not read for trackers, nor are packages without code`() {
        assertEquals(false, classifier.shouldReadCode(app("com.google.android.gm", googleOriginal)))
        assertEquals(
            false,
            classifier.shouldReadCode(app("com.example.overlay", oem).copy(hasCode = false)),
        )
        assertEquals(true, classifier.shouldReadCode(app("com.example.game", someDeveloper)))
    }

    @Test
    fun `apps whose code could not be read are counted, not passed off as clean`() {
        val result =
            classifier.classify(
                listOf(
                    withCode(app("com.example.a", someDeveloper), status = CodeStatus.NO_DEX),
                    withCode(app("com.example.b", someDeveloper), status = CodeStatus.NO_DEX),
                    withCode(app("com.example.c", someDeveloper), status = CodeStatus.UNREADABLE),
                    withCode(app("com.example.d", someDeveloper)),
                )
            )

        assertEquals(2, result.codeNotInApk)
        assertEquals(1, result.codeUnreadable)
    }

    @Test
    fun `without tracker data the result says trackers were not checked, not that none were found`() {
        val result =
            Classifier(loadCertificates(), trackersChecked = false)
                .classify(listOf(app("com.example.game", someDeveloper)))

        assertEquals(false, result.trackersChecked)
        assertTrue(result.trackerApps.isEmpty())
    }
}
