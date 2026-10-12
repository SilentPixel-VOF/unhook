package net.silentpixel.unhook.scan

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The certificates Google signs its apps with, from `assets/google-certificates.json`. The file
 * says where each entry was seen; see its `_source`.
 */
@Serializable
data class GoogleCertificates(val certificates: List<GoogleCertificate>) {
    private val bySha256 by lazy { certificates.associateBy { it.sha256 } }

    fun find(sha256: String): GoogleCertificate? = bySha256[sha256]

    companion object {
        const val ASSET = "google-certificates.json"

        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String): GoogleCertificates = json.decodeFromString(serializer(), text)
    }
}

@Serializable
data class GoogleCertificate(
    val sha256: String,
    /** Empty where only the digest is known (a mirror's page shows no subject). */
    val subject: String = "",
    /** The apps this certificate was read from, so an entry can be checked again. */
    val seenIn: List<String>,
    /**
     * The mirror whose page the digest was read from, for an app not yet seen on a phone; null when
     * it was read on a phone. Shown with the evidence, so the weaker source is never hidden.
     */
    val mirror: String? = null,
)
