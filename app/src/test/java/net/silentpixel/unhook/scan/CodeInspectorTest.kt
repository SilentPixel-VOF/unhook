package net.silentpixel.unhook.scan

import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CodeInspectorTest {

    @get:Rule val tmp = TemporaryFolder()

    // Signatures written the way Exodus writes them.
    private val analytics =
        Tracker(1, "Analytics", "com.google.firebase.analytics.", "https://example.com", "test")
    private val ads =
        Tracker(
            2,
            "Ads",
            "com.google.android.gms.ads.|com.google.ads.",
            "https://example.com",
            "test",
        )
    private val inspector = CodeInspector(SignatureMatcher(listOf(analytics, ads)))

    private fun apk(name: String, vararg entries: Pair<String, ByteArray>): String {
        val file = tmp.newFile("$name.apk")
        ZipOutputStream(file.outputStream()).use { zip ->
            for ((entry, bytes) in entries) {
                zip.putNextEntry(ZipEntry(entry))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return file.path
    }

    @Test
    fun `finds each tracker once, with the class that matched as evidence`() {
        val evidence = inspector.inspect(listOf(apk("t", "classes.dex" to fixtureDex("trackers"))))

        assertEquals(CodeStatus.READ, evidence.status)
        assertEquals(
            mapOf(
                1 to "com.google.firebase.analytics.FirebaseAnalytics",
                2 to "com.google.android.gms.ads.AdView",
            ),
            evidence.trackers.associate { it.tracker.id to it.className },
        )
    }

    @Test
    fun `a clean app has no tracker and no Play services class`() {
        val evidence = inspector.inspect(listOf(apk("c", "classes.dex" to fixtureDex("clean"))))

        assertEquals(CodeStatus.READ, evidence.status)
        assertTrue(evidence.trackers.isEmpty())
        assertNull(evidence.playServicesClass)
    }

    @Test
    fun `Play services code is found even where no tracker signature matches`() {
        val evidence =
            inspector.inspect(listOf(apk("p", "classes.dex" to fixtureDex("playservices"))))

        assertTrue(evidence.trackers.isEmpty())
        assertEquals(
            "com.google.android.gms.common.GoogleApiAvailability",
            evidence.playServicesClass,
        )
    }

    @Test
    fun `what the app uses Google for is read from the same classes, with the class as evidence`() {
        val ads = inspector.inspect(listOf(apk("u", "classes.dex" to fixtureDex("trackers"))))
        val base = inspector.inspect(listOf(apk("b", "classes.dex" to fixtureDex("playservices"))))

        assertEquals(
            listOf(
                UseEvidence(
                    GoogleUse.ADS,
                    EvidenceKind.CLASS,
                    "com.google.android.gms.ads.AdView",
                )
            ),
            ads.uses,
        )
        // GoogleApiAvailability is in every app with Play services: no use, and nothing unknown.
        assertTrue(base.uses.isEmpty())
        assertTrue(base.unknownParts.isEmpty())
    }

    @Test
    fun `every DEX file of a multidex app is read, and split APKs too`() {
        val base =
            apk(
                "base",
                "classes.dex" to fixtureDex("clean"),
                "classes2.dex" to fixtureDex("playservices"),
            )
        val split = apk("split", "classes.dex" to fixtureDex("trackers"))

        val evidence = inspector.inspect(listOf(base, split))

        assertEquals(setOf(1, 2), evidence.trackers.map { it.tracker.id }.toSet())
        assertEquals(
            "com.google.android.gms.common.GoogleApiAvailability",
            evidence.playServicesClass,
        )
    }

    @Test
    fun `a DEX file outside the root is data, not code`() {
        val evidence =
            inspector.inspect(listOf(apk("a", "assets/classes.dex" to fixtureDex("trackers"))))

        assertEquals(CodeStatus.NO_DEX, evidence.status)
        assertTrue(evidence.trackers.isEmpty())
    }

    @Test
    fun `a damaged DEX file makes the result partial, and the rest is still read`() {
        val evidence =
            inspector.inspect(
                listOf(
                    apk(
                        "d",
                        "classes.dex" to ByteArray(300),
                        "classes2.dex" to fixtureDex("trackers"),
                    )
                )
            )

        assertEquals(CodeStatus.UNREADABLE, evidence.status)
        assertEquals(2, evidence.trackers.size)
    }

    @Test
    fun `a DEX file whose header lies makes the app unreadable, never stops the scan`() {
        val lying =
            fixtureDex("trackers").copyOf().also { dex ->
                java.nio.ByteBuffer.wrap(dex)
                    .order(java.nio.ByteOrder.LITTLE_ENDIAN)
                    .putInt(0x60, -1)
            }

        val evidence = inspector.inspect(listOf(apk("lying", "classes.dex" to lying)))

        assertEquals(CodeStatus.UNREADABLE, evidence.status)
    }

    @Test
    fun `a DEX entry that unpacks past the limit is unreadable, not read whole`() {
        // A real DEX file padded past a small limit stands in for a zip bomb; the other APK is
        // still read.
        val small = CodeInspector(SignatureMatcher(listOf(analytics, ads)), maxDexBytes = 64 * 1024)
        val big = fixtureDex("trackers") + ByteArray(128 * 1024)

        val evidence =
            small.inspect(
                listOf(
                    apk("big", "classes.dex" to big),
                    apk("ok", "classes.dex" to fixtureDex("trackers")),
                )
            )

        assertEquals(CodeStatus.UNREADABLE, evidence.status)
        assertEquals(setOf(1, 2), evidence.trackers.map { it.tracker.id }.toSet())
    }

    @Test
    fun `a file that is not an APK is unreadable`() {
        val notAnApk = tmp.newFile("x.apk").apply { writeText("not a zip") }.path

        assertEquals(CodeStatus.UNREADABLE, inspector.inspect(listOf(notAnApk)).status)
    }

    @Test
    fun `an unescaped dot matches any character, as in Exodus' regular expressions`() {
        val matcher = SignatureMatcher(listOf(analytics))
        val (found, _) = matcher.match(sequenceOf("com_google_firebase_analytics_X"))

        assertEquals(1, found.size)
    }

    @Test
    fun `an escaped dot matches only a dot`() {
        val strict = analytics.copy(codeSignature = "com\\.google\\.firebase\\.analytics\\.")
        val (found, _) =
            SignatureMatcher(listOf(strict)).match(sequenceOf("com_google_firebase_analytics_X"))

        assertTrue(found.isEmpty())
    }

    @Test
    fun `a signature with real regular-expression syntax is honoured`() {
        val anchored =
            analytics.copy(codeSignature = "^com.google.firebase.analytics.FirebaseAnalytics$")
        val (found, _) =
            SignatureMatcher(listOf(anchored))
                .match(sequenceOf("com.google.firebase.analytics.FirebaseAnalyticsHelper"))

        assertTrue(found.isEmpty())
    }

    @Test
    fun `the signature may match anywhere in the class name`() {
        val (found, _) =
            SignatureMatcher(listOf(ads)).match(sequenceOf("shaded.com.google.ads.Banner"))

        assertEquals(1, found.size)
    }

    @Test
    fun `a tracker without a code signature matches nothing, instead of everything`() {
        val networkOnly = analytics.copy(id = 4, codeSignature = "")
        val (found, _) =
            SignatureMatcher(listOf(networkOnly)).match(sequenceOf("org.example.clean.Main"))

        assertTrue(found.isEmpty())
    }

    @Test
    fun `the fast matching gives the same answer as the regular expression, always`() {
        val signatures =
            listOf(
                "com.google.firebase.analytics.",
                """com\.google\.ads\.""",
                "io.fabric.|com.crashlytics.|com.google.firebase.crashlytics",
                "a.a.a",
                "gms.gms",
                "ads",
                "x.",
            )
        val tokens =
            listOf("com", "google", "firebase", "analytics", "ads", "gms", "a", "x", "io", "fabric")
        val separators = listOf(".", "_", "\$", "")
        val random = java.util.Random(20260930)
        val names =
            List(5000) {
                buildString {
                    repeat(1 + random.nextInt(7)) {
                        append(tokens[random.nextInt(tokens.size)])
                        append(separators[random.nextInt(separators.size)])
                    }
                }
            }

        for (signature in signatures) {
            val tracker = analytics.copy(codeSignature = signature)
            val regex = Regex(signature)
            val matcher = SignatureMatcher(listOf(tracker))
            for (name in names) {
                val fast = matcher.match(sequenceOf(name)).first.isNotEmpty()
                assertEquals("'$signature' on '$name'", regex.containsMatchIn(name), fast)
            }
        }
    }
}
