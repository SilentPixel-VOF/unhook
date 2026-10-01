package net.silentpixel.unhook.checklist

import java.io.File
import net.silentpixel.unhook.scan.DefaultRole
import net.silentpixel.unhook.scan.GoogleAppFinding
import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.GoogleTrackers
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.PlayServicesFinding
import net.silentpixel.unhook.scan.ScanResult
import net.silentpixel.unhook.scan.Tracker
import net.silentpixel.unhook.scan.TrackerFinding
import net.silentpixel.unhook.scan.TrackerMatch
import net.silentpixel.unhook.scan.WithoutGoogle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The bundled replacement set, as the app reads it. Unit tests run in the module folder. */
fun loadReplacements(): Replacements =
    Replacements.parse(File("src/main/assets/${Replacements.ASSET}").readText())

/** A swap entry for the rule tests, carrying only what the rules read. */
fun swap(packageName: String, name: String, effort: Effort, holdsData: Boolean = false) =
    Replacement(
        packageName = packageName,
        verdict = Verdict.SWAP,
        holdsData = holdsData,
        effort = effort,
        why = "x",
        alternatives = listOf(Alternative(name, "x", emptyList())),
        reviewed = "x",
    )

/** An entry without a swap: an app to disable, to leave in place or to do last. */
fun advice(packageName: String, verdict: Verdict) =
    Replacement(packageName = packageName, verdict = verdict, reviewed = "x")

class FootprintTest {

    // A set of our own, so a change to the bundled data cannot move these rules' tests.
    private val replacements =
        Replacements(
            listOf(
                swap("com.android.chrome", "Firefox", Effort.FIVE_MINUTES, holdsData = true),
                swap("com.google.android.gm", "Proton Mail", Effort.ONE_HOUR, holdsData = true),
                swap(
                    "com.google.android.apps.maps",
                    "OsmAnd",
                    Effort.FIFTEEN_MINUTES,
                    holdsData = true,
                ),
                swap(
                    "com.google.android.apps.photos",
                    "Immich",
                    Effort.HALF_A_DAY,
                    holdsData = true,
                ),
                swap("com.google.android.calculator", "Fossify Calculator", Effort.FIVE_MINUTES),
                swap("com.android.vending", "F-Droid", Effort.FIFTEEN_MINUTES),
                advice("com.google.android.apps.wellbeing", Verdict.DISABLE),
                advice("com.google.android.webview", Verdict.LEAVE),
                advice("com.google.android.gsf", Verdict.LAST),
            )
        )
    private val scorer = FootprintScorer(replacements)

    private val certificate = GoogleCertificate("f0".repeat(32), "", emptyList())
    private val analytics = Tracker(49, "Google Firebase Analytics", "a.", "", "test")
    private val adMob = Tracker(312, "Google AdMob", "b.", "", "test")
    private val tagManager = Tracker(105, "Google Tag Manager", "c.", "", "test")
    private val crashlytics = Tracker(27, "Google CrashLytics", "d.", "", "test")

    private fun app(
        packageName: String,
        enabled: Boolean = true,
        vararg roles: DefaultRole,
        label: String = packageName.substringAfterLast('.'),
    ) =
        InstalledApp(
            packageName = packageName,
            label = label,
            isSystem = false,
            isEnabled = enabled,
            hasCode = true,
            isAndroidModule = false,
            signers = emptyList(),
            playServicesVersion = null,
            defaultRoles = roles.toSet(),
        )

    private fun google(packageName: String, enabled: Boolean = true, vararg roles: DefaultRole) =
        GoogleAppFinding(app(packageName, enabled, *roles), certificate)

    private fun tracked(packageName: String, vararg trackers: Tracker, enabled: Boolean = true) =
        TrackerFinding(app(packageName, enabled), trackers.map { TrackerMatch(it, "${it.name}X") })

    private fun playServices(
        packageName: String,
        withoutGoogle: WithoutGoogle = WithoutGoogle.CANNOT_TELL,
    ) =
        PlayServicesFinding(
            app(packageName),
            declaredVersion = "12451000",
            className = null,
            withoutGoogle = withoutGoogle,
        )

    private fun result(
        googleApps: List<GoogleAppFinding> = emptyList(),
        playServicesApps: List<PlayServicesFinding> = emptyList(),
        trackerApps: List<TrackerFinding> = emptyList(),
        androidModules: List<InstalledApp> = emptyList(),
        googleReplacements: List<InstalledApp> = emptyList(),
    ) =
        ScanResult(
            appCount = 0,
            googleApps = googleApps,
            playServicesApps = playServicesApps,
            trackerApps = trackerApps,
            androidModules = androidModules,
            googleReplacements = googleReplacements,
            codeNotInApk = 0,
            codeUnreadable = 0,
            trackersChecked = true,
        )

    private fun single(finding: GoogleAppFinding) =
        scorer.score(result(googleApps = listOf(finding))).swaps.single()

    // Google's own apps.

    @Test
    fun `a Google app that is the default keyboard or browser weighs 10, and says which role`() {
        val gboard =
            single(google("com.google.android.inputmethod.latin", true, DefaultRole.KEYBOARD))
        val chrome = single(google("com.android.chrome", true, DefaultRole.BROWSER))

        assertEquals(10, gboard.points)
        assertEquals(Reason.DEFAULT_ROLE, gboard.reason)
        assertEquals(DefaultRole.KEYBOARD, gboard.role)
        assertEquals(10, chrome.points)
        assertEquals(DefaultRole.BROWSER, chrome.role)
    }

    @Test
    fun `a Google app that is the default launcher, SMS or phone app weighs 8`() {
        for (role in listOf(DefaultRole.LAUNCHER, DefaultRole.SMS, DefaultRole.PHONE)) {
            val item = single(google("com.google.android.example", true, role))
            assertEquals("$role", 8, item.points)
            assertEquals(role, item.role)
        }
    }

    @Test
    fun `Play services, the Services Framework, the Play Store and the Google app weigh 8`() {
        for (name in
            listOf(
                "com.google.android.gms",
                "com.google.android.gsf",
                "com.android.vending",
                "com.google.android.googlequicksearchbox",
            )) {
            val item = single(google(name))
            assertEquals(name, 8, item.points)
            assertEquals(Reason.CORE_SERVICE, item.reason)
        }
    }

    @Test
    fun `a Google app whose swap moves data out of the account weighs 6 and carries it`() {
        val item = single(google("com.google.android.gm"))

        assertEquals(6, item.points)
        assertEquals(Reason.LISTED_GOOGLE_APP, item.reason)
        assertEquals(listOf("Proton Mail"), item.replacement?.swaps)
    }

    @Test
    fun `a Google app with a swap but nothing kept in the account weighs 3`() {
        val item = single(google("com.google.android.calculator"))

        assertEquals(3, item.points)
        assertEquals(Reason.OTHER_GOOGLE_APP, item.reason)
        assertEquals(listOf("Fossify Calculator"), item.replacement?.swaps)
    }

    @Test
    fun `any other enabled Google app weighs 3`() {
        val item = single(google("com.google.android.apps.tasks"))

        assertEquals(3, item.points)
        assertEquals(Reason.OTHER_GOOGLE_APP, item.reason)
        assertEquals(null, item.replacement)
    }

    @Test
    fun `a Google app to disable weighs 3 like any other, and carries its advice`() {
        val item = single(google("com.google.android.apps.wellbeing"))

        assertEquals(3, item.points)
        assertEquals(Reason.OTHER_GOOGLE_APP, item.reason)
        assertEquals(Verdict.DISABLE, item.replacement?.verdict)
    }

    @Test
    fun `a Google app to leave in place weighs 1`() {
        val item = single(google("com.google.android.webview"))

        assertEquals(1, item.points)
        assertEquals(Reason.LEFT_IN_PLACE, item.reason)
    }

    @Test
    fun `an app to leave in place that holds a default role still weighs what the role does`() {
        val item = single(google("com.google.android.webview", true, DefaultRole.BROWSER))

        assertEquals(10, item.points)
        assertEquals(Reason.DEFAULT_ROLE, item.reason)
    }

    @Test
    fun `a core service with a swap keeps its 8 points and carries the swap`() {
        val item = single(google("com.android.vending"))

        assertEquals(8, item.points)
        assertEquals(Reason.CORE_SERVICE, item.reason)
        assertEquals(listOf("F-Droid"), item.replacement?.swaps)
    }

    @Test
    fun `an app takes its highest row, not the sum of the rows that apply`() {
        // Chrome is in the replacement set (6) and the default browser (10).
        val item = single(google("com.android.chrome", true, DefaultRole.BROWSER))

        assertEquals(10, item.points)
        // The swap still belongs to it: the role set the weight, the set supplies the effort.
        assertEquals(Effort.FIVE_MINUTES, item.replacement?.effort)
    }

    @Test
    fun `a listed app that is not the default takes no role`() {
        val item = single(google("com.android.chrome"))

        assertEquals(6, item.points)
        assertEquals(null, item.role)
    }

    @Test
    fun `a disabled Google app adds nothing and is not an open item`() {
        val footprint =
            scorer.score(
                result(googleApps = listOf(google("com.google.android.gm", enabled = false)))
            )

        assertEquals(0, footprint.score)
        assertTrue(footprint.swaps.isEmpty())
        // Listed apart, with its advice, so its card can still show the alternatives.
        val disabled = footprint.disabled.single()
        assertEquals("com.google.android.gm", disabled.app.packageName)
        assertEquals(0, disabled.points)
        assertEquals(Verdict.SWAP, disabled.replacement?.verdict)
    }

    @Test
    fun `Android modules and microG add nothing`() {
        val footprint =
            scorer.score(
                result(
                    androidModules = listOf(app("com.google.android.networkstack")),
                    googleReplacements = listOf(app("com.google.android.gms")),
                )
            )

        assertEquals(0, footprint.score)
        assertTrue(footprint.swaps.isEmpty() && footprint.otherApps.isEmpty())
    }

    // Other companies' apps.

    private fun singleOther(result: ScanResult) = scorer.score(result).otherApps.single()

    @Test
    fun `an app with one tracker weighs 2, with two 4, and never more than 4`() {
        fun points(vararg trackers: Tracker) =
            singleOther(result(trackerApps = listOf(tracked("com.example.game", *trackers)))).points

        assertEquals(2, points(analytics))
        assertEquals(4, points(analytics, adMob))
        assertEquals(4, points(analytics, adMob, tagManager))
    }

    @Test
    fun `an app whose only tracker is Crashlytics weighs 1`() {
        val item =
            singleOther(result(trackerApps = listOf(tracked("com.example.notes", crashlytics))))

        assertEquals(1, item.points)
        assertEquals(Reason.CRASH_REPORTING_ONLY, item.reason)
    }

    @Test
    fun `Crashlytics beside another tracker adds nothing to that tracker's points`() {
        val item =
            singleOther(
                result(trackerApps = listOf(tracked("com.example.shop", crashlytics, analytics)))
            )

        assertEquals(2, item.points)
        assertEquals(Reason.TRACKERS, item.reason)
        assertEquals(listOf(analytics), item.trackers.map { it.tracker })
    }

    @Test
    fun `an app that only uses Play services weighs 1`() {
        val item = singleOther(result(playServicesApps = listOf(playServices("com.example.bank"))))

        assertEquals(1, item.points)
        assertEquals(Reason.PLAY_SERVICES_ONLY, item.reason)
    }

    @Test
    fun `an app that only relies on the Play Store weighs 1, for that reason`() {
        val storeOnly =
            playServices("com.example.addon", WithoutGoogle.MAY_NOT_WORK)
                .copy(declaredVersion = null)

        val item = singleOther(result(playServicesApps = listOf(storeOnly)))

        assertEquals(1, item.points)
        assertEquals(Reason.PLAY_STORE_ONLY, item.reason)
        assertEquals(WithoutGoogle.MAY_NOT_WORK, item.withoutGoogle)
    }

    @Test
    fun `what may happen without Google is carried on the item, and moves no points`() {
        val breaking =
            singleOther(
                result(
                    playServicesApps =
                        listOf(playServices("com.example.bank", WithoutGoogle.MAY_NOT_WORK))
                )
            )
        val tracked = singleOther(result(trackerApps = listOf(tracked("com.example.game", adMob))))

        assertEquals(WithoutGoogle.MAY_NOT_WORK, breaking.withoutGoogle)
        assertEquals(1, breaking.points)
        // Not a Play services app, so nothing is said about it.
        assertEquals(null, tracked.withoutGoogle)
    }

    @Test
    fun `an app with trackers and Play services is one item, at its tracker points`() {
        val footprint =
            scorer.score(
                result(
                    playServicesApps = listOf(playServices("com.example.shop")),
                    trackerApps = listOf(tracked("com.example.shop", analytics)),
                )
            )

        assertEquals(2, footprint.otherApps.single().points)
        assertEquals(2, footprint.score)
    }

    @Test
    fun `a disabled app with trackers adds nothing`() {
        val footprint =
            scorer.score(
                result(trackerApps = listOf(tracked("com.example.game", adMob, enabled = false)))
            )

        assertEquals(0, footprint.score)
        assertTrue(footprint.otherApps.isEmpty())
    }

    // The total and the order.

    @Test
    fun `the score is the sum of every item's points`() {
        val footprint =
            scorer.score(
                result(
                    googleApps =
                        listOf(
                            google("com.android.chrome", true, DefaultRole.BROWSER), // 10
                            google("com.google.android.gms"), // 8
                            google("com.google.android.gm"), // 6
                            google("com.google.android.apps.tasks"), // 3
                            google("com.google.android.keep", enabled = false), // 0
                        ),
                    playServicesApps = listOf(playServices("com.example.bank")), // 1
                    trackerApps = listOf(tracked("com.example.game", analytics, adMob)), // 4
                )
            )

        assertEquals(32, footprint.score)
        assertEquals(footprint.score, (footprint.swaps + footprint.otherApps).sumOf { it.points })
    }

    @Test
    fun `nothing found scores 0`() {
        assertEquals(0, scorer.score(result()).score)
    }

    @Test
    fun `swaps are ordered by points divided by effort, most first`() {
        val footprint =
            scorer.score(
                result(
                    googleApps =
                        listOf(
                            google("com.google.android.apps.photos"), // 6 / 8
                            google("com.google.android.gm"), // 6 / 4
                            google("com.google.android.apps.maps"), // 6 / 2
                            google("com.android.chrome"), // 6 / 1
                        )
                )
            )

        assertEquals(
            listOf(
                "com.android.chrome",
                "com.google.android.apps.maps",
                "com.google.android.gm",
                "com.google.android.apps.photos",
            ),
            footprint.swaps.map { it.app.packageName },
        )
    }

    @Test
    fun `effort can put a lighter item above a heavier one`() {
        // Photos as the default launcher would be 8 points over half a day (1.0); Maps is 6 over
        // fifteen minutes (3.0).
        val footprint =
            scorer.score(
                result(
                    googleApps =
                        listOf(
                            google("com.google.android.apps.photos", true, DefaultRole.LAUNCHER),
                            google("com.google.android.apps.maps"),
                        )
                )
            )

        assertEquals("com.google.android.apps.maps", footprint.swaps.first().app.packageName)
    }

    @Test
    fun `Google apps without a suggested swap come after the ones with one, by points`() {
        val footprint =
            scorer.score(
                result(
                    googleApps =
                        listOf(
                            google("com.google.android.apps.tasks"), // 3, no swap
                            google("com.google.android.gms"), // 8, no swap
                            google("com.google.android.apps.photos"), // 6 / 8, with a swap
                        )
                )
            )

        assertEquals(
            listOf(
                "com.google.android.apps.photos",
                "com.google.android.gms",
                "com.google.android.apps.tasks",
            ),
            footprint.swaps.map { it.app.packageName },
        )
    }

    @Test
    fun `what can be done comes first, then no advice, then do-this-last, then leave-it`() {
        val footprint =
            scorer.score(
                result(
                    googleApps =
                        listOf(
                            google("com.google.android.webview"), // leave it, 1
                            google("com.google.android.gsf"), // do this last, 8
                            google("com.google.android.apps.tasks"), // no entry, 3
                            google("com.google.android.apps.wellbeing"), // disable, 3 / 1
                            google("com.android.vending"), // swap, 8 / 2
                            google("com.google.android.apps.photos"), // swap, 6 / 8
                        )
                )
            )

        assertEquals(
            listOf(
                "com.android.vending",
                "com.google.android.apps.wellbeing",
                "com.google.android.apps.photos",
                "com.google.android.apps.tasks",
                "com.google.android.gsf",
                "com.google.android.webview",
            ),
            footprint.swaps.map { it.app.packageName },
        )
    }

    @Test
    fun `other companies' apps are ordered by points, then by name`() {
        val footprint =
            scorer.score(
                result(
                    playServicesApps =
                        listOf(playServices("com.example.zebra"), playServices("com.example.bank")),
                    trackerApps = listOf(tracked("com.example.game", analytics, adMob)),
                )
            )

        assertEquals(
            listOf("com.example.game", "com.example.bank", "com.example.zebra"),
            footprint.otherApps.map { it.app.packageName },
        )
    }

    // The constants against the bundled data.

    @Test
    fun `the crash reporting id is Crashlytics in the bundled tracker file`() {
        val trackers =
            GoogleTrackers.parse(File("src/main/assets/${GoogleTrackers.ASSET}").readText())
                .trackers
        val names =
            trackers
                .filter { it.id in Weights.CRASH_REPORTING_TRACKERS }
                .map { it.name.lowercase() }

        assertEquals(Weights.CRASH_REPORTING_TRACKERS.size, names.size)
        assertTrue(names.toString(), names.all { it.contains("crashlytics") })
    }
}
