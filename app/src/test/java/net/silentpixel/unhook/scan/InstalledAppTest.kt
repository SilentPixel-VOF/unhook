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
    fun `the permission name is Android's own`() {
        assertEquals(android.Manifest.permission.INTERNET, INTERNET_PERMISSION)
    }
}
