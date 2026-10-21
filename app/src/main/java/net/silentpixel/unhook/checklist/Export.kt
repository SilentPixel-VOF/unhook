package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.Classifier
import net.silentpixel.unhook.scan.DefaultRole
import net.silentpixel.unhook.scan.EvidenceKind
import net.silentpixel.unhook.scan.GoogleCertificate
import net.silentpixel.unhook.scan.GoogleUse
import net.silentpixel.unhook.scan.GoogleUses
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.ScanResult
import net.silentpixel.unhook.scan.UseEvidence
import net.silentpixel.unhook.scan.WithoutGoogle

/**
 * The scan as plain text, for the user to keep or to show someone: the score, how it changed, and
 * every checklist item with its points, its reason and the evidence, so a reader can check a
 * finding from the text alone (CLAUDE.md, "Show the evidence for every finding"). Digests are
 * written in full here, where the screen shortens them.
 *
 * Pure, so its rules have tests (ExportTest). Its wording is its own, in English, not taken from
 * the screen's string resources: a report is read away from the app, and this way it needs no
 * Android to build. [date] turns a moment into the device's own date and time format.
 */
fun exportText(
    result: ScanResult,
    footprint: Footprint,
    history: History?,
    accountsReviewedAt: Long?,
    exportedAt: Long,
    date: (Long) -> String,
    device: Device,
    /** The "Switch OS" tab, under a heading of its own; null leaves it out. */
    switchOs: SwitchExport? = null,
): String {
    val lines = mutableListOf<String>()
    fun heading(text: String) {
        lines += ""
        lines += text.uppercase()
    }

    lines += "Unhook: Google apps, Play services and Google trackers on this phone"
    lines += "Exported ${date(exportedAt)}. ${counted(result.appCount, "app")} checked."
    lines += deviceLine(device)
    lines += ""
    lines += "Google footprint: ${points(footprint.score)}"
    lines +=
        "Lower is better. The points of the apps listed below add up to this number. " +
            "A disabled app counts for nothing."

    heading("Progress")
    val changes = history?.changes.orEmpty()
    when {
        history == null -> lines += "Progress could not be saved on this phone."
        changes.isEmpty() -> lines += "No earlier scan."
        else -> changes.forEach { lines += changeLine(it, date) }
    }

    val certificates = result.googleApps.associate { it.app.packageName to it.certificate }
    heading("Checklist: Google apps (${footprint.swaps.size})")
    if (footprint.swaps.isEmpty()) lines += "None found."
    for (item in footprint.swaps) {
        lines += ""
        lines += appLine(item.app)
        lines += "  ${points(item.points)}: ${reason(item)}"
        lines += "  Advice: ${advice(item.replacement)}"
        lines += googleEvidence(item.app, certificates[item.app.packageName])
    }

    heading("Your Google account")
    lines +=
        if (accountsReviewedAt == null) {
            "Not reviewed yet."
        } else {
            "Reviewed on ${date(accountsReviewedAt)}."
        }
    lines +=
        "Ticked by hand: Unhook cannot see the accounts on a phone, so no scan checks this " +
            "and it adds no points."

    val playServices = result.playServicesApps.associateBy { it.app.packageName }
    heading("Other apps to reconsider (${footprint.otherApps.size})")
    if (footprint.otherApps.isEmpty()) lines += "None found."
    for (item in footprint.otherApps) {
        lines += ""
        lines += appLine(item.app)
        lines += "  ${points(item.points)}: ${reason(item)}"
        item.withoutGoogle?.let { lines += "  Without Google: ${withoutGoogleText(it)}" }
        for (match in item.app.code?.trackers.orEmpty()) {
            lines += "  Evidence: contains ${match.tracker.name} (class ${match.className})"
        }
        playServices[item.app.packageName]?.let { finding ->
            finding.declaredVersion?.let {
                lines += "  Evidence: its manifest declares Google Play services version $it"
            }
            finding.className?.let {
                lines += "  Evidence: its code contains Google Play services (class $it)"
            }
            for ((use, marks) in GoogleUses.byUse(finding.uses)) {
                lines += "  Evidence: ${useText(use)} (${marks.joinToString { markText(it) }})"
            }
            for (className in finding.unknownParts) {
                lines +=
                    if (GoogleUses.isRenamed(className)) {
                        "  Evidence: contains Google Play services code under changed names, " +
                            "so what it does cannot be read (class $className)"
                    } else {
                        "  Evidence: contains a part of Google Play services that Unhook does " +
                            "not know (class $className)"
                    }
            }
        }
    }

    if (switchOs != null) {
        heading("Ready to switch OS?")
        lines += switchReportLines(switchOs)
    }

    val done = history?.done.orEmpty()
    if (done.isNotEmpty()) {
        heading("Done (${done.size})")
        for (item in done) {
            lines +=
                "${item.label} (${item.packageName}): not found, or disabled, since the scan of " +
                    "${date(item.doneAt ?: item.firstSeenAt)}. It was ${points(item.points)}."
        }
    }

    val disabled = result.googleApps.filterNot { it.app.isEnabled }
    if (disabled.isNotEmpty()) {
        heading("Google apps that are disabled (${disabled.size})")
        lines += "On the phone, but switched off: they count for nothing."
        for (finding in disabled) {
            lines += ""
            lines += appLine(finding.app)
            lines += googleEvidence(finding.app, finding.certificate)
        }
    }

    if (result.googleReplacements.isNotEmpty()) {
        heading("Replacements for Google's core apps (${result.googleReplacements.size})")
        for (app in result.googleReplacements) {
            val signer = app.signers.firstOrNull()
            lines += ""
            lines += appLine(app)
            val pushService = app.declaredPushService
            lines +=
                if (pushService != null && app.packageName !in Classifier.GOOGLE_CORE_PACKAGES) {
                    "  Evidence: delivers push messages to other apps, as only Google Play " +
                        "services and replacements such as microG do (declares the permission " +
                        "$pushService)"
                } else {
                    "  Evidence: uses the package name of a Google app but is signed by someone " +
                        "else: ${signer?.subject.orEmpty()} (SHA-256 ${signer?.sha256.orEmpty()})"
                }
        }
    }

    heading("Notes")
    if (result.trackersChecked) {
        // The Exodus data is under the Open Database License, which asks for this notice wherever
        // results made with it are shown.
        lines +=
            "Tracker signatures from the Exodus Privacy tracker list (exodus-privacy.eu.org), " +
                "used under the Open Database License. Finding the code of a tracker in an app " +
                "shows that the tracker is included, not that it is running."
    } else {
        lines += "Trackers were not checked: this version of the app has no tracker data."
    }
    if (footprint.otherApps.any { it.withoutGoogle != null }) {
        lines +=
            "\"Without Google\" says what may happen to an app when Google Play services and " +
                "the Play Store are gone or disabled. Unhook reads this from what an app " +
                "contains and has not run any of them, so an app can do better or worse than " +
                "it says here."
    }
    if (result.leftOutOfAppList.isNotEmpty()) {
        lines +=
            "Apps this phone hides from other apps, which Unhook found anyway and checked " +
                "like the rest: " +
                "${result.leftOutOfAppList.joinToString { appLine(it) }}."
    }
    if (result.codeNotInApk > 0) {
        lines +=
            "Preinstalled apps whose code is compiled into the system image, so it could not " +
                "be checked for trackers: ${result.codeNotInApk}."
    }
    if (result.codeUnreadable > 0) {
        lines +=
            "Apps that could not be read completely, so their tracker results may be " +
                "incomplete: ${result.codeUnreadable}."
    }
    if (result.androidModules.isNotEmpty()) {
        lines +=
            "Parts of Android that Google builds and updates, not listed as something to " +
                "replace: ${result.androidModules.size}."
    }

    // Last, as an appendix: every app with what decides whether it is Google's. An app signed with
    // a Google certificate Unhook does not know yet is missed silently, and only this list shows
    // it.
    heading("All apps checked (${result.apps.size})")
    lines +=
        "Every app on this phone with the certificate it is signed with, so an app Unhook " +
            "should have recognised can be found."
    val google = result.googleApps.mapTo(mutableSetOf()) { it.app.packageName }
    val modules = result.androidModules.mapTo(mutableSetOf()) { it.packageName }
    for (app in result.apps) {
        val marks = buildList {
            add(if (app.isSystem) "preinstalled" else "installed")
            if (!app.isEnabled) add("disabled")
            when (app.packageName) {
                in modules -> add("part of Android")
                in google -> add("recognised as Google's")
            }
        }
        val signers =
            app.signers
                .joinToString("; ") {
                    if (it.subject.isBlank()) "SHA-256 ${it.sha256}"
                    else "${it.subject} (SHA-256 ${it.sha256})"
                }
                .ifEmpty { "no certificate reported" }
        lines += ""
        lines += appLine(app)
        lines += "  ${marks.joinToString()}"
        lines += "  Signed by: $signers"
    }
    return lines.joinToString("\n", postfix = "\n")
}

/**
 * The Unhook build and the phone an export came from. A scan depends on both (which certificates
 * the build knows, what Android lets an app see), so a report read away from the phone needs them
 * to be checked.
 */
data class Device(
    val appVersion: String,
    val appVersionCode: Long,
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val sdk: Int,
)

/** Many phones repeat the maker in the model ("motorola edge 60 fusion"), so it is said once. */
internal fun deviceLine(device: Device): String {
    val phone =
        if (device.model.startsWith(device.manufacturer, ignoreCase = true)) {
            device.model
        } else {
            "${device.manufacturer} ${device.model}"
        }
    return "Unhook ${device.appVersion} (${device.appVersionCode}) on ${phone.trim()}, " +
        "Android ${device.androidVersion} (API ${device.sdk})."
}

private fun appLine(app: InstalledApp) = "${app.label} (${app.packageName})"

private fun googleEvidence(app: InstalledApp, certificate: GoogleCertificate?): List<String> =
    buildList {
        if (app.isSystem) add("  Evidence: preinstalled")
        if (certificate != null) {
            val source =
                certificate.mirror?.let { ", as $it lists it; not yet read on a phone" }.orEmpty()
            add(
                "  Evidence: signed with a Google certificate (SHA-256 ${certificate.sha256})$source"
            )
        }
        for (role in app.defaultRoles.sorted()) {
            add("  Evidence: Android reports it as ${roleText(role)}")
        }
        when (app.requestsInternet) {
            true -> add("  Evidence: its manifest asks for internet access")
            false -> add("  Evidence: its manifest does not ask for internet access")
            null -> Unit
        }
    }

private fun changeLine(change: ScoreChange, date: (Long) -> String): String {
    val difference = change.difference
    val note =
        when {
            difference == null -> "first scan"
            difference < 0 -> "${-difference} fewer"
            else -> "$difference more"
        }
    return "${date(change.takenAt)}: ${points(change.score)} ($note)"
}

private fun points(count: Int) = counted(count, "point")

private fun counted(count: Int, noun: String) = if (count == 1) "1 $noun" else "$count ${noun}s"

private fun reason(item: ChecklistItem): String =
    when (item.reason) {
        Reason.DEFAULT_ROLE -> roleText(item.role ?: DefaultRole.KEYBOARD)
        Reason.CORE_SERVICE -> "a core Google service"
        Reason.LISTED_GOOGLE_APP -> "a Google app that keeps your data in your Google account"
        Reason.OTHER_GOOGLE_APP -> "a Google app"
        Reason.LEFT_IN_PLACE -> "a Google app that is best left in place"
        Reason.TRACKERS ->
            "${counted(item.trackers.size, "Google tracker")} in its code " +
                "(${item.trackers.joinToString { it.tracker.name }})"
        Reason.CRASH_REPORTING_ONLY ->
            "only crash reporting from Google in its code " +
                "(${item.trackers.joinToString { it.tracker.name }})"
        Reason.PLAY_SERVICES_ONLY -> "uses Google Play services"
        Reason.PLAY_STORE_ONLY -> "relies on the Play Store"
    }

private fun withoutGoogleText(verdict: WithoutGoogle): String =
    when (verdict) {
        WithoutGoogle.MAY_NOT_WORK -> "may not work"
        WithoutGoogle.PARTS_MAY_NOT_WORK -> "parts may not work"
        WithoutGoogle.NO_SIGN -> "no sign that it needs Google to work"
        WithoutGoogle.CANNOT_TELL ->
            "uses Google Play services for something Unhook does not recognise"
    }

private fun useText(use: GoogleUse): String =
    when (use) {
        GoogleUse.LICENCE_CHECK ->
            "can check with the Play Store that it was installed or bought there, and may " +
                "refuse to start without an answer"
        GoogleUse.INTEGRITY ->
            "checks with Google that the phone and the app have not been changed (Play " +
                "Integrity); features that rely on this check may not work"
        GoogleUse.PUSH ->
            "can get push messages through Google; notifications may come late or not at all"
        GoogleUse.MAPS -> "can show Google's maps inside the app; they may not load"
        GoogleUse.SIGN_IN -> "lets you sign in with your Google account; that sign-in may not work"
        GoogleUse.FIDO ->
            "can sign in with a passkey or security key through Google Play services; that " +
                "sign-in may not work"
        GoogleUse.LOCATION ->
            "can ask Google Play services for the phone's location; finding your location may " +
                "not work"
        GoogleUse.PURCHASES ->
            "can sell through the Play Store; buying or restoring a purchase may not work"
        GoogleUse.PAY ->
            "contains Google Pay or Google Wallet; paying or adding a card that way may not work"
        GoogleUse.CAST -> "can send video or sound to a Chromecast; that may not work"
        GoogleUse.GAMES ->
            "contains Google Play Games; signing in there and its achievements may not work"
        GoogleUse.PHOTOS_BACKUP ->
            "can back photos up to Google Photos through the Google Photos app; that backup " +
                "may not work"
        GoogleUse.AI_CORE ->
            "can use Google's on-device AI (Gemini Nano) through Android AICore; that may not work"
        GoogleUse.SPEECH_SERVICES ->
            "can recognise speech with Google's ML Kit through Google's Speech Services app; " +
                "that may not work"
        GoogleUse.FIREBASE_MODEL ->
            "can download a model from Google's Firebase with Google's ML Kit, which needs " +
                "Google Play services for that; the download may not work"
        GoogleUse.BARCODES ->
            "scans barcodes with Google's ML Kit, which it gets through Google Play services; " +
                "scanning may not work"
        GoogleUse.VISION ->
            "scans barcodes, text or faces through Google Play services (Mobile Vision); that " +
                "may not work"
        GoogleUse.ML_KIT ->
            "reads text, faces, image labels or languages, suggests replies or scans documents " +
                "with Google's ML Kit, which it gets through Google Play services; that may not work"
        GoogleUse.NETWORK ->
            "gets its internet connection code (Cronet) from Google Play services; going " +
                "online may not work"
        GoogleUse.ADS ->
            "contains Google's ads, or can read the advertising ID; not something the app " +
                "needs to work"
        GoogleUse.MEASUREMENT ->
            "contains Google's measurement of how the app is used; not something the app " +
                "needs to work"
        GoogleUse.BARCODES_BUNDLED ->
            "scans barcodes with Google's ML Kit, which it carries itself; works without Google"
        GoogleUse.NETWORK_OWN ->
            "uses Google Play services' internet connection code (Cronet) when it can, and its " +
                "own otherwise; works without Google"
        GoogleUse.ML_KIT_BUNDLED ->
            "uses Google's ML Kit, which it carries itself; works without Google"
        GoogleUse.ML_KIT_DOWNLOADS ->
            "translates, finds addresses and dates in text, or reads handwriting with Google's " +
                "ML Kit, which downloads its models from Google's servers itself; works without " +
                "Google Play services"
        GoogleUse.APP_SET_ID ->
            "can read the app set ID, a number Google uses to link one company's apps on a " +
                "phone; not something the app needs to work"
    }

private fun markText(evidence: UseEvidence): String =
    when (evidence.kind) {
        EvidenceKind.PERMISSION -> "permission ${evidence.name}"
        EvidenceKind.META_DATA -> "manifest entry ${evidence.name}"
        EvidenceKind.CLASS -> "class ${evidence.name}"
    }

private fun roleText(role: DefaultRole): String =
    when (role) {
        DefaultRole.KEYBOARD -> "your default keyboard"
        DefaultRole.BROWSER -> "your default browser"
        DefaultRole.LAUNCHER -> "your home screen app"
        DefaultRole.SMS -> "your default SMS app"
        DefaultRole.PHONE -> "your default phone app"
    }

private fun advice(replacement: Replacement?): String =
    when (replacement?.verdict) {
        null -> "none yet"
        Verdict.SWAP -> {
            val names = replacement.swaps
            val listed =
                if (names.size <= 1) names.joinToString()
                else names.dropLast(1).joinToString() + " or " + names.last()
            val effort = replacement.effort?.let { ", ${effortText(it)}" }.orEmpty()
            "swap for $listed$effort"
        }
        Verdict.DISABLE -> "disable or uninstall it if this phone allows it, nothing to move"
        Verdict.LEAVE -> "leave it, nothing to do"
        Verdict.LAST -> "do this last"
    }

private fun effortText(effort: Effort): String =
    when (effort) {
        Effort.FIVE_MINUTES -> "about 5 minutes"
        Effort.FIFTEEN_MINUTES -> "about 15 minutes"
        Effort.ONE_HOUR -> "about an hour"
        Effort.HALF_A_DAY -> "about half a day"
    }
