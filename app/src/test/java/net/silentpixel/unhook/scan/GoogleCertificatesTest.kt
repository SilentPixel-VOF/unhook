package net.silentpixel.unhook.scan

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Reads the certificate list from the assets folder on disk. Unit tests run in the module folder.
 */
fun loadCertificates(): GoogleCertificates =
    GoogleCertificates.parse(File("src/main/assets/${GoogleCertificates.ASSET}").readText())

class GoogleCertificatesTest {

    private val certificates = loadCertificates().certificates

    @Test
    fun `every digest is a SHA-256 in lowercase hex, as the scan computes it`() {
        val bad = certificates.map { it.sha256 }.filterNot { it.matches(Regex("[0-9a-f]{64}")) }
        assertTrue("Not lowercase SHA-256 hex: $bad", bad.isEmpty())
    }

    @Test
    fun `no digest is listed twice`() {
        val digests = certificates.map { it.sha256 }
        assertEquals(digests.size, digests.toSet().size)
    }

    @Test
    fun `every entry says which apps it was read from`() {
        val unsourced = certificates.filter { it.seenIn.isEmpty() }.map { it.sha256 }
        assertTrue("No seenIn: $unsourced", unsourced.isEmpty())
    }

    @Test
    fun `the main Google certificate and its rotated successor are both present`() {
        val list = loadCertificates()
        assertNotNull(list.find("f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83"))
        assertNotNull(list.find("7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053"))
    }
}
