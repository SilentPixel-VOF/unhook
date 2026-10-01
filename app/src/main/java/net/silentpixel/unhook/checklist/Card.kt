package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.PlayServicesFinding
import net.silentpixel.unhook.scan.ScanResult
import net.silentpixel.unhook.scan.TrackerMatch

/**
 * What the card of one checklist item shows: the item, every piece of evidence the scan has for it,
 * and, for a Google app, how it leaves the phone once its replacement is in place. Every row on the
 * checklist opens one, so an app's evidence is read where the app is. Pure, so every rule has a
 * test (CardTest).
 */
data class Card(
    val item: ChecklistItem,
    /** The Google certificate the app is signed with; null for another company's app. */
    val certificate: GoogleCertificate?,
    /**
     * Null when no reviewed entry covers the app, the entry says to leave it in place, or the app
     * is not Google's or already disabled: the card then does not tell anyone to disable or
     * uninstall it.
     */
    val wayOut: WayOut?,
    /** What the app uses Google Play services for, when it does. */
    val playServices: PlayServicesFinding? = null,
    /** The Google trackers found in its code. */
    val trackers: List<TrackerMatch> = emptyList(),
)

/** How an app leaves the phone. The user does it in Settings; Unhook never does. */
enum class WayOut {
    UNINSTALL,
    /** For an app that came with the phone: Android offers Disable where it has no Uninstall. */
    DISABLE,
}

/**
 * The card for [packageName], a Google app on the checklist, another app under it or a disabled
 * Google app, or null when the last scan has no item for it.
 */
fun cardFor(packageName: String, result: ScanResult, footprint: Footprint): Card? {
    val item =
        (footprint.swaps + footprint.otherApps + footprint.disabled).firstOrNull {
            it.app.packageName == packageName
        } ?: return null
    val certificate =
        result.googleApps.firstOrNull { it.app.packageName == packageName }?.certificate
    val wayOut =
        when {
            certificate == null -> null
            // Already gone the way the card would point; the alternatives still apply.
            !item.app.isEnabled -> null
            item.replacement == null || item.replacement.verdict == Verdict.LEAVE -> null
            item.app.isSystem -> WayOut.DISABLE
            else -> WayOut.UNINSTALL
        }
    return Card(
        item,
        certificate,
        wayOut,
        playServices = result.playServicesApps.firstOrNull { it.app.packageName == packageName },
        trackers =
            result.trackerApps
                .firstOrNull { it.app.packageName == packageName }
                ?.trackers
                .orEmpty(),
    )
}
