package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.ScanResult

/**
 * What the card of one checklist item shows: the item, the evidence it is Google's, and how the app
 * leaves the phone once its replacement is in place. Pure, so every rule has a test (CardTest).
 */
data class Card(
    val item: ChecklistItem,
    /** The Google certificate the app is signed with: the evidence for the finding. */
    val certificate: GoogleCertificate,
    /**
     * Null when no reviewed entry covers the app, or the entry says to leave it in place: the card
     * then does not tell anyone to disable or uninstall it.
     */
    val wayOut: WayOut?,
)

/** How an app leaves the phone. The user does it in Settings; Unhook never does. */
enum class WayOut {
    UNINSTALL,
    /** For an app that came with the phone: Android offers Disable where it has no Uninstall. */
    DISABLE,
}

/** The card for [packageName], or null when the last scan has no open item for it. */
fun cardFor(packageName: String, result: ScanResult, footprint: Footprint): Card? {
    val item = footprint.swaps.firstOrNull { it.app.packageName == packageName } ?: return null
    val finding = result.googleApps.firstOrNull { it.app.packageName == packageName } ?: return null
    val wayOut =
        when {
            item.replacement == null || item.replacement.verdict == Verdict.LEAVE -> null
            item.app.isSystem -> WayOut.DISABLE
            else -> WayOut.UNINSTALL
        }
    return Card(item, finding.certificate, wayOut)
}
