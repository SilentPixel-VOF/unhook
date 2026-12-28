package net.silentpixel.unhook.scan

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The supported-phone lists in the assets folder, and where this phone falls on each. */
class OsDevicesTest {

    private val devices = OsDevices.parse(File("src/main/assets/${OsDevices.ASSET}").readText())

    private fun fit(manufacturer: String, device: String, list: String) =
        devices.fit(manufacturer, device).single { it.list.id == list }

    @Test
    fun `a Pixel 8 is on both lists, by its codename`() {
        val graphene = fit("Google", "shiba", "grapheneos")
        val calyx = fit("Google", "shiba", "calyxos")

        assertEquals("Pixel 8", (graphene as PhoneFit.Listed).device.name)
        assertEquals("Pixel 8", (calyx as PhoneFit.Listed).device.name)
    }

    @Test
    fun `a Pixel 10a is on both lists, the Pixel 10 only on GrapheneOS's`() {
        // CalyxOS added the 10a between the reads of 2026-10-13 and 2026-11-03.
        assertTrue(fit("Google", "stallion", "calyxos") is PhoneFit.Listed)
        assertTrue(fit("Google", "stallion", "grapheneos") is PhoneFit.Listed)
        assertTrue(fit("Google", "frankel", "grapheneos") is PhoneFit.Listed)
        assertTrue(fit("Google", "frankel", "calyxos") is PhoneFit.NotListed)
    }

    @Test
    fun `the user's Motorola is not a Pixel, and not on CalyxOS's Motorola list`() {
        // Build.MANUFACTURER and Build.DEVICE as the Motorola edge 60 fusion reports them.
        assertTrue(fit("motorola", "scout", "grapheneos") is PhoneFit.OtherBrand)
        val calyx = fit("motorola", "scout", "calyxos")
        assertEquals("Motorola", (calyx as PhoneFit.NotListed).brand.name)
    }

    @Test
    fun `the Oppo is on neither list`() {
        assertTrue(fit("OPPO", "OP4B65L1", "grapheneos") is PhoneFit.OtherBrand)
        assertTrue(fit("OPPO", "OP4B65L1", "calyxos") is PhoneFit.OtherBrand)
    }

    @Test
    fun `a phone on extended support says until when, and case does not matter`() {
        val pixel5 = fit("Google", "REDFIN", "calyxos") as PhoneFit.Listed
        assertEquals("February 2027", pixel5.device.until)
        assertTrue(fit("Fairphone", "FP5", "calyxos") is PhoneFit.Listed)
        assertTrue(fit("SHIFT GmbH", "otter", "calyxos") is PhoneFit.Listed)
    }

    @Test
    fun `a codename on the list from another maker does not count`() {
        assertTrue(fit("motorola", "shiba", "calyxos") is PhoneFit.NotListed)
    }

    @Test
    fun `every list names its page and the day it was read, and no codename twice`() {
        for (list in devices.lists) {
            assertTrue(list.url.startsWith("https://"))
            assertTrue(list.read.matches(Regex("""\d{4}-\d{2}-\d{2}""")))
            val codenames = list.devices.map { it.codename.lowercase() }
            assertEquals(codenames.size, codenames.toSet().size)
            for (device in list.devices) {
                assertTrue(
                    device.name,
                    list.brands.any { it.manufacturer.equals(device.manufacturer, true) },
                )
            }
        }
        assertTrue(devices.lineageos.startsWith("https://"))
    }

    @Test
    fun `the phone is named as people write it`() {
        assertEquals(
            "Motorola edge 60 fusion",
            ThisPhone.of("motorola", "motorola edge 60 fusion", "scout", devices).name,
        )
        assertEquals("OPPO CPH1951", ThisPhone.of("OPPO", "CPH1951", "OP4B65L1", devices).name)
        assertEquals("Google Pixel 8", ThisPhone.of("Google", "Pixel 8", "shiba", devices).name)
    }
}
