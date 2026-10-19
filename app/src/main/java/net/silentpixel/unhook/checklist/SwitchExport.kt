package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.GoogleUse
import net.silentpixel.unhook.scan.PhoneFit
import net.silentpixel.unhook.scan.Setups
import net.silentpixel.unhook.scan.Support
import net.silentpixel.unhook.scan.ThisPhone
import net.silentpixel.unhook.scan.WithoutGoogle

/** What the export needs for its "Ready to switch OS?" part, as the tab shows it. */
data class SwitchExport(
    val reports: List<SetupReport>,
    val setups: Setups,
    /** The apps the user cannot do without. */
    val mustHave: Set<String>,
    /** This phone on each system's list; null leaves those lines out. */
    val phone: ThisPhone?,
)

/**
 * The "Switch OS" tab as plain text, under the export's own heading: this phone on each system's
 * list, then per setup the counts, the must-have apps, every app by prediction with the parts
 * behind it, what each part does there and the pages that says so. The evidence for each part is
 * the app's own lines under "Other apps to reconsider", so it is not repeated here. In English, as
 * the rest of the export is.
 */
internal fun switchReportLines(switch: SwitchExport): List<String> = buildList {
    add(
        "What may happen to the apps that use Google Play services on a phone without " +
            "Google's own setup. Read from what each app contains, never from running it, so " +
            "this is a prediction: \"likely works\" is the most Unhook says. The evidence for " +
            "each app is under \"Other apps to reconsider\"."
    )

    switch.phone?.let { phone ->
        add("")
        add("This phone: ${phone.name} (codename ${phone.device}).")
        for (fit in phone.fits) {
            add(
                "${fitLine(fit, phone)} (${fit.list.name}'s list: ${fit.list.url}, read ${fit.list.read})"
            )
        }
        add(
            "LineageOS supports hundreds of phones, too many to carry: look for ${phone.device} " +
                "on ${phone.lineageos}"
        )
    }

    for (report in switch.reports) {
        val mustHave = report.mustHave(switch.mustHave)
        add("")
        add("${setupName(report.setup)} (${setupSystems(report.setup)})")
        add(
            "  ${report.apps.size} apps use Google Play services. " +
                WithoutGoogle.entries.joinToString(" ") {
                    "${verdictInLine(it).replaceFirstChar(Char::uppercase)}: ${report.count(it)}."
                }
        )
        if (mustHave.isEmpty()) {
            add("  Must-have apps: none marked.")
        } else {
            add("  ${mustHaveLead(mustHave.count { it.atRisk }, mustHave.size)}")
            add("  Your must-have apps (${mustHave.size}):")
            mustHave.forEach { add(appLine(it)) }
        }

        val blocking = report.blocking(switch.mustHave)
        add("  May stop you switching (${blocking.size}):")
        if (blocking.isEmpty()) add("    None.")
        blocking.forEach { add(appLine(it)) }
        val checking = report.checking(switch.mustHave)
        if (checking.isNotEmpty()) {
            add(
                "  Checks the phone with Google (${checking.size}): banking apps and some games " +
                    "refuse to run when this check fails; in other apps it guards one feature. " +
                    "Unhook cannot tell which from the app's code."
            )
            checking.forEach { add(appLine(it)) }
        }
        for (verdict in
            listOf(
                WithoutGoogle.PARTS_MAY_NOT_WORK,
                WithoutGoogle.CANNOT_TELL,
                WithoutGoogle.NO_SIGN,
            )) {
            val apps = report.rest(verdict, switch.mustHave)
            if (apps.isEmpty()) continue
            add("  ${restTitle(verdict)} (${apps.size}):")
            apps.forEach { add(appLine(it)) }
        }

        val parts = report.apps.flatMap { it.parts }.distinctBy { it.use }.sortedBy { it.use }
        if (parts.isNotEmpty()) {
            add("  What each part does here:")
            parts.forEach { add("    ${partLine(it, report.setup)}") }
        }
        if (report.googleAppCount > 0) {
            add(
                "  Google's own apps (${report.googleAppCount}), as the sources say; the " +
                    "checklist's swaps stay the advice:"
            )
            for (google in report.googleApps) {
                val app = google.finding.app
                val note = google.row.note?.let { ". $it" }.orEmpty()
                add(
                    "    ${app.label} (${app.packageName}): ${supportInLine(google.row.level)}$note."
                )
            }
            val more = report.googleAppsUnsourced
            if (more > 0) {
                add(
                    if (report.googleApps.isEmpty()) "    No source says how any of them do here."
                    else "    $more more: no source says how they do here."
                )
            }
        }
        val setup = report.setup.setup
        if (setup == null) {
            add("  Read from what each app contains, as the checklist's verdicts are.")
        } else {
            add("  Sources (a part none of them names counts as unknown, never as working):")
            switch.setups.sourcesFor(setup).forEach {
                add("    ${it.title}: ${it.url}, read ${it.read}")
            }
        }
    }
}

/** "9292 (nl.negentwee): may not work. Parts: ...", indented under its list. */
private fun appLine(app: SetupApp): String {
    val line = StringBuilder("    ${app.finding.app.label} (${app.packageName}): ")
    line.append(verdictInLine(app.verdict))
    if (app.codeUnclear) {
        line.append(
            ". Every part Unhook recognised works here, but some of the app's Google code is " +
                "renamed or could not be read"
        )
    }
    if (app.parts.isNotEmpty()) {
        line.append(". Parts to check: ").append(app.parts.joinToString { partName(it.use) })
    }
    return line.append('.').toString()
}

private fun partLine(part: SetupPart, setup: ReportSetup): String {
    val name = partName(part.use)
    val note = part.row?.note
    return when {
        setup == ReportSetup.NONE -> "$name: does not work here"
        part.level == Support.UNKNOWN -> "$name: no source says how this works here"
        note != null -> "$name: $note"
        else -> "$name: does not work here"
    }
}

private fun fitLine(fit: PhoneFit, phone: ThisPhone): String =
    when (fit) {
        is PhoneFit.Listed ->
            "${fit.list.name} supports this phone, listed as ${fit.device.name}" +
                fit.device.until
                    ?.let { ", on extended support: security updates until $it" }
                    .orEmpty() +
                "."
        is PhoneFit.NotListed ->
            "${fit.list.name} supports some ${fit.brand.name} phones, but this one is not on " +
                "its list."
        is PhoneFit.OtherBrand -> {
            val names = fit.list.brands.map { it.name }.distinct()
            val listed =
                if (names.size < 2) names.joinToString()
                else names.dropLast(1).joinToString() + " or " + names.last()
            "${fit.list.name} runs only on $listed phones; this phone is made by ${phone.maker}."
        }
    }

private fun mustHaveLead(blocking: Int, total: Int): String =
    when {
        total == 1 && blocking == 1 -> "Your must-have app may stop you switching."
        total == 1 -> "Your must-have app is not among the apps that may stop you switching."
        blocking == 0 -> "None of your $total must-have apps may stop you switching."
        else -> "$blocking of your $total must-have apps may stop you switching."
    }

private fun setupName(setup: ReportSetup): String =
    when (setup) {
        ReportSetup.NONE -> "No Google Play services"
        ReportSetup.MICROG -> "microG"
        ReportSetup.SANDBOXED_PLAY -> "Sandboxed Google Play"
    }

private fun setupSystems(setup: ReportSetup): String =
    when (setup) {
        ReportSetup.NONE -> "LineageOS and other systems with nothing in Google's place"
        ReportSetup.MICROG ->
            "CalyxOS, /e/OS and LineageOS for microG, with microG in Google's place"
        ReportSetup.SANDBOXED_PLAY -> "GrapheneOS, with Google Play installed as an ordinary app"
    }

private fun supportInLine(level: Support): String =
    when (level) {
        Support.WORKS -> "works"
        Support.PARTLY -> "works in part"
        Support.DOES_NOT_WORK -> "does not work"
        Support.UNKNOWN -> "no source says"
    }

/** The prediction inside a sentence: lower case, but for Unhook's own name. */
private fun verdictInLine(verdict: WithoutGoogle): String =
    when (verdict) {
        WithoutGoogle.MAY_NOT_WORK -> "may not work"
        WithoutGoogle.PARTS_MAY_NOT_WORK -> "parts may not work"
        WithoutGoogle.NO_SIGN -> "likely works"
        WithoutGoogle.CANNOT_TELL -> "Unhook cannot tell"
    }

private fun restTitle(verdict: WithoutGoogle): String =
    when (verdict) {
        WithoutGoogle.PARTS_MAY_NOT_WORK -> "Other apps where parts may not work"
        WithoutGoogle.CANNOT_TELL -> "Apps Unhook cannot tell about"
        WithoutGoogle.NO_SIGN -> "Apps that likely work"
        WithoutGoogle.MAY_NOT_WORK -> "May not work"
    }

/** The short name the tab uses for each part; the export's evidence lines have the sentence. */
private fun partName(use: GoogleUse): String =
    when (use) {
        GoogleUse.LICENCE_CHECK -> "Play Store licence check"
        GoogleUse.INTEGRITY -> "Play Integrity"
        GoogleUse.PUSH -> "Push messages"
        GoogleUse.MAPS -> "Google Maps in the app"
        GoogleUse.SIGN_IN -> "Google sign-in"
        GoogleUse.FIDO -> "Passkeys and security keys"
        GoogleUse.LOCATION -> "Location"
        GoogleUse.PURCHASES -> "Play Store purchases"
        GoogleUse.PAY -> "Google Pay in the app"
        GoogleUse.CAST -> "Cast"
        GoogleUse.GAMES -> "Google Play Games"
        GoogleUse.PHOTOS_BACKUP -> "Google Photos backup"
        GoogleUse.AI_CORE -> "On-device AI (AICore)"
        GoogleUse.SPEECH_SERVICES -> "Speech recognition"
        GoogleUse.FIREBASE_MODEL -> "Models from Firebase"
        GoogleUse.BARCODES -> "Barcode scanning"
        GoogleUse.VISION -> "Mobile Vision"
        GoogleUse.ML_KIT,
        GoogleUse.BARCODES_BUNDLED,
        GoogleUse.ML_KIT_BUNDLED,
        GoogleUse.ML_KIT_DOWNLOADS -> "ML Kit"
        GoogleUse.NETWORK,
        GoogleUse.NETWORK_OWN -> "Cronet network code"
        GoogleUse.ADS -> "Ads"
        GoogleUse.MEASUREMENT -> "Measurement"
        GoogleUse.APP_SET_ID -> "App set ID"
    }
