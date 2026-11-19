package net.silentpixel.unhook.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CodeReuseTest {

    private val stamp =
        CodeStamp(
            versionCode = 42,
            lastUpdateTime = 1_700_000_000_000,
            apkPaths = listOf("/data/app/org.example.notes-1/base.apk"),
            reader = "7@1700000000000",
        )

    private val evidence =
        CodeEvidence(
            status = CodeStatus.READ,
            trackers = emptyList(),
            playServicesClass = "com.google.android.gms.common.GoogleApiAvailability",
        )

    private val notes =
        InstalledApp(
            packageName = "org.example.notes",
            label = "Notes",
            isSystem = false,
            isEnabled = true,
            hasCode = true,
            isAndroidModule = false,
            signers = emptyList(),
            playServicesVersion = null,
            code = evidence,
            codeStamp = stamp,
        )

    @Test
    fun `an app read from the same build is not read again`() {
        assertEquals(evidence, CodeReuse(listOf(notes)).evidenceFor(notes.packageName, stamp))
    }

    @Test
    fun `an updated app is read again`() {
        val reuse = CodeReuse(listOf(notes))
        assertNull(reuse.evidenceFor(notes.packageName, stamp.copy(versionCode = 43)))
        assertNull(reuse.evidenceFor(notes.packageName, stamp.copy(lastUpdateTime = 1)))
        assertNull(
            reuse.evidenceFor(
                notes.packageName,
                stamp.copy(apkPaths = listOf("/data/app/org.example.notes-2/base.apk")),
            )
        )
        // A split APK added by an update can hold code of its own.
        assertNull(
            reuse.evidenceFor(
                notes.packageName,
                stamp.copy(apkPaths = stamp.apkPaths + "/data/app/org.example.notes-1/split.apk"),
            )
        )
    }

    @Test
    fun `a new build of Unhook reads every app again`() {
        assertNull(
            CodeReuse(listOf(notes)).evidenceFor(notes.packageName, stamp.copy(reader = "8@1"))
        )
    }

    @Test
    fun `a result that could not be read in full is read again`() {
        val unreadable = notes.copy(code = evidence.copy(status = CodeStatus.UNREADABLE))
        assertNull(CodeReuse(listOf(unreadable)).evidenceFor(notes.packageName, stamp))
    }

    @Test
    fun `an app with no DEX file keeps that result`() {
        val noDex = notes.copy(code = CodeEvidence(CodeStatus.NO_DEX, emptyList(), null))
        assertEquals(noDex.code, CodeReuse(listOf(noDex)).evidenceFor(notes.packageName, stamp))
    }

    @Test
    fun `an app the last scan did not read, or did not know, is read`() {
        // Saved by a build from before stamps, or code not read at all.
        val unstamped = notes.copy(codeStamp = null)
        assertNull(CodeReuse(listOf(unstamped)).evidenceFor(notes.packageName, stamp))
        assertNull(CodeReuse(listOf(notes.copy(code = null))).evidenceFor(notes.packageName, stamp))
        assertNull(CodeReuse(listOf(notes)).evidenceFor("org.example.other", stamp))
        assertNull(CodeReuse.NONE.evidenceFor(notes.packageName, stamp))
    }
}
