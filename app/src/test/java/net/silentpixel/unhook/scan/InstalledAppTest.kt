package net.silentpixel.unhook.scan

import org.junit.Assert.assertEquals
import org.junit.Test

class InstalledAppTest {

    @Test
    fun `an app whose manifest requests the internet permission asks for internet access`() {
        assertEquals(true, requestsInternet(listOf("a.b.OTHER", INTERNET_PERMISSION), null))
        assertEquals(true, requestsInternet(listOf(INTERNET_PERMISSION), "com.google.uid.shared"))
    }

    @Test
    fun `an app on its own that does not request it does not`() {
        assertEquals(false, requestsInternet(listOf("android.permission.NFC"), null))
        assertEquals(false, requestsInternet(emptyList(), null))
    }

    @Test
    fun `an app that shares a user id cannot be cleared by its own manifest`() {
        // It holds whatever the apps it shares the id with were granted.
        assertEquals(null, requestsInternet(emptyList(), "com.google.uid.shared"))
    }

    @Test
    fun `an app kept inside an Android module is part of that module`() {
        // The path Android 16 reports for Google's ad privacy app.
        val inModule =
            "/apex/com.android.adservices/priv-app/AdServicesApkGoogle@372038020/" +
                "AdServicesApkGoogle.apk"
        assertEquals(true, isInsideAndroidModule(inModule))
    }

    @Test
    fun `an app installed anywhere else is not`() {
        assertEquals(false, isInsideAndroidModule("/product/priv-app/Phonesky/Phonesky.apk"))
        assertEquals(false, isInsideAndroidModule("/data/app/~~x==/org.example-y==/base.apk"))
        assertEquals(false, isInsideAndroidModule(null))
    }

    @Test
    fun `the permission name is Android's own`() {
        assertEquals(android.Manifest.permission.INTERNET, INTERNET_PERMISSION)
    }

    // The test phone's two: one app under an id of its own, one sharing the system's id.
    private val uids =
        mapOf(
            1_101_000 to arrayOf("android", "org.example.hiddensystem"),
            1_110_350 to arrayOf("org.example.hidden"),
            1_110_351 to arrayOf("org.example.listed"),
            // The same app id under the phone's first user: someone else's apps.
            10_350 to arrayOf("org.example.owners"),
        )

    @Test
    fun `a package that has a user id but is not on Android's list was left out`() {
        val listed = setOf("android", "org.example.listed")

        val leftOut = packagesLeftOut(listed, ownUid = 1_110_915) { uids[it] }

        assertEquals(listOf("org.example.hiddensystem", "org.example.hidden"), leftOut)
    }

    @Test
    fun `only this user's ids are asked for`() {
        val asked = mutableListOf<Int>()

        packagesLeftOut(emptySet(), ownUid = 1_110_915) {
            asked += it
            null
        }

        assertEquals(1_101_000, asked.first())
        assertEquals(1_119_999, asked.last())
        assertEquals(19_000, asked.size)
    }

    @Test
    fun `a phone that lists everything has nothing left out`() {
        val listed = setOf("android", "org.example.hiddensystem", "org.example.hidden")

        assertEquals(
            listOf("org.example.listed"),
            packagesLeftOut(listed, ownUid = 1_110_915) { uids[it] },
        )
        assertEquals(
            emptyList<String>(),
            packagesLeftOut(listed + "org.example.listed", ownUid = 1_110_915) { uids[it] },
        )
    }
}
