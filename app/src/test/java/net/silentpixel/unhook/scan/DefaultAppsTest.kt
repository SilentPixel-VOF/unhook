package net.silentpixel.unhook.scan

import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultAppsTest {

    @Test
    fun `each package gets the roles it holds, and an app can hold several`() {
        val roles =
            rolesByPackage(
                mapOf(
                    DefaultRole.KEYBOARD to "com.google.android.inputmethod.latin",
                    DefaultRole.SMS to "com.google.android.apps.messaging",
                    DefaultRole.PHONE to "com.google.android.apps.messaging",
                )
            )

        assertEquals(
            mapOf(
                "com.google.android.inputmethod.latin" to setOf(DefaultRole.KEYBOARD),
                "com.google.android.apps.messaging" to setOf(DefaultRole.SMS, DefaultRole.PHONE),
            ),
            roles,
        )
    }

    @Test
    fun `a phone that reports no defaults gives no roles`() {
        assertEquals(emptyMap<String, Set<DefaultRole>>(), rolesByPackage(emptyMap()))
    }
}
