package net.silentpixel.unhook.scan

import org.junit.Assert.assertEquals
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

    private val classifier = Classifier(loadCertificates())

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
    }
}
