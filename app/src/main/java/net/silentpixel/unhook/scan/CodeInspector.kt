package net.silentpixel.unhook.scan

import java.io.File
import java.util.zip.ZipFile
import kotlinx.serialization.Serializable

/**
 * What reading an app's code found. Null on an app means its code was not read (see Classifier).
 */
@Serializable
data class CodeEvidence(
    val status: CodeStatus,
    /** One entry per tracker found, with the first class that matched its signature. */
    val trackers: List<TrackerMatch>,
    /** The first class of Google Play services inside the app, if any. */
    val playServicesClass: String?,
    /** What the code shows the app uses Google for, one entry per use. */
    val uses: List<UseEvidence> = emptyList(),
    /** The first class of each part of Play services the list of uses does not know. */
    val unknownParts: List<String> = emptyList(),
)

@Serializable
enum class CodeStatus {
    /** Every DEX file in the app was read. */
    READ,
    /**
     * The APK holds no DEX file: common for apps preinstalled on the system image, whose code is
     * compiled ahead of time outside the APK. Nothing can be said about their trackers.
     */
    NO_DEX,
    /** A DEX file could not be read (a format this app does not know, or a damaged file). */
    UNREADABLE,
}

@Serializable data class TrackerMatch(val tracker: Tracker, val className: String)

/**
 * Matches class names against tracker signatures, the way Exodus defines them: each signature is a
 * regular expression searched for anywhere in a class name, written with dots
 * (`com.google.firebase.analytics.`). Our own implementation, from the data format, not from
 * Exodus' AGPL code.
 */
class SignatureMatcher(trackers: List<Tracker>) {

    // A blank signature (Exodus has some: trackers it only knows by their network traffic) would
    // match every class, so it is left out rather than trusted.
    private val compiled =
        trackers.filter { it.codeSignature.isNotBlank() }.map { it to Pattern.of(it.codeSignature) }

    fun match(classNames: Sequence<String>): Pair<List<TrackerMatch>, String?> {
        val found = LinkedHashMap<Int, TrackerMatch>()
        var playServicesClass: String? = null
        for (name in classNames) {
            if (playServicesClass == null && name.startsWith(GoogleUses.PLAY_SERVICES_PACKAGE)) {
                playServicesClass = name
            }
            for ((tracker, pattern) in compiled) {
                if (tracker.id !in found && pattern.containsMatchIn(name)) {
                    found[tracker.id] = TrackerMatch(tracker, name)
                }
            }
        }
        return found.values.toList() to playServicesClass
    }

    /**
     * Most signatures are plain names where `.` means "any character", as in a regular expression.
     * Those are matched by hand, which is exact and much faster over tens of thousands of classes;
     * anything with other regular-expression syntax goes through [Regex].
     */
    private sealed interface Pattern {
        fun containsMatchIn(text: String): Boolean

        class Literals(alternatives: List<String>) : Pattern {
            private val alternatives = alternatives.map(::Alternative)

            override fun containsMatchIn(text: String) = this.alternatives.any { it.foundIn(text) }
        }

        /**
         * One `|` alternative. Its longest run without a wildcard (the "anchor", such as
         * `crashlytics`) must appear in any match, so a fast [String.indexOf] finds the only places
         * worth checking in full. Same answers as checking every position; the test suite holds it
         * to that.
         */
        class Alternative(private val pattern: String) {
            private val anchor: String
            private val anchorOffset: Int

            init {
                var best = ""
                var bestOffset = 0
                var start = 0
                for (segment in pattern.split('.')) {
                    if (segment.length > best.length) {
                        best = segment
                        bestOffset = start
                    }
                    start += segment.length + 1
                }
                anchor = best.replace('\u0000', '.')
                anchorOffset = bestOffset
            }

            fun foundIn(text: String): Boolean {
                if (anchor.isEmpty()) return indexWithWildcards(text, pattern, 0, text.length)
                var at = text.indexOf(anchor)
                while (at >= 0) {
                    val start = at - anchorOffset
                    if (start >= 0 && matchesAt(text, pattern, start)) return true
                    at = text.indexOf(anchor, at + 1)
                }
                return false
            }
        }

        class Expression(private val regex: Regex) : Pattern {
            override fun containsMatchIn(text: String) = regex.containsMatchIn(text)
        }

        companion object {
            // Letters, digits, `_` and `.`; anything else (including `$`, an anchor) is a real
            // expression.
            private val PLAIN = Regex("""[A-Za-z0-9_.]+""")

            fun of(signature: String): Pattern {
                val alternatives = signature.split('|')
                return if (
                    alternatives.all { it.isNotEmpty() && PLAIN.matches(it.replace("\\.", ".")) }
                ) {
                    Literals(alternatives.map { it.replace("\\.", "\u0000") })
                } else {
                    Expression(Regex(signature))
                }
            }

            // An unescaped '.' matches any character; an escaped one (stored as \u0000) only '.'.
            private fun indexWithWildcards(
                text: String,
                pattern: String,
                from: Int,
                to: Int,
            ): Boolean {
                for (start in from until to) if (matchesAt(text, pattern, start)) return true
                return false
            }

            private fun matchesAt(text: String, pattern: String, start: Int): Boolean {
                if (start + pattern.length > text.length) return false
                for (i in pattern.indices) {
                    val c = text[start + i]
                    val ok =
                        when (val p = pattern[i]) {
                            '.' -> true
                            '\u0000' -> c == '.'
                            else -> c == p
                        }
                    if (!ok) return false
                }
                return true
            }
        }
    }
}

/**
 * Reads the DEX files inside an app's APKs (the base and any splits) and matches their classes. A
 * DEX file that unpacks to more than [maxDexBytes] is unreadable rather than read.
 */
class CodeInspector(
    private val matcher: SignatureMatcher,
    private val maxDexBytes: Int = MAX_DEX_BYTES,
) {

    fun inspect(apkPaths: List<String>): CodeEvidence {
        // One DEX file in memory at a time (a large app has several of 10 MB and more); only the
        // class names are kept.
        val classNames = ArrayList<String>()
        var dexCount = 0
        var unreadable = false
        for (path in apkPaths) {
            try {
                ZipFile(File(path)).use { zip ->
                    for (entry in
                        zip.entries().asSequence().filter { DEX_ENTRY.matches(it.name) }) {
                        dexCount++
                        val dex = zip.getInputStream(entry).use { readAtMost(it, maxDexBytes) }
                        if (dex == null) {
                            unreadable = true
                            continue
                        }
                        try {
                            classNames += DexReader.classNames(dex)
                        } catch (e: DexReader.UnreadableDexException) {
                            unreadable = true
                        } catch (e: RuntimeException) {
                            // The file comes from another app and may be crafted. Whatever the
                            // reader missed costs this app its reading, never the whole scan.
                            unreadable = true
                        }
                    }
                }
            } catch (e: java.io.IOException) {
                unreadable = true
            } catch (e: SecurityException) {
                unreadable = true
            } catch (e: RuntimeException) {
                unreadable = true
            }
        }
        if (dexCount == 0 && !unreadable) return CodeEvidence(CodeStatus.NO_DEX, emptyList(), null)

        val (trackers, playServicesClass) = matcher.match(classNames.asSequence())
        val codeUses = GoogleUses.fromClasses(classNames.asSequence())
        return CodeEvidence(
            status = if (unreadable) CodeStatus.UNREADABLE else CodeStatus.READ,
            trackers = trackers,
            playServicesClass = playServicesClass,
            uses = codeUses.uses,
            unknownParts = codeUses.unknownParts,
        )
    }

    // The size a zip entry declares can be anything, so the bytes are counted as they come.
    private fun readAtMost(input: java.io.InputStream, max: Int): ByteArray? {
        val out = java.io.ByteArrayOutputStream()
        val chunk = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(chunk)
            if (n < 0) return out.toByteArray()
            if (out.size() + n > max) return null
            out.write(chunk, 0, n)
        }
    }

    private companion object {
        // A DEX file holds at most 65,536 methods, which in practice keeps it under about 20 MB.
        // An entry that unpacks to more is damaged or a zip bomb, and reading it whole could take
        // the memory of the scan's other threads with it.
        const val MAX_DEX_BYTES = 64 * 1024 * 1024

        // classes.dex, classes2.dex, ... at the root of the APK; DEX files elsewhere are data.
        val DEX_ENTRY = Regex("""classes\d*\.dex""")
    }
}
