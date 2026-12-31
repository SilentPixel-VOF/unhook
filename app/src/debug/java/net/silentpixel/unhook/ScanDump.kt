package net.silentpixel.unhook

import android.content.Context
import java.io.File
import net.silentpixel.unhook.checklist.Footprint
import net.silentpixel.unhook.scan.GoogleUses
import net.silentpixel.unhook.scan.InstalledApp
import net.silentpixel.unhook.scan.ScanResult
import net.silentpixel.unhook.scan.ScanState

/**
 * Debug builds only (a release build has an empty twin): after each scan, the whole result as plain
 * text in the app's private storage, so a check on a phone reads it in one command instead of
 * scrolling the screen for minutes (`run-android` skill). It lists the phone's apps, so it stays in
 * the app's own files: never the shared log, never Downloads. Backup is off for the app.
 */
object ScanDump {
    const val FILE = "last-scan.txt"

    fun write(context: Context, done: ScanState.Done) {
        // A dump that cannot be written must not cost the user the scan.
        try {
            File(context.filesDir, FILE).writeText(scanReport(done.result, done.footprint))
        } catch (e: Exception) {
            // Best-effort debug dump; ignore write failures.
        }
    }
}

/**
 * Everything the results screen rests on, one fact to a line, with enum names rather than the
 * screen's wording: made to be counted and compared between builds, not read by a user.
 */
fun scanReport(result: ScanResult, footprint: Footprint): String = buildString {
    fun line(text: String) = append(text).append('\n')
    fun app(app: InstalledApp) =
        "${app.label} (${app.packageName})" +
            (if (app.isEnabled) "" else " DISABLED") +
            (if (app.hasLauncherIcon == false) " NO_ICON" else "")

    line("apps ${result.appCount}")
    line("score ${footprint.score}, ${footprint.swaps.size + footprint.otherApps.size} items")
    line("left out of the app list ${result.leftOutOfAppList.size}")
    result.leftOutOfAppList.forEach { line("  ${app(it)}") }

    line("CHECKLIST ${footprint.swaps.size}")
    footprint.swaps.forEach {
        line("  ${it.points} ${it.reason} ${it.replacement?.verdict ?: "NO_ADVICE"} ${app(it.app)}")
    }
    line("OTHER APPS ${footprint.otherApps.size}")
    footprint.otherApps.forEach {
        line("  ${it.points} ${it.reason} ${it.withoutGoogle ?: "-"} ${app(it.app)}")
    }

    line("GOOGLE APPS ${result.googleApps.size}")
    result.googleApps.forEach { line("  ${app(it.app)} ${it.certificate.sha256}") }

    val verdicts = result.playServicesApps.groupingBy { it.withoutGoogle }.eachCount()
    line("PLAY SERVICES ${result.playServicesApps.size} $verdicts")
    result.playServicesApps.forEach { finding ->
        line("  ${finding.withoutGoogle} ${app(finding.app)}")
        finding.declaredVersion?.let { line("    declares $it") }
        finding.className?.let { line("    contains $it") }
        for ((use, marks) in GoogleUses.byUse(finding.uses)) {
            line("    $use ${marks.joinToString { "${it.kind} ${it.name}" }}")
        }
        finding.unknownParts.forEach {
            line("    ${if (GoogleUses.isRenamed(it)) "RENAMED" else "UNKNOWN"} $it")
        }
    }

    line("TRACKERS ${if (result.trackersChecked) result.trackerApps.size else "NOT_CHECKED"}")
    result.trackerApps.forEach { finding ->
        line("  ${app(finding.app)}")
        finding.trackers.forEach { line("    ${it.tracker.name} ${it.className}") }
    }

    line("REPLACEMENTS ${result.googleReplacements.size}")
    result.googleReplacements.forEach { line("  ${app(it)}") }
    line("ANDROID MODULES ${result.androidModules.size}")
    line("CODE NOT IN APK ${result.codeNotInApk}")
    line("CODE UNREADABLE ${result.codeUnreadable}")
}
