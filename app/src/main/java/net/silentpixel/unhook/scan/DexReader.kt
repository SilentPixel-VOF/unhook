package net.silentpixel.unhook.scan

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Lists the classes a DEX file defines, as `com.example.Name` (inner classes keep their `$`).
 *
 * Our own reader rather than a bytecode library: the scan needs nothing but the class names, which
 * the format keeps in three fixed tables (class definitions point at type ids, which point at
 * strings), and fewer dependencies keep the app easier to verify (PROGRESS.md, 2026-09-30). Written
 * from the format's documentation (source.android.com, "Dalvik executable format"), not from any
 * scanner's code.
 *
 * Only classes the file defines are listed, not the ones it merely refers to: a tracker counts when
 * its code is inside the app. A class name that appears only inside a string never counts.
 */
object DexReader {

    /** DEX versions whose layout is read here: 035 to 040, all that d8 writes as of 2026. */
    private val SUPPORTED_VERSIONS = setOf("035", "036", "037", "038", "039", "040")

    class UnreadableDexException(message: String) : Exception(message)

    fun classNames(dex: ByteArray): List<String> {
        if (dex.size < HEADER_SIZE) throw UnreadableDexException("shorter than a DEX header")
        val magic = String(dex, 0, 4, Charsets.US_ASCII)
        val version = String(dex, 4, 3, Charsets.US_ASCII)
        if (magic != "dex\n" || dex[7] != 0.toByte()) throw UnreadableDexException("not a DEX file")
        if (version !in SUPPORTED_VERSIONS) throw UnreadableDexException("DEX version $version")

        val buf = ByteBuffer.wrap(dex).order(ByteOrder.LITTLE_ENDIAN)
        val stringIdsSize = buf.getInt(0x38)
        val stringIdsOff = buf.getInt(0x3C)
        val typeIdsSize = buf.getInt(0x40)
        val typeIdsOff = buf.getInt(0x44)
        val classDefsSize = buf.getInt(0x60)
        val classDefsOff = buf.getInt(0x64)
        // The header is read from the file, so it is checked before it is believed: a count or an
        // offset that puts a table outside the file (a damaged or crafted app) is refused here,
        // before anything is allocated from it. A negative count once threw an exception nobody
        // caught, and stopped the whole scan over one app.
        checkTable(stringIdsOff, stringIdsSize, 4, dex.size)
        checkTable(typeIdsOff, typeIdsSize, 4, dex.size)
        checkTable(classDefsOff, classDefsSize, CLASS_DEF_SIZE, dex.size)

        return try {
            List(classDefsSize) { i ->
                val typeIdx = buf.getInt(classDefsOff + i * CLASS_DEF_SIZE)
                check(typeIdx in 0 until typeIdsSize) { "type index out of range" }
                val stringIdx = buf.getInt(typeIdsOff + typeIdx * 4)
                check(stringIdx in 0 until stringIdsSize) { "string index out of range" }
                descriptorToName(readString(dex, buf.getInt(stringIdsOff + stringIdx * 4)))
            }
        } catch (e: IndexOutOfBoundsException) {
            throw UnreadableDexException("a table points outside the file")
        } catch (e: IllegalStateException) {
            throw UnreadableDexException(e.message ?: "inconsistent tables")
        }
    }

    private fun checkTable(offset: Int, count: Int, itemSize: Int, fileSize: Int) {
        if (count < 0 || offset < 0 || offset.toLong() + count.toLong() * itemSize > fileSize) {
            throw UnreadableDexException("a table lies outside the file")
        }
    }

    // A string_data_item: its length in UTF-16 units as ULEB128, then MUTF-8 bytes ending in 0.
    // Class descriptors are ASCII in practice; any other byte decodes as UTF-8, close enough to
    // compare against package names, which are ASCII.
    private fun readString(dex: ByteArray, offset: Int): String {
        var pos = offset
        while (dex[pos].toInt() and 0x80 != 0) pos++ // skip the ULEB128 length
        pos++
        val start = pos
        while (dex[pos] != 0.toByte()) pos++
        return String(dex, start, pos - start, Charsets.UTF_8)
    }

    // "Lcom/example/Name;" to "com.example.Name". Anything else (never a class definition in a
    // valid file) is returned as it is.
    internal fun descriptorToName(descriptor: String): String =
        if (descriptor.length > 2 && descriptor[0] == 'L' && descriptor.last() == ';') {
            descriptor.substring(1, descriptor.length - 1).replace('/', '.')
        } else {
            descriptor
        }

    private const val HEADER_SIZE = 0x70
    private const val CLASS_DEF_SIZE = 32
}
