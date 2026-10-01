package net.silentpixel.unhook.checklist

import net.silentpixel.unhook.scan.DefaultRole
import net.silentpixel.unhook.scan.InstalledApp
import org.junit.Assert.assertEquals
import org.junit.Test

class GroupsTest {

    private fun item(
        packageName: String,
        icon: Boolean?,
        reason: Reason = Reason.LISTED_GOOGLE_APP,
        points: Int = 3,
    ) =
        ChecklistItem(
            InstalledApp(
                packageName = packageName,
                label = packageName,
                isSystem = true,
                isEnabled = true,
                hasCode = true,
                isAndroidModule = false,
                signers = emptyList(),
                playServicesVersion = null,
                hasLauncherIcon = icon,
            ),
            points,
            reason,
            role = if (reason == Reason.DEFAULT_ROLE) DefaultRole.KEYBOARD else null,
        )

    private val maps = item("maps", icon = true, points = 6)
    private val feedback = item("feedback", icon = false)
    private val services = item("gms", icon = false, reason = Reason.CORE_SERVICE, points = 8)
    private val keyboard = item("gboard", icon = false, reason = Reason.DEFAULT_ROLE, points = 10)
    private val unknown = item("unknown", icon = null)
    private val footprint =
        Footprint(
            score = 30,
            swaps = listOf(keyboard, services, maps, feedback, unknown),
            otherApps = emptyList(),
        )

    @Test
    fun `a part with no drawer icon goes to the background, in the checklist's order`() {
        val groups = footprint.groups(emptySet())

        assertEquals(listOf(feedback), groups.background)
        assertEquals(listOf(keyboard, services, maps, unknown), groups.toDo)
    }

    @Test
    fun `core services and default apps stay on the list without a drawer icon`() {
        val toDo = footprint.groups(emptySet()).toDo

        assertEquals(true, services in toDo)
        assertEquals(true, keyboard in toDo)
    }

    @Test
    fun `an app whose icon the phone would not report stays on the list`() {
        assertEquals(true, unknown in footprint.groups(emptySet()).toDo)
    }

    @Test
    fun `a marked app goes to cannot change first, background part or not`() {
        val groups = footprint.groups(setOf("feedback", "maps"))

        assertEquals(listOf(maps, feedback), groups.cannotChange)
        assertEquals(emptyList<ChecklistItem>(), groups.background)
        assertEquals(9, groups.cannotChangePoints)
    }

    @Test
    fun `every app is in exactly one group, so the points add up as before`() {
        val groups = footprint.groups(setOf("maps"))
        val all = groups.toDo + groups.background + groups.cannotChange

        assertEquals(footprint.swaps.toSet(), all.toSet())
        assertEquals(footprint.swaps.size, all.size)
    }
}
